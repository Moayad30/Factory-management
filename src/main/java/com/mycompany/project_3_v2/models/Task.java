package com.mycompany.project_3_v2.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Task {
    private int taskId;
    private String product;
    private int quantity;
    private String client;
    private String startDate;
    private String deliveryDate;
    public enum enStatus{cancel,inProgress,completed}
    private enStatus status;
    private double completionPercentage;
    private int productionLineId; 
    private List<RawMaterial> rawMaterials; 

    public Task(int taskId, String product, int quantity ,String client, String deliveryDate) {
        this.taskId = taskId;
        this.product = product;
        this.quantity = quantity;
        this.status=enStatus.inProgress;
        this.client = client;
        this.startDate= LocalDate.now().toString();
        this.deliveryDate = deliveryDate;
        this.completionPercentage = 0.0; 
        this.rawMaterials = new ArrayList<>(); 
    }

    public Task(int taskId, String product, int quantity, String client, String deliveryDate, int productionLineId) {
        this.taskId = taskId;
        this.product = product;
        this.startDate= LocalDate.now().toString();
        this.quantity = quantity;
        this.client = client;
        this.status=enStatus.inProgress;
        this.deliveryDate = deliveryDate;
        this.completionPercentage = 0.0; 
        this.productionLineId = productionLineId;
        this.rawMaterials = new ArrayList<>(); 
    }

    
    public void setStatus(enStatus status) {
        this.status = status;
    }

    public enStatus getStatus() {
        return status;
    }

    



    public String getStatusValue() {
        return status != null ? status.name() : "";
    }

    


    public String getStatusDisplayName() {
        if (status == null) {
            return "";
        }
        switch (status) {
            case completed:
                return "Completed";
            case cancel:
                return "Cancelled";
            case inProgress:
            default:
                return "In Progress";
        }
    }

    


    public void setStatusFromString(String statusValue) {
        if (statusValue == null) {
            return;
        }
        String v = statusValue.trim();
        if (v.isEmpty()) {
            return;
        }

        
        String normalized = v.replace(" ", "").replace("_", "");
        if (normalized.equalsIgnoreCase("inprogress")) {
            this.status = enStatus.inProgress;
            return;
        }
        if (normalized.equalsIgnoreCase("completed")) {
            this.status = enStatus.completed;
            return;
        }
        if (normalized.equalsIgnoreCase("cancel") || normalized.equalsIgnoreCase("cancelled") || normalized.equalsIgnoreCase("canceled")) {
            this.status = enStatus.cancel;
            return;
        }

        
        try {
            this.status = enStatus.valueOf(v);
        } catch (IllegalArgumentException ignored) {
            
        }
    }
    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStartDate()
    {
        return this.startDate;
    }

    public void setStartDate(String startDate) {
        if (startDate != null && !startDate.trim().isEmpty()) {
            this.startDate = startDate.trim();
        }
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;

        
        if (this.status != enStatus.cancel) {
            if (completionPercentage >= 100.0) {
                this.status = enStatus.completed;
            } else {
                this.status = enStatus.inProgress;
            }
        }
    }

    public int getProductionLineId() {
        return productionLineId;
    }

    public void setProductionLineId(int productionLineId) {
        this.productionLineId = productionLineId;
    }

    public List<RawMaterial> getRawMaterials() {
        return rawMaterials;
    }

    public void setRawMaterials(List<RawMaterial> rawMaterials) {
        this.rawMaterials = rawMaterials;
    }

    public void addRawMaterial(RawMaterial rawMaterial) {
        this.rawMaterials.add(rawMaterial);
    }

    public void removeRawMaterial(RawMaterial rawMaterial) {
        this.rawMaterials.remove(rawMaterial);
    }

    @Override
    public String toString() {
        return "Task{" +
                "taskId=" + taskId +
                ", product='" + product + '\'' +
                ", quantity=" + quantity +
                ", client='" + client + '\'' +
                ", startDate='" + startDate + '\'' +
                ", deliveryDate='" + deliveryDate + '\'' +
                ", status='" + getStatusValue() + '\'' +
                ", completionPercentage=" + completionPercentage +
                '}';
    }
}