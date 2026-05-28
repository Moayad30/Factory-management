package com.mycompany.project_3_v2.views;

import com.mycompany.project_3_v2.models.Task;

import javax.swing.*;
import java.awt.*;

public class TaskDetailsFrame extends JFrame {

    public TaskDetailsFrame(Task task) {
        setTitle("Task Details - ID: " + task.getTaskId());
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Task ID: " + task.getTaskId()));
        panel.add(new JLabel("Product: " + task.getProduct()));
        panel.add(new JLabel("Quantity: " + task.getQuantity()));
        panel.add(new JLabel("Client: " + task.getClient()));
        panel.add(new JLabel("Delivery Date: " + task.getDeliveryDate()));
        panel.add(new JLabel("start date: " + task.getStartDate()));
        panel.add(new JLabel(String.format("Completion: %.2f%%", task.getCompletionPercentage())));
        panel.add(new JLabel("Production Line ID: " + task.getProductionLineId()));
        panel.add(new JLabel("Status: " + task.getStatus()));
        if (!task.getRawMaterials().isEmpty()) {
            panel.add(new JLabel("Raw Materials:"));
            for (var material : task.getRawMaterials()) {
                panel.add(new JLabel(" - " + material.getMaterialName() + ": " + material.getQuantityNeeded()));
            }
        }
        JScrollPane scrollPane = new JScrollPane(panel);
        add(scrollPane);
    }
}