package dao.airline;

import db.DBConnection;
import java.sql.*;

public class BookingDAO {

    public boolean bookTicket(String username,String scheduleId,
                              String name,String age,String gender,
                              String proofT,String proofNo,String seat){

        Connection con = null;
        try{
            con = DBConnection.getConnection();
            Statement st = con.createStatement();

            System.out.println("=== Starting Airline Booking ===");
            System.out.println("Username: " + username + ", Schedule: " + scheduleId + ", Seat: " + seat);

            // ---------- GET USER ID ----------
            ResultSet rs = st.executeQuery(
                "SELECT user_id FROM users WHERE username='" + username + "'");

            if (!rs.next()) {
                System.err.println("ERROR: User not found: " + username);
                return false;
            }
            int userId = rs.getInt(1);
            System.out.println("User ID: " + userId);

            // ---------- DETERMINE CLASS FROM SEAT ----------
            // First Class: A1-B3 (rows A-B)
            // Business Class: C1-E6 (rows C-E)
            // Economy Class: F1-K6 (rows F-K)
            char seatRow = seat.charAt(0);
            String seatClass;
            String priceColumn;
            
            if (seatRow >= 'A' && seatRow <= 'B') {
                seatClass = "First Class";
                priceColumn = "first_class_price";
            } else if (seatRow >= 'C' && seatRow <= 'E') {
                seatClass = "Business Class";
                priceColumn = "business_class_price";
            } else {
                seatClass = "Economy Class";
                priceColumn = "economy_class_price";
            }
            System.out.println("Seat Class: " + seatClass + " (based on seat " + seat + ")");

            // ---------- GET TICKET PRICE ----------
            ResultSet rsPrice = st.executeQuery(
                "SELECT NVL(" + priceColumn + ", 5000.00) FROM flight_schedule WHERE schedule_id=" + scheduleId);
            
            if (!rsPrice.next()) {
                System.err.println("ERROR: Schedule not found: " + scheduleId);
                return false;
            }
            double ticketPrice = rsPrice.getDouble(1);
            System.out.println("Ticket Price: ₹" + ticketPrice + " (for " + seatClass + ")");

            // ---------- CREATE BOOKING ----------
            int bookingId = (int)(Math.random() * 100000);
            System.out.println("Creating booking ID: " + bookingId);

            int rows = st.executeUpdate(
                "INSERT INTO airline_booking VALUES(" + bookingId + "," + userId + "," + 
                scheduleId + ",SYSDATE,'BOOKED'," + ticketPrice + ")");
            System.out.println("Booking created: " + rows + " row(s) affected");

            // ---------- GET SEAT ID ----------
            // First get aircraft_id from schedule, then match seat_number
            ResultSet rsAircraft = st.executeQuery(
                "SELECT aircraft_id FROM aircraft WHERE schedule_id=" + scheduleId);
            
            if (!rsAircraft.next()) {
                System.err.println("ERROR: No aircraft found for schedule: " + scheduleId);
                return false;
            }
            int aircraftId = rsAircraft.getInt(1);
            System.out.println("Aircraft ID: " + aircraftId);
            
            ResultSet rsSeat = st.executeQuery(
                "SELECT seat_id FROM airline_seat WHERE aircraft_id=" + aircraftId + 
                " AND seat_number='" + seat + "'");

            if (!rsSeat.next()) {
                System.err.println("ERROR: Seat not found: " + seat + " in aircraft: " + aircraftId);
                return false;
            }
            int seatId = rsSeat.getInt(1);
            System.out.println("Seat ID: " + seatId);

            // ---------- INSERT PASSENGER ----------
            int passengerId = (int)(Math.random() * 100000);
            System.out.println("Creating passenger ID: " + passengerId);

            rows = st.executeUpdate(
                "INSERT INTO airline_passenger VALUES(" + passengerId + "," + bookingId + "," + 
                seatId + ",'" + name + "'," + age + ",'" + gender + "','" + proofT + "','" + 
                proofNo + "')");
            System.out.println("Passenger created: " + rows + " row(s) affected");

            // ---------- UPDATE SEAT STATUS ----------
            rows = st.executeUpdate(
                "UPDATE airline_seat SET seat_status='BOOKED' WHERE seat_id=" + seatId);
            System.out.println("Seat updated: " + rows + " row(s) affected");

            System.out.println("=== Booking Successful! ===");
            con.close();
            return true;
        }
        catch(Exception e){
            System.err.println("=== BOOKING ERROR ===");
            System.err.println("Error details: " + e.getMessage());
            e.printStackTrace();
        }
        finally {
            try {
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return false;
    }

    /**
     * Simplified booking method without proof details
     */
    public boolean bookSeat(String username, String scheduleId, String seat,
                            String name, String age, String gender) {
        return bookTicket(username, scheduleId, name, age, gender, "N/A", "N/A", seat);
    }
}