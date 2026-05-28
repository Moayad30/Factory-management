package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.FileStorageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ModifyLineStatusFrame extends JFrame {
    private JComboBox<String> lineSelectionComboBox;
    private JTextField lineIdField;
    private JTextField lineNameField;
    private JComboBox<String> statusComboBox;
    private JButton updateButton;
    private JButton backButton;

    public ModifyLineStatusFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Modify Production Line Status");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);

        
        lineSelectionComboBox = new JComboBox<>();
        lineSelectionComboBox.addItem("Select a Production Line...");
        loadProductionLinesIntoComboBox();

        lineIdField = new JTextField(10);
        lineIdField.setEditable(false); 
        lineIdField.setBackground(Color.LIGHT_GRAY); 
        lineNameField = new JTextField(15);
        lineNameField.setEditable(false); 

        String[] statuses = {"Active", "Inactive", "Maintenance", "Paused"};
        statusComboBox = new JComboBox<>(statuses);

        updateButton = new JButton("Update Status");
        backButton = new JButton("Back");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Modify Production Line Status", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Select Line:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(lineSelectionComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Line ID:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(lineIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(new JLabel("Line Name:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(lineNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        inputPanel.add(new JLabel("New Status:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(statusComboBox, gbc);

        add(inputPanel, BorderLayout.CENTER);

        
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.add(updateButton);
        buttonsPanel.add(backButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        
        lineSelectionComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectProductionLine();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateLineStatus();
            }
        });

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    


    private void loadProductionLinesIntoComboBox() {
        List<ProductionLine> allLines = DataManager.getInstance().getAllProductionLines();

        for (ProductionLine line : allLines) {
            lineSelectionComboBox.addItem("Line " + line.getLineId() + " - " + line.getLineName());
        }
    }

    


    private void selectProductionLine() {
        String selectedLine = (String) lineSelectionComboBox.getSelectedItem();

        if (selectedLine == null || selectedLine.equals("Select a Production Line...")) {
            
            lineIdField.setText("");
            lineNameField.setText("");
            statusComboBox.setSelectedIndex(0);
            return;
        }

        
        String[] parts = selectedLine.split(" - ", 2);
        if (parts.length >= 1) {
            String idPart = parts[0].replace("Line ", "").trim();
            try {
                int lineId = Integer.parseInt(idPart);

                
                
                ProductionLine line = DataManager.getInstance().getProductionLineById(lineId);

                if (line != null) {
                    lineIdField.setText(String.valueOf(line.getLineId()));
                    lineNameField.setText(line.getLineName());
                    statusComboBox.setSelectedItem(line.getStatus());
                }
            } catch (NumberFormatException ex) {
                FileStorageManager.getInstance().logError("Validation error: Invalid production line ID format in selection.");
                JOptionPane.showMessageDialog(this, "Error parsing line ID.",
                                            "Parse Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    




    private void updateLineStatus() {
        String lineIdText = lineIdField.getText().trim();
        String newStatus = (String) statusComboBox.getSelectedItem();

        if (lineIdText.isEmpty() || lineNameField.getText().trim().isEmpty()) {
            FileStorageManager.getInstance().logError("Validation error: Production line not selected.");
            JOptionPane.showMessageDialog(this, "Please select a production line first.",
                                        "No Line Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int lineId = Integer.parseInt(lineIdText);

            
            
            ProductionLine line = DataManager.getInstance().getProductionLineById(lineId);
            if (line != null) {
                line.setStatus(newStatus);

                
                
                DataManager.getInstance().updateProductionLine(line);
                JOptionPane.showMessageDialog(this, "Production line status updated successfully!");

                
                lineSelectionComboBox.removeAllItems();
                lineSelectionComboBox.addItem("Select a Production Line...");
                loadProductionLinesIntoComboBox();
            } else {
                FileStorageManager.getInstance().logError("Validation error: Production line not found for ID " + lineId + ".");
                JOptionPane.showMessageDialog(this, "Production line with ID " + lineId + " not found.",
                                            "Not Found", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            FileStorageManager.getInstance().logError("Validation error: Invalid production line ID input.");
            JOptionPane.showMessageDialog(this, "Error parsing line ID.",
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
