package ui.train;

import dao.train.CoachDAO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Coach extends JFrame {

    int scheduleId;
    String username;
    JPanel coachPanel;

    public Coach(String scheduleId, String username) {
        this.scheduleId = Integer.parseInt(scheduleId);
        this.username = username;

        setTitle("Select Coach");
        setSize(820, 460);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ---------- Top Panel with Back Button ----------
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        
        // Back Button - Top Left
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        backBtn.addActionListener(e -> {
            new Search1(username);
            dispose();
        });
        topPanel.add(backBtn, BorderLayout.WEST);
        
        // Title
        JLabel title = new JLabel(
                "Available Coaches for Schedule ID : " + scheduleId,
                JLabel.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(15, 10, 15, 10));
        topPanel.add(title, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);

        // ---------- Coach Panel ----------
        coachPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 25));
        coachPanel.setBackground(Color.WHITE);
        add(coachPanel, BorderLayout.CENTER);

        loadCoaches();

        setVisible(true);
    }

    private void loadCoaches() {

        List<String[]> coaches = CoachDAO.getCoachesBySchedule(scheduleId);

        if (coaches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No coaches available");
            return;
        }

        for (String[] c : coaches) {

            String coachId = c[0];
            String type = c[1];
            String availableSeats = c[2];
            String totalSeats = c[3];

            RoundedButton btn = new RoundedButton(
                    "<html><center>" +
                            "<b>Coach " + coachId + "</b><br>" +
                            "Class : " + type + "<br>" +
                            "Available: " + availableSeats + "/" + totalSeats +
                            "</center></html>"
            );

            btn.setPreferredSize(new Dimension(170, 95));
            btn.setFont(new Font("Arial", Font.BOLD, 13));

            // Color by class
            if (type.equalsIgnoreCase("AC")) {
                btn.setBackground(new Color(173, 216, 230));
            } else if (type.equalsIgnoreCase("SL")) {
                btn.setBackground(new Color(144, 238, 144));
            } else {
                btn.setBackground(new Color(255, 228, 181));
            }

            btn.addActionListener(e -> {
                int selectedCoachId = Integer.parseInt(coachId);
                new Seat(selectedCoachId, username);
                dispose(); // Close coach window
            });

            coachPanel.add(btn);
        }
    }

    // ---------- Rounded Button ----------
    class RoundedButton extends JButton {

        public RoundedButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getModel().isPressed()
                    ? getBackground().darker()
                    : getBackground());

            g2.fill(new RoundRectangle2D.Double(
                    0, 0, getWidth(), getHeight(), 30, 30));

            super.paintComponent(g);
            g2.dispose();
        }
    }
}
