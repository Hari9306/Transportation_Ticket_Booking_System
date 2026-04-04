package dao.airline;

import db.DBConnection;
import java.sql.*;
import java.util.*;

public class FlightDAO {

    // ---------- SEARCH FLIGHTS ----------
    public List<String[]> searchFlights(String src,String dest,String date){

        List<String[]> list = new ArrayList<>();

        try{
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            String sql =
            "SELECT f.flight_number,f.airline_name,fs.departure_time,"+
            "fs.arrival_time,fs.schedule_id,"+
            "fs.first_class_price,fs.business_class_price,fs.economy_class_price, "+
            "(60 - (SELECT COUNT(*) FROM airline_seat aseat "+
            "JOIN aircraft ac ON aseat.aircraft_id = ac.aircraft_id "+
            "WHERE ac.schedule_id = fs.schedule_id AND aseat.seat_status = 'BOOKED')) as seats_left "+
            "FROM flight f JOIN flight_schedule fs "+
            "ON f.flight_id=fs.flight_id "+
            "WHERE LOWER(f.source_airport)=LOWER('"+src+"') "+
            "AND LOWER(f.destination_airport)=LOWER('"+dest+"') "+
            "AND TRUNC(fs.journey_date)=TO_DATE('"+date+"','DD-MM-YYYY') "+
            "AND (TRUNC(fs.journey_date) > TRUNC(SYSDATE) OR "+
            "(TRUNC(fs.journey_date) = TRUNC(SYSDATE) AND TO_TIMESTAMP(fs.departure_time, 'HH24:MI') > SYSTIMESTAMP))";

            ResultSet rs = st.executeQuery(sql);

            while(rs.next()){
                String row[] = new String[9];
                row[0]=rs.getString(1);  // flight_number
                row[1]=rs.getString(2);  // airline_name
                row[2]=rs.getString(3);  // departure_time
                row[3]=rs.getString(4);  // arrival_time
                row[4]=rs.getString(9);  // seats_left (calculated)
                row[5]=rs.getString(5);  // schedule_id
                row[6]=rs.getString(6);  // first_class_price
                row[7]=rs.getString(7);  // business_class_price
                row[8]=rs.getString(8);  // economy_class_price
                list.add(row);
            }

            con.close();
        }
        catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }


    // ---------- LOAD AIRPORT LIST ----------
    public Set<String> getAirports(){

        Set<String> set=new TreeSet<>();

        try{
            Connection con=DBConnection.getConnection();
            Statement st=con.createStatement();

            ResultSet rs=st.executeQuery(
            "SELECT source_airport FROM flight UNION SELECT destination_airport FROM flight");

            while(rs.next())
                set.add(rs.getString(1));

            con.close();
        }
        catch(Exception e){ e.printStackTrace(); }

        return set;
    }
}