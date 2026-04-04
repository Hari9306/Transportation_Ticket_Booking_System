package dao.train;

import db.DBConnection;
import java.sql.*;
import java.util.List;

public class TrainBookingDAO {

    /**
     * Create a booking and add passengers
     * @return booking_id if successful, -1 if failed
     */
    public static int createBooking(String username, int scheduleId, List<PassengerInfo> passengers) {
        
        Connection con = null;
        int bookingId = -1;
        
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            
            // 1. Get next booking_id
            String getIdQuery = "SELECT NVL(MAX(booking_id), 0) + 1 FROM train_booking";
            PreparedStatement psId = con.prepareStatement(getIdQuery);
            ResultSet rs = psId.executeQuery();
            if (rs.next()) {
                bookingId = rs.getInt(1);
            }
            rs.close();
            psId.close();
            
            // 2. Get coach type and price from first passenger's seat
            String coachTypeQuery = "SELECT c.coach_type FROM train_seat ts " +
                                   "JOIN coach c ON ts.coach_id = c.coach_id " +
                                   "WHERE ts.seat_id = ?";
            PreparedStatement psCoach = con.prepareStatement(coachTypeQuery);
            psCoach.setInt(1, passengers.get(0).seatId);
            ResultSet rsCoach = psCoach.executeQuery();
            String coachType = "SL";
            if (rsCoach.next()) {
                coachType = rsCoach.getString(1);
            }
            rsCoach.close();
            psCoach.close();
            
            // 3. Get ticket price based on coach type
            String priceColumn = coachType.equals("AC") ? "ac_price" :
                                coachType.equals("GN") ? "gn_price" : "sl_price";
            String priceQuery = "SELECT " + priceColumn + " FROM train_schedule WHERE schedule_id = ?";
            PreparedStatement psPrice = con.prepareStatement(priceQuery);
            psPrice.setInt(1, scheduleId);
            ResultSet rsPrice = psPrice.executeQuery();
            double pricePerSeat = 800.00; // default
            if (rsPrice.next()) {
                pricePerSeat = rsPrice.getDouble(1);
            }
            rsPrice.close();
            psPrice.close();
            
            // Calculate total price
            double totalPrice = pricePerSeat * passengers.size();
            
            // 4. Insert booking with ticket price
            String bookingQuery = "INSERT INTO train_booking (booking_id, user_name, schedule_id, booking_date, booking_status, ticket_price) " +
                                 "VALUES (?, ?, ?, SYSDATE, 'CONFIRMED', ?)";
            PreparedStatement psBooking = con.prepareStatement(bookingQuery);
            psBooking.setInt(1, bookingId);
            psBooking.setString(2, username);
            psBooking.setInt(3, scheduleId);
            psBooking.setDouble(4, totalPrice);
            psBooking.executeUpdate();
            psBooking.close();
            
            // 5. Get next passenger_id
            String getPassIdQuery = "SELECT NVL(MAX(passenger_id), 0) + 1 FROM train_passenger";
            PreparedStatement psPassId = con.prepareStatement(getPassIdQuery);
            ResultSet rsPass = psPassId.executeQuery();
            int passengerId = 1;
            if (rsPass.next()) {
                passengerId = rsPass.getInt(1);
            }
            rsPass.close();
            psPassId.close();
            
            // 6. Insert passengers and update seat status
            String passengerQuery = "INSERT INTO train_passenger (passenger_id, booking_id, seat_id, passenger_name, age, gender) " +
                                   "VALUES (?, ?, ?, ?, ?, ?)";
            String updateSeatQuery = "UPDATE train_seat SET seat_status = 'BOOKED' WHERE seat_id = ?";
            
            PreparedStatement psPassenger = con.prepareStatement(passengerQuery);
            PreparedStatement psSeat = con.prepareStatement(updateSeatQuery);
            
            for (PassengerInfo passenger : passengers) {
                // Insert passenger
                psPassenger.setInt(1, passengerId);
                psPassenger.setInt(2, bookingId);
                psPassenger.setInt(3, passenger.seatId);
                psPassenger.setString(4, passenger.name);
                psPassenger.setInt(5, passenger.age);
                psPassenger.setString(6, passenger.gender);
                psPassenger.executeUpdate();
                
                // Update seat status
                psSeat.setInt(1, passenger.seatId);
                psSeat.executeUpdate();
                
                passengerId++;
            }
            
            psPassenger.close();
            psSeat.close();
            
            con.commit();
            return bookingId;
            
        } catch (Exception e) {
            e.printStackTrace();
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return -1;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    /**
     * Get seat_id from coach_id and seat_number
     */
    public static int getSeatId(int coachId, String seatNumber) {
        String query = "SELECT seat_id FROM train_seat WHERE coach_id = ? AND seat_number = ?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            
            ps.setInt(1, coachId);
            ps.setString(2, seatNumber);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("seat_id");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Get schedule_id from coach_id
     */
    public static int getScheduleIdFromCoach(int coachId) {
        String query = "SELECT schedule_id FROM coach WHERE coach_id = ?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            
            ps.setInt(1, coachId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("schedule_id");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Inner class to hold passenger information
     */
    public static class PassengerInfo {
        public int seatId;
        public String name;
        public int age;
        public String gender;
        
        public PassengerInfo(int seatId, String name, int age, String gender) {
            this.seatId = seatId;
            this.name = name;
            this.age = age;
            this.gender = gender;
        }
    }
}
