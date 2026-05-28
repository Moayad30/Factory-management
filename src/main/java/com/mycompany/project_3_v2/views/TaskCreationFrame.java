package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.InventoryItem;
import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.models.RawMaterial;
import com.mycompany.project_3_v2.models.Task;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.FileStorageManager;
import com.mycompany.project_3_v2.utils.IdGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskCreationFrame extends JFrame {
    private final ProductionLine productionLine;
    private final Runnable onTaskCreatedCallback;

    private JTextField productNameField;
    private JTextField quantityField;     
    private JTextField dueDateField;
    private JTextField clientField;
    private JTextField lineIdField;
    private JTextField lineNameField;
    private JTextField taskIdField;

    
    private JTable rawMaterialsTable;
    private DefaultTableModel rawMaterialsTableModel;
    private JComboBox<InventoryItem> materialComboBox;
    private JTextField quantityNeededField;  
    private JButton addMaterialButton;
    private JButton removeMaterialButton;

    
    private Integer lockedTaskQuantity = null;

    private static final int MAX_TEXT_LENGTH = 150;

    
    private static final DateTimeFormatter STRICT_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public TaskCreationFrame(ProductionLine productionLine, Runnable onTaskCreatedCallback) {
        if (productionLine == null) {
            throw new IllegalArgumentException("productionLine cannot be null");
        }
        this.productionLine = productionLine;
        this.onTaskCreatedCallback = onTaskCreatedCallback;

        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Create New Task - Line: " + productionLine.getLineId() + " - " + safeString(productionLine.getLineName()));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setAlwaysOnTop(true);
        setResizable(true);

        lineIdField = new JTextField(String.valueOf(productionLine.getLineId()), 20);
        lineIdField.setEditable(false);
        lineIdField.setBackground(Color.LIGHT_GRAY);

        lineNameField = new JTextField(safeString(productionLine.getLineName()), 20);
        lineNameField.setEditable(false);
        lineNameField.setBackground(Color.LIGHT_GRAY);

        taskIdField = new JTextField(10);
        taskIdField.setEditable(false);
        taskIdField.setBackground(Color.LIGHT_GRAY);

        productNameField = new JTextField(20);
        quantityField = new JTextField(10);
        clientField = new JTextField(20);

        
        applyDigitsOnlyFilter(quantityField);

        dueDateField = new JTextField(10);
        dueDateField.setForeground(Color.GRAY);
        dueDateField.setText("YYYY-MM-DD");
        dueDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (dueDateField.getText().equals("YYYY-MM-DD")) {
                    dueDateField.setText("");
                    dueDateField.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (dueDateField.getText().isEmpty()) {
                    dueDateField.setForeground(Color.GRAY);
                    dueDateField.setText("YYYY-MM-DD");
                }
            }
        });

        
        String[] columnNames = {"Material ID", "Material Name", "Category", "Unit Price", "Total Quantity Needed", "Total Cost"};
        rawMaterialsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Integer.class;
                    case 3: return Double.class;
                    case 4: return Integer.class;
                    case 5: return Double.class;
                    default: return String.class;
                }
            }
        };

        rawMaterialsTable = new JTable(rawMaterialsTableModel);

        materialComboBox = new JComboBox<>();
        quantityNeededField = new JTextField(8); 
        applyDigitsOnlyFilter(quantityNeededField);

        populateMaterialComboBox();

        addMaterialButton = new JButton("Add Material");
        removeMaterialButton = new JButton("Remove Material");
        addMaterialButton.setFocusPainted(false);
        removeMaterialButton.setFocusPainted(false);
    }

    private void populateMaterialComboBox() {
        materialComboBox.removeAllItems();

        try {
            DataManager dataManager = DataManager.getInstance();
            List<InventoryItem> inventoryItems = dataManager.getAllInventoryItems();

            if (inventoryItems != null) {
                for (InventoryItem item : inventoryItems) {
                    if (item != null) {
                        materialComboBox.addItem(item);
                    }
                }
            }
        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Failed to load inventory items: " + safeError(ex));
            JOptionPane.showMessageDialog(this,
                    "Failed to load inventory items.\n" + safeError(ex),
                    "Inventory Load Error", JOptionPane.ERROR_MESSAGE);
        }

        materialComboBox.insertItemAt(null, 0);
        materialComboBox.setSelectedIndex(0);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Create New Task for Line: " + productionLine.getLineId() + " - " + safeString(productionLine.getLineName()));
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel basicInfoPanel = new JPanel(new GridBagLayout());
        basicInfoPanel.setBorder(BorderFactory.createTitledBorder("Basic Task Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        basicInfoPanel.add(new JLabel("Production Line ID:"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(lineIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        basicInfoPanel.add(new JLabel("Production Line Name:"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(lineNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        basicInfoPanel.add(new JLabel("Task ID:"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(taskIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        basicInfoPanel.add(new JLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(productNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        basicInfoPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(quantityField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        basicInfoPanel.add(new JLabel("Client:"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(clientField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        basicInfoPanel.add(new JLabel("Delivery Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        basicInfoPanel.add(dueDateField, gbc);

        mainPanel.add(basicInfoPanel, BorderLayout.NORTH);

        JPanel rawMaterialsPanel = new JPanel(new BorderLayout());
        rawMaterialsPanel.setBorder(BorderFactory.createTitledBorder("Raw Materials Needed"));

        JPanel materialsSelectionPanel = new JPanel(new GridBagLayout());
        GridBagConstraints matGbc = new GridBagConstraints();
        matGbc.insets = new Insets(5, 5, 5, 5);
        matGbc.anchor = GridBagConstraints.WEST;

        matGbc.gridx = 0; matGbc.gridy = 0;
        materialsSelectionPanel.add(new JLabel("Available Materials:"), matGbc);
        matGbc.gridx = 1;
        materialsSelectionPanel.add(materialComboBox, matGbc);

        JPanel quantityPanel = new JPanel(new GridBagLayout());
        GridBagConstraints qtyGbc = new GridBagConstraints();
        qtyGbc.insets = new Insets(5, 5, 5, 5);
        qtyGbc.anchor = GridBagConstraints.WEST;

        qtyGbc.gridx = 0; qtyGbc.gridy = 0;
        quantityPanel.add(new JLabel("Quantity Needed (per product):"), qtyGbc);
        qtyGbc.gridx = 1;
        quantityPanel.add(quantityNeededField, qtyGbc);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonsPanel.add(addMaterialButton);
        buttonsPanel.add(removeMaterialButton);

        JPanel inputMainPanel = new JPanel(new BorderLayout());
        inputMainPanel.add(materialsSelectionPanel, BorderLayout.NORTH);
        inputMainPanel.add(quantityPanel, BorderLayout.CENTER);
        inputMainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        rawMaterialsPanel.add(inputMainPanel, BorderLayout.NORTH);

        JScrollPane tableScrollPane = new JScrollPane(rawMaterialsTable);
        rawMaterialsPanel.add(tableScrollPane, BorderLayout.CENTER);

        mainPanel.add(rawMaterialsPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton createButton = new JButton("Create Task");
        JButton cancelButton = new JButton("Cancel");
        createButton.setFocusPainted(false);
        cancelButton.setFocusPainted(false);

        buttonPanel.add(createButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> createNewTask());
        cancelButton.addActionListener(e -> dispose());
    }

    private void setupEventHandlers() {
        dueDateField.addActionListener(e -> createNewTask());
        addMaterialButton.addActionListener(e -> addRawMaterial());
        removeMaterialButton.addActionListener(e -> removeSelectedMaterial());
    }

    




    private void addRawMaterial() {
        InventoryItem selectedItem = (InventoryItem) materialComboBox.getSelectedItem();
        if (selectedItem == null) {
            logValidationError("No material selected for task.");
            JOptionPane.showMessageDialog(this, "Please select a material from the list.",
                    "Material Selection Required", JOptionPane.WARNING_MESSAGE);
            materialComboBox.requestFocus();
            return;
        }

        if (selectedItem.getItemId() <= 0) {
            logValidationError("Selected material has an invalid ID.");
            JOptionPane.showMessageDialog(this, "Selected material has an invalid ID.",
                    "Invalid Material", JOptionPane.ERROR_MESSAGE);
            materialComboBox.requestFocus();
            return;
        }

        
        Integer taskQuantity = parsePositiveInt(quantityField.getText().trim());
        if (taskQuantity == null) {
            logValidationError("Invalid task quantity before adding raw materials.");
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid positive Task Quantity before adding raw materials.",
                    "Task Quantity Required", JOptionPane.WARNING_MESSAGE);
            quantityField.requestFocus();
            return;
        }

        
        if (lockedTaskQuantity != null && !lockedTaskQuantity.equals(taskQuantity)) {
            logValidationError("Task quantity changed after raw materials were added.");
            JOptionPane.showMessageDialog(this,
                    "Task Quantity cannot be changed after adding raw materials.\n" +
                            "Remove all raw materials first to change quantity.",
                    "Quantity Locked", JOptionPane.WARNING_MESSAGE);
            quantityField.setText(String.valueOf(lockedTaskQuantity));
            return;
        }

        
        Integer perProductNeeded = parsePositiveInt(quantityNeededField.getText().trim());
        if (perProductNeeded == null) {
            logValidationError("Invalid quantity needed per product.");
            JOptionPane.showMessageDialog(this, "Please enter a valid positive quantity needed per product.",
                    "Invalid Quantity Needed", JOptionPane.ERROR_MESSAGE);
            quantityNeededField.requestFocus();
            return;
        }

        
        long totalNeededLong = (long) perProductNeeded * (long) taskQuantity;
        if (totalNeededLong > Integer.MAX_VALUE) {
            logValidationError("Total required quantity overflow for raw material.");
            JOptionPane.showMessageDialog(this, "Total required quantity is too large.",
                    "Quantity Overflow", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int totalNeeded = (int) totalNeededLong;

        DataManager dataManager;
        try {
            dataManager = DataManager.getInstance();
        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Data manager unavailable while adding raw materials: " + safeError(ex));
            JOptionPane.showMessageDialog(this,
                    "Data manager is not available.\n" + safeError(ex),
                    "System Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        InventoryItem inventoryItem;
        try {
            inventoryItem = dataManager.getInventoryItemById(selectedItem.getItemId());
        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Failed to read inventory item for material ID " + selectedItem.getItemId() + ": " + safeError(ex));
            JOptionPane.showMessageDialog(this,
                    "Failed to read inventory item.\n" + safeError(ex),
                    "Inventory Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (inventoryItem == null) {
            logValidationError("Selected material not found in inventory.");
            JOptionPane.showMessageDialog(this, "The selected material does not exist in inventory.",
                    "Material Not Found", JOptionPane.ERROR_MESSAGE);
            materialComboBox.requestFocus();
            return;
        }

        
        if (inventoryItem.getMinimumAllowed() < 0 || inventoryItem.getQuantityAdded() < 0) {
            logValidationError("Inventory data has negative quantities for material '" + safeString(inventoryItem.getItemName()) + "'.");
            JOptionPane.showMessageDialog(this,
                    "Inventory data for '" + safeString(inventoryItem.getItemName()) + "' is invalid (negative quantities).",
                    "Invalid Inventory Data", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (inventoryItem.getPrice() < 0) {
            logValidationError("Inventory data has negative price for material '" + safeString(inventoryItem.getItemName()) + "'.");
            JOptionPane.showMessageDialog(this,
                    "Inventory data for '" + safeString(inventoryItem.getItemName()) + "' is invalid (negative price).",
                    "Invalid Inventory Data", JOptionPane.ERROR_MESSAGE);
            return;
        }

        
        int existingRowIndex = -1;
        int alreadyInTable = 0;
        for (int r = 0; r < rawMaterialsTableModel.getRowCount(); r++) {
            Integer rowMaterialId = safeToInteger(rawMaterialsTableModel.getValueAt(r, 0));
            if (rowMaterialId != null && rowMaterialId == inventoryItem.getItemId()) {
                existingRowIndex = r;
                Integer existingQty = safeToInteger(rawMaterialsTableModel.getValueAt(r, 4));
                alreadyInTable = (existingQty != null ? existingQty : 0);
                break;
            }
        }

        long mergedTotalLong = (long) alreadyInTable + (long) totalNeeded;
        if (mergedTotalLong > Integer.MAX_VALUE) {
            logValidationError("Merged total quantity overflow for material '" + safeString(inventoryItem.getItemName()) + "'.");
            JOptionPane.showMessageDialog(this, "Merged total quantity is too large.",
                    "Quantity Overflow", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int newTotalForThisMaterial = (int) mergedTotalLong;

        if (inventoryItem.getQuantityAdded() - newTotalForThisMaterial < inventoryItem.getMinimumAllowed()) {
            logValidationError("Insufficient inventory for material '" + safeString(inventoryItem.getItemName()) + "'.");
            JOptionPane.showMessageDialog(this,
                    "Insufficient inventory for material '" + safeString(inventoryItem.getItemName()) + "'.\n" +
                            "Current quantity: " + inventoryItem.getQuantityAdded() + "\n" +
                            "Already allocated in this task: " + alreadyInTable + "\n" +
                            "Additional required: " + totalNeeded + " (=" + perProductNeeded + " per product × " + taskQuantity + " products)\n" +
                            "Minimum allowed: " + inventoryItem.getMinimumAllowed() + "\n" +
                            "Available for use: " + (inventoryItem.getQuantityAdded() - inventoryItem.getMinimumAllowed()),
                    "Insufficient Inventory", JOptionPane.ERROR_MESSAGE);
            quantityNeededField.requestFocus();
            return;
        }

        double totalCost = inventoryItem.getPrice() * newTotalForThisMaterial;

        if (existingRowIndex >= 0) {
            rawMaterialsTableModel.setValueAt(newTotalForThisMaterial, existingRowIndex, 4);
            rawMaterialsTableModel.setValueAt(totalCost, existingRowIndex, 5);
        } else {
            Object[] rowData = {
                    inventoryItem.getItemId(),
                    safeString(inventoryItem.getItemName()),
                    safeString(inventoryItem.getCategory()),
                    inventoryItem.getPrice(),
                    totalNeeded,
                    inventoryItem.getPrice() * totalNeeded
            };
            rawMaterialsTableModel.addRow(rowData);
        }

        
        if (lockedTaskQuantity == null) {
            lockedTaskQuantity = taskQuantity;
        }
        quantityField.setEditable(false);
        quantityField.setBackground(Color.LIGHT_GRAY);

        
        materialComboBox.setSelectedIndex(0);
        quantityNeededField.setText("");
        materialComboBox.requestFocus();
    }

    private void removeSelectedMaterial() {
        int selectedRow = rawMaterialsTable.getSelectedRow();
        if (selectedRow >= 0) {
            rawMaterialsTableModel.removeRow(selectedRow);

            
            if (rawMaterialsTableModel.getRowCount() == 0) {
                quantityField.setEditable(true);
                quantityField.setBackground(Color.WHITE);
                lockedTaskQuantity = null;
            }
        } else {
            logValidationError("No raw material selected for removal.");
            JOptionPane.showMessageDialog(this, "Please select a raw material to remove.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void createNewTask() {
        String productName = productNameField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String clientText = clientField.getText().trim();
        String dueDateString = dueDateField.getText().trim();

        
        if (rawMaterialsTableModel.getRowCount() == 0) {
            logValidationError("Raw materials required before creating task.");
            JOptionPane.showMessageDialog(this,
                    "You must add at least one raw material before creating a task.",
                    "Raw Materials Required", JOptionPane.WARNING_MESSAGE);
            materialComboBox.requestFocus();
            return;
        }

        
        if (productName.isEmpty()) {
            logValidationError("Product name is empty.");
            JOptionPane.showMessageDialog(this, "Please enter a product name.",
                    "Product Name Required", JOptionPane.WARNING_MESSAGE);
            productNameField.requestFocus();
            return;
        }
        if (productName.length() > MAX_TEXT_LENGTH) {
            logValidationError("Product name exceeds max length.");
            JOptionPane.showMessageDialog(this, "Product name is too long (max " + MAX_TEXT_LENGTH + " characters).",
                    "Invalid Product Name", JOptionPane.ERROR_MESSAGE);
            productNameField.requestFocus();
            return;
        }

        Integer quantity = parsePositiveInt(quantityText);
        if (quantity == null) {
            logValidationError("Invalid task quantity.");
            JOptionPane.showMessageDialog(this, "Please enter a valid positive quantity.",
                    "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
            quantityField.requestFocus();
            return;
        }

        
        if (lockedTaskQuantity != null && !lockedTaskQuantity.equals(quantity)) {
            logValidationError("Task quantity inconsistent with locked raw materials quantity.");
            JOptionPane.showMessageDialog(this,
                    "Task Quantity is inconsistent with raw materials calculations.\n" +
                            "Remove all raw materials and re-add them after setting the correct quantity.",
                    "Quantity Inconsistent", JOptionPane.ERROR_MESSAGE);
            quantityField.setText(String.valueOf(lockedTaskQuantity));
            return;
        }

        if (clientText.isEmpty()) {
            logValidationError("Client name is empty.");
            JOptionPane.showMessageDialog(this, "Please enter the client name.",
                    "Client Name Required", JOptionPane.WARNING_MESSAGE);
            clientField.requestFocus();
            return;
        }
        if (clientText.length() > MAX_TEXT_LENGTH) {
            logValidationError("Client name exceeds max length.");
            JOptionPane.showMessageDialog(this, "Client name is too long (max " + MAX_TEXT_LENGTH + " characters).",
                    "Invalid Client Name", JOptionPane.ERROR_MESSAGE);
            clientField.requestFocus();
            return;
        }

        
        LocalDate dueDate = null;
        if (!dueDateString.isEmpty() && !dueDateString.equals("YYYY-MM-DD")) {
            try {
                dueDate = LocalDate.parse(dueDateString, STRICT_DATE_FORMATTER);
                if (dueDate.isBefore(LocalDate.now())) {
                    logValidationError("Delivery date is in the past.");
                    JOptionPane.showMessageDialog(this, "Delivery date cannot be in the past.",
                            "Invalid Delivery Date", JOptionPane.ERROR_MESSAGE);
                    dueDateField.requestFocus();
                    return;
                }
            } catch (DateTimeParseException e) {
                logValidationError("Invalid delivery date format: " + dueDateString + ".");
                JOptionPane.showMessageDialog(this, "Please enter a valid date in YYYY-MM-DD format.",
                        "Invalid Date Format", JOptionPane.ERROR_MESSAGE);
                dueDateField.requestFocus();
                return;
            }
        }

        
        if (!validateRawMaterialsTable()) {
            return;
        }

        int taskId;
        try {
            taskId = IdGenerator.generateNextTaskId();
            if (taskId <= 0) {
                FileStorageManager.getInstance().logError("Generated task ID is invalid.");
                JOptionPane.showMessageDialog(this, "Generated Task ID is invalid.",
                        "ID Generation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Failed to generate task ID: " + safeError(ex));
            JOptionPane.showMessageDialog(this,
                    "Failed to generate Task ID.\n" + safeError(ex),
                    "ID Generation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Task newTask = new Task(
                taskId,
                productName,
                quantity,
                clientText,
                dueDate != null ? dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : ""
        );
        newTask.setProductionLineId(productionLine.getLineId());

        DataManager dataManager;
        try {
            dataManager = DataManager.getInstance();
        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Data manager unavailable while creating task: " + safeError(ex));
            JOptionPane.showMessageDialog(this,
                    "Data manager is not available.\n" + safeError(ex),
                    "System Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        
        for (int i = 0; i < rawMaterialsTableModel.getRowCount(); i++) {
            Integer materialId = safeToInteger(rawMaterialsTableModel.getValueAt(i, 0));
            Integer totalQuantityNeeded = safeToInteger(rawMaterialsTableModel.getValueAt(i, 4));

            if (materialId == null || materialId <= 0 || totalQuantityNeeded == null || totalQuantityNeeded <= 0) {
                logValidationError("Raw materials table has invalid data at row " + (i + 1) + ".");
                JOptionPane.showMessageDialog(this,
                        "Raw materials table contains invalid data. Please remove and re-add materials.",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return;
            }

            InventoryItem inventoryItem;
            try {
                inventoryItem = dataManager.getInventoryItemById(materialId);
            } catch (Exception ex) {
                FileStorageManager.getInstance().logError("Failed to read inventory item for material ID " + materialId + ": " + safeError(ex));
                JOptionPane.showMessageDialog(this,
                        "Failed to read inventory item.\n" + safeError(ex),
                        "Inventory Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (inventoryItem == null) {
                logValidationError("Material not found in inventory for ID " + materialId + ".");
                JOptionPane.showMessageDialog(this,
                        "Material with ID " + materialId + " not found in inventory.",
                        "Material Not Found", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (inventoryItem.getMinimumAllowed() < 0 || inventoryItem.getQuantityAdded() < 0) {
                logValidationError("Inventory data has negative quantities for material '" + safeString(inventoryItem.getItemName()) + "'.");
                JOptionPane.showMessageDialog(this,
                        "Inventory data for '" + safeString(inventoryItem.getItemName()) + "' is invalid (negative quantities).",
                        "Invalid Inventory Data", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (inventoryItem.getQuantityAdded() - totalQuantityNeeded < inventoryItem.getMinimumAllowed()) {
                logValidationError("Insufficient inventory for material '" + safeString(inventoryItem.getItemName()) + "'.");
                JOptionPane.showMessageDialog(this,
                        "Insufficient inventory for material '" + safeString(inventoryItem.getItemName()) + "'.\n" +
                                "Current quantity: " + inventoryItem.getQuantityAdded() + "\n" +
                                "Required (total): " + totalQuantityNeeded + "\n" +
                                "Minimum allowed: " + inventoryItem.getMinimumAllowed() + "\n" +
                                "Available for use: " + (inventoryItem.getQuantityAdded() - inventoryItem.getMinimumAllowed()),
                        "Insufficient Inventory", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        
        
        Map<Integer, Integer> originalQuantities = new HashMap<>();

        try {
            for (int i = 0; i < rawMaterialsTableModel.getRowCount(); i++) {
                Integer materialIdObj = safeToInteger(rawMaterialsTableModel.getValueAt(i, 0));
                Integer totalQtyObj = safeToInteger(rawMaterialsTableModel.getValueAt(i, 4));
                Double unitPriceObj = safeToDouble(rawMaterialsTableModel.getValueAt(i, 3));

                if (materialIdObj == null || materialIdObj <= 0 || totalQtyObj == null || totalQtyObj <= 0 ||
                        unitPriceObj == null || unitPriceObj < 0) {
                    throw new IllegalStateException("Invalid raw materials table data at row " + (i + 1));
                }

                int materialId = materialIdObj;
                int totalQuantityNeeded = totalQtyObj;
                double unitPrice = unitPriceObj;

                String materialName = safeString((String) rawMaterialsTableModel.getValueAt(i, 1));
                String category = safeString((String) rawMaterialsTableModel.getValueAt(i, 2));

                RawMaterial rawMaterial = new RawMaterial(materialId, materialName, category, unitPrice, totalQuantityNeeded, taskId);
                newTask.addRawMaterial(rawMaterial);

                InventoryItem inventoryItem = dataManager.getInventoryItemById(materialId);
                if (inventoryItem == null) {
                    throw new IllegalStateException("Material not found during deduction. ID: " + materialId);
                }

                originalQuantities.putIfAbsent(materialId, inventoryItem.getQuantityAdded());

                int newQty = inventoryItem.getQuantityAdded() - totalQuantityNeeded;
                if (newQty < 0) {
                    throw new IllegalStateException("Inventory would become negative for material ID " + materialId);
                }

                inventoryItem.setQuantityAdded(newQty);
                dataManager.updateInventoryItem(inventoryItem);
            }

            productionLine.addTask(newTask);

            dataManager.updateProductionLine(productionLine);
            dataManager.addTask(newTask);

        } catch (Exception ex) {
            FileStorageManager.getInstance().logError("Task creation failed: " + safeError(ex));
            
            try {
                for (Map.Entry<Integer, Integer> entry : originalQuantities.entrySet()) {
                    InventoryItem item = dataManager.getInventoryItemById(entry.getKey());
                    if (item != null) {
                        item.setQuantityAdded(entry.getValue());
                        dataManager.updateInventoryItem(item);
                    }
                }
            } catch (Exception ignored) {
                
            }

            JOptionPane.showMessageDialog(this,
                    "Failed to create task due to a system error.\n" + safeError(ex),
                    "Task Creation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Task created successfully on line " + productionLine.getLineId() + " - " + safeString(productionLine.getLineName()) + ".\n" +
                        "Assigned Task ID: " + taskId + "\n" +
                        "Raw materials have been deducted from inventory.",
                "Task Created", JOptionPane.INFORMATION_MESSAGE);

        if (onTaskCreatedCallback != null) {
            try {
                onTaskCreatedCallback.run();
            } catch (Exception ex) {
                FileStorageManager.getInstance().logError("Task refresh callback failed: " + safeError(ex));
                JOptionPane.showMessageDialog(this,
                        "Task was created, but refresh callback failed.\n" + safeError(ex),
                        "Callback Error", JOptionPane.WARNING_MESSAGE);
            }
        }

        
        productNameField.setText("");
        quantityField.setText("");
        clientField.setText("");
        dueDateField.setText("YYYY-MM-DD");
        dueDateField.setForeground(Color.GRAY);

        
        quantityField.setEditable(true);
        quantityField.setBackground(Color.WHITE);
        lockedTaskQuantity = null;

        
        rawMaterialsTableModel.setRowCount(0);

        
        materialComboBox.setSelectedIndex(0);
        quantityNeededField.setText("");

        
        populateMaterialComboBox();
    }

    
    
    

    private boolean validateRawMaterialsTable() {
        int rows = rawMaterialsTableModel.getRowCount();

        
        if (rows <= 0) {
            logValidationError("Raw materials table is empty.");
            JOptionPane.showMessageDialog(this,
                    "You must add at least one raw material before creating a task.",
                    "Raw Materials Required", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        
        Map<Integer, Boolean> seenIds = new HashMap<>();
        for (int i = 0; i < rows; i++) {
            Integer id = safeToInteger(rawMaterialsTableModel.getValueAt(i, 0));
            String name = safeString((String) rawMaterialsTableModel.getValueAt(i, 1));
            String category = safeString((String) rawMaterialsTableModel.getValueAt(i, 2));
            Double price = safeToDouble(rawMaterialsTableModel.getValueAt(i, 3));
            Integer totalQty = safeToInteger(rawMaterialsTableModel.getValueAt(i, 4));
            Double totalCost = safeToDouble(rawMaterialsTableModel.getValueAt(i, 5));

            if (id == null || id <= 0) {
                logValidationError("Invalid material ID in raw materials table at row " + (i + 1) + ".");
                JOptionPane.showMessageDialog(this,
                        "Raw materials table contains an invalid material ID at row " + (i + 1) + ".",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (seenIds.containsKey(id)) {
                logValidationError("Duplicate material ID in raw materials table: " + id + ".");
                JOptionPane.showMessageDialog(this,
                        "Duplicate material detected in raw materials table (Material ID: " + id + ").",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            seenIds.put(id, true);

            if (name.isEmpty()) {
                logValidationError("Invalid material name in raw materials table at row " + (i + 1) + ".");
                JOptionPane.showMessageDialog(this,
                        "Raw materials table contains an invalid material name at row " + (i + 1) + ".",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (category.length() > MAX_TEXT_LENGTH || name.length() > MAX_TEXT_LENGTH) {
                logValidationError("Material name or category too long in raw materials table at row " + (i + 1) + ".");
                JOptionPane.showMessageDialog(this,
                        "Raw materials table contains overly long text at row " + (i + 1) + ".",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (price == null || price < 0) {
                logValidationError("Invalid unit price in raw materials table at row " + (i + 1) + ".");
                JOptionPane.showMessageDialog(this,
                        "Raw materials table contains an invalid unit price at row " + (i + 1) + ".",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (totalQty == null || totalQty <= 0) {
                logValidationError("Invalid total quantity in raw materials table at row " + (i + 1) + ".");
                JOptionPane.showMessageDialog(this,
                        "Raw materials table contains an invalid total quantity at row " + (i + 1) + ".",
                        "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            
            
            if (totalCost != null) {
                if (Double.isNaN(totalCost) || Double.isInfinite(totalCost) || totalCost < 0) {
                    logValidationError("Invalid total cost in raw materials table at row " + (i + 1) + ".");
                    JOptionPane.showMessageDialog(this,
                            "Raw materials table contains an invalid total cost at row " + (i + 1) + ".",
                            "Invalid Raw Materials Data", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        }
        return true;
    }

    private void logValidationError(String message) {
        FileStorageManager.getInstance().logError("Validation error: " + message);
    }

    private static Integer parsePositiveInt(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        try {
            int v = Integer.parseInt(t);
            return (v > 0) ? v : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static void applyDigitsOnlyFilter(JTextField field) {
        if (field == null) return;
        if (field.getDocument() instanceof AbstractDocument) {
            ((AbstractDocument) field.getDocument()).setDocumentFilter(new DigitsOnlyFilter());
        }
    }

    private static class DigitsOnlyFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string == null) return;
            if (string.matches("\\d+")) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text == null) {
                super.replace(fb, offset, length, text, attrs);
                return;
            }
            if (text.isEmpty() || text.matches("\\d+")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    private static Integer safeToInteger(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Integer) return (Integer) obj;
        if (obj instanceof Number) return ((Number) obj).intValue();
        if (obj instanceof String) {
            String s = ((String) obj).trim();
            if (s.isEmpty()) return null;
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static Double safeToDouble(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Double) return (Double) obj;
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        if (obj instanceof String) {
            String s = ((String) obj).trim();
            if (s.isEmpty()) return null;
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static String safeString(String s) {
        return (s == null) ? "" : s.trim();
    }

    private static String safeError(Exception ex) {
        String msg = (ex.getMessage() != null) ? ex.getMessage().trim() : ex.getClass().getSimpleName();
        return msg.isEmpty() ? ex.getClass().getSimpleName() : msg;
    }
}
