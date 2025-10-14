import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class BankingManagementSystem extends JFrame {
    private HashMap<String, BankAccount> accounts;
    private JTextArea outputArea;
    
    public BankingManagementSystem() {
        accounts = new HashMap<>();
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("Banking Management System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(41, 128, 185));
        JLabel titleLabel = new JLabel("Banking Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton createAccountBtn = createStyledButton("Create Account");
        JButton depositBtn = createStyledButton("Deposit Money");
        JButton withdrawBtn = createStyledButton("Withdraw Money");
        JButton viewAccountBtn = createStyledButton("View Account Details");
        JButton exitBtn = createStyledButton("Exit");
        
        createAccountBtn.addActionListener(e -> createAccount());
        depositBtn.addActionListener(e -> depositMoney());
        withdrawBtn.addActionListener(e -> withdrawMoney());
        viewAccountBtn.addActionListener(e -> viewAccountDetails());
        exitBtn.addActionListener(e -> exitApplication());
        
        buttonPanel.add(createAccountBtn);
        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        buttonPanel.add(viewAccountBtn);
        buttonPanel.add(exitBtn);
        
        add(buttonPanel, BorderLayout.WEST);
        
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Output"));
        add(scrollPane, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
        setVisible(true);
        
        outputArea.setText("Welcome to Banking Management System!\n\n" +
                          "Please select an operation from the left panel.\n");
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBackground(new Color(52, 152, 219));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(52, 152, 219));
            }
        });
        
        return button;
    }
    
    private void createAccount() {
        JTextField nameField = new JTextField();
        JTextField accountNumberField = new JTextField();
        
        Object[] message = {
            "Account Holder Name:", nameField,
            "Account Number:", accountNumberField
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Create New Account", 
                                                   JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String accountNumber = accountNumberField.getText().trim();
            
            if (name.isEmpty() || accountNumber.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (accounts.containsKey(accountNumber)) {
                JOptionPane.showMessageDialog(this, "Account number already exists!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            BankAccount account = new BankAccount(accountNumber, name);
            accounts.put(accountNumber, account);
            
            outputArea.setText("Account Created Successfully!\n\n" +
                              "Account Number: " + accountNumber + "\n" +
                              "Account Holder: " + name + "\n" +
                              "Initial Balance: $0.00\n\n" +
                              "Total Accounts: " + accounts.size());
            
            JOptionPane.showMessageDialog(this, "Account created successfully!", 
                                        "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void depositMoney() {
        if (accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts exist. Please create an account first!", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JTextField accountNumberField = new JTextField();
        JTextField amountField = new JTextField();
        
        Object[] message = {
            "Account Number:", accountNumberField,
            "Deposit Amount:", amountField
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Deposit Money", 
                                                   JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String accountNumber = accountNumberField.getText().trim();
            String amountStr = amountField.getText().trim();
            
            if (accountNumber.isEmpty() || amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            BankAccount account = accounts.get(accountNumber);
            if (account == null) {
                JOptionPane.showMessageDialog(this, "Account not found!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than zero!", 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                double previousBalance = account.getBalance();
                account.deposit(amount);
                
                outputArea.setText("Deposit Successful!\n\n" +
                                  "Account Number: " + accountNumber + "\n" +
                                  "Account Holder: " + account.getAccountHolderName() + "\n" +
                                  "Previous Balance: $" + String.format("%.2f", previousBalance) + "\n" +
                                  "Deposited Amount: $" + String.format("%.2f", amount) + "\n" +
                                  "New Balance: $" + String.format("%.2f", account.getBalance()));
                
                JOptionPane.showMessageDialog(this, "Deposit successful!", 
                                            "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount! Please enter a valid number.", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void withdrawMoney() {
        if (accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts exist. Please create an account first!", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JTextField accountNumberField = new JTextField();
        JTextField amountField = new JTextField();
        
        Object[] message = {
            "Account Number:", accountNumberField,
            "Withdrawal Amount:", amountField
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Withdraw Money", 
                                                   JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String accountNumber = accountNumberField.getText().trim();
            String amountStr = amountField.getText().trim();
            
            if (accountNumber.isEmpty() || amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            BankAccount account = accounts.get(accountNumber);
            if (account == null) {
                JOptionPane.showMessageDialog(this, "Account not found!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than zero!", 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                double previousBalance = account.getBalance();
                
                if (account.withdraw(amount)) {
                    outputArea.setText("Withdrawal Successful!\n\n" +
                                      "Account Number: " + accountNumber + "\n" +
                                      "Account Holder: " + account.getAccountHolderName() + "\n" +
                                      "Previous Balance: $" + String.format("%.2f", previousBalance) + "\n" +
                                      "Withdrawn Amount: $" + String.format("%.2f", amount) + "\n" +
                                      "New Balance: $" + String.format("%.2f", account.getBalance()));
                    
                    JOptionPane.showMessageDialog(this, "Withdrawal successful!", 
                                                "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient balance!\nCurrent Balance: $" + 
                                                String.format("%.2f", account.getBalance()), 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount! Please enter a valid number.", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void viewAccountDetails() {
        if (accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts exist. Please create an account first!", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String accountNumber = JOptionPane.showInputDialog(this, "Enter Account Number:", 
                                                          "View Account Details", 
                                                          JOptionPane.QUESTION_MESSAGE);
        
        if (accountNumber != null && !accountNumber.trim().isEmpty()) {
            accountNumber = accountNumber.trim();
            BankAccount account = accounts.get(accountNumber);
            
            if (account != null) {
                outputArea.setText("Account Details:\n\n" + account.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Account not found!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                outputArea.setText("Account not found for Account Number: " + accountNumber);
            }
        }
    }
    
    private void exitApplication() {
        int option = JOptionPane.showConfirmDialog(this, 
                                                   "Are you sure you want to exit?", 
                                                   "Exit Confirmation", 
                                                   JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Thank you for using Banking Management System!", 
                                        "Goodbye", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankingManagementSystem());
    }
}
