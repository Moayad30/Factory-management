//package com.mycompany.project_3_v2.views;
//
//import com.mycompany.project_3_v2.models.ProductionLine;
//import com.mycompany.project_3_v2.models.Task;
//import com.mycompany.project_3_v2.utils.DataManager;
//import com.mycompany.project_3_v2.utils.FileStorageManager;
//
//import javax.swing.*;
//import javax.swing.table.DefaultTableModel;
//import java.awt.*;
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.time.format.DateTimeParseException;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//


/* هي مندمجها ب داشبورد الخطوط
احسن منوفر وقت وشغل
لا حدا يعدل هون
*/

//public class ProductsDashboardFrame extends JFrame {
//    private JTable productsTable;
//    private DefaultTableModel tableModel;
//    private JButton viewAllProductsButton;
//    private JButton viewByLineButton;
//    private JButton viewMostDemandedButton;
//    private JComboBox<String> lineFilterComboBox;
//    private JDialog lineFilterDialog;
//    private JDialog dateRangeDialog;
//    private JTextField startDateField;
//    private JTextField endDateField;
//
//    private List<ProductionLine> allProductionLines;
//
//    public ProductsDashboardFrame() {
//        initializeComponents();
//        setupLayout();
//        setupEventHandlers();
//        loadAndDisplayData();
//    }
//
//    private void initializeComponents() {
//        setTitle("Products Dashboard");
//        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
//        setSize(1000, 700);
//        setLocationRelativeTo(null);
//
//
//        String[] columnNames = {"Product Name", "Production Line", "Quantity", "Status", "Completion Date"};
//        tableModel = new DefaultTableModel(columnNames, 0) {
//            @Override
//            public boolean isCellEditable(int row, int column) {
//                return false;
//            }
//        };
//        productsTable = new JTable(tableModel);
//
//
//        viewAllProductsButton = new JButton("View All Products");
//        viewByLineButton = new JButton("View by Production Line");
//        viewMostDemandedButton = new JButton("View Most Demanded Products");
//        JButton returnButton = new JButton("Return to Menu");
//
//
//        viewAllProductsButton.setFocusPainted(false);
//        viewByLineButton.setFocusPainted(false);
//        viewMostDemandedButton.setFocusPainted(false);
//        returnButton.setFocusPainted(false);
//
//
//        lineFilterComboBox = new JComboBox<>();
//        lineFilterComboBox.addItem("Select Line");
//
//
//        startDateField = new JTextField(10);
//        endDateField = new JTextField(10);
//
//        startDateField.setForeground(Color.GRAY);
//        startDateField.setText("YYYY-MM-DD");
//        endDateField.setForeground(Color.GRAY);
//        endDateField.setText("YYYY-MM-DD");
//
//
//        setupDateFieldPlaceholder(startDateField);
//        setupDateFieldPlaceholder(endDateField);
//
//
//        allProductionLines = DataManager.getInstance().getAllProductionLines();
//
//
//        for (ProductionLine line : allProductionLines) {
//            lineFilterComboBox.addItem("Line " + line.getLineId() + " - " + line.getLineName());
//        }
//    }
//
//    private void setupDateFieldPlaceholder(JTextField dateField) {
//        dateField.addFocusListener(new java.awt.event.FocusAdapter() {
//            public void focusGained(java.awt.event.FocusEvent evt) {
//                if (dateField.getText().equals("YYYY-MM-DD")) {
//                    dateField.setText("");
//                    dateField.setForeground(Color.BLACK);
//                }
//            }
//            public void focusLost(java.awt.event.FocusEvent evt) {
//                if (dateField.getText().isEmpty()) {
//                    dateField.setForeground(Color.GRAY);
//                    dateField.setText("YYYY-MM-DD");
//                }
//            }
//        });
//    }
//
//
//    private void setupLayout() {
//        setLayout(new BorderLayout());
//
//
//        JPanel titlePanel = new JPanel();
//        JLabel titleLabel = new JLabel("Products Dashboard", SwingConstants.CENTER);
//        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
//        titlePanel.add(titleLabel);
//        add(titlePanel, BorderLayout.NORTH);
//
//
//        JButton returnButton = new JButton("Return to Menu");
//
//
//        viewAllProductsButton.setFocusPainted(false);
//        viewByLineButton.setFocusPainted(false);
//        viewMostDemandedButton.setFocusPainted(false);
//        returnButton.setFocusPainted(false);
//
//        JPanel buttonsPanel = new JPanel(new FlowLayout());
//        buttonsPanel.add(viewAllProductsButton);
//        buttonsPanel.add(viewByLineButton);
//        buttonsPanel.add(new JLabel("Filter by Line:"));
//        buttonsPanel.add(lineFilterComboBox);
//        buttonsPanel.add(viewMostDemandedButton);
//
//        add(buttonsPanel, BorderLayout.NORTH);
//
//
//        JPanel datePanel = new JPanel();
//        datePanel.add(new JLabel("Start Date:"));
//        datePanel.add(startDateField);
//        datePanel.add(new JLabel("End Date:"));
//        datePanel.add(endDateField);
//        add(datePanel, BorderLayout.CENTER);
//
//
//        JScrollPane tableScrollPane = new JScrollPane(productsTable);
//        add(tableScrollPane, BorderLayout.CENTER);
//
//
//        JPanel returnButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
//        returnButtonPanel.add(returnButton);
//        add(returnButtonPanel, BorderLayout.SOUTH);
//
//
//        returnButton.addActionListener(e -> this.dispose());
//    }
//
//    private void setupEventHandlers() {
//
//        viewAllProductsButton.addActionListener(e -> viewAllProducts());
//
//
//        viewByLineButton.addActionListener(e -> viewByProductionLine());
//
//
//        viewMostDemandedButton.addActionListener(e -> viewMostDemandedProducts());
//    }
//
//    private void loadAndDisplayData() {
//
//        reloadProductionLinesWithTasks();
//        viewAllProducts();
//    }
//
//    private void reloadProductionLinesWithTasks() {
//
//        allProductionLines = DataManager.getInstance().getAllProductionLines();
//
//
//        List<Task> allTasks = DataManager.getInstance().getAllTasks();
//
//
//        for (ProductionLine line : allProductionLines) {
//            line.getTasks().clear();
//        }
//
//
//        for (Task task : allTasks) {
//            for (ProductionLine line : allProductionLines) {
//                if (line.getLineId() == task.getProductionLineId()) {
//                    line.addTask(task);
//                    break;
//                }
//            }
//        }
//    }
//
//    private void viewAllProducts() {
//        tableModel.setRowCount(0);
//
//
//        for (ProductionLine line : allProductionLines) {
//            for (Task task : line.getTasks()) {
//                String status = task.getCompletionPercentage() >= 100.0 ? "Completed" : "In Progress";
//                String completionDate = task.getCompletionPercentage() >= 100.0 ?
//                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "N/A";
//
//                Object[] rowData = {
//                    task.getProduct(),
//                    "Line " + line.getLineId() + " - " + line.getLineName(),
//                    task.getQuantity(),
//                    status,
//                    completionDate
//                };
//                tableModel.addRow(rowData);
//            }
//        }
//    }
//
//    private void viewByProductionLine() {
//        String selectedLine = (String) lineFilterComboBox.getSelectedItem();
//        if (selectedLine == null || selectedLine.equals("Select Line")) {
//            FileStorageManager.getInstance().logError("Validation error: No production line selected for product filter.");
//            JOptionPane.showMessageDialog(this, "Please select a production line.", "Line Required", JOptionPane.WARNING_MESSAGE);
//            return;
//        }
//
//
//        String[] parts = selectedLine.split(" - ");
//        String lineIdStr = parts[0].replace("Line ", "");
//
//        try {
//            int lineId = Integer.parseInt(lineIdStr);
//
//
//            reloadProductionLinesWithTasks();
//
//            tableModel.setRowCount(0);
//
//
//            for (ProductionLine line : allProductionLines) {
//                if (line.getLineId() == lineId) {
//                    for (Task task : line.getTasks()) {
//                        String status = task.getCompletionPercentage() >= 100.0 ? "Completed" : "In Progress";
//                        String completionDate = task.getCompletionPercentage() >= 100.0 ?
//                            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "N/A";
//
//                        Object[] rowData = {
//                            task.getProduct(),
//                            "Line " + line.getLineId() + " - " + line.getLineName(),
//                            task.getQuantity(),
//                            status,
//                            completionDate
//                        };
//                        tableModel.addRow(rowData);
//                    }
//                    break;
//                }
//            }
//        } catch (NumberFormatException e) {
//            FileStorageManager.getInstance().logError("Validation error: Invalid production line ID format in product filter.");
//            JOptionPane.showMessageDialog(this, "Invalid line ID format.", "Error", JOptionPane.ERROR_MESSAGE);
//        }
//    }
//
//    private void viewMostDemandedProducts() {
//        String startDateStr = startDateField.getText();
//        String endDateStr = endDateField.getText();
//
//
//        if (startDateStr.equals("YYYY-MM-DD") || endDateStr.equals("YYYY-MM-DD")) {
//            FileStorageManager.getInstance().logError("Validation error: Start or end date missing for most demanded products.");
//            JOptionPane.showMessageDialog(this, "Please enter both start and end dates.", "Dates Required", JOptionPane.WARNING_MESSAGE);
//            return;
//        }
//
//        try {
//            LocalDate startDate = LocalDate.parse(startDateStr);
//            LocalDate endDate = LocalDate.parse(endDateStr);
//
//            if (startDate.isAfter(endDate)) {
//                FileStorageManager.getInstance().logError("Validation error: Start date is after end date for most demanded products.");
//                JOptionPane.showMessageDialog(this, "Start date must be before end date.", "Invalid Date Range", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//
//
//            reloadProductionLinesWithTasks();
//
//
//            Map<String, Integer> productDemandCount = new HashMap<>();
//
//            for (ProductionLine line : allProductionLines) {
//                for (Task task : line.getTasks()) {
//
//
//                    String product = task.getProduct();
//                    productDemandCount.put(product, productDemandCount.getOrDefault(product, 0) + 1);
//                }
//            }
//
//
//            List<Map.Entry<String, Integer>> sortedProducts = new ArrayList<>(productDemandCount.entrySet());
//            sortedProducts.sort((a, b) -> b.getValue().compareTo(a.getValue()));
//
//
//            tableModel.setRowCount(0);
//
//            for (Map.Entry<String, Integer> entry : sortedProducts) {
//                Object[] rowData = {
//                    entry.getKey(),
//                    "All Lines",
//                    entry.getValue(),
//                    "Most Demanded",
//                    startDateStr + " to " + endDateStr
//                };
//                tableModel.addRow(rowData);
//            }
//
//        } catch (DateTimeParseException e) {
//            FileStorageManager.getInstance().logError("Validation error: Invalid date format for most demanded products.");
//            JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD format.", "Date Format Error", JOptionPane.ERROR_MESSAGE);
//        }
//    }
//}
