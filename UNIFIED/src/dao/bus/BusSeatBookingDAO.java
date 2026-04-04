package dao.bus;

import db.DBConnection;
import java.sql.*;
import java.util.*;

public class BusSeatBookingDAO {

    /**
     * Get all booked seat numbers for a specific schedule
     */
    public Set<Integer> getBookedSeats(int scheduleId) {
        Set<Integer> bookedSeats = new HashSet<>();
        String sql = "SELECT seat_no FROM bus_seat_booking WHERE schedule_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                bookedSeats.add(rs.getInt("seat_no"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bookedSeats;
    }

    /**
     * Count total booked seats for a schedule
     */
    public int countBookedSeats(int scheduleId) {
        String sql = "SELECT COUNT(*) FROM bus_seat_booking WHERE schedule_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Check if a specific seat is already booked
     */
    public boolean isSeatBooked(int scheduleId, int seatNo) {
        String sql = "SELECT COUNT(*) FROM bus_seat_booking " +
                     "WHERE schedule_id = ? AND seat_no = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, scheduleId);
            ps.setInt(2, seatNo);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Book a seat - Transactional operation
     * Returns: true if successful, false if failed
     */
    public boolean bookSeat(int scheduleId, int seatNo, int passengerId, String username) {
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Double-booking check with row-level lock
            String checkSql = "SELECT COUNT(*) FROM bus_seat_booking " +
                            "WHERE schedule_id = ? AND seat_no = ? FOR UPDATE";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, scheduleId);
            checkPs.setInt(2, seatNo);
            ResultSet checkRs = checkPs.executeQuery();
            checkRs.next();
            
            if (checkRs.getInt(1) > 0) {
                conn.rollback();
                return false; // Seat already booked
            }

            // Get ticket price
            String priceQuery = "SELECT base_price FROM bus_schedule WHERE schedule_id = ?";
            PreparedStatement pricePs = conn.prepareStatement(priceQuery);
            pricePs.setInt(1, scheduleId);
            ResultSet priceRs = pricePs.executeQuery();
            double ticketPrice = 800.00; // default
            if (priceRs.next()) {
                ticketPrice = priceRs.getDouble(1);
            }
            priceRs.close();
            pricePs.close();

            // Insert seat booking
            String insertSql = "INSERT INTO bus_seat_booking " +
                             "(schedule_id, seat_no, passenger_id, user_name, ticket_price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertPs = conn.prepareStatement(insertSql);
            insertPs.setInt(1, scheduleId);
            insertPs.setInt(2, seatNo);
            insertPs.setInt(3, passengerId);
            insertPs.setString(4, username);
            insertPs.setDouble(5, ticketPrice);
            insertPs.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
            
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception ignored) {}
        }
    }

    /**
     * Complete booking with passenger creation and seat booking in one transaction
     */
    public boolean completeBooking(int scheduleId, int seatNo, 
                                   int passengerId, String name, int age, String gender, String username) {
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Check if seat is available
            String checkSql = "SELECT COUNT(*) FROM bus_seat_booking " +
                            "WHERE schedule_id = ? AND seat_no = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, scheduleId);
            checkPs.setInt(2, seatNo);
            ResultSet checkRs = checkPs.executeQuery();
            checkRs.next();
            
            if (checkRs.getInt(1) > 0) {
                conn.rollback();
                return false;
            }

            // Get ticket price
            String priceQuery = "SELECT base_price FROM bus_schedule WHERE schedule_id = ?";
            PreparedStatement pricePs = conn.prepareStatement(priceQuery);
            pricePs.setInt(1, scheduleId);
            ResultSet priceRs = pricePs.executeQuery();
            double ticketPrice = 800.00; // default
            if (priceRs.next()) {
                ticketPrice = priceRs.getDouble(1);
            }
            priceRs.close();
            pricePs.close();

            // Insert passenger
            String passengerSql = "INSERT INTO bus_passenger " +
                                "(passenger_id, name, age, gender) VALUES (?, ?, ?, ?)";
            PreparedStatement passengerPs = conn.prepareStatement(passengerSql);
            passengerPs.setInt(1, passengerId);
            passengerPs.setString(2, name);
            passengerPs.setInt(3, age);
            passengerPs.setString(4, gender);
            passengerPs.executeUpdate();

            // Insert seat booking
            String bookingSql = "INSERT INTO bus_seat_booking " +
                              "(schedule_id, seat_no, passenger_id, user_name, ticket_price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement bookingPs = conn.prepareStatement(bookingSql);
            bookingPs.setInt(1, scheduleId);
            bookingPs.setInt(2, seatNo);
            bookingPs.setInt(3, passengerId);
            bookingPs.setString(4, username);
            bookingPs.setDouble(5, ticketPrice);
            bookingPs.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
            
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception ignored) {}
        }
    }

    /**
     * Cancel a seat booking
     */
    public boolean cancelBooking(int scheduleId, int seatNo) {
        String sql = "DELETE FROM bus_seat_booking WHERE schedule_id = ? AND seat_no = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, scheduleId);
            ps.setInt(2, seatNo);
            
            int rows = ps.executeUpdate();
            return rows > 0;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
