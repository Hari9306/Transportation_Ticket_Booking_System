package ui.bus;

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
 * Bus Admin Dashboard - Manage Bus Schedules
 */
public class BusAdminUI extends JFrame {

    private static final Color PRIMARY = new Color(255, 152, 0);
    private static final Color ACCENT = new Color(33, 150, 243);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);

    private JTable busTable, scheduleTable;
    private DefaultTableModel busModel, scheduleModel;

    public BusAdminUI() {
        setTitle("Bus Admin Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadBuses();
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
        
        JLabel titleLabel = new JLabel("Bus Administration", SwingConstants.CENTER);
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

        // Tab 1: Manage Buses
        tabbedPane.addTab("Manage Buses", createBusPanel());

        // Tab 2: Manage Schedules
        tabbedPane.addTab("Manage Schedules", createSchedulePanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createBusPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Bus Table
        String[] busColumns = {"Bus ID", "Bus Number", "Bus Type", "From", "To", "Total Seats"};
        busModel = new DefaultTableModel(busColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        busTable = new JTable(busModel);
        busTable.setRowHeight(30);
        busTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        busTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        busTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(busTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton addBtn = createButton("Add Bus", PRIMARY);
        addBtn.addActionListener(e -> showAddBusDialog());
        
        JButton scheduleBtn = createButton("Schedule Selected", new Color(76, 175, 80));
        scheduleBtn.addActionListener(e -> scheduleSelectedBus());
        
        JButton deleteBtn = createButton("Delete Bus", new Color(244, 67, 54));
        deleteBtn.addActionListener(e -> deleteBus());
        
        JButton refreshBtn = createButton("Refresh", ACCENT);
        refreshBtn.addActionListener(e -> loadBuses());

        buttonPanel.add(addBtn);
        buttonPanel.add(scheduleBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadBuses() {
        busModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT bus_id, bus_number, bus_type, from_address, to_address, total_seats FROM buses ORDER BY bus_id";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                busModel.addRow(new Object[]{
                    rs.getInt("bus_id"),
                    rs.getString("bus_number"),
                    rs.getString("bus_type"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getInt("total_seats")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading buses: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddBusDialog() {
        JDialog dialog = new JDialog(this, "Add New Bus", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField busIdField = new JTextField(20);
        JTextField busNumberField = new JTextField(20);
        JTextField busTypeField = new JTextField(20);
        busTypeField.setText("Standard");
        JTextField fromAddressField = new JTextField(20);
        JTextField toAddressField = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Bus ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(busIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Bus Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(busNumberField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Bus Type:"), gbc);
        gbc.gridx = 1;
        dialog.add(busTypeField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("From Address:"), gbc);
        gbc.gridx = 1;
        dialog.add(fromAddressField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("To Address:"), gbc);
        gbc.gridx = 1;
        dialog.add(toAddressField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        JLabel noteLabel = new JLabel("Note: All buses have 32 seats (8x4 layout)");
        noteLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        noteLabel.setForeground(Color.GRAY);
        gbc.gridwidth = 2;
        dialog.add(noteLabel, gbc);

        JButton saveBtn = createButton("Save", PRIMARY);
        saveBtn.addActionListener(e -> {
            if (addBus(busIdField.getText(), busNumberField.getText(), busTypeField.getText(),
                      fromAddressField.getText(), toAddressField.getText())) {
                dialog.dispose();
                loadBuses();
            }
        });

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    private boolean addBus(String busId, String busNumber, String busType, String fromAddress, String toAddress) {
        try {
            if (busId.trim().isEmpty() || busNumber.trim().isEmpty() || 
                fromAddress.trim().isEmpty() || toAddress.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields!");
                return false;
            }

            Connection con = DBConnection.getConnection();
            
            // Check if bus ID already exists
            String checkQuery = "SELECT COUNT(*) FROM buses WHERE bus_id = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, Integer.parseInt(busId));
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, "Bus ID already exists!");
                return false;
            }
            rs.close();
            checkStmt.close();
            
            // Check if bus number already exists
            String checkNumQuery = "SELECT COUNT(*) FROM buses WHERE bus_number = ?";
            PreparedStatement checkNumStmt = con.prepareStatement(checkNumQuery);
            checkNumStmt.setString(1, busNumber);
            ResultSet rsNum = checkNumStmt.executeQuery();
            
            if (rsNum.next() && rsNum.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, "Bus Number already exists!");
                return false;
            }
            rsNum.close();
            checkNumStmt.close();
            
            // Insert new bus with route
            String query = "INSERT INTO buses (bus_id, bus_number, bus_type, from_address, to_address, total_seats) " +
                          "VALUES (?, ?, ?, ?, ?, 32)";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, Integer.parseInt(busId));
            pstmt.setString(2, busNumber);
            pstmt.setString(3, busType.trim().isEmpty() ? "Standard" : busType);
            pstmt.setString(4, fromAddress);
            pstmt.setString(5, toAddress);
            pstmt.executeUpdate();
            con.close();
            
            JOptionPane.showMessageDialog(this, "Bus added successfully!");
            return true;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Bus ID number!",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding bus: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void scheduleSelectedBus() {
        int selectedRow = busTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bus to schedule");
            return;
        }

        String busId = String.valueOf(busModel.getValueAt(selectedRow, 0));
        showAddScheduleDialog(busId);
    }

    private void deleteBus() {
        int selectedRow = busTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bus to delete");
            return;
        }

        int busId = (int) busModel.getValueAt(selectedRow, 0);
        String busNumber = (String) busModel.getValueAt(selectedRow, 1);
        
        // Check if bus has schedules
        try {
            Connection con = DBConnection.getConnection();
            String checkQuery = "SELECT COUNT(*) FROM bus_schedule WHERE bus_id = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, busId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "Cannot delete bus! It has existing schedules.\n" +
                    "Please delete all schedules first from the 'Manage Schedules' tab.",
                    "Delete Not Allowed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            rs.close();
            checkStmt.close();
            
            // Confirm deletion
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete bus " + busNumber + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                String deleteQuery = "DELETE FROM buses WHERE bus_id = ?";
                PreparedStatement pstmt = con.prepareStatement(deleteQuery);
                pstmt.setInt(1, busId);
                pstmt.executeUpdate();
                con.close();
                
                JOptionPane.showMessageDialog(this, "Bus deleted successfully!");
                loadBuses();
            } else {
                con.close();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Schedule Table
        String[] scheduleColumns = {"Schedule ID", "Bus Number", "From", "To", "Journey Date", "Departure", "Arrival"};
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
        addBtn.addActionListener(e -> showAddScheduleDialog());
        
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

    private void loadSchedules() {
        scheduleModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT bs.schedule_id, b.bus_number, b.from_address, b.to_address, " +
                          "bs.journey_date, bs.departure_time, bs.arrival_time " +
                          "FROM bus_schedule bs " +
                          "JOIN buses b ON bs.bus_id = b.bus_id " +
                          "WHERE (TRUNC(bs.journey_date) > TRUNC(SYSDATE) OR " +
                          "(TRUNC(bs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(bs.departure_time, 'HH24:MI') > SYSTIMESTAMP)) " +
                          "ORDER BY bs.journey_date, bs.departure_time";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                scheduleModel.addRow(new Object[]{
                    rs.getInt("schedule_id"),
                    rs.getString("bus_number"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getDate("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading schedules: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddScheduleDialog() {
        showAddScheduleDialog(null);
    }

    private void showAddScheduleDialog(String prefilledBusId) {
        JDialog dialog = new JDialog(this, "Add New Bus Schedule", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField busIdField = new JTextField(20);
        if (prefilledBusId != null) {
            busIdField.setText(prefilledBusId);
        }
        AdminDatePickerButton datePicker = new AdminDatePickerButton();
        JTextField depTimeField = new JTextField(20);
        JTextField arrTimeField = new JTextField(20);
        JTextField priceField = new JTextField("800.00", 20);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Bus ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(busIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel noteLabel = new JLabel("Note: Route is defined by the bus");
        noteLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        noteLabel.setForeground(Color.GRAY);
        gbc.gridwidth = 2;
        dialog.add(noteLabel, gbc);
        gbc.gridwidth = 1;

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
        dialog.add(new JLabel("Ticket Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(priceField, gbc);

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
                            "Cannot schedule buses for past time! Please select a future time.",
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
            
            if (addSchedule(busIdField.getText(), datePicker.getOracleDateString(), 
                          depTimeField.getText(), arrTimeField.getText(), priceField.getText())) {
                dialog.dispose();
                loadSchedules();
            }
        });

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    private boolean addSchedule(String busId, String date, String depTime, String arrTime, String price) {
        try {
            Connection con = DBConnection.getConnection();
            
            // Check if bus exists
            String checkBusQuery = "SELECT COUNT(*) FROM buses WHERE bus_id = ?";
            PreparedStatement checkBusStmt = con.prepareStatement(checkBusQuery);
            checkBusStmt.setInt(1, Integer.parseInt(busId));
            ResultSet busRs = checkBusStmt.executeQuery();
            
            if (!busRs.next() || busRs.getInt(1) == 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "Bus ID not found! Please add the bus in the 'Manage Buses' tab first.",
                    "Invalid Bus", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            busRs.close();
            checkBusStmt.close();
            
            // Check for scheduling conflicts
            String checkQuery = "SELECT COUNT(*) FROM bus_schedule " +
                              "WHERE bus_id = ? AND journey_date = TO_DATE(?, 'DD-MON-YYYY') " +
                              "AND (TO_TIMESTAMP(?, 'HH24:MI') < TO_TIMESTAMP(arrival_time, 'HH24:MI') " +
                              "AND TO_TIMESTAMP(?, 'HH24:MI') > TO_TIMESTAMP(departure_time, 'HH24:MI'))";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, Integer.parseInt(busId));
            checkStmt.setString(2, date);
            checkStmt.setString(3, depTime);
            checkStmt.setString(4, arrTime);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "This bus is already scheduled at an overlapping time on this date!\n" +
                    "Please choose a different time or date.",
                    "Schedule Conflict", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            rs.close();
            checkStmt.close();
            
            // Validate price
            double ticketPrice = Double.parseDouble(price);
            if (ticketPrice <= 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "Price must be greater than 0!",
                    "Invalid Price", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            // Note: schedule_id is auto-generated (IDENTITY column), route comes from bus table
            String query = "INSERT INTO bus_schedule (bus_id, journey_date, departure_time, arrival_time, base_price) " +
                          "VALUES (?, TO_DATE(?, 'DD-MON-YYYY'), ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, Integer.parseInt(busId));
            pstmt.setString(2, date);
            pstmt.setString(3, depTime);
            pstmt.setString(4, arrTime);
            pstmt.setDouble(5, ticketPrice);
            pstmt.executeUpdate();
            con.close();
            JOptionPane.showMessageDialog(this, "Bus schedule added successfully!");
            return true;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Bus ID!",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding schedule: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void viewSchedulePassengers() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to view passengers");
            return;
        }

        int scheduleId = (int) scheduleModel.getValueAt(selectedRow, 0);
        String busNumber = (String) scheduleModel.getValueAt(selectedRow, 1);
        String from = (String) scheduleModel.getValueAt(selectedRow, 2);
        String to = (String) scheduleModel.getValueAt(selectedRow, 3);
        String date = scheduleModel.getValueAt(selectedRow, 4).toString();
        String departure = (String) scheduleModel.getValueAt(selectedRow, 5);
        String arrival = (String) scheduleModel.getValueAt(selectedRow, 6);

        // Create dialog to show passengers
        JDialog dialog = new JDialog(this, "Passengers for Bus " + busNumber + " on " + date, false);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel headerLabel = new JLabel("Schedule ID: " + scheduleId + " | Bus: " + busNumber + " | Departure: " + departure);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Passenger Table
        String[] columns = {"Username", "Passenger Name", "Age", "Gender", "Seat Number", "Booking Date"};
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
            String query = "SELECT bsb.user_name, bp.name, bp.age, bp.gender, " +
                          "bsb.seat_no, bsb.booking_date " +
                          "FROM bus_seat_booking bsb " +
                          "JOIN bus_passenger bp ON bsb.passenger_id = bp.passenger_id " +
                          "WHERE bsb.schedule_id = ? " +
                          "ORDER BY bsb.seat_no";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("user_name"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getInt("seat_no"),
                    rs.getDate("booking_date")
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
                String finalBusNumber = busNumber;
                String finalFrom = from;
                String finalTo = to;
                String finalDate = date;
                String finalDeparture = departure;
                String finalArrival = arrival;
                printPdfBtn.addActionListener(e -> {
                    dialog.dispose();
                    printPassengersPDFDirect(finalScheduleId, finalBusNumber, 
                                           finalFrom, finalTo, finalDate, finalDeparture, finalArrival);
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
                "Are you sure you want to delete this schedule?\nThis will also delete all associated bookings.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                
                // First delete associated bookings
                String deleteBookingsQuery = "DELETE FROM bus_seat_booking WHERE schedule_id = ?";
                PreparedStatement pstmt1 = con.prepareStatement(deleteBookingsQuery);
                pstmt1.setInt(1, scheduleId);
                pstmt1.executeUpdate();
                
                // Then delete the schedule
                String deleteScheduleQuery = "DELETE FROM bus_schedule WHERE schedule_id = ?";
                PreparedStatement pstmt2 = con.prepareStatement(deleteScheduleQuery);
                pstmt2.setInt(1, scheduleId);
                pstmt2.executeUpdate();
                
                con.close();
                JOptionPane.showMessageDialog(this, "Schedule deleted successfully!");
                loadSchedules();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting schedule: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void printPassengersPDFDirect(int scheduleId, String busNumber,
                                         String from, String to, String date, String departure, String arrival) {

        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Passenger List");
            fileChooser.setSelectedFile(new File("Bus_" + busNumber + "_" + date + "_Passengers.pdf"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().endsWith(".pdf")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
                }

                // Fetch bus type and passengers from database
                Connection con = DBConnection.getConnection();
                
                // Get bus type
                String busTypeQuery = "SELECT b.bus_type FROM buses b " +
                                     "JOIN bus_schedule bs ON b.bus_id = bs.bus_id " +
                                     "WHERE bs.schedule_id = ?";
                PreparedStatement busTypePstmt = con.prepareStatement(busTypeQuery);
                busTypePstmt.setInt(1, scheduleId);
                ResultSet busTypeRs = busTypePstmt.executeQuery();
                String busType = "";
                if (busTypeRs.next()) {
                    busType = busTypeRs.getString("bus_type");
                }
                busTypeRs.close();
                busTypePstmt.close();
                
                // Fetch passengers from database
                String query = "SELECT bsb.user_name, bp.name, bp.age, bp.gender, " +
                              "bsb.seat_no, bsb.booking_date " +
                              "FROM bus_seat_booking bsb " +
                              "JOIN bus_passenger bp ON bsb.passenger_id = bp.passenger_id " +
                              "WHERE bsb.schedule_id = ? " +
                              "ORDER BY bsb.seat_no";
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
                contentStream.showText("BUS PASSENGER LIST");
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
                contentStream.showText("Bus: " + busNumber + " (" + busType + ")");
                contentStream.endText();
                yPosition -= leading;
                
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Route: " + from + " to " + to);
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
                contentStream.setFont(fontBold, 11);
                float col1 = margin;
                float col2 = margin + 100;
                float col3 = margin + 250;
                float col4 = margin + 330;
                float col5 = margin + 380;
                float col6 = margin + 450;
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col1, yPosition);
                contentStream.showText("Username");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col2, yPosition);
                contentStream.showText("Passenger Name");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col3, yPosition);
                contentStream.showText("Age");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col4, yPosition);
                contentStream.showText("Gender");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col5, yPosition);
                contentStream.showText("Seat No");
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.newLineAtOffset(col6, yPosition);
                contentStream.showText("Booking Date");
                contentStream.endText();
                
                yPosition -= leading;
                
                // Draw line under header
                contentStream.setLineWidth(0.5f);
                contentStream.moveTo(margin, yPosition);
                contentStream.lineTo(page.getMediaBox().getWidth() - margin, yPosition);
                contentStream.stroke();
                yPosition -= leading;
                
                // Table Data
                contentStream.setFont(fontRegular, 10);
                int count = 0;
                while (rs.next()) {
                    if (yPosition < 100) {
                        // Need new page
                        contentStream.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        contentStream = new PDPageContentStream(document, page);
                        yPosition = page.getMediaBox().getHeight() - margin;
                        contentStream.setFont(fontRegular, 10);
                    }
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col1, yPosition);
                    String username = rs.getString("user_name");
                    contentStream.showText(username.length() > 14 ? username.substring(0, 14) : username);
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col2, yPosition);
                    String passengerName = rs.getString("name");
                    contentStream.showText(passengerName.length() > 12 ? passengerName.substring(0, 12) : passengerName);
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col3, yPosition);
                    contentStream.showText(String.valueOf(rs.getInt("age")));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col4, yPosition);
                    contentStream.showText(rs.getString("gender"));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col5, yPosition);
                    contentStream.showText(String.valueOf(rs.getInt("seat_no")));
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col6, yPosition);
                    contentStream.showText(rs.getDate("booking_date").toString());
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
