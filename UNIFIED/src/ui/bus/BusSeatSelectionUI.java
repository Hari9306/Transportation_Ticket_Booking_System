package ui.bus;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Set;
import dao.bus.BusPassengerDAO;
import dao.bus.BusSeatBookingDAO;
import ui.PaymentSimulator;
import db.DBConnection;
import java.sql.*;

/**
 * Bus Seat Selection UI - Select seat and book ticket
 */
public class BusSeatSelectionUI extends JFrame {

    private static final Color PRIMARY      = new Color(33, 150, 243);
    private static final Color PRIMARY_DARK = new Color(21, 101, 192);
    private static final Color ACCENT       = new Color(255, 152, 0);
    private static final Color BG           = new Color(245, 245, 245);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color SEAT_FREE    = new Color(76, 175, 80);
    private static final Color SEAT_BOOKED  = new Color(244, 67, 54);
    private static final Color SEAT_SELECTED= new Color(255, 193, 7);
    private static final Color TEXT_DARK    = new Color(33, 33, 33);
    private static final Color TEXT_LIGHT   = Color.WHITE;
    private static final Font  LABEL_FONT   = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font  BTN_FONT     = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font  SEAT_FONT    = new Font("Segoe UI", Font.BOLD, 12);

    private String username;
    private int scheduleId;
    private int busId;
    private int selectedSeatNo = -1;
    private JPanel seatGrid;
    private JLabel seatInfoLabel;

    public BusSeatSelectionUI(String username, int scheduleId, int busId) {
        this.username = username;
        this.scheduleId = scheduleId;
        this.busId = busId;

        setTitle("Bus Seat Selection - Bus #" + busId);
        setSize(700, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BG);

        setLayout(new BorderLayout());
        add(buildSeatPanel(), BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel buildSeatPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);

        JPanel header = headerBar("Select Your Seat", () -> {
            new BusSearchUI(username);
            dispose();
        });
        outer.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG);

        JPanel busBody = new JPanel();
        busBody.setLayout(new BoxLayout(busBody, BoxLayout.Y_AXIS));
        busBody.setBackground(CARD_BG);
        busBody.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(16, new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));

        // Driver area
        JPanel driverRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        driverRow.setOpaque(false);
        JLabel driverIcon = new JLabel("  🚗  Driver");
        driverIcon.setFont(new Font("Segoe UI", Font.BOLD, 13));
        driverIcon.setForeground(new Color(120, 120, 120));
        driverRow.add(driverIcon);
        busBody.add(driverRow);
        busBody.add(Box.createVerticalStrut(8));

        // Price display
        double ticketPrice = getTicketPrice();
        JLabel priceLabel = new JLabel(String.format("Ticket Price: ₹%.2f per seat", ticketPrice));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        priceLabel.setForeground(new Color(0, 128, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        busBody.add(priceLabel);
        busBody.add(Box.createVerticalStrut(8));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        busBody.add(sep);
        busBody.add(Box.createVerticalStrut(12));

        // Seat grid: 8 rows x 4 cols with aisle
        seatGrid = new JPanel(new GridLayout(8, 5, 6, 6));
        seatGrid.setOpaque(false);
        busBody.add(seatGrid);

        busBody.add(Box.createVerticalStrut(15));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        legend.setOpaque(false);
        legend.add(legendItem(SEAT_FREE, "Available"));
        legend.add(legendItem(SEAT_BOOKED, "Booked"));
        legend.add(legendItem(SEAT_SELECTED, "Selected"));
        busBody.add(legend);

        busBody.add(Box.createVerticalStrut(12));

        // Info + book button
        seatInfoLabel = new JLabel("Click a green seat to select it");
        seatInfoLabel.setFont(LABEL_FONT);
        seatInfoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        busBody.add(seatInfoLabel);
        busBody.add(Box.createVerticalStrut(10));

        JButton bookBtn = styledButton("Book Selected Seat", ACCENT, TEXT_DARK);
        bookBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        bookBtn.addActionListener(e -> onBookSeat());
        busBody.add(wrapCenter(bookBtn, 220, 42));

        center.add(busBody);
        outer.add(center, BorderLayout.CENTER);

        refreshSeatLayout();
        
        return outer;
    }

    private void refreshSeatLayout() {
        seatGrid.removeAll();
        BusSeatBookingDAO dao = new BusSeatBookingDAO();
        Set<Integer> booked = dao.getBookedSeats(scheduleId);
        selectedSeatNo = -1;
        seatInfoLabel.setText("Click a green seat to select it");

        int seatNum = 1;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 5; col++) {
                if (col == 2) {
                    JLabel aisle = new JLabel("");
                    aisle.setPreferredSize(new Dimension(20, 40));
                    seatGrid.add(aisle);
                    continue;
                }
                final int seat = seatNum;
                JButton btn = new JButton(String.valueOf(seat));
                btn.setFont(SEAT_FONT);
                btn.setPreferredSize(new Dimension(55, 40));
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);

                if (booked.contains(seat)) {
                    btn.setBackground(SEAT_BOOKED);
                    btn.setForeground(TEXT_LIGHT);
                    btn.setToolTipText("Seat " + seat + " – Booked");
                    btn.setEnabled(false);
                } else {
                    btn.setBackground(SEAT_FREE);
                    btn.setForeground(TEXT_LIGHT);
                    btn.setToolTipText("Seat " + seat + " – Available");
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    btn.addActionListener(ev -> {
                        selectedSeatNo = seat;
                        seatInfoLabel.setText("Selected Seat: " + seat);
                        highlightSelection();
                    });
                }
                seatGrid.add(btn);
                seatNum++;
            }
        }
        seatGrid.revalidate();
        seatGrid.repaint();
    }

    private void highlightSelection() {
        BusSeatBookingDAO dao = new BusSeatBookingDAO();
        Set<Integer> booked = dao.getBookedSeats(scheduleId);
        int seatNum = 1;
        for (Component comp : seatGrid.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                int s = seatNum;
                seatNum++;
                if (booked.contains(s)) continue;
                if (s == selectedSeatNo) {
                    btn.setBackground(SEAT_SELECTED);
                    btn.setForeground(TEXT_DARK);
                } else {
                    btn.setBackground(SEAT_FREE);
                    btn.setForeground(TEXT_LIGHT);
                }
            }
        }
    }

    private void onBookSeat() {
        if (selectedSeatNo == -1) {
            showError("Please select a seat first.");
            return;
        }

        BusSeatBookingDAO dao = new BusSeatBookingDAO();
        if (dao.getBookedSeats(scheduleId).contains(selectedSeatNo)) {
            showError("Seat " + selectedSeatNo + " is already booked! Please choose another.");
            refreshSeatLayout();
            return;
        }
        showPassengerForm();
    }

    private void showPassengerForm() {
        JDialog dlg = new JDialog(this, "Passenger Details", true);
        dlg.setSize(420, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);
        dlg.getContentPane().setBackground(CARD_BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        // Title
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        JLabel ttl = new JLabel("Enter Passenger Details");
        ttl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        ttl.setForeground(PRIMARY_DARK);
        form.add(ttl, g);

        g.gridwidth = 1;

        // Seat info
        g.gridy = 1; g.gridx = 0; g.gridwidth = 2;
        JLabel seatLbl = new JLabel("Bus #" + busId + "  |  Seat: " + selectedSeatNo);
        seatLbl.setFont(LABEL_FONT);
        seatLbl.setForeground(new Color(100, 100, 100));
        form.add(seatLbl, g);

        g.gridwidth = 1;

        // Passenger ID (auto-generated)
        BusPassengerDAO passengerDAO = new BusPassengerDAO();
        int nextPassengerId = passengerDAO.getNextPassengerId();
        g.gridy = 2; g.gridx = 0;
        form.add(formLabel("Passenger ID:"), g);
        g.gridx = 1;
        JTextField pidField = new JTextField(String.valueOf(nextPassengerId), 15);
        pidField.setFont(LABEL_FONT);
        pidField.setEditable(false);
        pidField.setBackground(new Color(230, 230, 230));
        form.add(pidField, g);

        // Name
        g.gridy = 3; g.gridx = 0;
        form.add(formLabel("Name:"), g);
        g.gridx = 1;
        JTextField nameField = new JTextField(15);
        nameField.setFont(LABEL_FONT);
        form.add(nameField, g);

        // Age
        g.gridy = 4; g.gridx = 0;
        form.add(formLabel("Age:"), g);
        g.gridx = 1;
        JTextField ageField = new JTextField(15);
        ageField.setFont(LABEL_FONT);
        form.add(ageField, g);

        // Gender
        g.gridy = 5; g.gridx = 0;
        form.add(formLabel("Gender:"), g);
        g.gridx = 1;
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderCombo.setFont(LABEL_FONT);
        form.add(genderCombo, g);

        // Buttons
        g.gridy = 6; g.gridx = 0; g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);

        JButton confirmBtn = styledButton("Confirm Booking", PRIMARY, TEXT_LIGHT);
        JButton cancelBtn = styledButton("Cancel", SEAT_BOOKED, TEXT_LIGHT);

        cancelBtn.addActionListener(e -> dlg.dispose());
        confirmBtn.addActionListener(e -> {
            String pidStr = pidField.getText().trim();
            String name = nameField.getText().trim();
            String ageStr = ageField.getText().trim();
            String gender = (String) genderCombo.getSelectedItem();

            if (pidStr.isEmpty() || name.isEmpty() || ageStr.isEmpty()) {
                showError("All fields are required.");
                return;
            }

            int passengerId, age;
            try {
                passengerId = Integer.parseInt(pidStr);
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException ex) {
                showError("Passenger ID and Age must be numbers.");
                return;
            }

            // Get ticket price
            double ticketPrice = getTicketPrice();
            
            // Show payment dialog
            boolean paymentSuccess = PaymentSimulator.showPaymentDialog(
                this, ticketPrice, "Bus Ticket Payment");
            
            if (!paymentSuccess) {
                JOptionPane.showMessageDialog(this, 
                    "Payment cancelled or failed!",
                    "Payment Failed", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Payment successful, proceed with booking
            if (bookSeat(passengerId, name, age, gender)) {
                dlg.dispose();
                JOptionPane.showMessageDialog(this,
                        " Booking Confirmed!\n\n" +
                        "Bus #" + busId + "\n" +
                        "Seat: " + selectedSeatNo + "\n" +
                        "Passenger: " + name + "\n" +
                        "Passenger ID: " + passengerId,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                
                closeAllFrames();
                new ui.UnifiedBookingSystem(username);
            }
        });

        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);
        form.add(btnPanel, g);

        dlg.add(form);
        dlg.setVisible(true);
    }

    /**
     * Get ticket price for this bus schedule
     */
    private double getTicketPrice() {
        double price = 800.00; // default
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT base_price FROM bus_schedule WHERE schedule_id = ?");
            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                price = rs.getDouble(1);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return price;
    }

    private boolean bookSeat(int passengerId, String name, int age, String gender) {
        BusSeatBookingDAO dao = new BusSeatBookingDAO();
        boolean success = dao.completeBooking(scheduleId, selectedSeatNo, 
                                             passengerId, name, age, gender, username);
        if (!success) {
            showError("Seat " + selectedSeatNo + " was just booked by someone else!\nPlease choose another seat.");
            refreshSeatLayout();
        }
        return success;
    }

    private void closeAllFrames() {
        java.awt.Frame[] frames = java.awt.Frame.getFrames();
        for (java.awt.Frame frame : frames) {
            if (frame instanceof JFrame && frame.isDisplayable()) {
                frame.dispose();
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  UI Helpers
    // ══════════════════════════════════════════════════════════════

    private JPanel headerBar(String title) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY_DARK);
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(TEXT_LIGHT);
        bar.add(lbl, BorderLayout.CENTER);

        return bar;
    }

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

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL_FONT);
        l.setForeground(TEXT_DARK);
        return l;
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

    private JPanel legendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel swatch = new JPanel();
        swatch.setBackground(color);
        swatch.setPreferredSize(new Dimension(18, 18));
        item.add(swatch);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.add(lbl);
        return item;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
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
