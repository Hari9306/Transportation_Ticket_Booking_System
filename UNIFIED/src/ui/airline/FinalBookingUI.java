package ui.airline;

import dao.airline.BookingDAO;
import ui.PaymentSimulator;
import db.DBConnection;
import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class FinalBookingUI extends JFrame implements ActionListener{

    JButton confirmBtn;
    String u,s,n,a,g,pt,pn,seat;

    public FinalBookingUI(String u,String s,String n,String a,String g,String pt,String pn,String seat){

        this.u=u;
        this.s=s;
        this.n=n;
        this.a=a;
        this.g=g;
        this.pt=pt;
        this.pn=pn;
        this.seat=seat;

        setTitle("Confirm Booking");
        setSize(300,200);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel l=new JLabel("Confirm Ticket Booking?");
        l.setBounds(60,40,200,25);
        add(l);

        confirmBtn=new JButton("Confirm");
        confirmBtn.setBounds(90,100,120,30);
        add(confirmBtn);

        confirmBtn.addActionListener(this);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e){

        // Determine class from seat
        // First Class: A1-B3 (rows A-B)
        // Business Class: C1-E6 (rows C-E)
        // Economy Class: F1-K6 (rows F-K)
        char seatRow = seat.charAt(0);
        String priceColumn;
        String seatClass;
        
        if (seatRow >= 'A' && seatRow <= 'B') {
            priceColumn = "first_class_price";
            seatClass = "First Class";
        } else if (seatRow >= 'C' && seatRow <= 'E') {
            priceColumn = "business_class_price";
            seatClass = "Business Class";
        } else {
            priceColumn = "economy_class_price";
            seatClass = "Economy Class";
        }

        // Get ticket price from schedule based on class
        double ticketPrice = 5000.00; // default
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT NVL(" + priceColumn + ", 5000.00) FROM flight_schedule WHERE schedule_id=" + s);
            if (rs.next()) {
                ticketPrice = rs.getDouble(1);
            }
            rs.close();
            st.close();
            con.close();
        } catch (Exception ex) {
            System.err.println("Error fetching price: " + ex.getMessage());
            ex.printStackTrace();
            // Continue with default price
        }

        System.out.println("Processing payment for ₹" + ticketPrice + " (" + seatClass + ", Seat: " + seat + ")");

        // Show payment dialog
        boolean paymentSuccess = false;
        try {
            paymentSuccess = PaymentSimulator.showPaymentDialog(
                this, ticketPrice, "Airline Ticket Payment");
        } catch (Exception ex) {
            System.err.println("Payment dialog error: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error showing payment dialog: " + ex.getMessage(), 
                "Payment Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!paymentSuccess) {
            JOptionPane.showMessageDialog(this, "Payment cancelled or failed!", 
                "Payment Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        System.out.println("Payment successful, creating booking...");

        // Payment successful, proceed with booking
        BookingDAO dao = new BookingDAO();
        boolean result = dao.bookTicket(u,s,n,a,g,pt,pn,seat);

        if(result){
            JOptionPane.showMessageDialog(this,"Ticket Booked Successfully!");

            // Close all existing frames before opening new welcome page
            closeAllFrames();
            
            new ui.UnifiedBookingSystem(u); // RETURN TO WELCOME PAGE
        }
        else{
            JOptionPane.showMessageDialog(this,"Booking Failed!");
        }
    }
    
    /**
     * Close all open JFrame windows (except dialogs)
     */
    private void closeAllFrames() {
        java.awt.Frame[] frames = java.awt.Frame.getFrames();
        for (java.awt.Frame frame : frames) {
            if (frame instanceof JFrame && frame.isDisplayable()) {
                frame.dispose();
            }
        }
    }
}