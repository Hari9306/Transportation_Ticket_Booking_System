package ui.bus;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import java.util.Locale;
import dao.bus.BusScheduleDAO;
import dao.bus.BusSeatBookingDAO;
import ui.common.DatePickerButton;

/**
 * Bus Search and Listing UI - Select route and choose a bus
 */
public class BusSearchUI extends JFrame {

    private static final Color PRIMARY      = new Color(33, 150, 243);
    private static final Color PRIMARY_DARK = new Color(21, 101, 192);
    private static final Color ACCENT       = new Color(255, 152, 0);
    private static final Color BG           = new Color(245, 245, 245);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color SEAT_BOOKED  = new Color(244, 67, 54);
    private static final Color TEXT_DARK    = new Color(33, 33, 33);
    private static final Color TEXT_LIGHT   = Color.WHITE;
    private static final Font  TITLE_FONT   = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  LABEL_FONT   = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font  BTN_FONT     = new Font("Segoe UI", Font.BOLD, 14);

    private String username;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    private JComboBox<String> fromCombo, toCombo;
    private DatePickerButton datePicker;
    private JPanel busListPanel;

    public BusSearchUI(String username) {
        this.username = username;
        
        setTitle("Bus Ticket Booking - Search");
        setSize(900, 680);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BG);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG);

        mainPanel.add(buildRoutePanel(), "ROUTE");
        mainPanel.add(buildBusListPanel(), "BUSES");

        add(mainPanel);
        cardLayout.show(mainPanel, "ROUTE");
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════
    //  PANEL 1 – Route Selection
    // ══════════════════════════════════════════════════════════════
    private JPanel buildRoutePanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        
        // Back Button - Top Left
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backBtn.setBackground(new Color(100, 100, 100));
        backBtn.setForeground(TEXT_LIGHT);
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            new ui.UnifiedBookingSystem(username);
            dispose();
        });
        
        JPanel topLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topLeftPanel.setBackground(BG);
        topLeftPanel.add(backBtn);
        outer.add(topLeftPanel, BorderLayout.NORTH);

        JPanel card = createCard(460, 420);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = centeredLabel("Select Your Route", TITLE_FONT, PRIMARY_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 25, 0));
        card.add(title);

        card.add(fieldLabel("From"));
        fromCombo = styledCombo();
        card.add(wrapCenter(fromCombo, 320, 38));
        card.add(Box.createVerticalStrut(18));

        card.add(fieldLabel("To"));
        toCombo = styledCombo();
        card.add(wrapCenter(toCombo, 320, 38));
        card.add(Box.createVerticalStrut(18));

        card.add(fieldLabel("Journey Date"));
        datePicker = new DatePickerButton();
        datePicker.setButtonSize(200, 35);
        card.add(wrapCenter(datePicker, 320, 38));
        card.add(Box.createVerticalStrut(30));

        JButton search = styledButton("Search Buses", PRIMARY, TEXT_LIGHT);
        search.addActionListener(e -> onSearchBuses());
        card.add(wrapCenter(search, 220, 42));

        card.add(Box.createVerticalStrut(15));
        
        populateRouteDropdowns();

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private void populateRouteDropdowns() {
        BusScheduleDAO dao = new BusScheduleDAO();
        Set<String> froms = dao.getSourceAddresses();
        Set<String> tos = dao.getDestinationAddresses();
        froms.forEach(fromCombo::addItem);
        tos.forEach(toCombo::addItem);
    }

    private void onSearchBuses() {
        String from = (String) fromCombo.getSelectedItem();
        String to = (String) toCombo.getSelectedItem();
        String date = datePicker.getDateString();
        
        if (from == null || to == null) {
            showError("Select both addresses");
            return;
        }

        busListPanel.removeAll();
        busListPanel.setLayout(new BoxLayout(busListPanel, BoxLayout.Y_AXIS));

        BusScheduleDAO scheduleDAO = new BusScheduleDAO();
        BusSeatBookingDAO bookingDAO = new BusSeatBookingDAO();
        
        List<String[]> schedules = scheduleDAO.searchBusByRouteAndDate(from, to, date);
        
        if (schedules.isEmpty()) {
            busListPanel.add(centeredLabel("No buses found for this route.", LABEL_FONT, SEAT_BOOKED));
        } else {
            for (String[] schedule : schedules) {
                int schedId = Integer.parseInt(schedule[0]);
                int busId = Integer.parseInt(schedule[1]);
                String route = schedule[2] + "  →  " + schedule[3];
                String scheduleDate = schedule[4];
                String departureTime = schedule[5];
                String arrivalTime = schedule[6];
                double ticketPrice = Double.parseDouble(schedule[7]);
                
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                String priceFormatted = currencyFormat.format(ticketPrice);

                int booked = bookingDAO.countBookedSeats(schedId);

                JPanel busCard = createCard(650, 110);
                busCard.setMaximumSize(new Dimension(650, 110));
                busCard.setLayout(new BorderLayout(15, 0));
                busCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(6, 0, 6, 0),
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                                BorderFactory.createEmptyBorder(12, 18, 12, 18))));
                busCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                JLabel busIcon = new JLabel(new BusIcon(56, 40));
                busIcon.setPreferredSize(new Dimension(64, 48));
                JPanel iconWrap = new JPanel(new GridBagLayout());
                iconWrap.setOpaque(false);
                iconWrap.add(busIcon);
                busCard.add(iconWrap, BorderLayout.WEST);

                JPanel infoPanel = new JPanel(new GridLayout(3, 1));
                infoPanel.setOpaque(false);
                infoPanel.add(boldLabel("Bus #" + busId + "   |   " + route, 15, TEXT_DARK));
                infoPanel.add(boldLabel("Departure: " + departureTime + "   |   Arrival: " + arrivalTime + "   |   Seats: " + (32 - booked) + "/32",
                        12, new Color(100, 100, 100)));
                infoPanel.add(boldLabel("Ticket Price: " + priceFormatted + " per seat", 13, new Color(0, 128, 0)));
                busCard.add(infoPanel, BorderLayout.CENTER);

                JButton selectBtn = styledButton("Select", PRIMARY, TEXT_LIGHT);
                selectBtn.setPreferredSize(new Dimension(100, 36));
                selectBtn.addActionListener(ev -> onBusSelected(schedId, busId));
                JPanel btnWrap = new JPanel(new GridBagLayout());
                btnWrap.setOpaque(false);
                btnWrap.add(selectBtn);
                busCard.add(btnWrap, BorderLayout.EAST);

                busListPanel.add(Box.createVerticalStrut(6));
                busListPanel.add(busCard);
            }
        }

        busListPanel.revalidate();
        busListPanel.repaint();
        cardLayout.show(mainPanel, "BUSES");
    }

    // ══════════════════════════════════════════════════════════════
    //  PANEL 2 – Bus Listing
    // ══════════════════════════════════════════════════════════════
    private JPanel buildBusListPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);

        JPanel header = headerBar("Available Buses", () -> cardLayout.show(mainPanel, "ROUTE"));
        outer.add(header, BorderLayout.NORTH);

        busListPanel = new JPanel();
        busListPanel.setBackground(BG);
        JScrollPane scroll = new JScrollPane(busListPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    private void onBusSelected(int scheduleId, int busId) {
        new BusSeatSelectionUI(username, scheduleId, busId);
        dispose();
    }

    // ══════════════════════════════════════════════════════════════
    //  UI Helpers
    // ══════════════════════════════════════════════════════════════

    private JPanel headerBar(String title, Runnable onBack) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY_DARK);
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JButton back = new JButton("← Back");
        back.setFont(BTN_FONT);
        back.setForeground(TEXT_LIGHT);
        back.setBackground(PRIMARY_DARK);
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> onBack.run());
        bar.add(back, BorderLayout.WEST);

        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(TEXT_LIGHT);
        bar.add(lbl, BorderLayout.CENTER);

        return bar;
    }

    private JPanel createCard(int w, int h) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(w, h));
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        return card;
    }

    private JLabel centeredLabel(String text, Font font, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(fg);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(LABEL_FONT);
        l.setForeground(TEXT_DARK);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 70, 4, 0));
        return l;
    }

    private JLabel boldLabel(String text, int size, Color fg) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, size));
        l.setForeground(fg);
        return l;
    }

    private JComboBox<String> styledCombo() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(LABEL_FONT);
        cb.setBackground(Color.WHITE);
        cb.setMaximumSize(new Dimension(320, 38));
        return cb;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(BTN_FONT);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JPanel wrapCenter(JComponent comp, int w, int h) {
        comp.setPreferredSize(new Dimension(w, h));
        comp.setMaximumSize(new Dimension(w, h));
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrap.setOpaque(false);
        wrap.add(comp);
        return wrap;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ────── Bus icon ──────
    static class BusIcon implements Icon {
        private final int w, h;
        BusIcon(int w, int h) { this.w = w; this.h = h; }
        public int getIconWidth() { return w; }
        public int getIconHeight() { return h; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int bx = x + 2, by = y + 4, bw = w - 4, bh = h - 14;
            g2.setColor(new Color(33, 150, 243));
            g2.fillRoundRect(bx, by, bw, bh, 8, 8);
            g2.setColor(new Color(21, 101, 192));
            g2.fillRoundRect(bx, by, bw, 8, 8, 8);
            g2.setColor(new Color(187, 222, 251));
            int winY = by + 10, winH = 8, gap = 3;
            int winW = (bw - 10 - gap * 3) / 4;
            for (int i = 0; i < 4; i++) {
                g2.fillRoundRect(bx + 4 + i * (winW + gap), winY, winW, winH, 3, 3);
            }
            g2.setColor(new Color(144, 202, 249));
            g2.fillRoundRect(bx + bw - 14, by + 3, 12, bh - 6, 4, 4);
            g2.setColor(new Color(55, 55, 55));
            int wheelY = by + bh - 3, wheelR = 7;
            g2.fillOval(bx + 8, wheelY, wheelR, wheelR);
            g2.fillOval(bx + bw - 16, wheelY, wheelR, wheelR);
            g2.setColor(new Color(200, 200, 200));
            g2.fillOval(bx + 10, wheelY + 2, 3, 3);
            g2.fillOval(bx + bw - 14, wheelY + 2, 3, 3);
            g2.setColor(new Color(255, 235, 59));
            g2.fillOval(bx + bw - 5, by + bh - 8, 5, 5);
            g2.dispose();
        }
    }

    // ────── Rounded border ──────
    static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        RoundedBorder(int r, Color c) { radius = r; color = c; }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(4, 4, 4, 4); }
    }
}
