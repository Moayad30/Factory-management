package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.User;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.FileStorageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private String selectedUserType;
    private JLabel managerPoint;
    private JLabel supervisorPoint;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton resetButton;

    public LoginFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Factory Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);

        managerPoint = new JLabel("● Manager");
        managerPoint.setFont(new Font("Arial", Font.PLAIN, 14));
        managerPoint.setForeground(Color.GRAY);
        managerPoint.setCursor(new Cursor(Cursor.HAND_CURSOR));

        supervisorPoint = new JLabel("● Supervisor");
        supervisorPoint.setFont(new Font("Arial", Font.PLAIN, 14));
        supervisorPoint.setForeground(Color.GRAY);
        supervisorPoint.setCursor(new Cursor(Cursor.HAND_CURSOR));

        selectUserType("Manager"); 

        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        loginButton = new JButton("Login");
        resetButton = new JButton("Reset");

        loginButton.setFocusPainted(false);
        resetButton.setFocusPainted(false);
  

    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Factory Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(new JLabel("Select Role:"), gbc);

        
        JPanel userTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userTypePanel.add(managerPoint);
        userTypePanel.add(Box.createHorizontalStrut(20)); 
        userTypePanel.add(supervisorPoint);

        gbc.gridx = 1;
  
        centerPanel.add(userTypePanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        centerPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        centerPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        centerPanel.add(passwordField, gbc);

        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.add(Box.createHorizontalGlue()); 
        buttonPanel.add(loginButton);
        buttonPanel.add(Box.createHorizontalStrut(10)); 
        buttonPanel.add(resetButton);
        buttonPanel.add(Box.createHorizontalGlue()); 

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(buttonPanel, gbc);

        
        gbc.anchor = GridBagConstraints.WEST;

        add(centerPanel, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        
        managerPoint.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectUserType("Manager");
            }
        });

        supervisorPoint.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectUserType("Supervisor");
            }
        });

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authenticateUser();
            }
        });

        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetForm();
            }
        });

        
        ActionListener enterAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authenticateUser();
            }
        };
        usernameField.addActionListener(enterAction);
        passwordField.addActionListener(enterAction);
    }

    private void selectUserType(String userType) {
        this.selectedUserType = userType;

        if ("Manager".equals(userType)) {
            managerPoint.setForeground(Color.BLUE);
            supervisorPoint.setForeground(Color.GRAY);
        } else {
            managerPoint.setForeground(Color.GRAY);
            supervisorPoint.setForeground(Color.BLUE);
        }
    }

    private void authenticateUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String userType = this.selectedUserType;

        if (username.isEmpty() || password.isEmpty()) {
            FileStorageManager.getInstance().logError("Validation error: Missing username or password.");
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                                        "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }


        boolean isAuthenticated = validateCredentials(username, password, userType);

        if (isAuthenticated) {
            if ("Manager".equals(userType)) {
                openManagerInterface();
            } else {
                openSupervisorInterface();
            }
        } else {
            FileStorageManager.getInstance().logError("Validation error: Invalid credentials for user type " + userType + " and username " + username + ".");
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                                        "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateCredentials(String username, String password, String userType) {
        
        
        DataManager dataManager = DataManager.getInstance();
        User authenticatedUser = dataManager.authenticateUser(username, password);

        
        if (authenticatedUser != null) {
            return authenticatedUser.getRole().equals(userType);
        }

        return false;
    }

    private void resetForm() {
        usernameField.setText("");
        passwordField.setText("");
        selectUserType("Manager"); 
        usernameField.requestFocus();
    }

    private void openManagerInterface() {
        SwingUtilities.invokeLater(() -> {
            new ManagerMainFrame().setVisible(true);
            this.dispose(); 
        });
    }

    private void openSupervisorInterface() {
        SwingUtilities.invokeLater(() -> {
            new SupervisorMainFrame().setVisible(true);
            this.dispose(); 
        });
    }
  
    
    

}
