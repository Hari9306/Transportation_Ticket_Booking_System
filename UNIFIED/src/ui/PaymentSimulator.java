package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Payment Simulator for all booking modules
 * Simulates payment processing with UPI, Credit Card, Debit Card, Net Banking
 */
public class PaymentSimulator extends JDialog {

    private static final Color PRIMARY = new Color(33, 150, 243);
    private static final Color SUCCESS = new Color(76, 175, 80);
    private static final Color ERROR = new Color(244, 67, 54);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 33, 33);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font PRICE_FONT = new Font("Segoe UI", Font.BOLD, 24);

    private boolean paymentSuccessful = false;
    private double amount;
    private JComboBox<String> paymentMethodCombo;
    private JButton payButton;
    private JProgressBar progressBar;
    private JLabel statusLabel;

    /**
     * Create payment simulator dialog
     * @param parent Parent frame
     * @param amount Total amount to pay
     * @param title Title for the dialog
     */
    public PaymentSimulator(Frame parent, double amount, String title) {
        super(parent, title, true);
        this.amount = amount;
        
        setSize(500, 480);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(CARD_BG);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JLabel titleLabel = new JLabel("Complete Payment");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(10));

        // Amount to pay
        JLabel amountLabel = new JLabel("₹" + String.format("%.2f", amount));
        amountLabel.setFont(PRICE_FONT);
        amountLabel.setForeground(TEXT_DARK);
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(amountLabel);
        mainPanel.add(Box.createVerticalStrut(25));

        // Payment method selection
        JPanel methodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        methodPanel.setBackground(CARD_BG);
        methodPanel.setMaximumSize(new Dimension(450, 50));
        
        JLabel methodLabel = new JLabel("Payment Method:");
        methodLabel.setFont(LABEL_FONT);
        methodPanel.add(methodLabel);
        
        paymentMethodCombo = new JComboBox<>(new String[]{
            "UPI (GPay/PhonePe/Paytm)",
            "Credit Card",
            "Debit Card",
            "Net Banking",
            "Wallet"
        });
        paymentMethodCombo.setFont(LABEL_FONT);
        paymentMethodCombo.setPreferredSize(new Dimension(250, 35));
        methodPanel.add(paymentMethodCombo);
        
        mainPanel.add(methodPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Payment details card
        JPanel detailsPanel = createDetailsPanel();
        mainPanel.add(detailsPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Progress bar (hidden initially)
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setStringPainted(true);
        progressBar.setString("Processing payment...");
        progressBar.setFont(LABEL_FONT);
        progressBar.setPreferredSize(new Dimension(400, 30));
        progressBar.setMaximumSize(new Dimension(400, 30));
        progressBar.setVisible(false);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(progressBar);

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(LABEL_FONT);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(statusLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(CARD_BG);
        
        payButton = createStyledButton("Pay Now", SUCCESS);
        payButton.addActionListener(e -> processPayment());
        
        JButton cancelButton = createStyledButton("Cancel", ERROR);
        cancelButton.addActionListener(e -> {
            paymentSuccessful = false;
            dispose();
        });
        
        buttonPanel.add(payButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel);

        add(new JScrollPane(mainPanel));
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        panel.setMaximumSize(new Dimension(450, 120));

        JLabel infoTitle = new JLabel("Payment Information");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(infoTitle);
        panel.add(Box.createVerticalStrut(10));

        panel.add(createInfoRow("Amount:", "₹" + String.format("%.2f", amount)));
        panel.add(Box.createVerticalStrut(5));
        panel.add(createInfoRow("Transaction Fee:", "₹0.00"));
        panel.add(Box.createVerticalStrut(5));
        
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(5));
        
        JLabel totalRow = createInfoRow("Total:", "₹" + String.format("%.2f", amount));
        totalRow.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(totalRow);

        return panel;
    }

    private JLabel createInfoRow(String label, String value) {
        JLabel row = new JLabel(label + "   " + value);
        row.setFont(LABEL_FONT);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(140, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(bg.darker());
                }
            }
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(bg);
                }
            }
        });
        
        return btn;
    }

    private void processPayment() {
        // Disable payment button and method selection
        payButton.setEnabled(false);
        paymentMethodCombo.setEnabled(false);
        
        // Show progress bar
        progressBar.setVisible(true);
        statusLabel.setText(" ");
        
        // Simulate payment processing in background thread
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                // Simulate network delay (2-3 seconds)
                Thread.sleep(2000 + (int)(Math.random() * 1000));
                
                // 95% success rate (simulate occasional failures)
                return Math.random() < 0.95;
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    progressBar.setVisible(false);
                    
                    if (success) {
                        paymentSuccessful = true;
                        statusLabel.setText("✓ Payment Successful!");
                        statusLabel.setForeground(SUCCESS);
                        
                        // Auto-close after 1 second
                        Timer timer = new Timer(1000, e -> dispose());
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        paymentSuccessful = false;
                        statusLabel.setText("✗ Payment Failed! Please try again.");
                        statusLabel.setForeground(ERROR);
                        
                        // Re-enable controls
                        payButton.setEnabled(true);
                        paymentMethodCombo.setEnabled(true);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    paymentSuccessful = false;
                    statusLabel.setText("✗ Error processing payment.");
                    statusLabel.setForeground(ERROR);
                    payButton.setEnabled(true);
                    paymentMethodCombo.setEnabled(true);
                }
            }
        };
        
        worker.execute();
    }

    /**
     * Check if payment was successful
     * @return true if payment completed successfully
     */
    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    /**
     * Show payment dialog and return result
     * @param parent Parent frame
     * @param amount Amount to pay
     * @param title Dialog title
     * @return true if payment successful, false otherwise
     */
    public static boolean showPaymentDialog(Frame parent, double amount, String title) {
        PaymentSimulator simulator = new PaymentSimulator(parent, amount, title);
        simulator.setVisible(true);
        return simulator.isPaymentSuccessful();
    }
}
