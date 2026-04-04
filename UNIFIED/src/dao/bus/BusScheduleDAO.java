package dao.bus;

import db.DBConnection;
import java.sql.*;
import java.util.*;

public class BusScheduleDAO {

    /**
     * Get all unique source addresses from buses
     */
    public Set<String> getSourceAddresses() {
        Set<String> addresses = new LinkedHashSet<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(
                "SELECT DISTINCT from_address FROM buses ORDER BY from_address");
            
            while (rs.next()) {
                addresses.add(rs.getString("from_address"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return addresses;
    }

    /**
     * Get all unique destination addresses from buses
     */
    public Set<String> getDestinationAddresses() {
        Set<String> addresses = new LinkedHashSet<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(
                "SELECT DISTINCT to_address FROM buses ORDER BY to_address");
            
            while (rs.next()) {
                addresses.add(rs.getString("to_address"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return addresses;
    }

    /**
     * Search bus schedules by route
     * Returns: schedule_id, bus_id, from_address, to_address, journey_date
     */
    public List<String[]> searchBusByRoute(String fromAddress, String toAddress) {
        List<String[]> schedules = new ArrayList<>();
        
        String sql = "SELECT bs.schedule_id, bs.bus_id, b.from_address, b.to_address, " +
                     "TO_CHAR(bs.journey_date, 'YYYY-MM-DD') as journey_date " +
                     "FROM bus_schedule bs " +
                     "JOIN buses b ON bs.bus_id = b.bus_id " +
                     "WHERE UPPER(b.from_address) = UPPER(?) AND UPPER(b.to_address) = UPPER(?) " +
                     "AND (TRUNC(bs.journey_date) > TRUNC(SYSDATE) OR " +
                     "(TRUNC(bs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(bs.departure_time, 'HH24:MI') > SYSTIMESTAMP))";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, fromAddress);
            ps.setString(2, toAddress);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                schedules.add(new String[]{
                    rs.getString("schedule_id"),
                    rs.getString("bus_id"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getString("journey_date")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return schedules;
    }

    /**
     * Get schedule details by schedule ID
     */
    public String[] getScheduleById(int scheduleId) {
        String sql = "SELECT bs.schedule_id, bs.bus_id, b.from_address, b.to_address, " +
                     "TO_CHAR(bs.journey_date, 'YYYY-MM-DD') as journey_date, " +
                     "bs.departure_time, bs.arrival_time " +
                     "FROM bus_schedule bs " +
                     "JOIN buses b ON bs.bus_id = b.bus_id " +
                     "WHERE bs.schedule_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return new String[]{
                    rs.getString("schedule_id"),
                    rs.getString("bus_id"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getString("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time")
                };
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Search bus schedules by route and date
     * Returns: schedule_id, bus_id, from_address, to_address, journey_date, departure_time, arrival_time, base_price
     * @param dateStr date in format dd-MM-yyyy
     */
    public List<String[]> searchBusByRouteAndDate(String fromAddress, String toAddress, String dateStr) {
        List<String[]> schedules = new ArrayList<>();
        
        String sql = "SELECT bs.schedule_id, bs.bus_id, b.from_address, b.to_address, " +
                     "TO_CHAR(bs.journey_date, 'YYYY-MM-DD') as journey_date, " +
                     "bs.departure_time, bs.arrival_time, bs.base_price " +
                     "FROM bus_schedule bs " +
                     "JOIN buses b ON bs.bus_id = b.bus_id " +
                     "WHERE UPPER(b.from_address) = UPPER(?) " +
                     "AND UPPER(b.to_address) = UPPER(?) " +
                     "AND TO_CHAR(bs.journey_date, 'DD-MM-YYYY') = ? " +
                     "AND (TRUNC(bs.journey_date) > TRUNC(SYSDATE) OR " +
                     "(TRUNC(bs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(bs.departure_time, 'HH24:MI') > SYSTIMESTAMP))";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, fromAddress);
            ps.setString(2, toAddress);
            ps.setString(3, dateStr);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                schedules.add(new String[]{
                    rs.getString("schedule_id"),
                    rs.getString("bus_id"),
                    rs.getString("from_address"),
                    rs.getString("to_address"),
                    rs.getString("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    String.valueOf(rs.getDouble("base_price"))
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return schedules;
    }
}
