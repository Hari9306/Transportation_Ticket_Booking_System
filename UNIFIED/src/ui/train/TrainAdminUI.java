package ui.train;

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
 * Train Admin Dashboard - Manage Trains and Schedules
 */
public class TrainAdminUI extends JFrame {

    private static final Color PRIMARY = new Color(76, 175, 80);
    private static final Color ACCENT = new Color(255, 152, 0);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);

    private JTable trainTable, scheduleTable;
    private DefaultTableModel trainModel, scheduleModel;

    public TrainAdminUI() {
        setTitle("Train Admin Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadTrains();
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
        
        JLabel titleLabel = new JLabel("Train Administration", SwingConstants.CENTER);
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

        // Tab 1: Manage Trains
        tabbedPane.addTab("Manage Trains", createTrainPanel());

        // Tab 2: Manage Schedules
        tabbedPane.addTab("Manage Schedules", createSchedulePanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTrainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Train Table
        String[] trainColumns = {"Train ID", "Train Number", "Train Name", "Source Station", "Destination Station"};
        trainModel = new DefaultTableModel(trainColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        trainTable = new JTable(trainModel);
        trainTable.setRowHeight(30);
        trainTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        trainTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        trainTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(trainTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton addBtn = createButton("Add Train", PRIMARY);
        addBtn.addActionListener(e -> showAddTrainDialog());
        
        JButton scheduleBtn = createButton("Schedule Selected Train", new Color(76, 175, 80));
        scheduleBtn.addActionListener(e -> scheduleSelectedTrain());
        
        JButton deleteBtn = createButton("Delete Train", new Color(244, 67, 54));
        deleteBtn.addActionListener(e -> deleteTrain());
        
        JButton refreshBtn = createButton("Refresh", ACCENT);
        refreshBtn.addActionListener(e -> loadTrains());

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
        String[] scheduleColumns = {"Schedule ID", "Train Number", "Date", "Departure", "Arrival", "Available Seats"};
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

    private void loadTrains() {
        trainModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT * FROM train ORDER BY train_id";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                trainModel.addRow(new Object[]{
                    rs.getInt("train_id"),
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source_station"),
                    rs.getString("destination_station")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading trains: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSchedules() {
        scheduleModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            // Calculate available seats dynamically: Total seats - Booked seats
            String query = "SELECT ts.schedule_id, t.train_number, ts.journey_date, " +
                          "ts.departure_time, ts.arrival_time, " +
                          "(ts.ac_seats + ts.sl_seats + ts.gn_seats) - " +
                          "(SELECT COUNT(*) FROM train_seat tst " +
                          " JOIN coach c ON tst.coach_id = c.coach_id " +
                          " WHERE c.schedule_id = ts.schedule_id AND tst.seat_status = 'BOOKED') AS available_seats " +
                          "FROM train_schedule ts " +
                          "JOIN train t ON ts.train_id = t.train_id " +
                          "WHERE (TRUNC(ts.journey_date) > TRUNC(SYSDATE) OR " +
                          "(TRUNC(ts.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(ts.departure_time, 'HH24:MI') > SYSTIMESTAMP)) " +
                          "ORDER BY ts.journey_date, ts.departure_time";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                scheduleModel.addRow(new Object[]{
                    rs.getInt("schedule_id"),
                    rs.getString("train_number"),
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

    private void showAddTrainDialog() {
        JDialog dialog = new JDialog(this, "Add New Train", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField(20);
        JTextField numberField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField sourceField = new JTextField(20);
        JTextField destField = new JTextField(20);
        
        JTextField acCoachesField = new JTextField(20);
        acCoachesField.setText("5");
        acCoachesField.setToolTipText("Number of AC coaches (20 seats each)");
        
        JTextField slCoachesField = new JTextField(20);
        slCoachesField.setText("4");
        slCoachesField.setToolTipText("Number of Sleeper coaches (20 seats each)");
        
        JTextField gnCoachesField = new JTextField(20);
        gnCoachesField.setText("3");
        gnCoachesField.setToolTipText("Number of General coaches (20 seats each)");
        
        JLabel totalSeatsLabel = new JLabel("Total Seats: 240 (AC:100 SL:80 GN:60)");
        totalSeatsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalSeatsLabel.setForeground(PRIMARY);

        // Auto-calculate total seats
        Runnable updateTotalSeats = () -> {
            try {
                int ac = Integer.parseInt(acCoachesField.getText().trim());
                int sl = Integer.parseInt(slCoachesField.getText().trim());
                int gn =Integer.parseInt(gnCoachesField.getText().trim());
                int total = (ac + sl + gn) * 20;
                totalSeatsLabel.setText("Total Seats: " + total + " (AC:" + (ac*20) + " SL:" + (sl*20) + " GN:" + (gn*20) + ")");
            } catch (NumberFormatException e) {
                totalSeatsLabel.setText("Total Seats: 0");
            }
        };
        
        acCoachesField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
        });
        slCoachesField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
        });
        gnCoachesField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateTotalSeats.run(); }
        });

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Train ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Train Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(numberField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Train Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Source Station:"), gbc);
        gbc.gridx = 1;
        dialog.add(sourceField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Destination Station:"), gbc);
        gbc.gridx = 1;
        dialog.add(destField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        JLabel coachLabel = new JLabel("━━━ Coach Configuration ━━━");
        coachLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        coachLabel.setForeground(ACCENT);
        coachLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dialog.add(coachLabel, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 6;
        dialog.add(new JLabel("AC Coaches (20 seats each):"), gbc);
        gbc.gridx = 1;
        dialog.add(acCoachesField, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        dialog.add(new JLabel("Sleeper Coaches (20 seats each):"), gbc);
        gbc.gridx = 1;
        dialog.add(slCoachesField, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        dialog.add(new JLabel("General Coaches (20 seats each):"), gbc);
        gbc.gridx = 1;
        dialog.add(gnCoachesField, gbc);

        gbc.gridx = 0; gbc.gridy = 9;
        gbc.gridwidth = 2;
        dialog.add(totalSeatsLabel, gbc);

        JButton saveBtn = createButton("Save", PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                int ac = Integer.parseInt(acCoachesField.getText().trim());
                int sl = Integer.parseInt(slCoachesField.getText().trim());
                int gn = Integer.parseInt(gnCoachesField.getText().trim());
                
                if (ac < 0 || sl < 0 || gn < 0) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Coach counts cannot be negative!",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (addTrain(idField.getText(), numberField.getText(), nameField.getText(),
                            sourceField.getText(), destField.getText(), ac, sl, gn)) {
                    dialog.dispose();
                    loadTrains();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please enter valid numbers for coach counts!",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    private boolean addTrain(String id, String number, String name, String source, String dest, 
                            int acCoaches, int slCoaches, int gnCoaches) {
        try {
            Connection con = DBConnection.getConnection();
            String query = "INSERT INTO train (train_id, train_number, train_name, source_station, destination_station, " +
                          "ac_coaches, sl_coaches, gn_coaches) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, Integer.parseInt(id));
            pstmt.setString(2, number);
            pstmt.setString(3, name);
            pstmt.setString(4, source);
            pstmt.setString(5, dest);
            pstmt.setInt(6, acCoaches);
            pstmt.setInt(7, slCoaches);
            pstmt.setInt(8, gnCoaches);
            pstmt.executeUpdate();
            con.close();
            int totalSeats = (acCoaches + slCoaches + gnCoaches) * 20;
            JOptionPane.showMessageDialog(this, 
                "Train added successfully!\n" +
                "Coach Configuration: AC:" + acCoaches + " SL:" + slCoaches + " GN:" + gnCoaches + "\n" +
                "Total Capacity: " + totalSeats + " seats");
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding train: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void deleteTrain() {
        int selectedRow = trainTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a train to delete");
            return;
        }

        int trainId = (int) trainModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this train?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                String query = "DELETE FROM train WHERE train_id = ?";
                PreparedStatement pstmt = con.prepareStatement(query);
                pstmt.setInt(1, trainId);
                pstmt.executeUpdate();
                con.close();
                JOptionPane.showMessageDialog(this, "Train deleted successfully!");
                loadTrains();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting train: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void scheduleSelectedTrain() {
        int selectedRow = trainTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a train to schedule");
            return;
        }
        
        int trainId = (int) trainModel.getValueAt(selectedRow, 0);
        showAddScheduleDialog(String.valueOf(trainId));
    }

    private void showAddScheduleDialog(String prefilledTrainId) {
        JDialog dialog = new JDialog(this, "Add New Schedule", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Auto-generate schedule ID
        JLabel scheduleIdLabel = new JLabel("Auto-generated");
        scheduleIdLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        scheduleIdLabel.setForeground(new Color(100, 100, 100));
        
        JTextField trainIdField = new JTextField(20);
        if (prefilledTrainId != null) {
            trainIdField.setText(prefilledTrainId);
        }
        
        AdminDatePickerButton datePicker = new AdminDatePickerButton();
        JTextField depTimeField = new JTextField(20);
        JTextField arrTimeField = new JTextField(20);
        JTextField acPriceField = new JTextField("1500.00", 20);
        JTextField slPriceField = new JTextField("800.00", 20);
        JTextField gnPriceField = new JTextField("400.00", 20);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Schedule ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(scheduleIdLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Train ID:"), gbc);
        gbc.gridx = 1;
        dialog.add(trainIdField, gbc);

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
        dialog.add(new JLabel("AC Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(acPriceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        dialog.add(new JLabel("SL Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(slPriceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        dialog.add(new JLabel("GN Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(gnPriceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 8;
        gbc.gridwidth = 2;
        JLabel noteLabel = new JLabel("<html><center><i>Coach configuration will be loaded from train settings</i></center></html>");
        noteLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        noteLabel.setForeground(new Color(100, 100, 100));
        dialog.add(noteLabel, gbc);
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
                            "Cannot schedule trains for past time! Please select a future time.",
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
            
            if (addScheduleForTrain(trainIdField.getText(), 
                                   datePicker.getOracleDateString(),
                                   depTimeField.getText(), arrTimeField.getText(),
                                   acPriceField.getText(), slPriceField.getText(), gnPriceField.getText())) {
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
    
    private boolean addScheduleForTrain(String trainId, String date,
                                       String depTime, String arrTime,
                                       String acPrice, String slPrice, String gnPrice) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            int trnId = Integer.parseInt(trainId);
            
            // Get coach configuration from train table
            String getCoachQuery = "SELECT ac_coaches, sl_coaches, gn_coaches FROM train WHERE train_id = ?";
            PreparedStatement getCoachStmt = con.prepareStatement(getCoachQuery);
            getCoachStmt.setInt(1, trnId);
            ResultSet rs = getCoachStmt.executeQuery();
            
            if (!rs.next()) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "Train ID not found! Please enter a valid train ID.",
                    "Invalid Train", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            int acCoaches = rs.getInt("ac_coaches");
            int slCoaches = rs.getInt("sl_coaches");
            int gnCoaches = rs.getInt("gn_coaches");
            rs.close();
            getCoachStmt.close();
            
            if (acCoaches + slCoaches + gnCoaches == 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "This train has no coach configuration! Please update the train first.",
                    "No Coaches", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            // Check for scheduling conflicts
            String checkQuery = "SELECT COUNT(*) FROM train_schedule " +
                              "WHERE train_id = ? AND journey_date = TO_DATE(?, 'DD-MON-YYYY') " +
                              "AND (TO_TIMESTAMP(?, 'HH24:MI') < TO_TIMESTAMP(arrival_time, 'HH24:MI') " +
                              "AND TO_TIMESTAMP(?, 'HH24:MI') > TO_TIMESTAMP(departure_time, 'HH24:MI'))";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, trnId);
            checkStmt.setString(2, date);
            checkStmt.setString(3, depTime);
            checkStmt.setString(4, arrTime);
            ResultSet checkRs = checkStmt.executeQuery();
            
            if (checkRs.next() && checkRs.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "This train is already scheduled at an overlapping time on this date!\\n\" +\n                    \"Please choose a different time or date.",
                    "Schedule Conflict", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            checkRs.close();
            checkStmt.close();
            
            // Auto-generate schedule ID
            String getIdQuery = "SELECT NVL(MAX(schedule_id), 0) + 1 FROM train_schedule";
            PreparedStatement getIdStmt = con.prepareStatement(getIdQuery);
            ResultSet idRs = getIdStmt.executeQuery();
            int schedId = 1;
            if (idRs.next()) {
                schedId = idRs.getInt(1);
            }
            idRs.close();
            getIdStmt.close();
            
            // Now call the existing method with coach info from train
            con.close();
            return addScheduleWithCoaches(String.valueOf(schedId), trainId, date, 
                                        depTime, arrTime, acCoaches, slCoaches, gnCoaches,
                                        acPrice, slPrice, gnPrice);
            
        } catch (NumberFormatException ex) {
            try {
                if (con != null) con.close();
            } catch (Exception e) {}
            JOptionPane.showMessageDialog(this, 
                "Please enter valid train ID!",
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (Exception e) {
            try {
                if (con != null) con.close();
            } catch (Exception ex) {}
            JOptionPane.showMessageDialog(this, "Error preparing schedule: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    private boolean addScheduleWithCoaches(String scheduleId, String trainId, String date,
                                          String depTime, String arrTime,
                                          int acCoaches, int slCoaches, int gnCoaches,
                                          String acPrice, String slPrice, String gnPrice) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            
            // Check for scheduling conflicts
            String checkQuery = "SELECT COUNT(*) FROM train_schedule " +
                              "WHERE train_id = ? AND journey_date = TO_DATE(?, 'DD-MON-YYYY') " +
                              "AND (TO_TIMESTAMP(?, 'HH24:MI') < TO_TIMESTAMP(arrival_time, 'HH24:MI') " +
                              "AND TO_TIMESTAMP(?, 'HH24:MI') > TO_TIMESTAMP(departure_time, 'HH24:MI'))";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, Integer.parseInt(trainId));
            checkStmt.setString(2, date);
            checkStmt.setString(3, depTime);
            checkStmt.setString(4, arrTime);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "This train is already scheduled at an overlapping time on this date!\n" +
                    "Please choose a different time or date.",
                    "Schedule Conflict", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            rs.close();
            checkStmt.close();
            
            con.setAutoCommit(false); // Start transaction
            
            // Validate prices
            double acTicketPrice = Double.parseDouble(acPrice);
            double slTicketPrice = Double.parseDouble(slPrice);
            double gnTicketPrice = Double.parseDouble(gnPrice);
            if (acTicketPrice <= 0 || slTicketPrice <= 0 || gnTicketPrice <= 0) {
                con.close();
                JOptionPane.showMessageDialog(this, 
                    "All prices must be greater than 0!",
                    "Invalid Price", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            // Calculate total seats
            int acSeats = acCoaches * 20;
            int slSeats = slCoaches * 20;
            int gnSeats = gnCoaches * 20;
            int totalSeats = acSeats + slSeats + gnSeats;
            
            int schedId = Integer.parseInt(scheduleId);
            int trnId = Integer.parseInt(trainId);
            
            // 1. Insert train schedule with prices
            String scheduleQuery = "INSERT INTO train_schedule " +
                                  "(schedule_id, train_id, journey_date, departure_time, arrival_time, " +
                                  "available_seats, ac_coaches, ac_seats, sl_coaches, sl_seats, gn_coaches, gn_seats, " +
                                  "ac_price, sl_price, gn_price) " +
                                  "VALUES (?, ?, TO_DATE(?, 'DD-MON-YYYY'), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(scheduleQuery);
            pstmt.setInt(1, schedId);
            pstmt.setInt(2, trnId);
            pstmt.setString(3, date);
            pstmt.setString(4, depTime);
            pstmt.setString(5, arrTime);
            pstmt.setInt(6, totalSeats);
            pstmt.setInt(7, acCoaches);
            pstmt.setInt(8, acSeats);
            pstmt.setInt(9, slCoaches);
            pstmt.setInt(10, slSeats);
            pstmt.setInt(11, gnCoaches);
            pstmt.setInt(12, gnSeats);
            pstmt.setDouble(13, acTicketPrice);
            pstmt.setDouble(14, slTicketPrice);
            pstmt.setDouble(15, gnTicketPrice);
            pstmt.executeUpdate();
            
            // 2. Get next coach_id and seat_id
            int nextCoachId = getNextId(con, "SELECT NVL(MAX(coach_id), 0) + 1 FROM coach");
            int nextSeatId = getNextId(con, "SELECT NVL(MAX(seat_id), 0) + 1 FROM train_seat");
            
            // 3. Create coaches and seats for each type
            nextCoachId = createCoachesAndSeats(con, schedId, "AC", acCoaches, nextCoachId, nextSeatId);
            nextSeatId += acCoaches * 20;
            
            nextCoachId = createCoachesAndSeats(con, schedId, "SL", slCoaches, nextCoachId, nextSeatId);
            nextSeatId += slCoaches * 20;
            
            nextCoachId = createCoachesAndSeats(con, schedId, "GN", gnCoaches, nextCoachId, nextSeatId);
            
            con.commit(); // Commit transaction
            
            JOptionPane.showMessageDialog(this, 
                "Schedule added successfully!\n" +
                "Created " + (acCoaches + slCoaches + gnCoaches) + " coaches with " + totalSeats + " seats.\n" +
                "AC: " + acCoaches + " coaches (" + acSeats + " seats)\n" +
                "SL: " + slCoaches + " coaches (" + slSeats + " seats)\n" +
                "GN: " + gnCoaches + " coaches (" + gnSeats + " seats)");
            return true;
            
        } catch (Exception e) {
            try {
                if (con != null) con.rollback(); // Rollback on error
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, 
                "Error adding schedule: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private int getNextId(Connection con, String query) throws Exception {
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(query);
        rs.next();
        return rs.getInt(1);
    }
    
    private int createCoachesAndSeats(Connection con, int scheduleId, String coachType, 
                                     int numCoaches, int startCoachId, int startSeatId) throws Exception {
        if (numCoaches == 0) return startCoachId;
        
        String coachQuery = "INSERT INTO coach (coach_id, schedule_id, coach_type, total_seats) VALUES (?, ?, ?, 20)";
        String seatQuery = "INSERT INTO train_seat (seat_id, coach_id, seat_number, seat_status) VALUES (?, ?, ?, 'AVAILABLE')";
        
        PreparedStatement coachStmt = con.prepareStatement(coachQuery);
        PreparedStatement seatStmt = con.prepareStatement(seatQuery);
        
        int currentCoachId = startCoachId;
        int currentSeatId = startSeatId;
        
        for (int i = 0; i < numCoaches; i++) {
            // Insert coach
            coachStmt.setInt(1, currentCoachId);
            coachStmt.setInt(2, scheduleId);
            coachStmt.setString(3, coachType);
            coachStmt.executeUpdate();
            
            // Insert 20 seats for this coach
            for (int seatNum = 1; seatNum <= 20; seatNum++) {
                seatStmt.setInt(1, currentSeatId);
                seatStmt.setInt(2, currentCoachId);
                seatStmt.setString(3, String.valueOf(seatNum));
                seatStmt.executeUpdate();
                currentSeatId++;
            }
            
            currentCoachId++;
        }
        
        return currentCoachId;
    }

    private void viewSchedulePassengers() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to view passengers");
            return;
        }

        int scheduleId = (int) scheduleModel.getValueAt(selectedRow, 0);
        String trainNumber = (String) scheduleModel.getValueAt(selectedRow, 1);
        String date = scheduleModel.getValueAt(selectedRow, 2).toString();
        String departure = (String) scheduleModel.getValueAt(selectedRow, 3);
        String arrival = (String) scheduleModel.getValueAt(selectedRow, 4);

        // Create dialog to show passengers
        JDialog dialog = new JDialog(this, "Passengers for Train " + trainNumber + " on " + date, false);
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
        JLabel headerLabel = new JLabel("Schedule ID: " + scheduleId + " | Train: " + trainNumber + " | Departure: " + departure);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Passenger Table
        String[] columns = {"Booking ID", "Username", "Passenger Name", "Age", "Gender", "Seat Number", "Coach Type", "Status"};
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
            String query = "SELECT tb.booking_id, tb.user_name, tp.passenger_name, tp.age, tp.gender, " +
                          "ts.seat_number, c.coach_type, tb.booking_status " +
                          "FROM train_booking tb " +
                          "JOIN train_passenger tp ON tb.booking_id = tp.booking_id " +
                          "JOIN train_seat ts ON tp.seat_id = ts.seat_id " +
                          "JOIN coach c ON ts.coach_id = c.coach_id " +
                          "WHERE tb.schedule_id = ? " +
                          "ORDER BY tb.booking_id, ts.seat_number";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("user_name"),
                    rs.getString("passenger_name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("seat_number"),
                    rs.getString("coach_type"),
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
                String finalTrainNumber = trainNumber;
                String finalDate = date;
                String finalDeparture = departure;
                String finalArrival = arrival;
                printPdfBtn.addActionListener(e -> {
                    dialog.dispose();
                    printPassengersPDFDirect(finalScheduleId, finalTrainNumber, finalDate, 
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
                String query = "DELETE FROM train_schedule WHERE schedule_id = ?";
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

    private void printPassengersPDFDirect(int scheduleId, String trainNumber, String date, 
                                         String departure, String arrival) {

        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Passenger List");
            fileChooser.setSelectedFile(new File("Train_" + trainNumber + "_" + date + "_Passengers.pdf"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().endsWith(".pdf")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
                }

                // Fetch route info and passengers from database
                Connection con = DBConnection.getConnection();
                
                // Get route info
                String routeQuery = "SELECT t.source_station, t.destination_station FROM train t " +
                                   "JOIN train_schedule ts ON t.train_id = ts.train_id " +
                                   "WHERE ts.schedule_id = ?";
                PreparedStatement routePstmt = con.prepareStatement(routeQuery);
                routePstmt.setInt(1, scheduleId);
                ResultSet routeRs = routePstmt.executeQuery();
                String source = "";
                String destination = "";
                if (routeRs.next()) {
                    source = routeRs.getString("source_station");
                    destination = routeRs.getString("destination_station");
                }
                routeRs.close();
                routePstmt.close();
                
                // Fetch passengers from database
                String query = "SELECT tb.booking_id, tb.user_name, tp.passenger_name, tp.age, tp.gender, " +
                              "ts.seat_number, c.coach_type, tb.booking_status " +
                              "FROM train_booking tb " +
                              "JOIN train_passenger tp ON tb.booking_id = tp.booking_id " +
                              "JOIN train_seat ts ON tp.seat_id = ts.seat_id " +
                              "JOIN coach c ON ts.coach_id = c.coach_id " +
                              "WHERE tb.schedule_id = ? " +
                              "ORDER BY tb.booking_id, ts.seat_number";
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
                contentStream.showText("TRAIN PASSENGER LIST");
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
                contentStream.showText("Train: " + trainNumber);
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
                float col4 = margin + 230;
                float col5 = margin + 270;
                float col6 = margin + 340;
                float col7 = margin + 410;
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
                contentStream.showText("Coach");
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
                    String username = rs.getString("user_name");
                    contentStream.showText(username.length() > 12 ? username.substring(0, 12) : username);
                    contentStream.endText();
                    
                    contentStream.beginText();
                    contentStream.newLineAtOffset(col3, yPosition);
                    String passengerName = rs.getString("passenger_name");
                    contentStream.showText(passengerName.length() > 10 ? passengerName.substring(0, 10) : passengerName);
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
                    contentStream.showText(rs.getString("coach_type"));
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
