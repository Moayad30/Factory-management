package com.mycompany.project_3_v2.views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SupervisorMainFrame extends JFrame {
    private JButton inventoryManagementButton;
    private JButton productionLineManagementButton;
    private JButton logoutButton;
    private JButton returnButton;

    public SupervisorMainFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Supervisor Interface");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        inventoryManagementButton = new JButton("Inventory Management");
        productionLineManagementButton = new JButton("Production Lines Management");
        returnButton = new JButton("Return to Login");  

        
        inventoryManagementButton.setFocusPainted(false);
        productionLineManagementButton.setFocusPainted(false);
        returnButton.setFocusPainted(false);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Supervisor Interface", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel buttonsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonsPanel.add(inventoryManagementButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        buttonsPanel.add(productionLineManagementButton, gbc);

        add(buttonsPanel, BorderLayout.CENTER);

        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(returnButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        inventoryManagementButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openInventoryManagementInterface();
            }
        });

        productionLineManagementButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openProductionLinesManagementInterface();
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openLoginInterface();
            }
        });
    }

    



    private void openInventoryManagementInterface() {
        SwingUtilities.invokeLater(() -> {
            new InventoryManagementFrame().setVisible(true);
        });
    }

    



    private void openProductionLinesManagementInterface() {
        SwingUtilities.invokeLater(() -> {
            new ProductionLinesManagementFrame().setVisible(true);
        });
    }

    




    private void openLoginInterface() {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }
}