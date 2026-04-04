package dao.bus;

import db.DBConnection;
import java.sql.*;

public class BusPassengerDAO {

    /**
     * Get next available passenger ID
     */
    public int getNextPassengerId() {
        String sql = "SELECT NVL(MAX(passenger_id), 0) + 1 FROM bus_passenger";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }

    /**
     * Insert a new passenger
     * Returns true if successful
     */
    public boolean insertPassenger(int passengerId, String name, int age, String gender) {
        String sql = "INSERT INTO bus_passenger (passenger_id, name, age, gender) " +
                     "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, passengerId);
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, gender);
            
            int rows = ps.executeUpdate();
            return rows > 0;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get passenger details by ID
     */
    public String[] getPassengerById(int passengerId) {
        String sql = "SELECT passenger_id, name, age, gender " +
                     "FROM bus_passenger WHERE passenger_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return new String[]{
                    rs.getString("passenger_id"),
                    rs.getString("name"),
                    rs.getString("age"),
                    rs.getString("gender")
                };
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
