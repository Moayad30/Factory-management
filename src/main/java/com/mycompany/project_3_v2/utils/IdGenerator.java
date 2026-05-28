package com.mycompany.project_3_v2.utils;

import com.mycompany.project_3_v2.models.InventoryItem;
import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.models.Task;
import com.mycompany.project_3_v2.models.User;

import java.util.List;





public class IdGenerator {
    
    private IdGenerator() {}
    
    



    public static int generateNextInventoryItemId() {
        List<InventoryItem> allItems = DataManager.getInstance().getAllInventoryItems();
        int maxId = 0;
        
        for (InventoryItem item : allItems) {
            if (item.getItemId() > maxId) {
                maxId = item.getItemId();
            }
        }
        
        return maxId + 1;
    }
    
    



    public static int generateNextProductionLineId() {
        List<ProductionLine> allLines = DataManager.getInstance().getAllProductionLines();
        int maxId = 0;
        
        for (ProductionLine line : allLines) {
            if (line.getLineId() > maxId) {
                maxId = line.getLineId();
            }
        }
        
        return maxId + 1;
    }
    
    



    public static int generateNextTaskId() {
        List<Task> allTasks = DataManager.getInstance().getAllTasks();
        int maxId = 0;
        
        for (Task task : allTasks) {
            if (task.getTaskId() > maxId) {
                maxId = task.getTaskId();
            }
        }
        
        return maxId + 1;
    }
    
    



    public static int generateNextUserId() {
        List<User> allUsers = DataManager.getInstance().getAllUsers();
        int maxId = 0;
        
        for (User user : allUsers) {
            if (user.getUserId() > maxId) {
                maxId = user.getUserId();
            }
        }
        
        return maxId + 1;
    }
}