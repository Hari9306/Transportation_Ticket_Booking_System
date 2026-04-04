package ui.train;

import dao.train.SeatDAO;
import dao.train.TrainBookingDAO;
import dao.train.TrainBookingDAO.PassengerInfo;
import ui.PaymentSimulator;
import db.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Seat extends JFrame {

    private int coachId;
    private String username;
    private JPanel mainPanel;
    private Map<JCheckBox, String> checkboxToSeatMap = new HashMap<>();
    private List<String[]> allSeats;

    public Seat(int coachId, String username) {
        this.coachId = coachId;
        this.username = username;

        setTitle("Seat Selection - Coach " + coachId);
        setSize(700, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Get price for display
        double pricePerSeat = getPriceForCoach(coachId);
        int scheduleId = getScheduleIdFromCoach(coachId);
        
        // Top Panel with Back Button, Title, and Price
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Back Button
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            new Coach(String.valueOf(scheduleId), username);
            dispose();
        });
        topPanel.add(backBtn, BorderLayout.WEST);
        
        // Center content (Title + Price)
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("Select Seats to Book", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel(String.format("Ticket Price: ₹%.2f per seat", pricePerSeat), SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        priceLabel.setForeground(new Color(0, 128, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        centerPanel.add(Box.createVerticalStrut(5));
        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(5));
        centerPanel.add(priceLabel);
        centerPanel.add(Box.createVerticalStrut(5));
        
        topPanel.add(centerPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Main panel with seats
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JButton bookBtn = new JButton("Book Selected Seats");
        bookBtn.setFont(new Font("Arial", Font.BOLD, 16));
        bookBtn.setBackground(new Color(76, 175, 80));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFocusPainted(false);
        bookBtn.setOpaque(true);
        bookBtn.setBorderPainted(false);
        bookBtn.setPreferredSize(new Dimension(250, 45));
        bookBtn.addActionListener(e -> onBookSeats());
        
        bottomPanel.add(bookBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        loadSeats();
        setVisible(true);
    }

    private void loadSeats() {
        allSeats = SeatDAO.getSeatsByCoach(coachId);
        int index = 0;

        while (index < allSeats.size()) {
            int remaining = allSeats.size() - index;
            JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
            row.setBackground(Color.WHITE);

            // ===== NORMAL GROUP (8 seats) =====
            if (remaining >= 8) {
                RoundedPanel left = new RoundedPanel();
                left.setLayout(new GridLayout(2, 3, 15, 10));
                left.setPreferredSize(new Dimension(260, 120));
                left.setBorder(new EmptyBorder(15, 15, 15, 15));

                for (int i = 0; i < 6; i++, index++) {
                    left.add(createSeat(allSeats.get(index)));
                }

                RoundedPanel right = new RoundedPanel();
                right.setLayout(new GridLayout(2, 1, 10, 10));
                right.setPreferredSize(new Dimension(90, 120));
                right.setBorder(new EmptyBorder(15, 15, 15, 15));

                for (int i = 0; i < 2; i++, index++) {
                    right.add(createSeat(allSeats.get(index)));
                }

                row.add(left);
                row.add(right);
            }
            // ===== LAST GROUP (4 seats) =====
            else {
                RoundedPanel left = new RoundedPanel();
                left.setLayout(new GridLayout(1, 3, 15, 10));
                left.setPreferredSize(new Dimension(260, 80));
                left.setBorder(new EmptyBorder(15, 15, 15, 15));

                for (int i = 0; i < 3; i++, index++) {
                    left.add(createSeat(allSeats.get(index)));
                }

                RoundedPanel right = new RoundedPanel();
                right.setLayout(new GridLayout(1, 1));
                right.setPreferredSize(new Dimension(90, 80));
                right.setBorder(new EmptyBorder(15, 15, 15, 15));

                right.add(createSeat(allSeats.get(index)));
                index++;

                row.add(left);
                row.add(right);
            }

            mainPanel.add(row);
            mainPanel.add(Box.createVerticalStrut(35));
        }
    }

    private JCheckBox createSeat(String[] seat) {
        String seatNo = seat[0];
        String status = seat[1];

        JCheckBox cb = new JCheckBox(seatNo);
        cb.setFont(new Font("Arial", Font.BOLD, 13));
        cb.setFocusPainted(false);
        cb.setOpaque(true);

        if ("BOOKED".equalsIgnoreCase(status)) {
            cb.setSelected(true);
            cb.setEnabled(false);
            cb.setBackground(new Color(210, 210, 210));
        } else {
            cb.setBackground(new Color(180, 255, 180));
            checkboxToSeatMap.put(cb, seatNo);
        }

        return cb;
    }

    private void onBookSeats() {
        // Get selected seats
        List<JCheckBox> selectedSeats = new ArrayList<>();
        for (JCheckBox cb : checkboxToSeatMap.keySet()) {
            if (cb.isSelected()) {
                selectedSeats.add(cb);
            }
        }

        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select at least one seat to book.",
                "No Seat Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Show passenger details form for each seat
        List<PassengerInfo> passengers = new ArrayList<>();
        
        for (JCheckBox cb : selectedSeats) {
            String seatNumber = checkboxToSeatMap.get(cb);
            int seatId = TrainBookingDAO.getSeatId(coachId, seatNumber);
            
            if (seatId == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Error: Could not find seat ID for seat " + seatNumber,
                    "Booking Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Show passenger form
            PassengerInfo passenger = showPassengerForm(seatNumber);
            if (passenger == null) {
                // User cancelled
                return;
            }
            
            passenger.seatId = seatId;
            passengers.add(passenger);
        }

        // Get schedule ID
        int scheduleId = TrainBookingDAO.getScheduleIdFromCoach(coachId);
        
        if (scheduleId == -1) {
            JOptionPane.showMessageDialog(this, 
                "Error: Could not find schedule for this coach.",
                "Booking Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Get ticket price based on coach type
        double totalPrice = getTotalPrice(scheduleId, coachId, passengers.size());
        
        // Show payment dialog
        boolean paymentSuccess = PaymentSimulator.showPaymentDialog(
            this, totalPrice, "Train Ticket Payment");
        
        if (!paymentSuccess) {
            JOptionPane.showMessageDialog(this, 
                "Payment cancelled or failed!",
                "Payment Failed", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Payment successful, proceed with booking
        int bookingId = TrainBookingDAO.createBooking(username, scheduleId, passengers);
        
        if (bookingId > 0) {
            JOptionPane.showMessageDialog(this, 
                "Booking Successful!\n\n" +
                "Booking ID: " + bookingId + "\n" +
                "Seats Booked: " + selectedSeats.size() + "\n" +
                "Coach: " + coachId,
                "Booking Confirmed", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close all existing frames before opening new welcome page
            closeAllFrames();
            
            new ui.UnifiedBookingSystem(username); // RETURN TO WELCOME PAGE
        } else {
            JOptionPane.showMessageDialog(this, 
                "Booking Failed!\n\nPlease try again or contact support.",
                "Booking Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Get price per seat for this coach
     */
    private double getPriceForCoach(int coachId) {
        double pricePerSeat = 800.00; // default
        try {
            Connection con = DBConnection.getConnection();
            
            // Get coach type and schedule ID
            PreparedStatement psCoach = con.prepareStatement(
                "SELECT coach_type, schedule_id FROM coach WHERE coach_id = ?");
            psCoach.setInt(1, coachId);
            ResultSet rsCoach = psCoach.executeQuery();
            String coachType = "SL";
            int scheduleId = 0;
            if (rsCoach.next()) {
                coachType = rsCoach.getString(1);
                scheduleId = rsCoach.getInt(2);
            }
            rsCoach.close();
            psCoach.close();
            
            // Get price for coach type
            String priceColumn = coachType.equals("AC") ? "ac_price" :
                                coachType.equals("GN") ? "gn_price" : "sl_price";
            
            PreparedStatement psPrice = con.prepareStatement(
                "SELECT " + priceColumn + " FROM train_schedule WHERE schedule_id = ?");
            psPrice.setInt(1, scheduleId);
            ResultSet rsPrice = psPrice.executeQuery();
            if (rsPrice.next()) {
                pricePerSeat = rsPrice.getDouble(1);
            }
            rsPrice.close();
            psPrice.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pricePerSeat;
    }
    
    /**
     * Get schedule ID from coach ID
     */
    private int getScheduleIdFromCoach(int coachId) {
        int scheduleId = 0;
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT schedule_id FROM coach WHERE coach_id = ?");
            ps.setInt(1, coachId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                scheduleId = rs.getInt(1);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return scheduleId;
    }
    
    /**
     * Calculate total price for train booking
     */
    private double getTotalPrice(int scheduleId, int coachId, int numPassengers) {
        double pricePerSeat = getPriceForCoach(coachId);
        return pricePerSeat * numPassengers;
    }

    private PassengerInfo showPassengerForm(String seatNumber) {
        JDialog dialog = new JDialog(this, "Passenger Details - Seat " + seatNumber, true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField ageField = new JTextField(20);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Passenger Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        dialog.add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        dialog.add(genderBox, gbc);

        PassengerInfo[] result = new PassengerInfo[1];

        JButton submitBtn = new JButton("Submit");
        submitBtn.setBackground(new Color(76, 175, 80));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setOpaque(true);
        submitBtn.setBorderPainted(false);
        submitBtn.setFocusPainted(false);
        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String ageStr = ageField.getText().trim();
            String gender = (String) genderBox.getSelectedItem();

            if (name.isEmpty() || ageStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please fill all fields.",
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int age = Integer.parseInt(ageStr);
                if (age < 1 || age > 120) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Please enter a valid age (1-120).",
                        "Validation Error", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                result[0] = new PassengerInfo(0, name, age, gender);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Age must be a number.",
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);

        dialog.setVisible(true);
        return result[0];
    }

    /**
     * Close all open JFrame windows (except dialogs)
     */
    private void closeAllFrames() {
        Frame[] frames = Frame.getFrames();
        for (Frame frame : frames) {
            if (frame instanceof JFrame && frame.isDisplayable()) {
                frame.dispose();
            }
        }
    }

    // --------------------------------------------------
    // Rounded panel
    // --------------------------------------------------
    static class RoundedPanel extends JPanel {

        public RoundedPanel() {
            setOpaque(false);
            setBackground(new Color(245, 245, 245));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

            g2.setColor(new Color(180, 180, 180));
            g2.drawRoundRect(0, 0,
                    getWidth() - 1, getHeight() - 1, 25, 25);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
