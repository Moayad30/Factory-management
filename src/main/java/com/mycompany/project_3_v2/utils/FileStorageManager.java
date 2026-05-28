package com.mycompany.project_3_v2.utils;

import com.mycompany.project_3_v2.models.InventoryItem;
import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.models.RawMaterial;
import com.mycompany.project_3_v2.models.Task;
import com.mycompany.project_3_v2.models.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileStorageManager {
    private static FileStorageManager instance;

    private static final String INVENTORY_ITEMS_FILE = "inventory_items.txt";
    private static final String PRODUCTION_LINES_FILE = "production_lines.txt";
    private static final String TASKS_FILE = "tasks.txt";
    private static final String USERS_FILE = "users.txt";
    private static final String ERROR_LOG_FILE = "error.txt";

    private FileStorageManager() {
        
        initializeFiles();
    }

    public static synchronized FileStorageManager getInstance() {
        if (instance == null) {
            instance = new FileStorageManager();
        }
        return instance;
    }


    private void initializeFiles() {
        try {
            new File(INVENTORY_ITEMS_FILE).createNewFile();
            new File(PRODUCTION_LINES_FILE).createNewFile();
            new File(TASKS_FILE).createNewFile();
            new File(ERROR_LOG_FILE).createNewFile();
        } catch (IOException e) {
            logError("Error initializing files: " + e.getMessage());
        }
    }

    
    public synchronized void saveInventoryItem(InventoryItem item) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(INVENTORY_ITEMS_FILE, true))) {
            
            writer.println(item.getItemId() + "," +
                    item.getItemName() + "," +
                    item.getCategory() + "," +
                    item.getPrice() + "," +
                    item.getQuantityAdded() + "," +
                    item.getMinimumAllowed());
        } catch (IOException e) {
            logError("Error saving inventory item: " + e.getMessage());
        }
    }

    public synchronized List<InventoryItem> loadAllInventoryItems() {
        List<InventoryItem> items = new ArrayList<>();
        File file = new File(INVENTORY_ITEMS_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                logError("Error creating inventory items file: " + e.getMessage());
                return items; 
            }
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split(",", -1); 
                    if (parts.length >= 6) {
                        try {
                            int itemId = Integer.parseInt(parts[0]);
                            String itemName = parts[1];
                            String category = parts[2];
                            double price = Double.parseDouble(parts[3]);
                            int quantityAdded = Integer.parseInt(parts[4]);
                            int minimumAllowed = Integer.parseInt(parts[5]);

                            items.add(new InventoryItem(itemId, itemName, category, price, quantityAdded, minimumAllowed));
                        } catch (NumberFormatException e) {
                            logError("Error parsing inventory item data: " + e.getMessage() + " - Line: " + line);
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            logError("Inventory items file not found: " + e.getMessage());
        }
        return items;
    }

    public synchronized void saveAllInventoryItems(List<InventoryItem> items) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(INVENTORY_ITEMS_FILE, false))) {
            for (InventoryItem item : items) {
                
                writer.println(item.getItemId() + "," +
                        item.getItemName() + "," +
                        item.getCategory() + "," +
                        item.getPrice() + "," +
                        item.getQuantityAdded() + "," +
                        item.getMinimumAllowed());
            }
        } catch (IOException e) {
            logError("Error saving all inventory items: " + e.getMessage());
        }
    }

    public synchronized void updateInventoryItem(InventoryItem updatedItem) {
        List<InventoryItem> allItems = loadAllInventoryItems();
        boolean found = false;

        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId() == updatedItem.getItemId()) {
                allItems.set(i, updatedItem);
                found = true;
                break;
            }
        }

        if (found) {
            saveAllInventoryItems(allItems);
        }
    }

    public synchronized void deleteInventoryItem(int itemId) {
        List<InventoryItem> allItems = loadAllInventoryItems();
        allItems.removeIf(item -> item.getItemId() == itemId);
        saveAllInventoryItems(allItems);
    }

    public synchronized InventoryItem findInventoryItemById(int itemId) {
        List<InventoryItem> allItems = loadAllInventoryItems();
        for (InventoryItem item : allItems) {
            if (item.getItemId() == itemId) {
                return item;
            }
        }
        return null;
    }

    
    public synchronized void saveProductionLine(ProductionLine line) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PRODUCTION_LINES_FILE, true))) {
            
            writer.println(line.getLineId() + "," +
                    line.getLineName() + "," +
                    line.getStatus() + "," +
                    line.getCompletionPercentage());
        } catch (IOException e) {
            logError("Error saving production line: " + e.getMessage());
        }
    }

    public synchronized List<ProductionLine> loadAllProductionLines() {
        List<ProductionLine> lines = new ArrayList<>();
        File file = new File(PRODUCTION_LINES_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                logError("Error creating production lines file: " + e.getMessage());
                return lines; 
            }
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 4) {
                        try {
                            int lineId = Integer.parseInt(parts[0]);
                            String lineName = parts[1];
                            String status = parts[2];
                            double completionPercentage = Double.parseDouble(parts[3]);

                            ProductionLine productionLine = new ProductionLine(lineId, lineName);
                            productionLine.setStatus(status);
                            productionLine.setCompletionPercentage(completionPercentage);
                            lines.add(productionLine);
                        } catch (NumberFormatException e) {
                            logError("Error parsing production line data: " + e.getMessage() + " - Line: " + line);
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            logError("Production lines file not found: " + e.getMessage());
        }
        return lines;
    }

    public synchronized void saveAllProductionLines(List<ProductionLine> lines) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PRODUCTION_LINES_FILE, false))) {
            for (ProductionLine line : lines) {
                
                writer.println(line.getLineId() + "," +
                        line.getLineName() + "," +
                        line.getStatus() + "," +
                        line.getCompletionPercentage());
            }
        } catch (IOException e) {
            logError("Error saving all production lines: " + e.getMessage());
        }
    }

    public synchronized void updateProductionLine(ProductionLine updatedLine) {
        List<ProductionLine> allLines = loadAllProductionLines();
        boolean found = false;

        for (int i = 0; i < allLines.size(); i++) {
            if (allLines.get(i).getLineId() == updatedLine.getLineId()) {
                allLines.set(i, updatedLine);
                found = true;
                break;
            }
        }

        if (found) {
            saveAllProductionLines(allLines);
        }
    }

    public synchronized boolean updateProductionLineCompletion(int lineId, double completionPercentage) {
        List<ProductionLine> allLines = loadAllProductionLines();
        for (ProductionLine line : allLines) {
            if (line.getLineId() == lineId) {
                double normalized = Math.max(0.0, Math.min(100.0, completionPercentage));
                line.setCompletionPercentage(normalized);
                saveAllProductionLines(allLines);
                return true;
            }
        }
        return false;
    }

    public synchronized void deleteProductionLine(int lineId) {
        List<ProductionLine> allLines = loadAllProductionLines();
        allLines.removeIf(line -> line.getLineId() == lineId);
        saveAllProductionLines(allLines);
    }

    public synchronized ProductionLine findProductionLineById(int lineId) {
        List<ProductionLine> allLines = loadAllProductionLines();
        for (ProductionLine line : allLines) {
            if (line.getLineId() == lineId) {
                return line;
            }
        }
        return null;
    }

    
    public synchronized void saveTask(Task task) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TASKS_FILE, true))) {
            
            writer.println(task.getTaskId() + "," +
                    task.getProduct() + "," +
                    task.getQuantity() + "," +
                    task.getClient() + "," +
                    task.getStartDate() + "," +
                    task.getDeliveryDate() + "," +
                    task.getStatusValue() + "," +
                    task.getCompletionPercentage() + "," +
                    task.getProductionLineId());
        } catch (IOException e) {
            logError("Error saving task: " + e.getMessage());
        }
    }

    public synchronized List<Task> loadAllTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(TASKS_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                logError("Error creating tasks file: " + e.getMessage());
                return tasks; 
            }
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 9) { 
                        try {
                            int taskId = Integer.parseInt(parts[0]);
                            String product = parts[1];
                            int quantity = Integer.parseInt(parts[2]);
                            String client = parts[3];
                            String startDate = parts[4];
                            String deliveryDate = parts[5];
                            String status = parts[6];
                            double completionPercentage = Double.parseDouble(parts[7]);
                            int productionLineId = Integer.parseInt(parts[8]);

                            Task task = new Task(taskId, product, quantity, client, deliveryDate);
                            task.setStartDate(startDate);
                            task.setCompletionPercentage(completionPercentage);
                            if (status != null && !status.trim().isEmpty()) {
                                task.setStatusFromString(status);
                            }
                            task.setProductionLineId(productionLineId); 
                            tasks.add(task);
                        } catch (NumberFormatException e) {
                            logError("Error parsing task data: " + e.getMessage() + " - Line: " + line);
                        }
                    } else if (parts.length >= 7) { 
                        try {
                            int taskId = Integer.parseInt(parts[0]);
                            String product = parts[1];
                            int quantity = Integer.parseInt(parts[2]);
                            String client = parts[3];
                            String deliveryDate = parts[4];
                            double completionPercentage = Double.parseDouble(parts[5]);
                            int productionLineId = Integer.parseInt(parts[6]); 

                            Task task = new Task(taskId, product, quantity, client, deliveryDate);
                            task.setCompletionPercentage(completionPercentage);
                            task.setProductionLineId(productionLineId); 
                            tasks.add(task);
                        } catch (NumberFormatException e) {
                            logError("Error parsing task data: " + e.getMessage() + " - Line: " + line);
                        }
                    } else if (parts.length >= 6) {
                        
                        try {
                            int taskId = Integer.parseInt(parts[0]);
                            String product = parts[1];
                            int quantity = Integer.parseInt(parts[2]);
                            String client = parts[3];
                            String deliveryDate = parts[4];
                            double completionPercentage = Double.parseDouble(parts[5]);

                            Task task = new Task(taskId, product, quantity, client, deliveryDate);
                            task.setCompletionPercentage(completionPercentage);
                            
                            tasks.add(task);
                        } catch (NumberFormatException e) {
                            logError("Error parsing task data: " + e.getMessage() + " - Line: " + line);
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            logError("Tasks file not found: " + e.getMessage());
        }
        return tasks;
    }

    public synchronized void saveAllTasks(List<Task> tasks) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TASKS_FILE, false))) {
            for (Task task : tasks) {
                
                writer.println(task.getTaskId() + "," +
                        task.getProduct() + "," +
                        task.getQuantity() + "," +
                        task.getClient() + "," +
                        task.getStartDate() + "," +
                        task.getDeliveryDate() + "," +
                        task.getStatusValue() + "," +
                        task.getCompletionPercentage() + "," +
                        task.getProductionLineId());
            }
        } catch (IOException e) {
            logError("Error saving all tasks: " + e.getMessage());
        }
    }

    public synchronized void updateTask(Task updatedTask) {
        List<Task> allTasks = loadAllTasks();
        boolean found = false;

        for (int i = 0; i < allTasks.size(); i++) {
            if (allTasks.get(i).getTaskId() == updatedTask.getTaskId()) {
                allTasks.set(i, updatedTask);
                found = true;
                break;
            }
        }

        if (found) {
            saveAllTasks(allTasks);
        }
    }

    public synchronized Double advanceTaskProgress(int taskId, double increment) {
        if (increment <= 0.0) {
            return null;
        }
        List<Task> allTasks = loadAllTasks();
        for (Task task : allTasks) {
            if (task.getTaskId() == taskId) {
                if (task.getStatus() == Task.enStatus.cancel) {
                    return null;
                }
                double current = task.getCompletionPercentage();
                if (current >= 100.0) {
                    return null;
                }
                double next = Math.min(100.0, current + increment);
                if (next <= current) {
                    return null;
                }
                task.setCompletionPercentage(next);
                saveAllTasks(allTasks);
                return next;
            }
        }
        return null;
    }

    public synchronized void deleteTask(int taskId) {
        List<Task> allTasks = loadAllTasks();
        allTasks.removeIf(task -> task.getTaskId() == taskId);
        saveAllTasks(allTasks);
    }

    public synchronized Task findTaskById(int taskId) {
        List<Task> allTasks = loadAllTasks();
        for (Task task : allTasks) {
            if (task.getTaskId() == taskId) {
                return task;
            }
        }
        return null;
    }

    
    public synchronized List<RawMaterial> loadAllRawMaterials() {

        

        return new ArrayList<>();
    }

    public synchronized void logError(String errorMessage) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ERROR_LOG_FILE, true))) {
            writer.println(java.time.LocalDateTime.now() + " - " + errorMessage);
        } catch (IOException e) {
            System.err.println("Could not write to error log: " + e.getMessage());
        }
    }

    
    public synchronized void saveUser(User user) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE, true))) {
            
            writer.println(user.getUserId() + "," +
                    user.getUsername() + "," +
                    user.getPassword() + "," +
                    user.getRole() + "," +
                    user.getFullName());
        } catch (IOException e) {
            logError("Error saving user: " + e.getMessage());
        }
    }

    public synchronized List<User> loadAllUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                logError("Error creating users file: " + e.getMessage());
                return users; 
            }
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split(",", -1); 
                    if (parts.length >= 5) {
                        try {
                            int userId = Integer.parseInt(parts[0]);
                            String username = parts[1];
                            String password = parts[2];
                            String role = parts[3];
                            String fullName = parts[4];

                            users.add(new User(userId, username, password, role, fullName));
                        } catch (NumberFormatException e) {
                            logError("Error parsing user data: " + e.getMessage() + " - Line: " + line);
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            logError("Users file not found: " + e.getMessage());
        }
        return users;
    }

    public synchronized void saveAllUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE, false))) {
            for (User user : users) {
                
                writer.println(user.getUserId() + "," +
                        user.getUsername() + "," +
                        user.getPassword() + "," +
                        user.getRole() + "," +
                        user.getFullName());
            }
        } catch (IOException e) {
            logError("Error saving all users: " + e.getMessage());
        }
    }

    public synchronized void updateUser(User updatedUser) {
        List<User> allUsers = loadAllUsers();
        boolean found = false;

        for (int i = 0; i < allUsers.size(); i++) {
            if (allUsers.get(i).getUserId() == updatedUser.getUserId()) {
                allUsers.set(i, updatedUser);
                found = true;
                break;
            }
        }

        if (found) {
            saveAllUsers(allUsers);
        }
    }

    public synchronized void deleteUser(int userId) {
        List<User> allUsers = loadAllUsers();
        allUsers.removeIf(user -> user.getUserId() == userId);
        saveAllUsers(allUsers);
    }

    public synchronized User findUserById(int userId) {
        List<User> allUsers = loadAllUsers();
        for (User user : allUsers) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    public synchronized User findUserByUsername(String username) {
        List<User> allUsers = loadAllUsers();
        for (User user : allUsers) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public synchronized User authenticateUser(String username, String password) {
        List<User> allUsers = loadAllUsers();
        for (User user : allUsers) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }


    
    public synchronized void clearAllData() {
        try {
            new PrintWriter(INVENTORY_ITEMS_FILE).close();
            new PrintWriter(PRODUCTION_LINES_FILE).close();
            new PrintWriter(TASKS_FILE).close();
            new PrintWriter(USERS_FILE).close();
        } catch (FileNotFoundException e) {
            logError("Error clearing data files: " + e.getMessage());
        }
    }
}
