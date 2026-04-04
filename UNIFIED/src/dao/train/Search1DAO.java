package dao.train;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import db.DBConnection;

public class Search1DAO {

    /**
     * Get all unique stations from the train table
     * Returns all source and destination stations combined
     */
    public static Set<String> getStations() {
        Set<String> stations = new LinkedHashSet<>();
        
        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            
            // Get all unique stations from both source and destination
            String sql = "SELECT source_station FROM train " +
                        "UNION " +
                        "SELECT destination_station FROM train " +
                        "ORDER BY 1";
            
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                stations.add(rs.getString(1));
            }
            
            rs.close();
            stmt.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return stations;
    }

    // Fetch schedules based on source, destination, and date
    public static List<String[]> search(String source, String destination, String journeyDate) {
        List<String[]> results = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection(); // your DB connection class

            String sql = "SELECT ts.schedule_id, t.train_name, t.source_station, t.destination_station, " +
                         "TO_CHAR(ts.journey_date, 'YYYY-MM-DD') as journey_date, " +
                         "ts.departure_time, ts.arrival_time, ts.available_seats, " +
                         "ts.ac_seats, ts.sl_seats, ts.gn_seats, " +
                         "ts.ac_price, ts.sl_price, ts.gn_price " +
                         "FROM train_schedule ts " +
                         "JOIN train t ON ts.train_id = t.train_id " +
                         "WHERE t.source_station = ? AND t.destination_station = ? " +
                         "AND TO_CHAR(ts.journey_date, 'DD-MM-YYYY') = ? " +
                         "AND (TRUNC(ts.journey_date) > TRUNC(SYSDATE) OR " +
                         "(TRUNC(ts.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(ts.departure_time, 'HH24:MI') > SYSTIMESTAMP))";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, source);
            ps.setString(2, destination);
            ps.setString(3, journeyDate);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] row = new String[] {
                    String.valueOf(rs.getInt("schedule_id")),
                    rs.getString("train_name"),
                    rs.getString("source_station"),
                    rs.getString("destination_station"),
                    rs.getString("journey_date"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    String.valueOf(rs.getInt("available_seats")),
                    String.valueOf(rs.getInt("ac_seats")),
                    String.valueOf(rs.getInt("sl_seats")),
                    String.valueOf(rs.getInt("gn_seats")),
                    String.valueOf(rs.getDouble("ac_price")),
                    String.valueOf(rs.getDouble("sl_price")),
                    String.valueOf(rs.getDouble("gn_price"))
                };
                results.add(row);
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return results;
    }
}
