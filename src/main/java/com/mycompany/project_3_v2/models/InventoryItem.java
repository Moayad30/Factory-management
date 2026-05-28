package com.mycompany.project_3_v2.models;

public class InventoryItem {
    private int itemId;
    private String itemName;
    private String category;
    private double price;
    private int quantityAdded;
    private int minimumAllowed;

    public InventoryItem(int itemId, String itemName, String category, double price, int quantityAdded, int minimumAllowed) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.quantityAdded = quantityAdded;
        this.minimumAllowed = minimumAllowed;
    }

    
    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantityAdded() {
        return quantityAdded;
    }

    public void setQuantityAdded(int quantityAdded) {
        this.quantityAdded = quantityAdded;
    }

    public int getMinimumAllowed() {
        return minimumAllowed;
    }

    public void setMinimumAllowed(int minimumAllowed) {
        this.minimumAllowed = minimumAllowed;
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", quantityAdded=" + quantityAdded +
                ", minimumAllowed=" + minimumAllowed +
                '}';
    }
}