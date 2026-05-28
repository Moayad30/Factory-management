package com.mycompany.project_3_v2.views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ManagerMainFrame extends JFrame {
    private JButton addLineButton;
    private JButton modifyStatusButton;
    private JButton showPerformanceButton;
    private JButton logoutButton;
    private JButton returnButton;

    public ManagerMainFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Manager Interface");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        addLineButton = new JButton("Add Production Line");
        modifyStatusButton = new JButton("Modify Line Status");
        showPerformanceButton = new JButton("Show Production Line Performance");
        returnButton = new JButton("Return to Login");  

        
        addLineButton.setFocusPainted(false);
        modifyStatusButton.setFocusPainted(false);
        showPerformanceButton.setFocusPainted(false);
        returnButton.setFocusPainted(false);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Manager Interface", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonsPanel.add(addLineButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        buttonsPanel.add(modifyStatusButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        buttonsPanel.add(showPerformanceButton, gbc);

        add(buttonsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(returnButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addLineButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAddLineInterface();
            }
        });

        modifyStatusButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openModifyStatusInterface();
            }
        });

        showPerformanceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openPerformanceDisplayInterface();
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openLoginInterface();
            }
        });
    }


    private void openAddLineInterface() {
        SwingUtilities.invokeLater(() -> {
            new AddProductionLineFrame().setVisible(true);
            
            
            


           

            
            
            
        });
    }


    private void openModifyStatusInterface() {
        SwingUtilities.invokeLater(() -> {
            new ModifyLineStatusFrame().setVisible(true);
        });
    }

    private void openPerformanceDisplayInterface() {
        SwingUtilities.invokeLater(() -> {
            new ProductionLinePerformanceFrame().setVisible(true);
        });
    }


    
    
    
    
    
    private void openLoginInterface() {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
   }
    
    
    
    
    
}