package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.InventoryItem;

import javax.swing.*;
import java.awt.*;

public class

ViewInventoryItemFrame extends JFrame {
    private InventoryItem item;
    private JTextField itemIdField;
    private JTextField itemNameField;
    private JTextField categoryField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField minimumAllowedField;
    private JButton closeButton;

    public ViewInventoryItemFrame(InventoryItem item) {
        this.item = item;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        populateFields();
    }

    private void initializeComponents() {
        setTitle("View Inventory Item");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);

        itemIdField = new JTextField(10);
        itemIdField.setEditable(false);
        
        itemNameField = new JTextField(15);
        itemNameField.setEditable(false);
        
        categoryField = new JTextField(15);
        categoryField.setEditable(false);
        
        priceField = new JTextField(10);
        priceField.setEditable(false);
        
        quantityField = new JTextField(10);
        quantityField.setEditable(false);
        
        minimumAllowedField = new JTextField(10);
        minimumAllowedField.setEditable(false);

        closeButton = new JButton("Close");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("View Inventory Item", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Item ID:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(itemIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(itemNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(categoryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        inputPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(priceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        inputPanel.add(new JLabel("Quantity Added:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(quantityField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        inputPanel.add(new JLabel("Minimum Allowed:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(minimumAllowedField, gbc);

        add(inputPanel, BorderLayout.CENTER);

        
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.add(closeButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        closeButton.addActionListener(e -> dispose());
    }

    private void populateFields() {
        itemIdField.setText(String.valueOf(item.getItemId()));
        itemNameField.setText(item.getItemName());
        categoryField.setText(item.getCategory());
        priceField.setText(String.valueOf(item.getPrice()));
        quantityField.setText(String.valueOf(item.getQuantityAdded()));
        minimumAllowedField.setText(String.valueOf(item.getMinimumAllowed()));
    }
}