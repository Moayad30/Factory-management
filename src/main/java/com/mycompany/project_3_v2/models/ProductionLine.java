package com.mycompany.project_3_v2.models;

import java.util.ArrayList;
import java.util.List;

public class ProductionLine {
    private int lineId;
    private String lineName;
    private String status;
    private double completionPercentage;
    private List<Task> tasks;
    private String evaluation;
    private String notes;

    public ProductionLine(int lineId, String lineName) {
        this.lineId = lineId;
        this.lineName = lineName;
        this.status = "Inactive"; 
        this.completionPercentage = 0.0;
        this.tasks = new ArrayList<>();
        this.evaluation = "";
        this.notes = "";
    }

    
    public int getLineId() {
        return lineId;
    }

    public void setLineId(int lineId) {
        this.lineId = lineId;
    }

    public String getLineName() {
        return lineName;
    }

    public void setLineName(String lineName) {
        this.lineName = lineName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void addTask(Task task) {
        this.tasks.add(task);
        updateCompletionPercentage();
    }

    public void removeTask(Task task) {
        this.tasks.remove(task);
        updateCompletionPercentage();
    }

    public String getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(String evaluation) {
        this.evaluation = evaluation;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    
    public void updateCompletionPercentage() {
        if (tasks.isEmpty()) {
            this.completionPercentage = 0.0;
            return;
        }

        double totalProgress = 0.0;
        int activeCount = 0;
        for (Task task : tasks) {
            if (task.getStatus() == Task.enStatus.cancel) {
                continue;
            }
            totalProgress += task.getCompletionPercentage();
            activeCount++;
        }
        this.completionPercentage = (activeCount == 0) ? 0.0 : totalProgress / activeCount;
    }

    @Override
    public String toString() {
        return "ProductionLine{" +
                "lineId=" + lineId +
                ", lineName='" + lineName + '\'' +
                ", status='" + status + '\'' +
                ", completionPercentage=" + completionPercentage +
                '}';
    }
}
