package ui.airline;

import dao.airline.SeatDAO;
import dao.airline.BookingDAO;
import ui.PaymentSimulator;
import db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;

public class SeatSelectionUI extends JFrame {

    String username, scheduleId;
    String selectedSeat = null;
    double firstClassPrice = 10000.00;
    double businessClassPrice = 6000.00;
    double economyClassPrice = 3000.00;

    public SeatSelectionUI(String username, String scheduleId) {
        this.username = username;
        this.scheduleId = scheduleId;

        // Fetch prices from database
        fetchPrices();

        setTitle("Aircraft Seat Selection");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Top Panel with Back Button and Title
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Back Button
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            new SearchFlightsUI(username);
            dispose();
        });
        topPanel.add(backBtn, BorderLayout.WEST);
        
        // Title
        JLabel title = new JLabel("Select Your Seat", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        topPanel.add(title, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);

        // Main panel with seats
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);

        SeatDAO dao = new SeatDAO();
        Set<String> booked = dao.getBookedSeats(scheduleId);

        char row = 'A';

        // FIRST CLASS: Rows A-B (2 rows × 3 seats = 6 seats)
        mainPanel.add(section("FIRST CLASS - ₹" + formatPrice(firstClassPrice), Color.RED));
        for (int i = 0; i < 2; i++) {
            mainPanel.add(rowPanel(row, 3, booked));
            row++;
        }

        mainPanel.add(space());

        // BUSINESS CLASS: Rows C-E (3 rows × 6 seats = 18 seats)
        mainPanel.add(section("BUSINESS CLASS - ₹" + formatPrice(businessClassPrice), Color.BLUE));
        for (int i = 0; i < 3; i++) {
            mainPanel.add(rowPanel(row, 6, booked));
            row++;
        }

        mainPanel.add(space());

        // ECONOMY CLASS: Rows F-K (6 rows × 6 seats = 36 seats)
        mainPanel.add(section("ECONOMY CLASS - ₹" + formatPrice(economyClassPrice), Color.GREEN));
        for (int i = 0; i < 6; i++) {
            mainPanel.add(rowPanel(row, 6, booked));
            row++;
        }

        mainPanel.setPreferredSize(new Dimension(850, 950));

        JScrollPane scroll = new JScrollPane(
                mainPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel rowPanel(char row, int seats, Set<String> booked) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        panel.setBackground(Color.WHITE);

        int left = seats / 2;
        int right = seats - left;

        for (int i = 1; i <= left; i++)
            panel.add(seatBtn("" + row + i, booked));

        panel.add(Box.createHorizontalStrut(60));

        for (int i = left + 1; i <= seats; i++)
            panel.add(seatBtn("" + row + i, booked));

        return panel;
    }

    private JButton seatBtn(String seat, Set<String> booked) {
        JButton btn = new JButton(seat);
        btn.setPreferredSize(new Dimension(55, 40));
        btn.setFont(new Font("Arial", Font.BOLD, 13));

        if (booked.contains(seat)) {
            btn.setBackground(Color.RED);
            btn.setEnabled(false);
        } else {
            btn.setBackground(Color.GREEN);

            btn.addActionListener(e -> {
                selectedSeat = seat;
                showPassengerDialog();
            });
        }

        return btn;
    }

    private void showPassengerDialog() {
        JDialog dialog = new JDialog(this, "Passenger Details - Seat " + selectedSeat, true);
        dialog.setSize(480, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Enter Passenger Details");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        dialog.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Seat info
        gbc.gridy = 1; gbc.gridx = 0; gbc.gridwidth = 2;
        String seatClass = getSeatClass(selectedSeat);
        double seatPrice = getSeatPrice(selectedSeat);
        JLabel seatInfo = new JLabel("Seat: " + selectedSeat + " | " + seatClass + " | ₹" + String.format("%.2f", seatPrice));
        seatInfo.setFont(new Font("Arial", Font.PLAIN, 14));
        seatInfo.setForeground(new Color(0, 128, 0));
        dialog.add(seatInfo, gbc);
        gbc.gridwidth = 1;

        // Name
        gbc.gridy = 2; gbc.gridx = 0;
        dialog.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(15);
        dialog.add(nameField, gbc);

        // Age
        gbc.gridy = 3; gbc.gridx = 0;
        dialog.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        JTextField ageField = new JTextField(15);
        dialog.add(ageField, gbc);

        // Gender
        gbc.gridy = 4; gbc.gridx = 0;
        dialog.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        dialog.add(genderBox, gbc);

        // Buttons
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 15, 10);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setPreferredSize(new Dimension(160, 45));
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 15));
        confirmBtn.setBackground(Color.GREEN);
        confirmBtn.setForeground(Color.BLACK);
        confirmBtn.setOpaque(true);
        confirmBtn.setFocusPainted(false);
        confirmBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(120, 45));
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 15));
        cancelBtn.setBackground(Color.RED);
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.setOpaque(true);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        cancelBtn.addActionListener(e -> dialog.dispose());
        
        confirmBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String age = ageField.getText().trim();
            String gender = genderBox.getSelectedItem().toString();

            if (name.isEmpty() || age.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.");
                return;
            }

            try {
                Integer.parseInt(age);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Age must be a number.");
                return;
            }

            dialog.dispose();
            
            // Process booking with payment
            processBooking(name, age, gender);
        });

        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, gbc);

        dialog.setVisible(true);
    }

    private void processBooking(String name, String age, String gender) {
        double ticketPrice = getSeatPrice(selectedSeat);
        String seatClass = getSeatClass(selectedSeat);

        // Show payment dialog
        boolean paymentSuccess = PaymentSimulator.showPaymentDialog(
            this, ticketPrice, "Airline Ticket Payment - " + seatClass);
        
        if (!paymentSuccess) {
            JOptionPane.showMessageDialog(this, 
                "Payment cancelled or failed!",
                "Payment Failed", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Payment successful, proceed with booking
        BookingDAO dao = new BookingDAO();
        boolean success = dao.bookSeat(username, scheduleId, selectedSeat, name, age, gender);

        if (success) {
            JOptionPane.showMessageDialog(this,
                "Booking Confirmed!\n\n" +
                "Seat: " + selectedSeat + "\n" +
                "Class: " + seatClass + "\n" +
                "Passenger: " + name + "\n" +
                "Price: ₹" + String.format("%.2f", ticketPrice),
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            closeAllFrames();
            new ui.UnifiedBookingSystem(username);
        } else {
            JOptionPane.showMessageDialog(this,
                "Booking failed! Seat may have been booked by someone else.",
                "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSeatClass(String seat) {
        char seatRow = seat.charAt(0);
        if (seatRow >= 'A' && seatRow <= 'B') {
            return "First Class";
        } else if (seatRow >= 'C' && seatRow <= 'E') {
            return "Business Class";
        } else {
            return "Economy Class";
        }
    }

    private double getSeatPrice(String seat) {
        char seatRow = seat.charAt(0);
        if (seatRow >= 'A' && seatRow <= 'B') {
            return firstClassPrice;
        } else if (seatRow >= 'C' && seatRow <= 'E') {
            return businessClassPrice;
        } else {
            return economyClassPrice;
        }
    }

    private void closeAllFrames() {
        java.awt.Frame[] frames = java.awt.Frame.getFrames();
        for (java.awt.Frame frame : frames) {
            if (frame instanceof JFrame && frame.isDisplayable()) {
                frame.dispose();
            }
        }
    }

    private JLabel section(String text, Color c) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Arial", Font.BOLD, 17));
        l.setForeground(c);
        l.setBorder(BorderFactory.createEmptyBorder(25, 0, 10, 0));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private Component space() {
        return Box.createVerticalStrut(30);
    }

    private void fetchPrices() {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT first_class_price, business_class_price, economy_class_price " +
                          "FROM flight_schedule WHERE schedule_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, Integer.parseInt(scheduleId));
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                firstClassPrice = rs.getDouble("first_class_price");
                businessClassPrice = rs.getDouble("business_class_price");
                economyClassPrice = rs.getDouble("economy_class_price");
                System.out.println("Prices loaded - First: ₹" + firstClassPrice + 
                                 ", Business: ₹" + businessClassPrice + 
                                 ", Economy: ₹" + economyClassPrice);
            }
        } catch (Exception e) {
            System.err.println("Error fetching prices: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String formatPrice(double price) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("en", "IN"));
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(price);
    }
}
