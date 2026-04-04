package ui;

import dao.airline.UserDAO;
import ui.airline.SearchFlightsUI;
import ui.airline.AirlineAdminUI;
import ui.train.Search1;
import ui.train.TrainAdminUI;
import ui.bus.BusSearchUI;
import ui.bus.BusAdminUI;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Unified Transportation Booking System - Main Launcher
 * Provides role-based login and access to booking/admin modules:
 * - Users: Can book tickets for Airline/Train/Bus
 * - Admins: Can manage schedules (module-specific)
 */
public class UnifiedBookingSystem extends JFrame {

    private static final Color PRIMARY = new Color(33, 150, 243);
    private static final Color PRIMARY_DARK = new Color(21, 101, 192);
    private static final Color ACCENT = new Color(255, 152, 0);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font BTN_FONT = new Font("Segoe UI", Font.BOLD, 16);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private String currentUser;
    private String currentRole;

    public UnifiedBookingSystem() {
        setTitle("Unified Transportation Booking System");
        setSize(650, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        showLoginScreen();
        setVisible(true);
    }

    /**
     * Constructor for returning to welcome screen after booking
     * @param username - logged in username
     */
    public UnifiedBookingSystem(String username) {
        this.currentUser = username;
        
        // Get role from database
        UserDAO dao = new UserDAO();
        this.currentRole = dao.getUserRole(username);
        
        setTitle("Unified Transportation Booking System");
        setSize(650, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Show user menu directly
        if (currentRole != null && currentRole.equals("USER")) {
            showUserMenu();
        } else {
            // Fallback to login if something goes wrong
            showLoginScreen();
        }
        
        setVisible(true);
    }

    private void showLoginScreen() {
        getContentPane().removeAll();
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)));
        loginPanel.setPreferredSize(new Dimension(500, 520));

        // Title
        JLabel title = new JLabel("Booking System", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        loginPanel.add(title);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(userLabel);

        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setMaximumSize(new Dimension(300, 35));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(usernameField);
        loginPanel.add(Box.createVerticalStrut(20));

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(passLabel);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setMaximumSize(new Dimension(300, 35));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(passwordField);
        loginPanel.add(Box.createVerticalStrut(10));
        
        // Show Password Checkbox
        JCheckBox showPasswordCheckbox = new JCheckBox("Show Password");
        showPasswordCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheckbox.setAlignmentX(Component.CENTER_ALIGNMENT);
        showPasswordCheckbox.setOpaque(false);
        showPasswordCheckbox.addActionListener(e -> {
            if (showPasswordCheckbox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });
        loginPanel.add(showPasswordCheckbox);
        loginPanel.add(Box.createVerticalStrut(20));

        // Login Button
        JButton loginBtn = createStyledButton("Login", PRIMARY);
        loginBtn.setPreferredSize(new Dimension(200, 45));
        loginBtn.setMaximumSize(new Dimension(200, 45));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());
        loginPanel.add(loginBtn);

        loginPanel.add(Box.createVerticalStrut(15));

        // Register Button
        JButton registerBtn = createStyledButton("Register New User", ACCENT);
        registerBtn.setPreferredSize(new Dimension(200, 40));
        registerBtn.setMaximumSize(new Dimension(200, 40));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> showRegistrationDialog());
        loginPanel.add(registerBtn);

        loginPanel.add(Box.createVerticalStrut(20));
        
        // Forgot Password Button/Link
        JButton forgotPasswordBtn = new JButton("Forgot Password?");
        forgotPasswordBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        forgotPasswordBtn.setForeground(PRIMARY);
        forgotPasswordBtn.setBackground(Color.WHITE);
        forgotPasswordBtn.setBorderPainted(true);
        forgotPasswordBtn.setBorder(BorderFactory.createLineBorder(PRIMARY, 2, true));
        forgotPasswordBtn.setFocusPainted(false);
        forgotPasswordBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotPasswordBtn.setPreferredSize(new Dimension(200, 40));
        forgotPasswordBtn.setMaximumSize(new Dimension(200, 40));
        forgotPasswordBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPasswordBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                forgotPasswordBtn.setBackground(PRIMARY);
                forgotPasswordBtn.setForeground(Color.WHITE);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                forgotPasswordBtn.setBackground(Color.WHITE);
                forgotPasswordBtn.setForeground(PRIMARY);
            }
        });
        forgotPasswordBtn.addActionListener(e -> showForgotPasswordDialog());
        loginPanel.add(forgotPasswordBtn);

        add(loginPanel);
        revalidate();
        repaint();

        // Enter key listener
        passwordField.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password",
                    "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserDAO dao = new UserDAO();
        String role = dao.authenticate(username, password);
        
        if (role != null) {
            currentUser = username;
            currentRole = role;
            
            // Route based on role
            if (role.equals("USER")) {
                showUserMenu();
            } else if (role.equals("AIRLINE_ADMIN")) {
                new AirlineAdminUI();
                dispose();
            } else if (role.equals("TRAIN_ADMIN")) {
                new TrainAdminUI();
                dispose();
            } else if (role.equals("BUS_ADMIN")) {
                new BusAdminUI();
                dispose();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }

    private void showUserMenu() {
        getContentPane().removeAll();
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(Color.WHITE);
        menuPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)));
        menuPanel.setPreferredSize(new Dimension(480, 520));

        // Welcome message
        JLabel welcome = new JLabel("Welcome, " + currentUser + "!", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcome.setForeground(PRIMARY_DARK);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        menuPanel.add(welcome);

        JLabel subtitle = new JLabel("Select a Booking Service", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        menuPanel.add(subtitle);

        // Airline Button
        JButton airlineBtn = createStyledButton("Airline Booking", new Color(33, 150, 243));
        airlineBtn.setPreferredSize(new Dimension(320, 55));
        airlineBtn.setMaximumSize(new Dimension(320, 55));
        airlineBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        airlineBtn.addActionListener(e -> launchAirline());
        menuPanel.add(airlineBtn);
        menuPanel.add(Box.createVerticalStrut(15));

        // Train Button
        JButton trainBtn = createStyledButton("Train Booking", new Color(76, 175, 80));
        trainBtn.setPreferredSize(new Dimension(320, 55));
        trainBtn.setMaximumSize(new Dimension(320, 55));
        trainBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        trainBtn.addActionListener(e -> launchTrain());
        menuPanel.add(trainBtn);
        menuPanel.add(Box.createVerticalStrut(15));

        // Bus Button
        JButton busBtn = createStyledButton("Bus Booking", new Color(255, 152, 0));
        busBtn.setPreferredSize(new Dimension(320, 55));
        busBtn.setMaximumSize(new Dimension(320, 55));
        busBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        busBtn.addActionListener(e -> launchBus());
        menuPanel.add(busBtn);
        menuPanel.add(Box.createVerticalStrut(15));

        // Booking History Button
        JButton historyBtn = createStyledButton("My Booking Logs", new Color(156, 39, 176));
        historyBtn.setPreferredSize(new Dimension(320, 55));
        historyBtn.setMaximumSize(new Dimension(320, 55));
        historyBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        historyBtn.addActionListener(e -> launchBookingHistory());
        menuPanel.add(historyBtn);
        menuPanel.add(Box.createVerticalStrut(25));

        // Logout Button
        JButton logoutBtn = createStyledButton("Logout", new Color(244, 67, 54));
        logoutBtn.setPreferredSize(new Dimension(150, 40));
        logoutBtn.setMaximumSize(new Dimension(150, 40));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> logout());
        menuPanel.add(logoutBtn);

        add(menuPanel);
        revalidate();
        repaint();
    }

    private void launchAirline() {
        new SearchFlightsUI(currentUser);
        dispose();
    }

    private void launchTrain() {
        new Search1(currentUser);
        dispose();
    }

    private void launchBus() {
        new BusSearchUI(currentUser);
        dispose();
    }

    private void launchBookingHistory() {
        new UserBookingHistoryUI(currentUser);
        dispose();
    }

    private void logout() {
        currentUser = null;
        currentRole = null;
        showLoginScreen();
    }

    private void showRegistrationDialog() {
        JDialog regDialog = new JDialog(this, "Register New User", true);
        regDialog.setSize(500, 650);
        regDialog.setLocationRelativeTo(this);
        regDialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.0;
        regDialog.add(userLabel, gbc);

        JTextField regUsernameField = new JTextField();
        regUsernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        regUsernameField.setPreferredSize(new Dimension(280, 35));
        regUsernameField.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        regDialog.add(regUsernameField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0.0;
        regDialog.add(passLabel, gbc);

        JPasswordField regPasswordField = new JPasswordField();
        regPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        regPasswordField.setPreferredSize(new Dimension(280, 35));
        regPasswordField.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        regDialog.add(regPasswordField, gbc);

        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0.0;
        regDialog.add(confirmLabel, gbc);

        JPasswordField confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        confirmPasswordField.setPreferredSize(new Dimension(280, 35));
        confirmPasswordField.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        regDialog.add(confirmPasswordField, gbc);
        
        // Security Questions Header
        JLabel securityHeader = new JLabel("<html><b>Security Questions (for password recovery)</b></html>");
        securityHeader.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        securityHeader.setForeground(PRIMARY);
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        regDialog.add(securityHeader, gbc);
        
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 10, 8, 10);
        
        // Security Question 1
        JLabel q1Label = new JLabel("<html>Q1: First school name?</html>");
        q1Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0.0;
        regDialog.add(q1Label, gbc);

        JTextField answer1Field = new JTextField();
        answer1Field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        answer1Field.setPreferredSize(new Dimension(280, 35));
        answer1Field.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        regDialog.add(answer1Field, gbc);
        
        // Security Question 2
        JLabel q2Label = new JLabel("<html>Q2: Best childhood friend?</html>");
        q2Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0.0;
        regDialog.add(q2Label, gbc);

        JTextField answer2Field = new JTextField();
        answer2Field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        answer2Field.setPreferredSize(new Dimension(280, 35));
        answer2Field.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        regDialog.add(answer2Field, gbc);
        
        // Security Question 3
        JLabel q3Label = new JLabel("<html>Q3: Childhood dream job?</html>");
        q3Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.weightx = 0.0;
        regDialog.add(q3Label, gbc);

        JTextField answer3Field = new JTextField();
        answer3Field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        answer3Field.setPreferredSize(new Dimension(280, 35));
        answer3Field.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        regDialog.add(answer3Field, gbc);

        // Register Button
        JButton submitBtn = new JButton("Register");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setBackground(PRIMARY);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setOpaque(true);
        submitBtn.setBorderPainted(false);
        submitBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(20, 10, 10, 10);
        
        submitBtn.addActionListener(e -> {
            String username = regUsernameField.getText().trim();
            String password = new String(regPasswordField.getPassword()).trim();
            String confirmPassword = new String(confirmPasswordField.getPassword()).trim();
            String answer1 = answer1Field.getText().trim();
            String answer2 = answer2Field.getText().trim();
            String answer3 = answer3Field.getText().trim();

            // Validation
            if (username.isEmpty() || password.isEmpty() || answer1.isEmpty() || answer2.isEmpty() || answer3.isEmpty()) {
                JOptionPane.showMessageDialog(regDialog, 
                    "Please fill all fields including security questions.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (username.length() < 3) {
                JOptionPane.showMessageDialog(regDialog, 
                    "Username must be at least 3 characters long.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.length() < 6) {
                JOptionPane.showMessageDialog(regDialog, 
                    "Password must be at least 6 characters long.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(regDialog, 
                    "Passwords do not match.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                confirmPasswordField.setText("");
                return;
            }

            // Register user with security questions
            UserDAO dao = new UserDAO();
            boolean success = dao.registerUser(username, password, answer1, answer2, answer3);

            if (success) {
                JOptionPane.showMessageDialog(regDialog, 
                    "Registration successful! You can now login with your credentials.", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                regDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(regDialog, 
                    "<html>Registration failed.<br/><br/>" +
                    "Possible causes:<br/>" +
                    "1. Username already exists<br/>" +
                    "2. Database columns missing (run UpdateSecurityQuestions.sql)<br/><br/>" +
                    "Check console for detailed error message.</html>", 
                    "Registration Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        regDialog.add(submitBtn, gbc);

        // Cancel Button
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridy = 8;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(5, 10, 10, 10);
        cancelBtn.addActionListener(e -> regDialog.dispose());
        regDialog.add(cancelBtn, gbc);

        regDialog.setVisible(true);
        
        // Request focus on username field after dialog is visible
        SwingUtilities.invokeLater(() -> regUsernameField.requestFocusInWindow());
    }
    
    private void showForgotPasswordDialog() {
        JDialog forgotDialog = new JDialog(this, "Forgot Password", true);
        forgotDialog.setSize(500, 600);
        forgotDialog.setLocationRelativeTo(this);
        forgotDialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Instructions
        JLabel infoLabel = new JLabel("<html><b>Reset Your Password</b><br/>Answer security questions to reset your password</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 10, 20, 10);
        forgotDialog.add(infoLabel, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0.0;
        forgotDialog.add(userLabel, gbc);

        JTextField forgotUsernameField = new JTextField();
        forgotUsernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        forgotUsernameField.setPreferredSize(new Dimension(280, 35));
        forgotUsernameField.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        forgotDialog.add(forgotUsernameField, gbc);
        
        // Security Questions Header
        JLabel securityHeader = new JLabel("<html><b>Security Questions</b></html>");
        securityHeader.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        securityHeader.setForeground(PRIMARY);
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        forgotDialog.add(securityHeader, gbc);
        
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Security Question 1
        JLabel q1Label = new JLabel("<html>What was the name of<br/>your first school?</html>");
        q1Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0.0;
        forgotDialog.add(q1Label, gbc);

        JTextField answer1Field = new JTextField();
        answer1Field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        answer1Field.setPreferredSize(new Dimension(280, 35));
        answer1Field.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        forgotDialog.add(answer1Field, gbc);
        
        // Security Question 2
        JLabel q2Label = new JLabel("<html>What is the name of your<br/>best childhood friend?</html>");
        q2Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0.0;
        forgotDialog.add(q2Label, gbc);

        JTextField answer2Field = new JTextField();
        answer2Field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        answer2Field.setPreferredSize(new Dimension(280, 35));
        answer2Field.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        forgotDialog.add(answer2Field, gbc);
        
        // Security Question 3
        JLabel q3Label = new JLabel("<html>What was your<br/>childhood dream job?</html>");
        q3Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0.0;
        forgotDialog.add(q3Label, gbc);

        JTextField answer3Field = new JTextField();
        answer3Field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        answer3Field.setPreferredSize(new Dimension(280, 35));
        answer3Field.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        forgotDialog.add(answer3Field, gbc);

        // New Password
        JLabel newPassLabel = new JLabel("New Password:");
        newPassLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.weightx = 0.0;
        forgotDialog.add(newPassLabel, gbc);

        JPasswordField newPasswordField = new JPasswordField();
        newPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        newPasswordField.setPreferredSize(new Dimension(280, 35));
        newPasswordField.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        forgotDialog.add(newPasswordField, gbc);

        // Confirm New Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.weightx = 0.0;
        forgotDialog.add(confirmLabel, gbc);

        JPasswordField confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        confirmPasswordField.setPreferredSize(new Dimension(280, 35));
        confirmPasswordField.setMinimumSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        forgotDialog.add(confirmPasswordField, gbc);

        // Reset Button
        JButton resetBtn = new JButton("Reset Password");
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetBtn.setBackground(PRIMARY);
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFocusPainted(false);
        resetBtn.setOpaque(true);
        resetBtn.setBorderPainted(false);
        resetBtn.setPreferredSize(new Dimension(160, 40));
        gbc.gridx = 0; gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(20, 10, 10, 10);
        
        resetBtn.addActionListener(e -> {
            String username = forgotUsernameField.getText().trim();
            String answer1 = answer1Field.getText().trim();
            String answer2 = answer2Field.getText().trim();
            String answer3 = answer3Field.getText().trim();
            String newPassword = new String(newPasswordField.getPassword()).trim();
            String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

            // Validation
            if (username.isEmpty() || answer1.isEmpty() || answer2.isEmpty() || answer3.isEmpty() || newPassword.isEmpty()) {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Please fill all fields.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (newPassword.length() < 6) {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Password must be at least 6 characters long.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Passwords do not match.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                confirmPasswordField.setText("");
                return;
            }

            // Check if username exists
            UserDAO dao = new UserDAO();
            if (!dao.checkUsernameExists(username)) {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Username not found. Please check your username.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Verify security questions
            boolean securityVerified = dao.verifySecurityQuestions(username, answer1, answer2, answer3);
            if (!securityVerified) {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Security question answers are incorrect. Please try again.", 
                    "Verification Failed", 
                    JOptionPane.ERROR_MESSAGE);
                answer1Field.setText("");
                answer2Field.setText("");
                answer3Field.setText("");
                return;
            }

            // Reset password
            boolean success = dao.resetPassword(username, newPassword);

            if (success) {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Password reset successful! You can now login with your new password.", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                forgotDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(forgotDialog, 
                    "Password reset failed. Please try again.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        forgotDialog.add(resetBtn, gbc);

        // Cancel Button
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridy = 9;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(5, 10, 10, 10);
        cancelBtn.addActionListener(e -> forgotDialog.dispose());
        forgotDialog.add(cancelBtn, gbc);

        forgotDialog.setVisible(true);
        
        // Request focus on username field after dialog is visible
        SwingUtilities.invokeLater(() -> forgotUsernameField.requestFocusInWindow());
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(BTN_FONT);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new UnifiedBookingSystem());
    }
}
