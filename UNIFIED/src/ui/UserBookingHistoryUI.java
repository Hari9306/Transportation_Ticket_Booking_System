package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.io.*;
import java.nio.file.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;

/**
 * Unified Booking History - View and Cancel bookings across all modules
 */
public class UserBookingHistoryUI extends JFrame {

    private static final Color PRIMARY = new Color(33, 150, 243);
    private static final Color SUCCESS = new Color(76, 175, 80);
    private static final Color WARNING = new Color(255, 152, 0);
    private static final Color DANGER = new Color(244, 67, 54);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    
    private String username;
    private JTabbedPane tabbedPane;

    public UserBookingHistoryUI(String username) {
        this.username = username;
        setTitle("My Booking History - " + username);
        setSize(1200, 700);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadAllBookings();

        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        
        // Back Button - Top Left in header
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setBackground(PRIMARY);
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        backBtn.addActionListener(e -> {
            new ui.UnifiedBookingSystem(username);
            dispose();
        });
        headerPanel.add(backBtn, BorderLayout.WEST);
        
        JLabel titleLabel = new JLabel("My Booking History", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane for different modules
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("Airline Bookings", createAirlinePanel());
        tabbedPane.addTab("Train Bookings", createTrainPanel());
        tabbedPane.addTab("Bus Bookings", createBusPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        
        JButton refreshBtn = createButton("Refresh All", SUCCESS);
        refreshBtn.addActionListener(e -> loadAllBookings());
        
        bottomPanel.add(refreshBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createAirlinePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"Booking ID", "Flight Number", "From", "To", "Date", "Departure", "Status", "Passenger", "Seat"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setName("airline");

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton printBtn = createButton("Print Ticket", new Color(33, 150, 243));
        printBtn.addActionListener(e -> printAirlineTicket(table, model));
        JButton cancelBtn = createButton("Cancel Selected Booking", DANGER);
        cancelBtn.addActionListener(e -> cancelAirlineBooking(table, model));
        btnPanel.add(printBtn);
        btnPanel.add(cancelBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTrainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"Booking ID", "Train Number", "Train Name", "From", "To", "Date", "Departure", "Status", "Passengers"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setName("train");

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton printBtn = createButton("Print Ticket", new Color(33, 150, 243));
        printBtn.addActionListener(e -> printTrainTicket(table, model));
        JButton cancelBtn = createButton("Cancel Selected Booking", DANGER);
        cancelBtn.addActionListener(e -> cancelTrainBooking(table, model));
        btnPanel.add(printBtn);
        btnPanel.add(cancelBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBusPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"Schedule ID", "Bus ID", "From", "To", "Date", "Departure", "Seat No", "Passenger", "Booking Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setName("bus");

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton printBtn = createButton("Print Ticket", new Color(33, 150, 243));
        printBtn.addActionListener(e -> printBusTicket(table, model));
        JButton cancelBtn = createButton("Cancel Selected Booking", DANGER);
        cancelBtn.addActionListener(e -> cancelBusBooking(table, model));
        btnPanel.add(printBtn);
        btnPanel.add(cancelBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadAllBookings() {
        loadAirlineBookings();
        loadTrainBookings();
        loadBusBookings();
    }

    private void loadAirlineBookings() {
        JPanel airlinePanel = (JPanel) tabbedPane.getComponentAt(0);
        JScrollPane scrollPane = (JScrollPane) airlinePanel.getComponent(0);
        JTable table = (JTable) scrollPane.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT ab.booking_id, f.flight_number, f.source_airport, f.destination_airport, " +
                          "fs.journey_date, fs.departure_time, ab.booking_status, " +
                          "ap.passenger_name, als.seat_number " +
                          "FROM airline_booking ab " +
                          "JOIN users u ON ab.user_id = u.user_id " +
                          "JOIN flight_schedule fs ON ab.schedule_id = fs.schedule_id " +
                          "JOIN flight f ON fs.flight_id = f.flight_id " +
                          "LEFT JOIN airline_passenger ap ON ab.booking_id = ap.booking_id " +
                          "LEFT JOIN airline_seat als ON ap.seat_id = als.seat_id " +
                          "WHERE u.username = ? " +
                          "AND (TRUNC(fs.journey_date) > TRUNC(SYSDATE) OR " +
                          "(TRUNC(fs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(fs.departure_time, 'HH24:MI') > SYSTIMESTAMP)) " +
                          "ORDER BY fs.journey_date, fs.departure_time";
            
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("flight_number"),
                    rs.getString("source_airport"),
                    rs.getString("destination_airport"),
                    rs.getDate("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("booking_status"),
                    rs.getString("passenger_name"),
                    rs.getString("seat_number")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading airline bookings: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void loadTrainBookings() {
        JPanel trainPanel = (JPanel) tabbedPane.getComponentAt(1);
        JScrollPane scrollPane = (JScrollPane) trainPanel.getComponent(0);
        JTable table = (JTable) scrollPane.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT tb.booking_id, t.train_number, t.train_name, " +
                          "t.source_station, t.destination_station, " +
                          "ts.journey_date, ts.departure_time, tb.booking_status, " +
                          "LISTAGG(tp.passenger_name, ', ') WITHIN GROUP (ORDER BY tp.passenger_name) as passenger_names " +
                          "FROM train_booking tb " +
                          "JOIN train_schedule ts ON tb.schedule_id = ts.schedule_id " +
                          "JOIN train t ON ts.train_id = t.train_id " +
                          "LEFT JOIN train_passenger tp ON tb.booking_id = tp.booking_id " +
                          "WHERE tb.user_name = ? " +
                          "AND (TRUNC(ts.journey_date) > TRUNC(SYSDATE) OR " +
                          "(TRUNC(ts.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(ts.departure_time, 'HH24:MI') > SYSTIMESTAMP)) " +
                          "GROUP BY tb.booking_id, t.train_number, t.train_name, t.source_station, " +
                          "t.destination_station, ts.journey_date, ts.departure_time, tb.booking_status " +
                          "ORDER BY ts.journey_date, ts.departure_time";
            
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source_station"),
                    rs.getString("destination_station"),
                    rs.getDate("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("booking_status"),
                    rs.getString("passenger_names")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading train bookings: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void loadBusBookings() {
        JPanel busPanel = (JPanel) tabbedPane.getComponentAt(2);
        JScrollPane scrollPane = (JScrollPane) busPanel.getComponent(0);
        JTable table = (JTable) scrollPane.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT bsb.schedule_id, bs.bus_id, b.from_address, b.to_address, " +
                          "bs.journey_date, bs.departure_time, bsb.seat_no, " +
                          "bp.name, bsb.booking_date " +
                          "FROM bus_seat_booking bsb " +
                          "JOIN bus_schedule bs ON bsb.schedule_id = bs.schedule_id " +
                          "JOIN buses b ON bs.bus_id = b.bus_id " +
                          "JOIN bus_passenger bp ON bsb.passenger_id = bp.passenger_id " +
                          "WHERE bsb.user_name = ? " +
                          "AND (TRUNC(bs.journey_date) > TRUNC(SYSDATE) OR " +
                          "(TRUNC(bs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(bs.departure_time, 'HH24:MI') > SYSTIMESTAMP)) " +
                          "ORDER BY bs.journey_date, bs.departure_time";
            
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("schedule_id"),
                    rs.getInt("bus_id"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getDate("journey_date"),
                    rs.getString("departure_time"),
                    rs.getInt("seat_no"),
                    rs.getString("name"),
                    rs.getDate("booking_date")
                });
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading bus bookings: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cancelAirlineBooking(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel");
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        String journeyDateStr = model.getValueAt(selectedRow, 4).toString(); // Date column
        String departureTime = (String) model.getValueAt(selectedRow, 5); // Departure column
        String status = (String) model.getValueAt(selectedRow, 6);

        if ("CANCELLED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This booking is already cancelled");
            return;
        }
        
        // Check if departure is within 1 hour
        try {
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date journeyDate = dateFormat.parse(journeyDateStr);
            
            String[] timeParts = departureTime.split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);
            
            java.util.Calendar departureCal = java.util.Calendar.getInstance();
            departureCal.setTime(journeyDate);
            departureCal.set(java.util.Calendar.HOUR_OF_DAY, hour);
            departureCal.set(java.util.Calendar.MINUTE, minute);
            
            java.util.Calendar oneHourFromNow = java.util.Calendar.getInstance();
            oneHourFromNow.add(java.util.Calendar.HOUR, 1);
            
            if (departureCal.before(oneHourFromNow)) {
                JOptionPane.showMessageDialog(this, 
                    "Cannot cancel booking! Flights departing within 1 hour cannot be cancelled.",
                    "Cancellation Not Allowed", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception e) {
            // If there's an error parsing the date/time, continue with cancellation
            System.err.println("Error checking departure time: " + e.getMessage());
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel Booking ID: " + bookingId + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                
                // Update booking status
                String updateQuery = "UPDATE airline_booking SET booking_status = 'CANCELLED' WHERE booking_id = ?";
                PreparedStatement pstmt = con.prepareStatement(updateQuery);
                pstmt.setInt(1, bookingId);
                pstmt.executeUpdate();
                
                // Update seat status back to AVAILABLE
                String seatQuery = "UPDATE airline_seat SET seat_status = 'AVAILABLE' " +
                                  "WHERE seat_id IN (SELECT seat_id FROM airline_passenger WHERE booking_id = ?)";
                PreparedStatement pstmt2 = con.prepareStatement(seatQuery);
                pstmt2.setInt(1, bookingId);
                pstmt2.executeUpdate();
                
                con.close();
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully!");
                loadAirlineBookings();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error cancelling booking: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelTrainBooking(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel");
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        String journeyDateStr = model.getValueAt(selectedRow, 5).toString(); // Date column
        String departureTimeStr = (String) model.getValueAt(selectedRow, 6); // Departure column
        String status = (String) model.getValueAt(selectedRow, 7);

        if ("CANCELLED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This booking is already cancelled");
            return;
        }
        
        // Check if departure is within 1 hour
        try {
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date journeyDate = dateFormat.parse(journeyDateStr);
            
            String[] timeParts = departureTimeStr.split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);
            
            java.util.Calendar departureCal = java.util.Calendar.getInstance();
            departureCal.setTime(journeyDate);
            departureCal.set(java.util.Calendar.HOUR_OF_DAY, hour);
            departureCal.set(java.util.Calendar.MINUTE, minute);
            
            java.util.Calendar oneHourFromNow = java.util.Calendar.getInstance();
            oneHourFromNow.add(java.util.Calendar.HOUR, 1);
            
            if (departureCal.before(oneHourFromNow)) {
                JOptionPane.showMessageDialog(this, 
                    "Cannot cancel booking! Trains departing within 1 hour cannot be cancelled.",
                    "Cancellation Not Allowed", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception e) {
            // If there's an error parsing the date/time, continue with cancellation
            System.err.println("Error checking departure time: " + e.getMessage());
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel Booking ID: " + bookingId + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                
                // Update booking status
                String updateQuery = "UPDATE train_booking SET booking_status = 'CANCELLED' WHERE booking_id = ?";
                PreparedStatement pstmt = con.prepareStatement(updateQuery);
                pstmt.setInt(1, bookingId);
                pstmt.executeUpdate();
                
                // Update seat status back to AVAILABLE
                String seatQuery = "UPDATE train_seat SET seat_status = 'AVAILABLE' " +
                                  "WHERE seat_id IN (SELECT seat_id FROM train_passenger WHERE booking_id = ?)";
                PreparedStatement pstmt2 = con.prepareStatement(seatQuery);
                pstmt2.setInt(1, bookingId);
                pstmt2.executeUpdate();
                
                con.close();
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully!");
                loadTrainBookings();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error cancelling booking: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelBusBooking(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel");
            return;
        }

        int scheduleId = (int) model.getValueAt(selectedRow, 0);
        String journeyDateStr = model.getValueAt(selectedRow, 4).toString(); // Date column
        String departureTimeStr = (String) model.getValueAt(selectedRow, 5); // Departure column
        int seatNo = (int) model.getValueAt(selectedRow, 6);
        
        // Check if departure is within 1 hour
        try {
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date journeyDate = dateFormat.parse(journeyDateStr);
            
            String[] timeParts = departureTimeStr.split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);
            
            java.util.Calendar departureCal = java.util.Calendar.getInstance();
            departureCal.setTime(journeyDate);
            departureCal.set(java.util.Calendar.HOUR_OF_DAY, hour);
            departureCal.set(java.util.Calendar.MINUTE, minute);
            
            java.util.Calendar oneHourFromNow = java.util.Calendar.getInstance();
            oneHourFromNow.add(java.util.Calendar.HOUR, 1);
            
            if (departureCal.before(oneHourFromNow)) {
                JOptionPane.showMessageDialog(this, 
                    "Cannot cancel booking! Buses departing within 1 hour cannot be cancelled.",
                    "Cancellation Not Allowed", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception e) {
            // If there's an error parsing the date/time, continue with cancellation
            System.err.println("Error checking departure time: " + e.getMessage());
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this bus booking?\nSchedule: " + scheduleId + ", Seat: " + seatNo,
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();
                
                // Get passenger_id first
                String getPassengerQuery = "SELECT passenger_id FROM bus_seat_booking WHERE schedule_id = ? AND seat_no = ?";
                PreparedStatement pstmt1 = con.prepareStatement(getPassengerQuery);
                pstmt1.setInt(1, scheduleId);
                pstmt1.setInt(2, seatNo);
                ResultSet rs = pstmt1.executeQuery();
                
                int passengerId = -1;
                if (rs.next()) {
                    passengerId = rs.getInt("passenger_id");
                }
                
                // Delete booking
                String deleteBookingQuery = "DELETE FROM bus_seat_booking WHERE schedule_id = ? AND seat_no = ?";
                PreparedStatement pstmt2 = con.prepareStatement(deleteBookingQuery);
                pstmt2.setInt(1, scheduleId);
                pstmt2.setInt(2, seatNo);
                pstmt2.executeUpdate();
                
                // Delete passenger record
                if (passengerId != -1) {
                    String deletePassengerQuery = "DELETE FROM bus_passenger WHERE passenger_id = ?";
                    PreparedStatement pstmt3 = con.prepareStatement(deletePassengerQuery);
                    pstmt3.setInt(1, passengerId);
                    pstmt3.executeUpdate();
                }
                
                con.close();
                JOptionPane.showMessageDialog(this, "Bus booking cancelled successfully!");
                loadBusBookings();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error cancelling booking: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void printAirlineTicket(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to print");
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT ab.booking_id, ab.user_id, u.username, " +
                          "f.flight_number, f.airline_name, f.source_airport, f.destination_airport, " +
                          "fs.journey_date, fs.departure_time, fs.arrival_time, " +
                          "ap.passenger_name, ap.age, ap.gender, " +
                          "ase.seat_number, ac.cabin_class, ab.booking_status, ab.booking_date " +
                          "FROM airline_booking ab " +
                          "JOIN users u ON ab.user_id = u.user_id " +
                          "JOIN flight_schedule fs ON ab.schedule_id = fs.schedule_id " +
                          "JOIN flight f ON fs.flight_id = f.flight_id " +
                          "JOIN airline_passenger ap ON ab.booking_id = ap.booking_id " +
                          "JOIN airline_seat ase ON ap.seat_id = ase.seat_id " +
                          "JOIN aircraft ac ON ase.aircraft_id = ac.aircraft_id " +
                          "WHERE ab.booking_id = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                showAirlineTicketDialog(
                    rs.getInt("booking_id"),
                    rs.getString("username"),
                    rs.getString("flight_number"),
                    rs.getString("airline_name"),
                    rs.getString("source_airport"),
                    rs.getString("destination_airport"),
                    rs.getDate("journey_date").toString(),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getString("passenger_name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("seat_number"),
                    rs.getString("cabin_class"),
                    rs.getString("booking_status"),
                    rs.getDate("booking_date").toString()
                );
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading ticket: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printTrainTicket(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to print");
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT tb.booking_id, tb.user_name, " +
                          "t.train_number, t.train_name, t.source_station, t.destination_station, " +
                          "ts.journey_date, ts.departure_time, ts.arrival_time, " +
                          "tp.passenger_name, tp.age, tp.gender, " +
                          "tse.seat_number, c.coach_type, tb.booking_status, tb.booking_date " +
                          "FROM train_booking tb " +
                          "JOIN train_schedule ts ON tb.schedule_id = ts.schedule_id " +
                          "JOIN train t ON ts.train_id = t.train_id " +
                          "JOIN train_passenger tp ON tb.booking_id = tp.booking_id " +
                          "JOIN train_seat tse ON tp.seat_id = tse.seat_id " +
                          "JOIN coach c ON tse.coach_id = c.coach_id " +
                          "WHERE tb.booking_id = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            
            StringBuilder passengers = new StringBuilder();
            String commonInfo = null;
            while (rs.next()) {
                if (commonInfo == null) {
                    commonInfo = rs.getInt("booking_id") + "|" +
                               rs.getString("user_name") + "|" +
                               rs.getString("train_number") + "|" +
                               rs.getString("train_name") + "|" +
                               rs.getString("source_station") + "|" +
                               rs.getString("destination_station") + "|" +
                               rs.getDate("journey_date").toString() + "|" +
                               rs.getString("departure_time") + "|" +
                               rs.getString("arrival_time") + "|" +
                               rs.getString("booking_status") + "|" +
                               rs.getDate("booking_date").toString();
                }
                if (passengers.length() > 0) passengers.append("\n");
                passengers.append(rs.getString("passenger_name")).append(" | ")
                         .append("Age: ").append(rs.getInt("age")).append(" | ")
                         .append(rs.getString("gender")).append(" | ")
                         .append("Seat: ").append(rs.getString("seat_number")).append(" | ")
                         .append("Coach: ").append(rs.getString("coach_type"));
            }
            
            if (commonInfo != null) {
                String[] parts = commonInfo.split("\\|");
                showTrainTicketDialog(
                    Integer.parseInt(parts[0]), parts[1], parts[2], parts[3],
                    parts[4], parts[5], parts[6], parts[7], parts[8],
                    passengers.toString(), parts[9], parts[10]
                );
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading ticket: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printBusTicket(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to print");
            return;
        }

        int scheduleId = (int) model.getValueAt(selectedRow, 0);
        int seatNo = (int) model.getValueAt(selectedRow, 6);
        
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT bsb.schedule_id, bsb.user_name, bsb.seat_no, bsb.booking_date, " +
                          "b.bus_number, b.bus_type, b.from_address, b.to_address, " +
                          "bs.journey_date, bs.departure_time, bs.arrival_time, " +
                          "bp.name, bp.age, bp.gender " +
                          "FROM bus_seat_booking bsb " +
                          "JOIN bus_schedule bs ON bsb.schedule_id = bs.schedule_id " +
                          "JOIN buses b ON bs.bus_id = b.bus_id " +
                          "JOIN bus_passenger bp ON bsb.passenger_id = bp.passenger_id " +
                          "WHERE bsb.schedule_id = ? AND bsb.seat_no = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setInt(1, scheduleId);
            pstmt.setInt(2, seatNo);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                showBusTicketDialog(
                    rs.getInt("schedule_id"),
                    rs.getString("user_name"),
                    rs.getString("bus_number"),
                    rs.getString("bus_type"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getDate("journey_date").toString(),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getInt("seat_no"),
                    rs.getDate("booking_date").toString()
                );
            }
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading ticket: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAirlineTicketDialog(int bookingId, String username, String flightNumber, 
                                        String airlineName, String source, String destination,
                                        String date, String departure, String arrival,
                                        String passengerName, int age, String gender,
                                        String seatNumber, String cabinClass, String status, String bookingDate) {
        JDialog dialog = new JDialog(this, "Flight Ticket - Booking #" + bookingId, true);
        dialog.setSize(500, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("✈ FLIGHT TICKET", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(createTicketRow("Booking ID:", "#" + bookingId));
        contentPanel.add(createTicketRow("Username:", username));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Airline:", airlineName));
        contentPanel.add(createTicketRow("Flight Number:", flightNumber));
        contentPanel.add(createTicketRow("From:", source));
        contentPanel.add(createTicketRow("To:", destination));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Journey Date:", date));
        contentPanel.add(createTicketRow("Departure:", departure));
        contentPanel.add(createTicketRow("Arrival:", arrival));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Passenger:", passengerName));
        contentPanel.add(createTicketRow("Age/Gender:", age + " / " + gender));
        contentPanel.add(createTicketRow("Seat Number:", seatNumber));
        contentPanel.add(createTicketRow("Class:", cabinClass));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Status:", status));
        contentPanel.add(createTicketRow("Booked On:", bookingDate));

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton downloadBtn = createButton("Download Ticket", SUCCESS);
        downloadBtn.addActionListener(e -> downloadAirlineTicket(bookingId, username, flightNumber, airlineName, source, destination, date, departure, arrival, passengerName, age, gender, seatNumber, cabinClass, status, bookingDate));
        JButton closeBtn = createButton("Close", new Color(100, 100, 100));
        closeBtn.addActionListener(e -> dialog.dispose());
        footerPanel.add(downloadBtn);
        footerPanel.add(closeBtn);
        dialog.add(footerPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void showTrainTicketDialog(int bookingId, String username, String trainNumber, String trainName,
                                      String source, String destination, String date, String departure,
                                      String arrival, String passengers, String status, String bookingDate) {
        JDialog dialog = new JDialog(this, "Train Ticket - Booking #" + bookingId, true);
        dialog.setSize(500, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("🚂 TRAIN TICKET", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(createTicketRow("Booking ID:", "#" + bookingId));
        contentPanel.add(createTicketRow("Username:", username));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Train:", trainNumber + " - " + trainName));
        contentPanel.add(createTicketRow("From:", source));
        contentPanel.add(createTicketRow("To:", destination));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Journey Date:", date));
        contentPanel.add(createTicketRow("Departure:", departure));
        contentPanel.add(createTicketRow("Arrival:", arrival));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        JLabel passLabel = new JLabel("Passengers:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(passLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        
        JTextArea passArea = new JTextArea(passengers);
        passArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        passArea.setEditable(false);
        passArea.setBackground(new Color(245, 245, 245));
        passArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        passArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(passArea);
        
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Status:", status));
        contentPanel.add(createTicketRow("Booked On:", bookingDate));

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton downloadBtn = createButton("Download Ticket", SUCCESS);
        downloadBtn.addActionListener(e -> downloadTrainTicket(bookingId, username, trainNumber, trainName, source, destination, date, departure, arrival, passengers, status, bookingDate));
        JButton closeBtn = createButton("Close", new Color(100, 100, 100));
        closeBtn.addActionListener(e -> dialog.dispose());
        footerPanel.add(downloadBtn);
        footerPanel.add(closeBtn);
        dialog.add(footerPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void showBusTicketDialog(int scheduleId, String username, String busNumber, String busType,
                                    String from, String to, String date, String departure, String arrival,
                                    String passengerName, int age, String gender, int seatNo, String bookingDate) {
        JDialog dialog = new JDialog(this, "Bus Ticket - Schedule #" + scheduleId, true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("🚌 BUS TICKET", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(createTicketRow("Schedule ID:", "#" + scheduleId));
        contentPanel.add(createTicketRow("Username:", username));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Bus Number:", busNumber));
        contentPanel.add(createTicketRow("Bus Type:", busType));
        contentPanel.add(createTicketRow("From:", from));
        contentPanel.add(createTicketRow("To:", to));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Journey Date:", date));
        contentPanel.add(createTicketRow("Departure:", departure));
        contentPanel.add(createTicketRow("Arrival:", arrival));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Passenger:", passengerName));
        contentPanel.add(createTicketRow("Age/Gender:", age + " / " + gender));
        contentPanel.add(createTicketRow("Seat Number:", String.valueOf(seatNo)));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(createSeparator());
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTicketRow("Booked On:", bookingDate));

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton downloadBtn = createButton("Download Ticket", SUCCESS);
        downloadBtn.addActionListener(e -> downloadBusTicket(scheduleId, username, busNumber, busType, from, to, date, departure, arrival, passengerName, age, gender, seatNo, bookingDate));
        JButton closeBtn = createButton("Close", new Color(100, 100, 100));
        closeBtn.addActionListener(e -> dialog.dispose());
        footerPanel.add(downloadBtn);
        footerPanel.add(closeBtn);
        dialog.add(footerPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void downloadAirlineTicket(int bookingId, String username, String flightNumber, String airlineName,
                                      String source, String destination, String date, String departure,
                                      String arrival, String passengerName, int age, String gender,
                                      String seatNumber, String cabinClass, String status, String bookingDate) {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Flight Ticket");
            fileChooser.setSelectedFile(new File("FlightTicket_" + bookingId + "_" + username + ".pdf"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().endsWith(".pdf")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
                }
                
                PDDocument document = new PDDocument();
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                
                PDPageContentStream contentStream = new PDPageContentStream(document, page);
                PDFont fontBold = PDType1Font.HELVETICA_BOLD;
                PDFont fontRegular = PDType1Font.HELVETICA;
                
                float margin = 50;
                float yPosition = page.getMediaBox().getHeight() - margin;
                float leading = 20f;
                
                // Title
                contentStream.setFont(fontBold, 18);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("FLIGHT TICKET");
                contentStream.endText();
                yPosition -= leading * 2;
                
                // Booking Info
                contentStream.setFont(fontRegular, 12);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Booking ID:", "#" + bookingId, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Username:", username, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Flight Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Flight Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Airline:", airlineName, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Flight Number:", flightNumber, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "From:", source, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "To:", destination, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Journey Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Journey Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Journey Date:", date, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Departure Time:", departure, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Arrival Time:", arrival, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Passenger Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Passenger Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Passenger Name:", passengerName, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Age / Gender:", age + " / " + gender, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Seat Number:", seatNumber, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Class:", cabinClass, margin, yPosition, leading);
                yPosition -= leading;
                
                // Booking Status
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Status:", status, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Booked On:", bookingDate, margin, yPosition, leading);
                yPosition -= leading * 2;
                
                // Footer
                contentStream.setFont(fontRegular, 10);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Thank you for choosing our airline service!");
                contentStream.endText();
                
                contentStream.close();
                document.save(fileToSave);
                document.close();
                
                JOptionPane.showMessageDialog(this, 
                    "Ticket downloaded successfully!\nSaved to: " + fileToSave.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error downloading ticket: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void downloadTrainTicket(int bookingId, String username, String trainNumber, String trainName,
                                    String source, String destination, String date, String departure,
                                    String arrival, String passengers, String status, String bookingDate) {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Train Ticket");
            fileChooser.setSelectedFile(new File("TrainTicket_" + bookingId + "_" + username + ".pdf"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().endsWith(".pdf")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
                }
                
                PDDocument document = new PDDocument();
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                
                PDPageContentStream contentStream = new PDPageContentStream(document, page);
                PDFont fontBold = PDType1Font.HELVETICA_BOLD;
                PDFont fontRegular = PDType1Font.HELVETICA;
                
                float margin = 50;
                float yPosition = page.getMediaBox().getHeight() - margin;
                float leading = 20f;
                
                // Title
                contentStream.setFont(fontBold, 18);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("TRAIN TICKET");
                contentStream.endText();
                yPosition -= leading * 2;
                
                // Booking Info
                contentStream.setFont(fontRegular, 12);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Booking ID:", "#" + bookingId, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Username:", username, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Train Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Train Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Train:", trainNumber + " - " + trainName, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "From:", source, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "To:", destination, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Journey Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Journey Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Journey Date:", date, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Departure Time:", departure, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Arrival Time:", arrival, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Passengers
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Passengers");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                contentStream.setFont(fontRegular, 10);
                String[] passengerLines = passengers.split("\n");
                for (String passengerLine : passengerLines) {
                    if (!passengerLine.trim().isEmpty()) {
                        contentStream.beginText();
                        contentStream.newLineAtOffset(margin + 10, yPosition);
                        contentStream.showText(passengerLine.trim());
                        contentStream.endText();
                        yPosition -= leading * 0.8f;
                    }
                }
                yPosition -= leading * 0.5f;
                
                // Booking Status
                contentStream.setFont(fontRegular, 12);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Status:", status, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Booked On:", bookingDate, margin, yPosition, leading);
                yPosition -= leading * 2;
                
                // Footer
                contentStream.setFont(fontRegular, 10);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Thank you for choosing train service!");
                contentStream.endText();
                
                contentStream.close();
                document.save(fileToSave);
                document.close();
                
                JOptionPane.showMessageDialog(this, 
                    "Ticket downloaded successfully!\nSaved to: " + fileToSave.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error downloading ticket: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void downloadBusTicket(int scheduleId, String username, String busNumber, String busType,
                                  String from, String to, String date, String departure, String arrival,
                                  String passengerName, int age, String gender, int seatNo, String bookingDate) {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Bus Ticket");
            fileChooser.setSelectedFile(new File("BusTicket_" + scheduleId + "_" + username + "_Seat" + seatNo + ".pdf"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().endsWith(".pdf")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
                }
                
                PDDocument document = new PDDocument();
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                
                PDPageContentStream contentStream = new PDPageContentStream(document, page);
                PDFont fontBold = PDType1Font.HELVETICA_BOLD;
                PDFont fontRegular = PDType1Font.HELVETICA;
                
                float margin = 50;
                float yPosition = page.getMediaBox().getHeight() - margin;
                float leading = 20f;
                
                // Title
                contentStream.setFont(fontBold, 18);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("BUS TICKET");
                contentStream.endText();
                yPosition -= leading * 2;
                
                // Booking Info
                contentStream.setFont(fontRegular, 12);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Schedule ID:", "#" + scheduleId, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Username:", username, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Bus Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Bus Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Bus Number:", busNumber, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Bus Type:", busType, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "From:", from, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "To:", to, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Journey Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Journey Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Journey Date:", date, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Departure Time:", departure, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Arrival Time:", arrival, margin, yPosition, leading);
                yPosition -= leading;
                
                // Section: Passenger Details
                contentStream.setFont(fontBold, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Passenger Details");
                contentStream.endText();
                yPosition -= leading;
                drawLine(contentStream, margin, yPosition, page.getMediaBox().getWidth() - margin, yPosition);
                yPosition -= leading;
                
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Passenger Name:", passengerName, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Age / Gender:", age + " / " + gender, margin, yPosition, leading);
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Seat Number:", String.valueOf(seatNo), margin, yPosition, leading);
                yPosition -= leading;
                
                // Booking Status
                yPosition = addPDFLine(contentStream, fontBold, fontRegular, "Booked On:", bookingDate, margin, yPosition, leading);
                yPosition -= leading * 2;
                
                // Footer
                contentStream.setFont(fontRegular, 10);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Thank you for choosing bus service!");
                contentStream.endText();
                
                contentStream.close();
                document.save(fileToSave);
                document.close();
                
                JOptionPane.showMessageDialog(this, 
                    "Ticket downloaded successfully!\nSaved to: " + fileToSave.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error downloading ticket: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method for adding lines to PDF
    private float addPDFLine(PDPageContentStream contentStream, PDFont fontBold, PDFont fontRegular,
                            String label, String value, float margin, float yPosition, float leading) throws IOException {
        contentStream.setFont(fontBold, 12);
        contentStream.beginText();
        contentStream.newLineAtOffset(margin, yPosition);
        contentStream.showText(label);
        contentStream.endText();
        
        contentStream.setFont(fontRegular, 12);
        contentStream.beginText();
        contentStream.newLineAtOffset(margin + 150, yPosition);
        contentStream.showText(value);
        contentStream.endText();
        
        return yPosition - leading;
    }

    // Helper method for drawing lines in PDF
    private void drawLine(PDPageContentStream contentStream, float x1, float y, float x2, float y2) throws IOException {
        contentStream.setLineWidth(0.5f);
        contentStream.moveTo(x1, y);
        contentStream.lineTo(x2, y2);
        contentStream.stroke();
    }

    private JPanel createTicketRow(String label, String value) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLabel.setPreferredSize(new Dimension(140, 25));
        panel.add(lblLabel);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lblValue);

        return panel;
    }

    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(200, 200, 200));
        return sep;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 40));
        return btn;
    }
}
