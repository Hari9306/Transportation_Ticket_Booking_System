package ui.common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Date picker for admin scheduling with validation to prevent past dates.
 * Returns date in Oracle format (DD-MON-YYYY) for database insertion.
 */
public class AdminDatePickerButton extends JPanel {
    
    private Date selectedDate;
    private JButton dateButton;
    private SimpleDateFormat displayFormat = new SimpleDateFormat("dd-MMM-yyyy");
    private SimpleDateFormat oracleFormat = new SimpleDateFormat("dd-MMM-yyyy");
    
    private static final Color BUTTON_BG = new Color(33, 150, 243);
    private static final Color BUTTON_FG = Color.WHITE;
    
    public AdminDatePickerButton() {
        this(null);
    }
    
    public AdminDatePickerButton(Date initialDate) {
        setLayout(new BorderLayout());
        setOpaque(false);
        
        // Default to today if no date provided
        selectedDate = initialDate != null ? initialDate : new Date();
        
        dateButton = new JButton();
        dateButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateButton.setBackground(BUTTON_BG);
        dateButton.setForeground(BUTTON_FG);
        dateButton.setFocusPainted(false);
        dateButton.setBorderPainted(false);
        dateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dateButton.setPreferredSize(new Dimension(200, 30));
        
        updateButtonText();
        
        dateButton.addActionListener(e -> openCalendarDialog());
        
        add(dateButton, BorderLayout.CENTER);
    }
    
    private void updateButtonText() {
        dateButton.setText("📅 " + displayFormat.format(selectedDate));
    }
    
    private void openCalendarDialog() {
        AdminCalendarDialog dialog = new AdminCalendarDialog(
            (Window) SwingUtilities.getWindowAncestor(this), 
            selectedDate
        );
        dialog.setVisible(true);
        
        if (dialog.getSelectedDate() != null) {
            selectedDate = dialog.getSelectedDate();
            updateButtonText();
        }
    }
    
    /**
     * Get selected date formatted for Oracle (DD-MON-YYYY)
     */
    public String getOracleDateString() {
        return oracleFormat.format(selectedDate).toUpperCase();
    }
    
    /**
     * Get the selected Date object
     */
    public Date getDate() {
        return selectedDate;
    }
    
    /**
     * Set the selected date
     */
    public void setDate(Date date) {
        this.selectedDate = date != null ? date : new Date();
        updateButtonText();
    }
    
    /**
     * Check if selected date is in the future (not expired)
     */
    public boolean isValidDate() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        Calendar selected = Calendar.getInstance();
        selected.setTime(selectedDate);
        selected.set(Calendar.HOUR_OF_DAY, 0);
        selected.set(Calendar.MINUTE, 0);
        selected.set(Calendar.SECOND, 0);
        selected.set(Calendar.MILLISECOND, 0);
        
        return !selected.before(today);
    }
    
    /**
     * Check if selected date is today
     */
    public boolean isToday() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        Calendar selected = Calendar.getInstance();
        selected.setTime(selectedDate);
        selected.set(Calendar.HOUR_OF_DAY, 0);
        selected.set(Calendar.MINUTE, 0);
        selected.set(Calendar.SECOND, 0);
        selected.set(Calendar.MILLISECOND, 0);
        
        return selected.equals(today);
    }
}

/**
 * Calendar dialog with past date validation for admin scheduling
 */
class AdminCalendarDialog extends JDialog {
    
    private Date selectedDate;
    private Calendar calendar;
    private JLabel monthYearLabel;
    private JPanel daysPanel;
    
    private static final Color HEADER_BG = new Color(33, 150, 243);
    private static final Color HEADER_FG = Color.WHITE;
    private static final Color TODAY_BG = new Color(255, 193, 7);
    private static final Color SELECTED_BG = new Color(76, 175, 80);
    private static final Color HOVER_BG = new Color(200, 230, 255);
    private static final Color DAY_FG = new Color(33, 33, 33);
    private static final Color DISABLED_FG = new Color(200, 200, 200);
    private static final Color DISABLED_BG = new Color(245, 245, 245);
    
    public AdminCalendarDialog(Window owner, Date initialDate) {
        super(owner, "Select Schedule Date", ModalityType.APPLICATION_MODAL);
        
        calendar = Calendar.getInstance();
        if (initialDate != null) {
            calendar.setTime(initialDate);
        }
        selectedDate = null;
        
        initUI();
        
        setSize(420, 400);
        setLocationRelativeTo(owner);
        setResizable(false);
    }
    
    private void initUI() {
        setLayout(new BorderLayout());
        
        // Header with month/year and navigation
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton prevBtn = new JButton("◀");
        styleNavButton(prevBtn);
        prevBtn.addActionListener(e -> changeMonth(-1));
        
        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        monthYearLabel.setForeground(HEADER_FG);
        updateMonthYearLabel();
        
        JButton nextBtn = new JButton("▶");
        styleNavButton(nextBtn);
        nextBtn.addActionListener(e -> changeMonth(1));
        
        headerPanel.add(prevBtn, BorderLayout.WEST);
        headerPanel.add(monthYearLabel, BorderLayout.CENTER);
        headerPanel.add(nextBtn, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Days of week header
        JPanel weekPanel = new JPanel(new GridLayout(1, 7));
        weekPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : days) {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(HEADER_BG);
            weekPanel.add(label);
        }
        
        // Calendar grid
        daysPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        daysPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 15, 10));
        updateCalendarGrid();
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(weekPanel, BorderLayout.NORTH);
        centerPanel.add(daysPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom info label
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        
        JLabel infoLabel = new JLabel("! Past dates are disabled", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        infoLabel.setForeground(new Color(150, 150, 150));
        bottomPanel.add(infoLabel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton todayBtn = new JButton("Today");
        todayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        todayBtn.addActionListener(e -> selectToday());
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(todayBtn);
        buttonPanel.add(cancelBtn);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void styleNavButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(HEADER_BG);
        btn.setForeground(HEADER_FG);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(50, 30));
    }
    
    private void updateMonthYearLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy");
        monthYearLabel.setText(sdf.format(calendar.getTime()));
    }
    
    private void changeMonth(int delta) {
        calendar.add(Calendar.MONTH, delta);
        updateMonthYearLabel();
        updateCalendarGrid();
    }
    
    private void updateCalendarGrid() {
        daysPanel.removeAll();
        
        Calendar temp = (Calendar) calendar.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        
        int firstDayOfWeek = temp.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = temp.getActualMaximum(Calendar.DAY_OF_MONTH);
        
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        int currentDay = calendar.get(Calendar.DAY_OF_MONTH);
        
        // Empty cells before first day
        for (int i = 1; i < firstDayOfWeek; i++) {
            daysPanel.add(new JLabel(""));
        }
        
        // Day buttons
        for (int day = 1; day <= daysInMonth; day++) {
            final int dayNum = day;
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            dayBtn.setForeground(DAY_FG);
            dayBtn.setBackground(Color.WHITE);
            dayBtn.setBorderPainted(false);
            dayBtn.setFocusPainted(false);
            dayBtn.setPreferredSize(new Dimension(50, 40));
            dayBtn.setMargin(new Insets(5, 5, 5, 5));
            
            temp.set(Calendar.DAY_OF_MONTH, day);
            
            // Check if date is in the past
            boolean isPast = temp.before(today);
            
            if (isPast) {
                // Disable past dates
                dayBtn.setEnabled(false);
                dayBtn.setBackground(DISABLED_BG);
                dayBtn.setForeground(DISABLED_FG);
                dayBtn.setCursor(Cursor.getDefaultCursor());
            } else {
                dayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                
                // Highlight today
                if (temp.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                    temp.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                    temp.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH)) {
                    dayBtn.setBackground(TODAY_BG);
                    dayBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                }
                
                // Highlight selected day
                if (day == currentDay) {
                    dayBtn.setBackground(SELECTED_BG);
                    dayBtn.setForeground(Color.WHITE);
                    dayBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                }
                
                // Hover effect for enabled dates
                dayBtn.addMouseListener(new MouseAdapter() {
                    private Color originalBg;
                    
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        originalBg = dayBtn.getBackground();
                        if (!originalBg.equals(SELECTED_BG) && !originalBg.equals(TODAY_BG)) {
                            dayBtn.setBackground(HOVER_BG);
                        }
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (!dayBtn.getBackground().equals(SELECTED_BG) && 
                            !dayBtn.getBackground().equals(TODAY_BG)) {
                            dayBtn.setBackground(originalBg);
                        }
                    }
                });
                
                dayBtn.addActionListener(e -> selectDate(dayNum));
            }
            
            daysPanel.add(dayBtn);
        }
        
        daysPanel.revalidate();
        daysPanel.repaint();
    }
    
    private void selectDate(int day) {
        calendar.set(Calendar.DAY_OF_MONTH, day);
        
        // Double check it's not a past date
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        if (calendar.before(today)) {
            JOptionPane.showMessageDialog(this, 
                "Cannot schedule on past dates!", 
                "Invalid Date", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        selectedDate = calendar.getTime();
        dispose();
    }
    
    private void selectToday() {
        calendar = Calendar.getInstance();
        selectedDate = calendar.getTime();
        dispose();
    }
    
    public Date getSelectedDate() {
        return selectedDate;
    }
}
