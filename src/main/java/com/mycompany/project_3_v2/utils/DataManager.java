package com.mycompany.project_3_v2.utils;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.models.Task;
import com.mycompany.project_3_v2.models.InventoryItem;
import com.mycompany.project_3_v2.models.User;

import java.util.ArrayList;
import java.util.List;














public class DataManager {
    private static DataManager instance;
    private FileStorageManager fileStorageManager;

    private DataManager() {
        this.fileStorageManager = FileStorageManager.getInstance();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
            
            instance.initializeDataFromFiles();
        }
        return instance;
    }

    


    private void initializeDataFromFiles() {
        
        
        fileStorageManager.loadAllInventoryItems();
        fileStorageManager.loadAllProductionLines();
        fileStorageManager.loadAllTasks();
    }

    
    








    public void addProductionLine(ProductionLine line) {
        
        if (line.getLineId() <= 0) {
            line.setLineId(IdGenerator.generateNextProductionLineId());
        }
        fileStorageManager.saveProductionLine(line);
    }

    








    public List<ProductionLine> getAllProductionLines() {
        return fileStorageManager.loadAllProductionLines();
    }

    





    public ProductionLine getProductionLineById(int id) {
        return fileStorageManager.findProductionLineById(id);
    }

    




    public void updateProductionLine(ProductionLine updatedLine) {
        fileStorageManager.updateProductionLine(updatedLine);
    }

    public boolean updateProductionLineCompletion(int lineId, double completionPercentage) {
        return fileStorageManager.updateProductionLineCompletion(lineId, completionPercentage);
    }

    




    public boolean removeProductionLine(int id) {
        fileStorageManager.deleteProductionLine(id);
        return true; 
    }

    
    








    public void addTask(Task task) {
        
        if (task.getTaskId() <= 0) {
            task.setTaskId(IdGenerator.generateNextTaskId());
        }
        fileStorageManager.saveTask(task);
    }

    




    public List<Task> getAllTasks() {
        return fileStorageManager.loadAllTasks();
    }

    





    public Task getTaskById(int id) {
        return fileStorageManager.findTaskById(id);
    }

    




    public void updateTask(Task updatedTask) {
        fileStorageManager.updateTask(updatedTask);
    }

    public Double advanceTaskProgress(int taskId, double increment) {
        return fileStorageManager.advanceTaskProgress(taskId, increment);
    }

    




    public boolean removeTask(int id) {
        fileStorageManager.deleteTask(id);
        return true; 
    }

    
    








    public void addInventoryItem(InventoryItem item) {
        
        if (item.getItemId() <= 0) {
            item.setItemId(IdGenerator.generateNextInventoryItemId());
        }
        fileStorageManager.saveInventoryItem(item);
    }

    




    public List<InventoryItem> getAllInventoryItems() {
        return fileStorageManager.loadAllInventoryItems();
    }

    





    public InventoryItem getInventoryItemById(int id) {
        return fileStorageManager.findInventoryItemById(id);
    }

    




    public void updateInventoryItem(InventoryItem updatedItem) {
        fileStorageManager.updateInventoryItem(updatedItem);
    }

    




    public boolean removeInventoryItem(int id) {
        fileStorageManager.deleteInventoryItem(id);
        return true; 
    }

    
    





    public List<InventoryItem> searchInventoryByName(String name) {
        List<InventoryItem> allItems = fileStorageManager.loadAllInventoryItems();
        List<InventoryItem> result = new ArrayList<>();
        for (InventoryItem item : allItems) {
            if (item.getItemName().toLowerCase().contains(name.toLowerCase())) {
                result.add(item);
            }
        }
        return result;
    }

    





    public List<InventoryItem> filterInventoryByCategory(String category) {
        List<InventoryItem> allItems = fileStorageManager.loadAllInventoryItems();
        List<InventoryItem> result = new ArrayList<>();
        for (InventoryItem item : allItems) {
            if (item.getCategory().toLowerCase().contains(category.toLowerCase())) {
                result.add(item);
            }
        }
        return result;
    }

    




    public List<InventoryItem> getLowStockItems() {
        List<InventoryItem> allItems = fileStorageManager.loadAllInventoryItems();
        List<InventoryItem> lowStock = new ArrayList<>();
        for (InventoryItem item : allItems) {
            if (item.getQuantityAdded() <= item.getMinimumAllowed()) {
                lowStock.add(item);
            }
        }
        return lowStock;
    }
    public List<InventoryItem> getEmptyItems() {
        List<InventoryItem> allItems = fileStorageManager.loadAllInventoryItems();
        List<InventoryItem> lowStock = new ArrayList<>();
        for (InventoryItem item : allItems) {
            if (item.getQuantityAdded() == 0) {
                lowStock.add(item);
            }
        }
        return lowStock;
    }
    public List<InventoryItem> getAvailableItems() {
        List<InventoryItem> allItems = fileStorageManager.loadAllInventoryItems();
        List<InventoryItem> lowStock = new ArrayList<>();
        for (InventoryItem item : allItems) {
            if (item.getQuantityAdded() > 0) {
                lowStock.add(item);
            }
        }
        return lowStock;
    }
    
    public void addUser(User user) {
        
        if (user.getUserId() <= 0) {
            user.setUserId(IdGenerator.generateNextUserId());
        }
        fileStorageManager.saveUser(user);
    }

    public List<User> getAllUsers() {
        return fileStorageManager.loadAllUsers();
    }

    public User getUserById(int id) {
        return fileStorageManager.findUserById(id);
    }

    public User getUserByUsername(String username) {
        return fileStorageManager.findUserByUsername(username);
    }

    public User authenticateUser(String username, String password) {
        return fileStorageManager.authenticateUser(username, password);
    }

    public void updateUser(User updatedUser) {
        fileStorageManager.updateUser(updatedUser);
    }

    public boolean removeUser(int id) {
        fileStorageManager.deleteUser(id);
        return true;
    }
}
