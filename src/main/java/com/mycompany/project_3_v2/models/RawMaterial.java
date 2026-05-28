package com.mycompany.project_3_v2.models;

public class RawMaterial {
    private int materialId;
    private String materialName;
    private String category;
    private double unitPrice;
    private int quantityNeeded; 
    private int taskId; 

    public RawMaterial(int materialId, String materialName, String category, double unitPrice, int quantityNeeded, int taskId) {
        this.materialId = materialId;
        this.materialName = materialName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantityNeeded = quantityNeeded;
        this.taskId = taskId;
    }

    
    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(int quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    
    public double getTotalCost() {
        return unitPrice * quantityNeeded;
    }

    @Override
    public String toString() {
        return "RawMaterial{" +
                "materialId=" + materialId +
                ", materialName='" + materialName + '\'' +
                ", category='" + category + '\'' +
                ", unitPrice=" + unitPrice +
                ", quantityNeeded=" + quantityNeeded +
                ", taskId=" + taskId +
                '}';
    }
}