package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.DataRefreshService;
import com.mycompany.project_3_v2.utils.FileStorageManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductionLinePerformanceFrame extends JFrame {
    private JTable performanceTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton evaluateButton;
    private JButton backButton;
    private DataRefreshService dataRefreshService;

    public ProductionLinePerformanceFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadPerformanceData();

        
        dataRefreshService = new DataRefreshService(4000);
        dataRefreshService.registerDataRefresh(this::loadPerformanceData);

        
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (dataRefreshService != null) {
                    dataRefreshService.stop();
                }
                dispose();
            }
        });
    }

    private void initializeComponents() {
        setTitle("Production Line Performance");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        
        String[] columnNames = {
                "Line ID",
                "Line Name",
                "Status",
                "Completion %",
                "Total Tasks",
                "Completed Tasks"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        performanceTable = new JTable(tableModel);

        refreshButton = new JButton("Refresh");
        evaluateButton = new JButton("Evaluate & Notes");
        backButton = new JButton("Back");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Production Line Performance", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Performance Overview"));
        
        JScrollPane scrollPane = new JScrollPane(performanceTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        add(tablePanel, BorderLayout.CENTER);

        
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(evaluateButton);
        buttonsPanel.add(backButton);
        add(buttonsPanel, BorderLayout.SOUTH);
        
        
 
    }

    private void setupEventHandlers() {
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadPerformanceData();
            }
        });

        evaluateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openEvaluationInterface();
            }
        });

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    




    private void loadPerformanceData() {
        
        tableModel.setRowCount(0);

        DataManager dataManager = DataManager.getInstance();
        List<ProductionLine> lines = dataManager.getAllProductionLines();
        List<com.mycompany.project_3_v2.models.Task> tasks = dataManager.getAllTasks();

        Map<Integer, Integer> totalTasksByLine = new HashMap<>();
        Map<Integer, Integer> completedTasksByLine = new HashMap<>();

        for (com.mycompany.project_3_v2.models.Task task : tasks) {
            if (task == null) {
                continue;
            }
            if (task.getStatus() == com.mycompany.project_3_v2.models.Task.enStatus.cancel) {
                continue;
            }
            int lineId = task.getProductionLineId();
            totalTasksByLine.put(lineId, totalTasksByLine.getOrDefault(lineId, 0) + 1);
            if (task.getStatus() == com.mycompany.project_3_v2.models.Task.enStatus.completed
                    || task.getCompletionPercentage() >= 100.0) {
                completedTasksByLine.put(lineId, completedTasksByLine.getOrDefault(lineId, 0) + 1);
            }
        }

        for (ProductionLine line : lines) {
            DecimalFormat df = new DecimalFormat("#.##");
            Object[] rowData = {
                line.getLineId(),
                line.getLineName(),
                line.getStatus(),
                df.format(line.getCompletionPercentage()) + "%",
                totalTasksByLine.getOrDefault(line.getLineId(), 0),
                completedTasksByLine.getOrDefault(line.getLineId(), 0)
            };
            tableModel.addRow(rowData);
        }
    }

    




    private void openEvaluationInterface() {
        int selectedRow = performanceTable.getSelectedRow();
        if (selectedRow == -1) {
            FileStorageManager.getInstance().logError("Validation error: No production line selected for evaluation.");
            JOptionPane.showMessageDialog(this, "Please select a production line to evaluate.",
                                        "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        
        int lineId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());

        
        
        ProductionLine line = DataManager.getInstance().getProductionLineById(lineId);

        if (line != null) {
            EvaluationFrame evaluationFrame = new EvaluationFrame(line);
            evaluationFrame.setVisible(true);
        } else {
            FileStorageManager.getInstance().logError("Validation error: Selected production line not found for evaluation.");
            JOptionPane.showMessageDialog(this, "Could not find the selected production line.",
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
