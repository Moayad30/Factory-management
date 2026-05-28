package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.models.Task;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.DataRefreshService;
import com.mycompany.project_3_v2.utils.FileStorageManager;
import com.mycompany.project_3_v2.utils.TaskProgressWorker;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class ProductionLinesManagementFrame extends JFrame {
    private JTable tasksTable;
    private DefaultTableModel tableModel;
    private JButton addTaskButton;
    private JButton viewTaskButton;
    private JButton cancelTaskButton;
    private JComboBox<String> lineFilterComboBox;
    private JComboBox<String> statusFilterComboBox;
    private JComboBox<String> productFilterComboBox;
    private JButton refreshButton;
    private JButton clearFiltersButton;

    
    private JPanel mostDemandedPanel;
    private JTextField searchStartDateField;
    private JTextField searchEndDateField;
    private JButton findMostDemandedButton;
    private JLabel resultLabel;

    private List<ProductionLine> allProductionLines;
    private DataRefreshService dataRefreshService;
    private final ConcurrentMap<Integer, TaskProgressWorker> taskWorkers = new ConcurrentHashMap<>();
    private final ConcurrentMap<Integer, Thread> taskWorkerThreads = new ConcurrentHashMap<>();

    public ProductionLinesManagementFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadAndDisplayData();

        dataRefreshService = new DataRefreshService(4000);
        dataRefreshService.registerDataRefresh(this::refreshDataPreserveFilters);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                if (dataRefreshService != null) {
                    dataRefreshService.stop();
                }
                stopAllTaskWorkers();
            }
        });
    }

    private void initializeComponents() {
        setTitle("Production Lines Management Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        
        searchStartDateField = new JTextField(10);
        searchEndDateField = new JTextField(10);
        findMostDemandedButton = new JButton("Find Most Demanded Product");
        resultLabel = new JLabel("Most demanded product will appear here");
        resultLabel.setFont(new Font("Arial", Font.BOLD, 12));
        resultLabel.setForeground(Color.BLUE);
        viewTaskButton = new JButton("View Task Details");
        
        setupDateFieldPlaceholder(searchStartDateField, "YYYY-MM-DD");
        setupDateFieldPlaceholder(searchEndDateField, "YYYY-MM-DD");
        
        viewTaskButton.setFocusPainted(false);
        String[] columnNames = {
                "Line ID",
                "Line Name",
                "Line Status",
                "Task ID",
                "Status",
                "Quantity",
                "Completion %",
                "Product Name",
                "Start Date",
                "Delivery Date"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 3) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        tasksTable = new JTable(tableModel);
        tasksTable.setAutoCreateRowSorter(true);

        
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        for (int i = 0; i < tasksTable.getColumnCount(); i++) {
            tasksTable.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
        }

        
        addTaskButton = new JButton("Add Task");
        cancelTaskButton = new JButton("Cancel Task");
        refreshButton = new JButton("Refresh");
        clearFiltersButton = new JButton("Clear Filters");

        
        addTaskButton.setFocusPainted(false);
        cancelTaskButton.setFocusPainted(false);
        refreshButton.setFocusPainted(false);
        clearFiltersButton.setFocusPainted(false);
        findMostDemandedButton.setFocusPainted(false);

        
        lineFilterComboBox = new JComboBox<>();
        lineFilterComboBox.addItem("All Lines");

        statusFilterComboBox = new JComboBox<>();
        statusFilterComboBox.addItem("All Status");
        statusFilterComboBox.addItem("In Progress");
        statusFilterComboBox.addItem("Completed");
        statusFilterComboBox.addItem("Cancelled");

        productFilterComboBox = new JComboBox<>();
        productFilterComboBox.addItem("All Products");

    }

    private void setupLayout() {
        setLayout(new BorderLayout(5, 5));

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Production Lines Management Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        
        mostDemandedPanel = new JPanel(new GridBagLayout());
        mostDemandedPanel.setBorder(BorderFactory.createTitledBorder(
                "Find Most Demanded Product by Date Range"));
        mostDemandedPanel.setBackground(new Color(190, 191, 191));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        
        gbc.gridx = 0; gbc.gridy = 0;
        mostDemandedPanel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        mostDemandedPanel.add(searchStartDateField, gbc);

        
        gbc.gridx = 2; gbc.gridy = 0;
        mostDemandedPanel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3;
        mostDemandedPanel.add(searchEndDateField, gbc);

        
        gbc.gridx = 4; gbc.gridy = 0;
        mostDemandedPanel.add(findMostDemandedButton, gbc);

        
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        mostDemandedPanel.add(resultLabel, gbc);

        
        JPanel filtersPanel = new JPanel(new FlowLayout());
        filtersPanel.setBorder(BorderFactory.createTitledBorder("Table Filters"));
        filtersPanel.add(new JLabel("Filter by Line:"));
        filtersPanel.add(lineFilterComboBox);
        filtersPanel.add(new JLabel("Filter by Status:"));
        filtersPanel.add(statusFilterComboBox);
        filtersPanel.add(new JLabel("Filter by Product:"));
        filtersPanel.add(productFilterComboBox);
        filtersPanel.add(clearFiltersButton);

        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(mostDemandedPanel, BorderLayout.NORTH);
        topPanel.add(filtersPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Production Tasks"));
        JScrollPane tableScrollPane = new JScrollPane(tasksTable);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);

        
        JPanel bottomPanel = new JPanel(new BorderLayout());

        
        JPanel controlButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlButtonsPanel.add(addTaskButton);
        controlButtonsPanel.add(viewTaskButton);
        controlButtonsPanel.add(cancelTaskButton);
        controlButtonsPanel.add(refreshButton);
        JPanel returnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton returnButton = new JButton("Return to Menu");
        returnButton.setFocusPainted(false);
        returnButton.addActionListener(e -> this.dispose());
        returnPanel.add(returnButton);

        bottomPanel.add(controlButtonsPanel, BorderLayout.WEST);
        bottomPanel.add(returnPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        
        findMostDemandedButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findMostDemandedProduct();
            }
        });
        
        lineFilterComboBox.addActionListener(e -> applyFilters());
        statusFilterComboBox.addActionListener(e -> applyFilters());
        productFilterComboBox.addActionListener(e -> applyFilters());

        clearFiltersButton.addActionListener(e -> clearFilters());
        viewTaskButton.addActionListener(e -> openViewDialog());
        addTaskButton.addActionListener(e -> openAddTaskDialog());
        cancelTaskButton.addActionListener(e -> cancelSelectedTask());
        refreshButton.addActionListener(e -> refreshDataPreserveFilters());
    }

    
    private void findMostDemandedProduct() {
        String startDateStr = searchStartDateField.getText().trim();
        String endDateStr = searchEndDateField.getText().trim();

        
        if (startDateStr.isEmpty() || startDateStr.equals("YYYY-MM-DD") ||
                endDateStr.isEmpty() || endDateStr.equals("YYYY-MM-DD")) {
            FileStorageManager.getInstance().logError("Validation error: Start or end date missing for most demanded product search.");
            JOptionPane.showMessageDialog(this,
                    "Please enter both start and end dates.",
                    "Dates Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);

            if (startDate.isAfter(endDate)) {
                FileStorageManager.getInstance().logError("Validation error: Start date is after end date for most demanded product search.");
                JOptionPane.showMessageDialog(this,
                        "Start date must be before end date.",
                        "Invalid Date Range", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = findMostDemandedProductInRange(startDate, endDate);

            if (result != null && !result.isEmpty()) {
                resultLabel.setText("🎯 Most Demanded Product: " + result);
                resultLabel.setForeground(new Color(0, 100, 0));
            } else {
                resultLabel.setText("No products found in this date range");
                resultLabel.setForeground(Color.RED);
            }

        } catch (DateTimeParseException e) {
            FileStorageManager.getInstance().logError("Validation error: Invalid date format for most demanded product search.");
            JOptionPane.showMessageDialog(this,
                    "Invalid date format. Please use YYYY-MM-DD format (e.g., 2024-01-15).",
                    "Date Format Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private String findMostDemandedProductInRange(LocalDate startDate, LocalDate endDate) {
        Map<String, Integer> productDemand = new HashMap<>();

        
        for (ProductionLine line : allProductionLines) {
            for (Task task : line.getTasks()) {
                try {
                    LocalDate taskDate = LocalDate.parse(task.getDeliveryDate());

                    if ((taskDate.isEqual(startDate) || taskDate.isAfter(startDate)) &&
                            (taskDate.isEqual(endDate) || taskDate.isBefore(endDate))) {

                        String productName = task.getProduct();
                        int currentTotal = productDemand.getOrDefault(productName, 0);
                        productDemand.put(productName, currentTotal + task.getQuantity());
                    }
                } catch (Exception e) {
                    continue;
                }
            }
        }

        if (productDemand.isEmpty()) {
            return "";
        }

        
        String mostDemandedProduct = "";
        int maxDemand = 0;

        for (Map.Entry<String, Integer> entry : productDemand.entrySet()) {
            if (entry.getValue() > maxDemand) {
                maxDemand = entry.getValue();
                mostDemandedProduct = entry.getKey();
            }
        }

        return mostDemandedProduct + " (Total Quantity: " + maxDemand + ")";
    }

    private void loadAndDisplayData() {
        
        allProductionLines = DataManager.getInstance().getAllProductionLines();

        
        List<Task> allTasks = DataManager.getInstance().getAllTasks();

        
        for (ProductionLine line : allProductionLines) {
            line.getTasks().clear();
        }

        
        for (Task task : allTasks) {
            for (ProductionLine line : allProductionLines) {
                if (line.getLineId() == task.getProductionLineId()) {
                    line.addTask(task);
                    break;
                }
            }
        }

        
        updateLineFilterComboBox();
        updateProductFilterComboBox();

        
        loadAllTasks();

        syncTaskWorkers(allTasks);
    }

    private void refreshDataPreserveFilters() {
        String selectedLine = (String) lineFilterComboBox.getSelectedItem();
        String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
        String selectedProduct = (String) productFilterComboBox.getSelectedItem();

        loadAndDisplayData();

        restoreComboSelection(lineFilterComboBox, selectedLine);
        restoreComboSelection(statusFilterComboBox, selectedStatus);
        restoreComboSelection(productFilterComboBox, selectedProduct);

        applyFilters();
    }

    private void restoreComboSelection(JComboBox<String> comboBox, String selection) {
        if (selection == null) {
            return;
        }
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            String item = comboBox.getItemAt(i);
            if (selection.equals(item)) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void updateLineFilterComboBox() {
        lineFilterComboBox.removeAllItems();
        lineFilterComboBox.addItem("All Lines");
        for (ProductionLine line : allProductionLines) {
            lineFilterComboBox.addItem("Line " + line.getLineId() + " - " + line.getLineName());
        }
    }

    private void updateProductFilterComboBox() {
        productFilterComboBox.removeAllItems();
        productFilterComboBox.addItem("All Products");

        Set<String> uniqueProducts = new HashSet<>();
        for (ProductionLine line : allProductionLines) {
            for (Task task : line.getTasks()) {
                if (task.getProduct() != null && !task.getProduct().trim().isEmpty()) {
                    uniqueProducts.add(task.getProduct());
                }
            }
        }

        for (String product : uniqueProducts) {
            productFilterComboBox.addItem(product);
        }
    }

    private void loadAllTasks() {
        tableModel.setRowCount(0);

        for (ProductionLine line : allProductionLines) {
            for (Task task : line.getTasks()) {
                addTaskToTable(line, task);
            }
        }
    }

    private void addTaskToTable(ProductionLine line, Task task) {
        String status = task.getStatusDisplayName();
        Object[] rowData = {
                line.getLineId(),
                line.getLineName(),
                line.getStatus(),
                task.getTaskId(),
                status,
                task.getQuantity(),
                String.format("%.2f%%", task.getCompletionPercentage()),
                task.getProduct(),
                task.getStartDate(), 
                task.getDeliveryDate()
        };
        tableModel.addRow(rowData);
    }

    
    private String generateStartDateForTask(Task task) {
        if (task.getDeliveryDate() != null && !task.getDeliveryDate().isEmpty()) {
            try {
                LocalDate deliveryDate = LocalDate.parse(task.getDeliveryDate());
                LocalDate startDate = deliveryDate.minusDays(14); 
                return startDate.toString();
            } catch (Exception e) {
                return LocalDate.now().toString();
            }
        }
        return LocalDate.now().toString();
    }

    private void applyFilters() {
        tableModel.setRowCount(0);

        String selectedLine = (String) lineFilterComboBox.getSelectedItem();
        String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
        String selectedProduct = (String) productFilterComboBox.getSelectedItem();

        if (selectedLine == null || selectedStatus == null || selectedProduct == null) {
            return;
        }

        boolean filterByLine = !selectedLine.equals("All Lines");
        boolean filterByStatus = !selectedStatus.equals("All Status");
        boolean filterByProduct = !selectedProduct.equals("All Products");

        for (ProductionLine line : allProductionLines) {
            String lineDisplay = "Line " + line.getLineId() + " - " + line.getLineName();
            if (filterByLine && !lineDisplay.equals(selectedLine)) {
                continue;
            }

            for (Task task : line.getTasks()) {
                String taskStatus = task.getStatusDisplayName();
                if (filterByStatus && !taskStatus.equals(selectedStatus)) {
                    continue;
                }

                if (filterByProduct) {
                    if (task.getProduct() == null || !task.getProduct().equals(selectedProduct)) {
                        continue;
                    }
                }

                addTaskToTable(line, task);
            }
        }
    }

    private void clearFilters() {
        lineFilterComboBox.setSelectedIndex(0);
        statusFilterComboBox.setSelectedIndex(0);
        productFilterComboBox.setSelectedIndex(0);
        loadAllTasks();
    }
    private void openViewDialog()
    {
        viewTaskButton.addActionListener(e -> {
            int selectedRow = tasksTable.getSelectedRow();
            if (selectedRow >= 0) {
                final int taskId = (Integer) tableModel.getValueAt(selectedRow, 3); 
                final int lineId = (Integer) tableModel.getValueAt(selectedRow, 0); 

                Task selectedTask = null;
                for (ProductionLine line : allProductionLines) {
                    if (line.getLineId() == lineId) {
                        for (Task task : line.getTasks()) {
                            if (task.getTaskId() == taskId) {
                                selectedTask = task;
                                break;
                            }
                        }
                        break;
                    }
                }

                if (selectedTask != null) {
                    new TaskDetailsFrame(selectedTask).setVisible(true);
                }
            } else {
                FileStorageManager.getInstance().logError("Validation error: No task selected for viewing details.");
                JOptionPane.showMessageDialog(this, "Please select a task first.", "No Task Selected", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
    private void openAddTaskDialog() {
        if (allProductionLines == null || allProductionLines.isEmpty()) {
            FileStorageManager.getInstance().logError("Validation error: No production lines available when adding a task.");
            JOptionPane.showMessageDialog(this,
                    "No production lines available. Please add production lines first.",
                    "No Production Lines", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog selectionDialog = new JDialog(this, "Select Production Line", true);
        selectionDialog.setSize(400, 200);
        selectionDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel instructionLabel = new JLabel("Select Production Line:");
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(instructionLabel, gbc);

        JComboBox<String> lineSelectionBox = new JComboBox<>();
        lineSelectionBox.addItem("Select a Line...");
        for (ProductionLine line : allProductionLines) {
            lineSelectionBox.addItem("ID: " + line.getLineId() + " - " + line.getLineName());
        }

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("Select Line:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(lineSelectionBox, gbc);

        JPanel buttonPanel = new JPanel();
        JButton selectButton = new JButton("Select");
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);

        selectButton.addActionListener(e -> {
            String selected = (String) lineSelectionBox.getSelectedItem();
            if (selected == null || selected.equals("Select a Line...")) {
                FileStorageManager.getInstance().logError("Validation error: No production line selected for new task.");
                JOptionPane.showMessageDialog(selectionDialog,
                        "Please select a production line.",
                        "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String[] parts = selected.split(" - ", 2);
            if (parts.length >= 1) {
                String idPart = parts[0].replace("ID: ", "").trim();
                try {
                    int lineId = Integer.parseInt(idPart);
                    ProductionLine targetLine = null;
                    for (ProductionLine line : allProductionLines) {
                        if (line.getLineId() == lineId) {
                            targetLine = line;
                            break;
                        }
                    }

                    if (targetLine != null) {
                        openAddTaskToLine(targetLine);
                        selectionDialog.dispose();
                    } else {
                        FileStorageManager.getInstance().logError("Validation error: Production line not found for ID " + lineId + ".");
                        JOptionPane.showMessageDialog(selectionDialog,
                                "Production line with ID " + lineId + " not found.",
                                "Line Not Found", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    FileStorageManager.getInstance().logError("Validation error: Invalid production line ID format when adding task.");
                    JOptionPane.showMessageDialog(selectionDialog,
                            "Invalid Line ID format.",
                            "Invalid Input", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(e -> selectionDialog.dispose());

        selectionDialog.add(panel, BorderLayout.CENTER);
        selectionDialog.add(buttonPanel, BorderLayout.SOUTH);
        selectionDialog.setVisible(true);
    }

    private void openAddTaskToLine(ProductionLine targetLine) {
        TaskCreationFrame taskCreationFrame = new TaskCreationFrame(targetLine, this::loadAndDisplayData);
        taskCreationFrame.setLocationRelativeTo(this);
        taskCreationFrame.setVisible(true);
    }

    private void cancelSelectedTask() {
        int selectedRow = tasksTable.getSelectedRow();
        if (selectedRow < 0) {
            FileStorageManager.getInstance().logError("Validation error: No task selected for cancellation.");
            JOptionPane.showMessageDialog(this,
                    "Please select a task to cancel.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = tasksTable.convertRowIndexToModel(selectedRow);
        int taskId = (Integer) tableModel.getValueAt(modelRow, 3);
        int lineId = (Integer) tableModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel task ID: " + taskId + " on line ID: " + lineId + "?",
                "Confirm Cancel Task",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean taskFound = false;

        for (ProductionLine line : allProductionLines) {
            if (line.getLineId() != lineId) continue;

            for (Task task : line.getTasks()) {
                if (task.getTaskId() == taskId) {
                    if (task.getStatus() == Task.enStatus.completed || task.getCompletionPercentage() >= 100.0) {
                        FileStorageManager.getInstance().logError("Validation error: Attempted to cancel completed task ID " + taskId + ".");
                        JOptionPane.showMessageDialog(this,
                                "This task is already completed and cannot be cancelled.",
                                "Cancel Not Allowed", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    task.setStatus(Task.enStatus.cancel);

                    DataManager.getInstance().updateTask(task);
                    stopTaskWorker(taskId);

                    line.updateCompletionPercentage();
                    DataManager.getInstance().updateProductionLine(line);

                    taskFound = true;
                    break;
                }
            }

            break;
        }

        if (!taskFound) {
            FileStorageManager.getInstance().logError("Validation error: Task not found for cancellation. Task ID " + taskId + ", Line ID " + lineId + ".");
            JOptionPane.showMessageDialog(this,
                    "Task ID " + taskId + " was not found on line ID " + lineId + ".",
                    "Task Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loadAndDisplayData();
    }

    private void syncTaskWorkers(List<Task> allTasks) {
        Map<Integer, Boolean> lineActiveMap = new HashMap<>();
        if (allProductionLines != null) {
            for (ProductionLine line : allProductionLines) {
                lineActiveMap.put(line.getLineId(), isLineActive(line.getStatus()));
            }
        }

        Set<Integer> activeTaskIds = new HashSet<>();

        for (Task task : allTasks) {
            if (task == null) {
                continue;
            }
            if (task.getTaskId() <= 0 || task.getProductionLineId() <= 0) {
                continue;
            }
            boolean lineActive = lineActiveMap.getOrDefault(task.getProductionLineId(), false);
            if (task.getStatus() == Task.enStatus.inProgress && task.getCompletionPercentage() < 100.0 && lineActive) {
                activeTaskIds.add(task.getTaskId());
                startTaskWorker(task);
            } else {
                stopTaskWorker(task.getTaskId());
            }
        }

        for (Integer taskId : new ArrayList<>(taskWorkers.keySet())) {
            if (!activeTaskIds.contains(taskId)) {
                stopTaskWorker(taskId);
            }
        }
    }

    private boolean isLineActive(String status) {
        if (status == null) {
            return false;
        }
        return "Active".equalsIgnoreCase(status.trim());
    }

    private void startTaskWorker(Task task) {
        if (taskWorkers.containsKey(task.getTaskId())) {
            return;
        }

        TaskProgressWorker worker = new TaskProgressWorker(
                task.getTaskId(),
                task.getProductionLineId(),
                new TaskProgressWorker.TaskProgressListener() {
                    @Override
                    public void onProgressUpdated(int taskId, int lineId, double completionPercentage, String statusDisplayName) {
                        updateTaskRow(taskId, lineId, completionPercentage, statusDisplayName);
                    }

                    @Override
                    public void onTaskStopped(int taskId, int lineId, String statusDisplayName) {
                        removeTaskWorker(taskId);
                        if (statusDisplayName != null && !statusDisplayName.isEmpty()) {
                            updateTaskRow(taskId, lineId, null, statusDisplayName);
                        }
                    }
                }
        );

        Thread thread = new Thread(worker, "task-progress-" + task.getTaskId());
        thread.setDaemon(true);
        taskWorkers.put(task.getTaskId(), worker);
        taskWorkerThreads.put(task.getTaskId(), thread);
        thread.start();
    }

    private void updateTaskRow(int taskId, int lineId, Double completionPercentage, String statusDisplayName) {
        SwingUtilities.invokeLater(() -> {
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                Object rowTaskId = tableModel.getValueAt(row, 3);
                Object rowLineId = tableModel.getValueAt(row, 0);
                if (!(rowTaskId instanceof Integer) || !(rowLineId instanceof Integer)) {
                    continue;
                }
                if (((Integer) rowTaskId) == taskId && ((Integer) rowLineId) == lineId) {
                    if (statusDisplayName != null && !statusDisplayName.isEmpty()) {
                        tableModel.setValueAt(statusDisplayName, row, 4);
                    }
                    if (completionPercentage != null) {
                        tableModel.setValueAt(String.format("%.2f%%", completionPercentage), row, 6);
                    }
                    break;
                }
            }
        });
    }

    private void stopTaskWorker(int taskId) {
        TaskProgressWorker worker = taskWorkers.remove(taskId);
        if (worker != null) {
            worker.stop();
        }
        Thread thread = taskWorkerThreads.remove(taskId);
        if (thread != null) {
            thread.interrupt();
        }
    }

    private void removeTaskWorker(int taskId) {
        taskWorkers.remove(taskId);
        taskWorkerThreads.remove(taskId);
    }

    private void stopAllTaskWorkers() {
        for (Integer taskId : new ArrayList<>(taskWorkers.keySet())) {
            stopTaskWorker(taskId);
        }
    }


    
    private void setupDateFieldPlaceholder(JTextField dateField, String placeholder) {
        dateField.setForeground(Color.GRAY);
        dateField.setText(placeholder);
        dateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (dateField.getText().equals(placeholder)) {
                    dateField.setText("");
                    dateField.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (dateField.getText().isEmpty()) {
                    dateField.setForeground(Color.GRAY);
                    dateField.setText(placeholder);
                }
            }
        });
    }
}
