package ui.airline;

import db.DBConnection;
import ui.common.AdminDatePickerButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.io.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;

/**
 * Airline Admin Dashboard - Manage Flights and Schedules
 */
public class AirlineAdminUI extends JFrame {

    private static final Color PRIMARY = new Color(33, 150, 243);
    private static final Color ACCENT = new Color(255, 152, 0);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);

    private JTable flightTable, scheduleTable;
    private DefaultTableModel flightModel, scheduleModel;

    public AirlineAdminUI() {
        setTitle("Airline Admin Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadFlights();
        loadSchedules();

        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        
        JLabel titleLabel = new JLabel("Airline Administration", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Logout Button
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.setBackground(new Color(244, 67, 54));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(120, 40));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        logoutBtn.addActionListener(e -> {
            new ui.UnifiedBookingSystem("");
            dispose();
        });
        
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        logoutPanel.setBackground(PRIMARY);
        logoutPanel.add(logoutBtn);
        headerPanel.add(logoutPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Main content - Tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Tab 1: Manage Flights
        tabbedPane.addTab("Manage Flights", createFlightPanel());

        // Tab 2: Manage Schedules
        tabbedPane.addTab("Manage Schedules", createSchedulePanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createFlightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Flight Table
        String[] flightColumns = {"Flight ID", "Flight Number", "Airline", "Source", "Destination"};
        flightModel = new DefaultTableModel(flightColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        flightTable = new JTable(flightModel);
        flightTable.setRowHeight(30);
        flightTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        flightTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        flightTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(flightTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton addBtn = createButton("Add Flight", PRIMARY);
        addBtn.addActionListener(e -> showAddFlightDialog());
        
        JButton scheduleBtn = createButton("Schedule Selected", new Color(76, 175, 80));
        scheduleBtn.addActionListener(e -> scheduleSelectedFlight());
        
        JButton deleteBtn = createButton("Delete Flight", new Color(244, 67, 54));
        deleteBtn.addActionListener(e -> deleteFlight());
        
        JButton refreshBtn = createButton("Refresh", ACCENT);
        refreshBtn.addActionListener(e -> loadFlights());

        buttonPanel.add(addBtn);
        buttonPanel.add(scheduleBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Schedule Table
        String[] scheduleColumns = {"Schedule ID", "Flight Number", "Date", "Departure", "Arrival", "Available Seats"};
        scheduleModel = new DefaultTableModel(scheduleColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scheduleTable = new JTable(scheduleModel);
        scheduleTable.setRowHeight(30);
        scheduleTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        scheduleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        scheduleTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton addBtn = createButton("Add Schedule", PRIMARY);
        addBtn.addActionListener(e -> showAddScheduleDialog(null));
        
        JButton viewPassengersBtn = createButton("View Passengers", new Color(33, 150, 243));
        viewPassengersBtn.addActionListener(e -> viewSchedulePassengers());
        
        JButton deleteBtn = createButton("Delete Schedule", new Color(244, 67, 54));
        deleteBtn.addActionListener(e -> deleteSchedule());
        
        JButton refreshBtn = createButton("Refresh", ACCENT);
        refreshBtn.addActionListener(e -> loadSchedules());

        buttonPanel.add(addBtn);
        buttonPanel.add(viewPassengersBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadFlights() {
        flightModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT * FROM flight ORDER BY flight_id";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                flightModel.addRow(new Object[]{
                    rs.getInt("flight_id"),
                    rs.getString("flight_number"),
                    rs.getString("airline_name"),
                    rs.getString("source_airport"),
                    rs.getString("destination_airport")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading flights: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSchedules() {
        scheduleModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            // Calculate available seats dynamically: Total seats (60) - Booked seats
            String query = "SELECT fs.schedule_id, f.flight_number, fs.journey_date, " +
                          "fs.departure_time, fs.arrival_time, " +
                          "60 - (SELECT COUNT(*) FROM airline_seat ase " +
                          " JOIN aircraft ac ON ase.aircraft_id = ac.aircraft_id " +
                          " WHERE ac.schedule_id = fs.schedule_id AND ase.seat_status = 'BOOKED') AS available_seats " +
                          "FROM flight_schedule fs " +
                          "JOIN flight f ON fs.flight_id = f.flight_id " +
                          "WHERE (TRUNC(fs.journey_date) > TRUNC(SYSDATE) OR " +
                          "(TRUNC(fs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(fs.departure_time, 'HH24:MI') > SYSTIMESTAMP)) " +
                          "ORDER BY fs.journey_date, fs.departure_time";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                scheduleModel.addRow(new Object[]{
                    rs.getInt("schedule_id"),
                    rs.getString("flight_number"),
                    rs.getDate("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getInt("available_seats")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading schedules: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddFlightDialog() {
        JDialog dialog = new JDialog(this, "Add New Flight", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField(20);
        JTextField numberField = new JTextField(20);
        JTextField airlineField = new JTextField(20);
        JTextField sourceField = new JTextField(20);
        JTextField destField = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Flight ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Flight Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(numberField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Airline Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(airlineField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Source Airport:"), gbc);
        gbc.gridx = 1;
        dialog.add(sourceField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Destination Airport:"), gbc);
        gbc.gridx = 1;
        dialog.add(destField, gbc);

        JButton saveBtn = createButton("Save", PRIMARY);
        saveBtn.addActionListener(e -> {
            if (addFlight(idField.getText(), numberField.getText(), airlineField.getText(),
                         sourceField.getText(), destField.getText())) {
                dialog.dispose();
                loadFlights();
            }
        });

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    private boolean addFlight(String id, String number, String airline, String source, String dest) {
        try {
            Connection con = DBConnection.getConnection();
            String query = "INSERT INTO flight VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, Integer.parseInt(id));
            pstmt.setString(2, number);
            pstmt.setString(3, airline);
            pstmt.setString(4, source);
            pstmt.setString(5, dest);
            pstmt.executeUpdate();
            con.close();
            JOptionPane.showMessageDialog(this, "Flight added successfully!");
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding flight: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void deleteFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a flight to delete");
            return;
        }

        int flightId = (int) flightModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this flight?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                String query = "DELETE FROM flight WHERE flight_id = ?";
                PreparedStatement pstmt = con.prepareStatement(query);
                pstmt.setInt(1, flightId);
                pstmt.executeUpdate();
                con.close();
                JOptionPane.showMessageDialog(this, "Flight deleted successfully!");
                loadFlights();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting flight: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void scheduleSelectedFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a flight to schedule");
            return;
        }
        int flightId = (int) flightModel.getValueAt(selectedRow, 0);
        showAddScheduleDialog(String.valueOf(flightId));
    }
    
    private void showAddScheduleDialog(String prefilledFlightId) {
        JDialog dialog = new JDialog(this, "Add New Schedule", true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Auto-generate schedule ID
        JLabel scheduleIdLabel = new JLabel("Auto-generated");
        scheduleIdLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        scheduleIdLabel.setForeground(new Color(100, 100, 100));
        
        JTextField flightIdField = new JTextField(20);
        if (prefilledFlightId != null) {
            flightIdField.setText(prefilledFlightId);
        }
        
        AdminDatePickerButton datePicker = new AdminDatePickerButton();
        JTextField depTimeField = new JTextField(20);
        JTextField arrTimeField = new JTextField(20);
        JTextField firstClassPriceField = new JTextField("10000.00", 20);
        JTextField businessClassPriceField = new JTextField("6000.00", 20);
        JTextField economyClassPriceField = new JTextField("3000.00", 20);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Schedule ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(scheduleIdLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Flight ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(flightIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Journey Date:"), gbc);
        gbc.gridx = 1;
        dialog.add(datePicker, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Departure Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        dialog.add(depTimeField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Arrival Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        dialog.add(arrTimeField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(new JLabel("First Class Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(firstClassPriceField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        dialog.add(new JLabel("Business Class Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(businessClassPriceField, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        dialog.add(new JLabel("Economy Class Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(economyClassPriceField, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        JLabel seatsInfoLabel = new JLabel("Available Seats: 60 (First: 6, Business: 18, Economy: 36)");
        seatsInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        seatsInfoLabel.setForeground(new Color(100, 100, 100));
        gbc.gridwidth = 2;
        dialog.add(seatsInfoLabel, gbc);
        gbc.gridwidth = 1;

        JButton saveBtn = createButton("Save", PRIMARY);
        saveBtn.addActionListener(e -> {
            if (!datePicker.isValidDate()) {
                JOptionPane.showMessageDialog(dialog, 
                    "Cannot schedule on past dates! Please select today or a future date.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Check if scheduling for today with past time
            if (datePicker.isToday()) {
                String depTime = depTimeField.getText().trim();
                if (!depTime.isEmpty() && !depTime.matches("\\d{1,2}:\\d{2}")) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Invalid time format! Please use HH:MM format.",
                        "Invalid Time", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    String[] parts = depTime.split(":");
                    int hour = Integer.parseInt(parts[0]);
                    int minute = Integer.parseInt(parts[1]);
                    java.util.Calendar now = java.util.Calendar.getInstance();
                    java.util.Calendar departure = java.util.Calendar.getInstance();
                    departure.set(java.util.Calendar.HOUR_OF_DAY, hour);
                    departure.set(java.util.Calendar.MINUTE, minute);
                    
                    if (departure.before(now) || departure.equals(now)) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Cannot schedule flights for past time! Please select a future time.",
                            "Invalid Time", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Invalid time format! Please use HH:MM format.",
                        "Invalid Time", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            
            if (addScheduleWithAutoId(flightIdField.getText(), datePicker.getOracleDateString(),
                          depTimeField.getText(), arrTimeField.getText(), 
                          firstClassPriceField.getText(), businessClassPriceField.getText(), 
                          economyClassPriceField.getText())) {
                dialog.dispose();
                loadSchedules();
            }
        });

        gbc.gridx = 0; gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    private boolean addScheduleWithAutoId(String flightId, String date,
                                String depTime, String arrTime, 
                                String firstClassPrice, String businessClassPrice, String economyClassPrice) {
        final int STANDARD_SEATS = 60; // All flights have 60 seats (6 first class + 18 business + 36 economy)
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            
            // Check if flight exists
            String checkFlightQuery = "SELECT COUNT(*) FROM flight WHERE flight_id = ?";
            PreparedStatement checkFlightStmt = con.prepareStatement(checkFlightQuery);
            checkFlightStmt.setInt(1, Integer.parseInt(flightId));
            ResultSet flightRs = checkFlightStmt.executeQuery();
            
            if (!flightRs.next() || flightRs.getInt(1) == 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "Flight ID not found! Please enter a valid flight ID.",
                    "Invalid Flight", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            flightRs.close();
            checkFlightStmt.close();
            
            // Check for scheduling conflicts
            String checkQuery = "SELECT COUNT(*) FROM flight_schedule " +
                              "WHERE flight_id = ? AND journey_date = TO_DATE(?, 'DD-MON-YYYY') " +
                              "AND (TO_TIMESTAMP(?, 'HH24:MI') < TO_TIMESTAMP(arrival_time, 'HH24:MI') " +
                              "AND TO_TIMESTAMP(?, 'HH24:MI') > TO_TIMESTAMP(departure_time, 'HH24:MI'))";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, Integer.parseInt(flightId));
            checkStmt.setString(2, date);
            checkStmt.setString(3, depTime);
            checkStmt.setString(4, arrTime);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "This flight is already scheduled at an overlapping time on this date!\n" +
                    "Please choose a different time or date.",
                    "Schedule Conflict", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            rs.close();
            checkStmt.close();
            
            // Auto-generate schedule ID
            String getIdQuery = "SELECT NVL(MAX(schedule_id), 0) + 1 FROM flight_schedule";
            PreparedStatement getIdStmt = con.prepareStatement(getIdQuery);
            ResultSet idRs = getIdStmt.executeQuery();
            int scheduleId = 1;
            if (idRs.next()) {
                scheduleId = idRs.getInt(1);
            }
            idRs.close();
            getIdStmt.close();
            
            // Validate prices
            double fcPrice = Double.parseDouble(firstClassPrice);
            double bcPrice = Double.parseDouble(businessClassPrice);
            double ecPrice = Double.parseDouble(economyClassPrice);
            
            if (fcPrice <= 0 || bcPrice <= 0 || ecPrice <= 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "All prices must be greater than 0!",
                    "Invalid Price", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            // Logical validation: First Class should be most expensive
            if (fcPrice < bcPrice || fcPrice < ecPrice || bcPrice < ecPrice) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "Price hierarchy should be: First Class > Business Class > Economy Class",
                    "Invalid Price Hierarchy", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            // Insert schedule with three prices
            String query = "INSERT INTO flight_schedule (schedule_id, flight_id, journey_date, departure_time, arrival_time, available_seats, first_class_price, business_class_price, economy_class_price) VALUES (?, ?, TO_DATE(?, 'DD-MON-YYYY'), ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, scheduleId);
            pstmt.setInt(2, Integer.parseInt(flightId));
            pstmt.setString(3, date);
            pstmt.setString(4, depTime);
            pstmt.setString(5, arrTime);
            pstmt.setInt(6, STANDARD_SEATS);
            pstmt.setDouble(7, fcPrice);
            pstmt.setDouble(8, bcPrice);
            pstmt.setDouble(9, ecPrice);
            pstmt.executeUpdate();
            pstmt.close();
            
            // Auto-create aircraft for this schedule
            createAircraftForSchedule(con, scheduleId);
            
            con.close();
            JOptionPane.showMessageDialog(this, 
                "Schedule added successfully!\nSchedule ID: " + scheduleId);
            return true;
        } catch (NumberFormatException ex) {
            try {
                if (con != null) con.close();
            } catch (Exception e) {}
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid number for Flight ID!",
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (Exception e) {
            try {
                if (con != null) con.close();
            } catch (Exception ex) {}
            JOptionPane.showMessageDialog(this, "Error adding schedule: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Create aircraft and seats for a schedule
     * Standard aircraft: 60 seats (First: 6, Business: 18, Economy: 36)
     */
    private void createAircraftForSchedule(Connection con, int scheduleId) throws SQLException {
        // Get next aircraft ID
        String getIdQuery = "SELECT NVL(MAX(aircraft_id), 0) + 1 FROM aircraft";
        PreparedStatement getIdStmt = con.prepareStatement(getIdQuery);
        ResultSet idRs = getIdStmt.executeQuery();
        int aircraftId = 1;
        if (idRs.next()) {
            aircraftId = idRs.getInt(1);
        }
        idRs.close();
        getIdStmt.close();
        
        // Create aircraft
        String aircraftQuery = "INSERT INTO aircraft VALUES (?, ?, 'Mixed', 60)";
        PreparedStatement aircraftStmt = con.prepareStatement(aircraftQuery);
        aircraftStmt.setInt(1, aircraftId);
        aircraftStmt.setInt(2, scheduleId);
        aircraftStmt.executeUpdate();
        aircraftStmt.close();
        
        // Create seats using batch insert for better performance
        String seatQuery = "INSERT INTO airline_seat VALUES ((SELECT NVL(MAX(seat_id), 0) + 1 FROM airline_seat), ?, ?, 'AVAILABLE')";
        PreparedStatement seatStmt = con.prepareStatement(seatQuery);
        
        // First Class: Rows A-B, Seats 1-3 (6 seats)
        for (char row = 'A'; row <= 'B'; row++) {
            for (int seat = 1; seat <= 3; seat++) {
                seatStmt.setInt(1, aircraftId);
                seatStmt.setString(2, "" + row + seat);
                seatStmt.executeUpdate();
            }
        }
        
        // Business Class: Rows C-E, Seats 1-6 (18 seats)
        for (char row = 'C'; row <= 'E'; row++) {
            for (int seat = 1; seat <= 6; seat++) {
                seatStmt.setInt(1, aircraftId);
                seatStmt.setString(2, "" + row + seat);
                seatStmt.executeUpdate();
            }
        }
        
        // Economy Class: Rows F-K, Seats 1-6 (36 seats)
        for (char row = 'F'; row <= 'K'; row++) {
            for (int seat = 1; seat <= 6; seat++) {
                seatStmt.setInt(1, aircraftId);
                seatStmt.setString(2, "" + row + seat);
                seatStmt.executeUpdate();
            }
        }
        
        seatStmt.close();
        System.out.println("Created aircraft " + aircraftId + " with 60 seats for schedule " + scheduleId);
    }

    private void viewSchedulePassengers() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to view passengers");
            return;
        }

        int scheduleId = (int) scheduleModel.getValueAt(selectedRow, 0);
        String flightNumber = (String) scheduleModel.getValueAt(selectedRow, 1);
        String date = scheduleModel.getValueAt(selectedRow, 2).toString();
        String departure = (String) scheduleModel.getValueAt(selectedRow, 3);
        String arrival = (String) scheduleModel.getValueAt(selectedRow, 4);

        // Create dialog to show passengers
        JDialog dialog = new JDialog(this, "Passengers for Flight " + flightNumber + " on " + date, false);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // Add window listener to refresh schedules when dialog closes
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                loadSchedules(); // Refresh available seats count
            }
        });

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel headerLabel = new JLabel("Schedule ID: " + scheduleId + " | Flight: " + flightNumber + " | Departure: " + departure);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Passenger Table
        String[] columns = {"Booking ID", "Username", "Passenger Name", "Age", "Gender", "Seat Number", "Class", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(240, 240, 240));

        // Load passengers
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT ab.booking_id, ab.user_id, u.username, ap.passenger_name, ap.age, ap.gender, " +
                          "ase.seat_number, ac.cabin_class, ab.booking_status " +
                          "FROM airline_booking ab " +
                          "JOIN users u ON ab.user_id = u.user_id " +
                          "JOIN airline_passenger ap ON ab.booking_id = ap.booking_id " +
                          "JOIN airline_seat ase ON ap.seat_id = ase.seat_id " +
                          "JOIN aircraft ac ON ase.aircraft_id = ac.aircraft_id " +
                          "WHERE ab.schedule_id = ? " +
                          "ORDER BY ab.booking_id, ase.seat_number";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("username"),
                    rs.getString("passenger_name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("seat_number"),
                    rs.getString("cabin_class"),
                    rs.getString("booking_status")
                });
                count++;
            }
            con.close();

            if (count == 0) {
                JLabel noDataLabel = new JLabel("No passengers booked for this schedule yet.", SwingConstants.CENTER);
                noDataLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                noDataLabel.setForeground(new Color(150, 150, 150));
                dialog.add(noDataLabel, BorderLayout.CENTER);
            } else {
                JScrollPane scrollPane = new JScrollPane(table);
                dialog.add(scrollPane, BorderLayout.CENTER);

                // Footer with count and print button
                JPanel footerPanel = new JPanel(new BorderLayout());
                footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
                
                JLabel countLabel = new JLabel("Total Passengers: " + count);
                countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                footerPanel.add(countLabel, BorderLayout.WEST);
                
                JButton printPdfBtn = createButton("Print PDF", new Color(156, 39, 176));
                printPdfBtn.setPreferredSize(new Dimension(120, 35));
                int finalScheduleId = scheduleId;
                String finalFlightNumber = flightNumber;
                String finalDate = date;
                String finalDeparture = departure;
                String finalArrival = arrival;
                printPdfBtn.addActionListener(e -> {
                    dialog.dispose();
                    printPassengersPDFDirect(finalScheduleId, finalFlightNumber, finalDate, 
                                           finalDeparture, finalArrival);
                });
                footerPanel.add(printPdfBtn, BorderLayout.EAST);
                
                dialog.add(footerPanel, BorderLayout.SOUTH);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading passengers: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            dialog.dispose();
            return;
        }

        dialog.setVisible(true);
    }

    private void deleteSchedule() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to delete");
            return;
        }

        int scheduleId = (int) scheduleModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this schedule?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                String query = "DELETE FROM flight_schedule WHERE schedule_id = ?";
                PreparedStatement pstmt = con.prepareStatement(query);
                pstmt.setInt(1, scheduleId);
                pstmt.executeUpdate();
                con.close();
                JOptionPane.showMessageDialog(this, "Schedule deleted successfully!");
                loadSchedules();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting schedule: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void printPassengersPDFDirect(int scheduleId, String flightNumber, String date, 
                                         String departure, String arrival) {

        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Passenger List");
            fileChooser.setSelectedFile(new File("Flight_" + flightNumber + "_" + date + "_Passengers.pdf"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().endsWith(".pdf")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
                }

                // Fetch route info and passengers from database
                Connection con = DBConnection.getConnection();
                
                // Get route info
                String routeQuery = "SELECT f.source_airport, f.destination_airport FROM flight f " +
                                   "JOIN flight_schedule fs ON f.flight_id = fs.flight_id " +
                                   "WHERE fs.schedule_id = ?";
                PreparedStatement routePstmt = con.prepareStatement(routeQuery);
                routePstmt.setInt(1, scheduleId);
                ResultSet routeRs = routePstmt.executeQuery();
                String source = "";
                String destination = "";
                if (routeRs.next()) {
                    source = routeRs.getString("source_airport");
                    destination = routeRs.getString("destination_airport");
                }
                routeRs.close();
                routePstmt.close();
                
                // Fetch passengers from database
                String query = "SELECT ab.booking_id, ab.user_id, u.username, ap.passenger_name, ap.age, ap.gender, " +
                              "ase.seat_number, ac.cabin_class, ab.booking_status " +
                              "FROM airline_booking ab " +
                              "JOIN users u ON ab.user_id = u.user_id " +
                              "JOIN airline_passenger ap ON ab.booking_id = ap.booking_id " +
                              "JOIN airline_seat ase ON ap.seat_id = ase.seat_id " +
                              "JOIN aircraft ac ON ase.aircraft_id = ac.aircraft_id " +
                              "WHERE ab.schedule_id = ? " +
                              "ORDER BY ab.booking_id, ase.seat_number";
                PreparedStatement pstmt = con.prepareStatement(query);
                pstmt.setInt(1, scheduleId);
                ResultSet rs = pstmt.executeQuery();

                // Create PDF
                PDDocument document = new PDDocument();
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                
                PDPageContentStream contentStream = new PDPageContentStream(document, page);
                PDFont fontBold = PDType1Font.HELVETICA_BOLD;
                PDFont fontRegular = PDType1Font.HELVETICA;
                
                float margin = 50;
                float yPosition = page.getMediaBox().getHeight() - margin;
                float leading = 15f;
                
                // Title
                contentStream.setFont(fontBold, 20);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("FLIGHT PASSENGER LIST");
                contentStream.endText();
                yPosition -= leading * 2;
                
                // Schedule Info
                contentStream.setFont(fontBold, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Schedule ID: " + scheduleId);
                contentStream.endText();
                yPosition -= leading;
                
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Flight: " + flightNumber);
                contentStream.endText();
                yPosition -= leading;
                
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Route: " + source + " to " + destination);
                contentStream.endText();
                yPosition -= leading;
                
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Date: " + date + " | Departure: " + departure + " | Arrival: " + arrival);
                contentStream.endText();
                yPosition -= leading * 2;
                
                // Draw line
                contentStream.setLineWidth(1f);
                contentStream.moveTo(margin, yPosition);
                contentStream.lineTo(page.getMediaBox().getWidth() - margin, yPosition);
                contentStream.stroke();
                yPosition -= leading * 1.5f;
                
                // Table Header
                contentStream.setFont(fontBold, 10);
                float col1 = margin;
                float col2 = margin + 50;
                float col3 = margin + 150;
                float col4 = margin + 250;
                float col5 = margin + 290;
                float col6 = margin + 360;
                float col7 = margin + 420;
                float col8 = margin + 480;
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col1, yPosition);
                contentStream.showText("Booking");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col2, yPosition);
                contentStream.showText("Username");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col3, yPosition);
                contentStream.showText("Passenger");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col4, yPosition);
                contentStream.showText("Age");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col5, yPosition);
                contentStream.showText("Gender");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col6, yPosition);
                contentStream.showText("Seat");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col7, yPosition);
                contentStream.showText("Class");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col8, yPosition);
                contentStream.showText("Status");
                contentStream.endText();
                
                yPosition -= leading;
                
                // Draw line under header
                contentStream.setLineWidth(0.5f);
                contentStream.moveTo(margin, yPosition);
                contentStream.lineTo(page.getMediaBox().getWidth() - margin, yPosition);
                contentStream.stroke();
                yPosition -= leading;
                
                // Table Data
                contentStream.setFont(fontRegular, 9);
                int count = 0;
                while (rs.next()) {
                    if (yPosition < 100) {
                        // Need new page
                        contentStream.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        contentStream = new PDPageContentStream(document, page);
                        yPosition = page.getMediaBox().getHeight() - margin;
                        contentStream.setFont(fontRegular, 9);
                    }
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col1, yPosition);
                    contentStream.showText(String.valueOf(rs.getInt("booking_id")));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col2, yPosition);
                    String username = rs.getString("username");
                    contentStream.showText(username.length() > 12 ? username.substring(0, 12) : username);
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col3, yPosition);
                    String passengerName = rs.getString("passenger_name");
                    contentStream.showText(passengerName.length() > 12 ? passengerName.substring(0, 12) : passengerName);
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col4, yPosition);
                    contentStream.showText(String.valueOf(rs.getInt("age")));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col5, yPosition);
                    contentStream.showText(rs.getString("gender"));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col6, yPosition);
                    contentStream.showText(rs.getString("seat_number"));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col7, yPosition);
                    contentStream.showText(rs.getString("cabin_class"));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col8, yPosition);
                    contentStream.showText(rs.getString("booking_status"));
                    contentStream.endText();
                    
                    yPosition -= leading;
                    count++;
                }
                
                con.close();
                
                // Total passengers
                yPosition -= leading;
                contentStream.setFont(fontBold, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Total Passengers: " + count);
                contentStream.endText();
                
                contentStream.close();
                document.save(fileToSave);
                document.close();
                
                JOptionPane.showMessageDialog(this, 
                    "Passenger list saved successfully!\\nSaved to: " + fileToSave.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error generating PDF: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 40));
        return btn;
    }
}
