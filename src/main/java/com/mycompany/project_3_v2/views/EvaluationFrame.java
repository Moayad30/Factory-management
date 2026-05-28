package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.utils.DataManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EvaluationFrame extends JFrame {
    private ProductionLine line;
    private JTextField lineIdField;
    private JTextField lineNameField;
    private JTextField completionPercentageField;
    private JTextArea evaluationTextArea;
    private JTextArea notesTextArea;
    private JScrollPane evalScrollPane;
    private JScrollPane notesScrollPane;
    private JButton saveButton;
    private JButton cancelButton;

    public EvaluationFrame(ProductionLine line) {
        this.line = line;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        populateFields();
    }

    private void initializeComponents() {
        setTitle("Evaluate Production Line");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);

        lineIdField = new JTextField(10);
        lineIdField.setEditable(false);
        
        lineNameField = new JTextField(15);
        lineNameField.setEditable(false);
        
        completionPercentageField = new JTextField(10);
        completionPercentageField.setEditable(false);
        
        evaluationTextArea = new JTextArea(5, 20);
        evaluationTextArea.setWrapStyleWord(true);
        evaluationTextArea.setLineWrap(true);

        notesTextArea = new JTextArea(8, 20);
        notesTextArea.setWrapStyleWord(true);
        notesTextArea.setLineWrap(true);

        evalScrollPane = new JScrollPane(evaluationTextArea);
        notesScrollPane = new JScrollPane(notesTextArea);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Evaluate Production Line", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Line ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(lineIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Line Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(lineNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Completion %:"), gbc);
        gbc.gridx = 1;
        formPanel.add(completionPercentageField, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("Evaluation:"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.3;
        formPanel.add(evalScrollPane, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("Notes:"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.4;
        formPanel.add(notesScrollPane, gbc);

        add(formPanel, BorderLayout.CENTER);

        
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveEvaluation();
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
        lineIdField.setText(String.valueOf(line.getLineId()));
        lineNameField.setText(line.getLineName());
        completionPercentageField.setText(String.valueOf(line.getCompletionPercentage()) + "%");
        
        evaluationTextArea.setText(line.getEvaluation());
        notesTextArea.setText(line.getNotes());
    }

    




    private void saveEvaluation() {
        String evaluation = evaluationTextArea.getText().trim();
        String notes = notesTextArea.getText().trim();

        
        line.setEvaluation(evaluation);
        line.setNotes(notes);

        
        
        DataManager.getInstance().updateProductionLine(line);

        
        saveEvaluationToFile(line.getLineId(), line.getLineName(), evaluation, notes);

        JOptionPane.showMessageDialog(this, "Evaluation and notes saved successfully!");
    }

    






    private void saveEvaluationToFile(int lineId, String lineName, String evaluation, String notes) {
        try {
            
            String fileName = "evaluations_log.txt";
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timestamp = now.format(formatter);

            try (FileWriter writer = new FileWriter(fileName, true)) { 
                writer.write("=== EVALUATION RECORD ===\n");
                writer.write("Timestamp: " + timestamp + "\n");
                writer.write("Line ID: " + lineId + "\n");
                writer.write("Line Name: " + lineName + "\n");
                writer.write("Evaluation: " + evaluation + "\n");
                writer.write("Notes: " + notes + "\n");
                writer.write("------------------------\n\n");
            }
        } catch (IOException e) {
            
            try (java.io.PrintWriter errorWriter = new java.io.PrintWriter(new java.io.FileWriter("error.txt", true))) {
                errorWriter.println(LocalDateTime.now() + " - Error saving evaluation to file: " + e.getMessage());
            } catch (IOException ioException) {
                System.err.println("Could not write to error log: " + ioException.getMessage());
            }
        }
    }
}