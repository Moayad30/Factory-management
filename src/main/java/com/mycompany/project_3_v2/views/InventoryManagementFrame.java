package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.InventoryItem;
import com.mycompany.project_3_v2.utils.DataManager;
import com.mycompany.project_3_v2.utils.DataRefreshService;
import com.mycompany.project_3_v2.utils.FileStorageManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class InventoryManagementFrame extends JFrame {
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton viewButton;
    private JButton editButton;
    private JButton deleteButton;
    
    private JButton backButton;
    private JButton refreshButton;

    
    private JComboBox<String> searchTypeComboBox;
    private JTextField searchTextField;
    private JComboBox<String> caseComboBox;
    private JPanel searchPanel;

    private DataRefreshService dataRefreshService;

    public InventoryManagementFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadInventoryData();

        dataRefreshService = new DataRefreshService(4000);
        dataRefreshService.registerDataRefresh(this::refreshTable);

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
        setTitle("Inventory Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        
        String[] columnNames = {"Item ID", "Item Name", "Category", "Price", "Quantity", "Min Allowed"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        inventoryTable = new JTable(tableModel);

        
        addButton = new JButton("Add");
        viewButton = new JButton("View");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        
        backButton = new JButton("Return to Menu");
        refreshButton = new JButton("Refresh");

        
        addButton.setFocusPainted(false);
        viewButton.setFocusPainted(false);
        editButton.setFocusPainted(false);
        deleteButton.setFocusPainted(false);
        
        backButton.setFocusPainted(false);
        refreshButton.setFocusPainted(false);

        
        String[] searchTypes = {"Name", "Category", "Case"};
        searchTypeComboBox = new JComboBox<>(searchTypes);
        searchTypeComboBox.setFocusable(false);

        searchTextField = new JTextField(15);

        String[] caseOptions = {"under min limit", "available", "empty"};
        caseComboBox = new JComboBox<>(caseOptions);
        caseComboBox.setFocusable(false);

        
        caseComboBox.setVisible(false);

        
        refreshButton.addActionListener(e -> refreshTable());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Inventory Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);

        
        searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by: "));
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchTextField);
        searchPanel.add(caseComboBox);

        
        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topButtonPanel.add(backButton);

        
        JPanel northMainPanel = new JPanel();
        northMainPanel.setLayout(new BorderLayout());

        
        northMainPanel.add(topButtonPanel, BorderLayout.NORTH);

        
        northMainPanel.add(titlePanel, BorderLayout.CENTER);

        
        northMainPanel.add(searchPanel, BorderLayout.SOUTH);

        
        add(northMainPanel, BorderLayout.NORTH);

        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Inventory Items"));

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);

        
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.add(addButton);
        buttonsPanel.add(viewButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        
        buttonsPanel.add(refreshButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAddInventoryItemInterface();
            }
        });

        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openViewInventoryItemInterface();
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openEditInventoryItemInterface();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedItem();
            }
        });

        

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        
        searchTypeComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSearchInterface();
            }
        });

        searchTextField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                performSearch();
            }
        });

        caseComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
    }

    


    private void updateSearchInterface() {
        String selectedType = (String) searchTypeComboBox.getSelectedItem();

        switch (selectedType) {
            case "Name":
            case "Category":
                searchTextField.setVisible(true);
                caseComboBox.setVisible(false);
                searchTextField.setText("");
                searchTextField.requestFocus();
                break;
            case "Case":
                searchTextField.setVisible(false);
                caseComboBox.setVisible(true);
                break;
        }

        
        searchPanel.revalidate();
        searchPanel.repaint();
        loadInventoryData(); 
    }

    


    private void performSearch() {
        String selectedType = (String) searchTypeComboBox.getSelectedItem();

        if (selectedType == null) {
            loadInventoryData();
            return;
        }

        
        tableModel.setRowCount(0);

        DataManager dataManager = DataManager.getInstance();
        List<InventoryItem> searchResults = null;

        switch (selectedType) {
            case "Name":
                String nameTerm = searchTextField.getText().trim();
                if (nameTerm.isEmpty()) {
                    loadInventoryData();
                    return;
                }
                searchResults = dataManager.searchInventoryByName(nameTerm);
                break;

            case "Category":
                String categoryTerm = searchTextField.getText().trim();
                if (categoryTerm.isEmpty()) {
                    loadInventoryData();
                    return;
                }
                searchResults = dataManager.filterInventoryByCategory(categoryTerm);
                break;

            case "Case":
                String caseType = (String) caseComboBox.getSelectedItem();
                if (caseType == null) {
                    loadInventoryData();
                    return;
                }

                switch (caseType) {
                    case "under min limit":
                        searchResults = dataManager.getLowStockItems();
                        break;
                    case "available":
                        searchResults = dataManager.getAvailableItems();
                        break;
                    case "empty":
                        searchResults = dataManager.getEmptyItems();
                        break;
                    default:
                        loadInventoryData();
                        return;
                }
                break;
        }

        if (searchResults != null) {
            displaySearchResults(searchResults);
        } else {
            loadInventoryData();
        }
    }

    


    private void displaySearchResults(List<InventoryItem> items) {
        for (InventoryItem item : items) {
            Object[] rowData = {
                    item.getItemId(),
                    item.getItemName(),
                    item.getCategory(),
                    item.getPrice(),
                    item.getQuantityAdded(),
                    item.getMinimumAllowed()
            };
            tableModel.addRow(rowData);
        }
    }

    private void loadInventoryData() {
        tableModel.setRowCount(0);
        DataManager dataManager = DataManager.getInstance();
        List<InventoryItem> allItems = dataManager.getAllInventoryItems();
        displaySearchResults(allItems);
    }

    private void openAddInventoryItemInterface() {
        SwingUtilities.invokeLater(() -> {
            new AddInventoryItemFrame(this).setVisible(true);
        });
    }

    private void openViewInventoryItemInterface() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            FileStorageManager.getInstance().logError("Validation error: No inventory item selected for view.");
            JOptionPane.showMessageDialog(this, "Please select an inventory item to view.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        InventoryItem item = DataManager.getInstance().getInventoryItemById(itemId);

        if (item != null) {
            ViewInventoryItemFrame viewFrame = new ViewInventoryItemFrame(item);
            viewFrame.setVisible(true);
        } else {
            FileStorageManager.getInstance().logError("Validation error: Selected inventory item not found for view.");
            JOptionPane.showMessageDialog(this, "Could not find the selected inventory item.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openEditInventoryItemInterface() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            FileStorageManager.getInstance().logError("Validation error: No inventory item selected for edit.");
            JOptionPane.showMessageDialog(this, "Please select an inventory item to edit.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        InventoryItem item = DataManager.getInstance().getInventoryItemById(itemId);

        if (item != null) {
            EditInventoryItemFrame editFrame = new EditInventoryItemFrame(item, this);
            editFrame.setVisible(true);
        } else {
            FileStorageManager.getInstance().logError("Validation error: Selected inventory item not found for edit.");
            JOptionPane.showMessageDialog(this, "Could not find the selected inventory item.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedItem() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            FileStorageManager.getInstance().logError("Validation error: No inventory item selected for delete.");
            JOptionPane.showMessageDialog(this, "Please select an inventory item to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());

        int option = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this inventory item?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            boolean removed = DataManager.getInstance().removeInventoryItem(itemId);
            if (removed) {
                loadInventoryData();
                JOptionPane.showMessageDialog(this, "Inventory item deleted successfully!");
            } else {
                FileStorageManager.getInstance().logError("Error deleting inventory item with ID " + itemId + ".");
                JOptionPane.showMessageDialog(this, "Failed to delete inventory item.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    
    private void saveInventoryState() {
        DataManager dataManager = DataManager.getInstance();
        dataManager.getAllInventoryItems();
        dataManager.getAllProductionLines();
        dataManager.getAllTasks();

        JOptionPane.showMessageDialog(this, "Inventory state saved successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshTable() {
        performSearch();
    }
}
