package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.InventoryItem;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.FileStorageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EditInventoryItemFrame extends JFrame {
    private InventoryItem item;
    private InventoryManagementFrame parentFrame;
    private JTextField itemIdField;
    private JTextField itemNameField;
    private JTextField categoryField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField minimumAllowedField;
    private JButton saveButton;
    private JButton cancelButton;

    public EditInventoryItemFrame(InventoryItem item, InventoryManagementFrame parentFrame) {
        this.item = item;
        this.parentFrame = parentFrame;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        populateFields();
    }

    private void initializeComponents() {
        setTitle("Edit Inventory Item");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 400);
        setLocationRelativeTo(parentFrame);

        itemIdField = new JTextField(10);
        itemIdField.setEditable(false); 
        
        itemNameField = new JTextField(15);
        categoryField = new JTextField(15);
        priceField = new JTextField(10);
        quantityField = new JTextField(10);
        minimumAllowedField = new JTextField(10);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Edit Inventory Item", SwingConstants.CENTER);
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
        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateItem();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void populateFields() {
        itemIdField.setText(String.valueOf(item.getItemId()));
        itemNameField.setText(item.getItemName());
        categoryField.setText(item.getCategory());
        priceField.setText(String.valueOf(item.getPrice()));
        quantityField.setText(String.valueOf(item.getQuantityAdded()));
        minimumAllowedField.setText(String.valueOf(item.getMinimumAllowed()));
    }

    




    private void updateItem() {
        try {
            String itemName = itemNameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            int minimumAllowed = Integer.parseInt(minimumAllowedField.getText());

            
            if (itemName.isEmpty()) {
                FileStorageManager.getInstance().logError("Validation error: Inventory item name is empty.");
                JOptionPane.showMessageDialog(this, "Item name cannot be empty.",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (category.isEmpty()) {
                FileStorageManager.getInstance().logError("Validation error: Inventory item category is empty.");
                JOptionPane.showMessageDialog(this, "Category cannot be empty.",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (price < 0 || quantity < 0 || minimumAllowed < 0) {
                FileStorageManager.getInstance().logError("Validation error: Inventory item values must be non-negative.");
                JOptionPane.showMessageDialog(this, "Price, quantity, and minimum allowed must be non-negative.",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            
            item.setItemName(itemName);
            item.setCategory(category);
            item.setPrice(price);
            item.setQuantityAdded(quantity);
            item.setMinimumAllowed(minimumAllowed);

            
            
            DataManager.getInstance().updateInventoryItem(item);

            
            parentFrame.refreshTable();

            JOptionPane.showMessageDialog(this, "Inventory item updated successfully!");
            dispose();
        } catch (NumberFormatException ex) {
            FileStorageManager.getInstance().logError("Validation error: Inventory item numeric fields are invalid.");
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Price, Quantity, and Minimum Allowed.",
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
