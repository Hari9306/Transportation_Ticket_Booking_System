package ui.airline;

import dao.airline.FlightDAO;
import ui.common.DatePickerButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Font;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.*;

public class SearchFlightsUI extends JFrame implements ActionListener{

    JComboBox<String> srcBox,destBox;
    DatePickerButton datePicker;
    JButton searchBtn;
    JTable table;
    DefaultTableModel model;
    String username;

    public SearchFlightsUI(String user){

        username=user;

        setTitle("Search Flights");
        setSize(820,480);
        setLayout(null);
        setLocationRelativeTo(null);

        // Back Button - Top Left
        JButton backBtn=new JButton("← Back");
        backBtn.setBounds(10,10,100,30);
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backBtn.addActionListener(e -> {
            new ui.UnifiedBookingSystem(username);
            dispose();
        });
        add(backBtn);

        JLabel l1=new JLabel("Source");
        l1.setBounds(30,55,80,25);
        add(l1);

        srcBox=new JComboBox<>();
        srcBox.setBounds(120,55,150,25);
        add(srcBox);

        JLabel l2=new JLabel("Destination");
        l2.setBounds(300,55,100,25);
        add(l2);

        destBox=new JComboBox<>();
        destBox.setBounds(400,55,150,25);
        add(destBox);

        JLabel l3=new JLabel("Journey Date");
        l3.setBounds(580,55,100,25);
        add(l3);

        datePicker=new DatePickerButton();
        datePicker.setBounds(680,55,130,30);
        datePicker.setButtonSize(130, 30);
        add(datePicker);

        searchBtn=new JButton("Search");
        searchBtn.setBounds(350,95,120,30);
        add(searchBtn);

        searchBtn.addActionListener(this);

        model=new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{
                "Flight No","Airline","Depart","Arrival","Seats Left","First Class","Business","Economy","ScheduleID"
        });

        table=new JTable(model);
        
        // Hide the ScheduleID column (last column)
        table.getColumnModel().getColumn(8).setMinWidth(0);
        table.getColumnModel().getColumn(8).setMaxWidth(0);
        table.getColumnModel().getColumn(8).setWidth(0);
        
        JScrollPane sp=new JScrollPane(table);
        sp.setBounds(30,145,760,270);
        add(sp);

        FlightDAO dao=new FlightDAO();
        Set<String> airports=dao.getAirports();

        for(String a:airports){
            srcBox.addItem(a);
            destBox.addItem(a);
        }

        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){

                int row=table.getSelectedRow();
                if(row==-1) return;

                String scheduleId=table.getValueAt(row,8).toString();

                new SeatSelectionUI(username,scheduleId);
                dispose(); // CLOSE SEARCH
            }
        });

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e){

        model.setRowCount(0);

        String src=srcBox.getSelectedItem().toString();
        String dest=destBox.getSelectedItem().toString();
        String dateText=datePicker.getDateString();

        if(src.equals(dest)){
            JOptionPane.showMessageDialog(this,"Source and Destination cannot be same");
            return;
        }

        FlightDAO dao=new FlightDAO();
        List<String[]> list=dao.searchFlights(src,dest,dateText);

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        
        for(String row[]:list) {
            // Format prices with currency symbol
            String[] displayRow = new String[9];
            displayRow[0] = row[0];  // Flight No
            displayRow[1] = row[1];  // Airline
            displayRow[2] = row[2];  // Depart
            displayRow[3] = row[3];  // Arrival
            displayRow[4] = row[4];  // Seats
            displayRow[5] = currencyFormat.format(Double.parseDouble(row[6]));  // First Class
            displayRow[6] = currencyFormat.format(Double.parseDouble(row[7]));  // Business
            displayRow[7] = currencyFormat.format(Double.parseDouble(row[8]));  // Economy
            displayRow[8] = row[5];  // ScheduleID (hidden)
            model.addRow(displayRow);
        }

        if(list.isEmpty())
            JOptionPane.showMessageDialog(this,"No Flights Found");
    }
}