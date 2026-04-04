package ui.airline;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PassengerUI extends JFrame implements ActionListener{

    JTextField nameField,ageField;
    JComboBox<String> genderBox,classBox;
    JButton nextBtn;

    String username,scheduleId;

    public PassengerUI(String u,String s){

        username=u;
        scheduleId=s;

        setTitle("Passenger Details");
        setSize(380,320);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Back Button - Top Left
        JButton backBtn=new JButton("← Back");
        backBtn.setBounds(10,10,100,30);
        backBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backBtn.addActionListener(e -> {
            new ui.airline.SearchFlightsUI(username);
            dispose();
        });
        add(backBtn);

        addLabel("Name",30,50);
        nameField=new JTextField();
        nameField.setBounds(150,50,170,25);
        add(nameField);

        addLabel("Age",30,90);
        ageField=new JTextField();
        ageField.setBounds(150,90,170,25);
        add(ageField);

        addLabel("Gender",30,130);
        genderBox=new JComboBox<>(new String[]{"Male","Female","Other"});
        genderBox.setBounds(150,130,170,25);
        add(genderBox);

        addLabel("Class",30,170);
        classBox=new JComboBox<>(new String[]{
                "First Class",
                "Business Class",
                "Economy Class"
        });
        classBox.setBounds(150,170,170,25);
        add(classBox);

        nextBtn=new JButton("Next → Select Seat");
        nextBtn.setBounds(100,230,170,35);
        add(nextBtn);

        nextBtn.addActionListener(this);

        setVisible(true);
    }

    void addLabel(String text,int x,int y){
        JLabel l=new JLabel(text);
        l.setBounds(x,y,120,25);
        add(l);
    }

    public void actionPerformed(ActionEvent e){

        String name=nameField.getText().trim();
        String age=ageField.getText().trim();

        if(name.isEmpty()||age.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please fill all fields");
            return;
        }

        if(!age.matches("\\d+")){
            JOptionPane.showMessageDialog(this,"Age must be a number");
            return;
        }

        // Now using simplified seat selection
        new SeatSelectionUI(username, scheduleId);

        dispose(); // CLOSE THIS PAGE
    }
}