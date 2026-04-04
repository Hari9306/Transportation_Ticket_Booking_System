package dao.train;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoachDAO {

    public static List<String[]> getCoachesBySchedule(int scheduleId) {

        List<String[]> list = new ArrayList<>();

        String sql = "SELECT c.coach_id, c.coach_type, c.total_seats, " +
                     "(SELECT COUNT(*) FROM train_seat ts WHERE ts.coach_id = c.coach_id AND ts.seat_status = 'AVAILABLE') as available_seats " +
                     "FROM coach c WHERE c.schedule_id = ? AND c.coach_type != 'GN' ORDER BY c.coach_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("coach_id"),
                    rs.getString("coach_type"),
                    String.valueOf(rs.getInt("available_seats")),
                    rs.getString("total_seats")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
