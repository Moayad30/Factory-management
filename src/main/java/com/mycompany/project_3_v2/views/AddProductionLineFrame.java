package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.IdGenerator;
import com.mycompany.project_3_v2.utils.FileStorageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class AddProductionLineFrame extends JFrame {
    private JPanel linesContainerPanel;
    private List<LineFormPanel> lineFormPanels;
    private JButton saveButton;
    private JButton backButton;
    private JButton addLineButton;

    
    private class LineFormPanel extends JPanel {
        private JTextField lineIdField;
        private JTextField lineNameField;
        private JButton removeButton;

        public LineFormPanel() {
            setLayout(new BorderLayout());

            JPanel linePanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0;
            linePanel.add(new JLabel("Line ID:"), gbc);
            gbc.gridx = 1;
            lineIdField = new JTextField(8);
            lineIdField.setEditable(false);
            lineIdField.setBackground(Color.LIGHT_GRAY);
            lineIdField.setText(" ");
            linePanel.add(lineIdField, gbc);

            gbc.gridx = 2; gbc.gridy = 0;
            linePanel.add(new JLabel("Line Name:"), gbc);
            gbc.gridx = 3;
            lineNameField = new JTextField(15);
            linePanel.add(lineNameField, gbc);

            gbc.gridx = 4; gbc.gridy = 0;
            removeButton = new JButton("Remove");
            removeButton.setFocusPainted(false);
            linePanel.add(removeButton, gbc);

            add(linePanel, BorderLayout.CENTER);

            
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(5, 5, 5, 5),
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1)
            ));
        }

        public String getLineId() { return lineIdField.getText().trim(); }
        public String getLineName() { return lineNameField.getText().trim(); }
        public JButton getRemoveButton() { return removeButton; }
        public void setLineId(String id) { lineIdField.setText(id); }
        public void setLineName(String name) { lineNameField.setText(name); }
        public void clearLineName() { lineNameField.setText(""); }
        public JTextField getLineNameField() { return lineNameField; }
    }

    public AddProductionLineFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        addNewLineForm(); 
    }

    private void initializeComponents() {
        setTitle("Add Production Lines");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        linesContainerPanel = new JPanel();
        linesContainerPanel.setLayout(new BoxLayout(linesContainerPanel, BoxLayout.Y_AXIS));
        lineFormPanels = new ArrayList<>();

        saveButton = new JButton("Save All Lines");
        backButton = new JButton("Back");
        addLineButton = new JButton("Add New Line");

        
        saveButton.setFocusPainted(false);
        backButton.setFocusPainted(false);
        addLineButton.setFocusPainted(false);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Add New Production Lines", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel mainPanel = new JPanel(new BorderLayout());

        
        JPanel linesPanel = new JPanel(new BorderLayout());
        linesPanel.setBorder(BorderFactory.createTitledBorder("Production Lines"));

        JScrollPane scrollPane = new JScrollPane(linesContainerPanel);
        scrollPane.setPreferredSize(new Dimension(750, 300));
        linesPanel.add(scrollPane, BorderLayout.CENTER);

        
        JPanel addButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButtonPanel.add(addLineButton);
        linesPanel.add(addButtonPanel, BorderLayout.SOUTH);

        mainPanel.add(linesPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addLineButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addNewLineForm();
            }
        });

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveAllLines();
            }
        });

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    


    private void addNewLineForm() {
        LineFormPanel linePanel = new LineFormPanel();
        lineFormPanels.add(linePanel);

        
        linePanel.getRemoveButton().addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to remove this line?",
                    "Confirm Remove",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                linesContainerPanel.remove(linePanel);
                lineFormPanels.remove(linePanel);
                linesContainerPanel.revalidate();
                linesContainerPanel.repaint();
            }
        });

        linesContainerPanel.add(linePanel);
        linesContainerPanel.revalidate();
        linesContainerPanel.repaint();

        
        SwingUtilities.invokeLater(() -> {
            linePanel.getLineNameField().requestFocusInWindow();
        });
    }

    


    private void saveAllLines() {
        try {
            if (lineFormPanels.isEmpty()) {
                FileStorageManager.getInstance().logError("Validation error: No production lines to save.");
                JOptionPane.showMessageDialog(this, "No production lines to save.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean allValid = true;
            List<ProductionLine> linesToSave = new ArrayList<>();
            List<String> lineNames = new ArrayList<>();

            
            for (LineFormPanel linePanel : lineFormPanels) {
                String lineName = linePanel.getLineName();

                if (lineName.isEmpty()) {
                    FileStorageManager.getInstance().logError("Validation error: Production line name is empty.");
                    JOptionPane.showMessageDialog(this,
                            "Line Name is required for all lines.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    allValid = false;
                    break;
                }

                
                if (lineNames.contains(lineName.toLowerCase())) {
                    FileStorageManager.getInstance().logError("Validation error: Duplicate production line name '" + lineName + "'.");
                    JOptionPane.showMessageDialog(this,
                            "Line name '" + lineName + "' is already used. Please use a unique name.",
                            "Duplicate Name", JOptionPane.ERROR_MESSAGE);
                    allValid = false;
                    break;
                }

                lineNames.add(lineName.toLowerCase());
            }

            if (!allValid) return;

            
            DataManager dataManager = DataManager.getInstance();
            int savedCount = 0;
            StringBuilder successMessage = new StringBuilder();

            for (LineFormPanel linePanel : lineFormPanels) {
                String lineName = linePanel.getLineName();

                
                int lineId = IdGenerator.generateNextProductionLineId();

                ProductionLine line = new ProductionLine(lineId, lineName);
                line.setStatus("Active");

                dataManager.addProductionLine(line);
                savedCount++;
                successMessage.append("- Line '").append(lineName)
                        .append("' with ID: ").append(lineId)
                        .append("\n");

                
                linePanel.setLineId(String.valueOf(lineId));
            }

            if (savedCount > 0) {
                String message = savedCount + " production line(s) saved successfully!\n\n" +
                        "Saved lines:\n" + successMessage.toString();

                int option = JOptionPane.showConfirmDialog(this,
                        message + "\nDo you want to add more lines?",
                        "Success",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);

                if (option == JOptionPane.YES_OPTION) {
                    
                    linesContainerPanel.removeAll();
                    lineFormPanels.clear();
                    linesContainerPanel.revalidate();
                    linesContainerPanel.repaint();

                    
                    SwingUtilities.invokeLater(() -> {
                        addNewLineForm();
                    });
                } else {
                    
                    dispose();
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "No lines were saved. Please check your inputs.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Error saving production lines: " + ex.getMessage());
            JOptionPane.showMessageDialog(this,
                    "An error occurred while saving: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    

//
//    private boolean hasUnsavedData() {
//        for (LineFormPanel linePanel : lineFormPanels) {
//            if (!linePanel.getLineName().isEmpty()) {
//                return true;
//            }
//        }
//        return false;
//    }
}
