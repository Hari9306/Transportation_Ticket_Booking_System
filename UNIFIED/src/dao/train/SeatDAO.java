package dao.train;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {

    public static List<String[]> getSeatsByCoach(int coachId) {

        List<String[]> seats = new ArrayList<>();

        String sql =
    "SELECT seat_number, seat_status " +
    "FROM train_seat WHERE coach_id = ? " +
    "ORDER BY TO_NUMBER(seat_number)";
;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, coachId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                seats.add(new String[]{
                    rs.getString("seat_number"),
                    rs.getString("seat_status")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return seats;
    }
}
