package com.mycompany.project_3_v2.utils;

import com.mycompany.project_3_v2.models.ProductionLine;
import com.mycompany.project_3_v2.models.Task;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class TaskProgressWorker implements Runnable {
    public interface TaskProgressListener {
        void onProgressUpdated(int taskId, int lineId, double completionPercentage, String statusDisplayName);
        void onTaskStopped(int taskId, int lineId, String statusDisplayName);
    }

    private static final long STEP_DELAY_MS = 1000;
    private static final double STEP_INCREMENT = 0.7;

    private final int taskId;
    private final int lineId;
    private final TaskProgressListener listener;
    private final AtomicBoolean running = new AtomicBoolean(true);

    public TaskProgressWorker(int taskId, int lineId, TaskProgressListener listener) {
        this.taskId = taskId;
        this.lineId = lineId;
        this.listener = listener;
    }

    public void stop() {
        running.set(false);
    }

    @Override
    public void run() {
        DataManager dataManager = DataManager.getInstance();

        while (running.get()) {
            Task task = dataManager.getTaskById(taskId);
            if (task == null) {
                notifyStopped("");
                return;
            }

            if (task.getStatus() == Task.enStatus.cancel) {
                notifyStopped("Cancelled");
                return;
            }

            if (task.getCompletionPercentage() >= 100.0) {
                notifyProgress(task.getCompletionPercentage(), "Completed");
                notifyStopped("Completed");
                return;
            }

            ProductionLine line = dataManager.getProductionLineById(lineId);
            if (line == null) {
                notifyStopped("");
                return;
            }

            if (!isLineActive(line.getStatus())) {
                if (!sleepStep()) {
                    return;
                }
                continue;
            }

            Double newCompletion = dataManager.advanceTaskProgress(taskId, STEP_INCREMENT);
            if (newCompletion != null) {
                String statusDisplay = newCompletion >= 100.0 ? "Completed" : "In Progress";
                notifyProgress(newCompletion, statusDisplay);
                updateLineCompletion(dataManager);

                if (newCompletion >= 100.0) {
                    notifyStopped("Completed");
                    return;
                }
            }

            if (!sleepStep()) {
                return;
            }
        }
    }

    private void updateLineCompletion(DataManager dataManager) {
        List<Task> allTasks = dataManager.getAllTasks();
        double total = 0.0;
        int count = 0;

        for (Task task : allTasks) {
            if (task.getProductionLineId() == lineId) {
                if (task.getStatus() == Task.enStatus.cancel) {
                    continue;
                }
                total += task.getCompletionPercentage();
                count++;
            }
        }

        double completion = (count == 0) ? 0.0 : total / count;
        dataManager.updateProductionLineCompletion(lineId, completion);
    }

    private boolean isLineActive(String status) {
        if (status == null) {
            return false;
        }
        return "Active".equalsIgnoreCase(status.trim());
    }

    private boolean sleepStep() {
        try {
            Thread.sleep(STEP_DELAY_MS);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void notifyProgress(double completion, String statusDisplayName) {
        if (listener != null) {
            listener.onProgressUpdated(taskId, lineId, completion, statusDisplayName);
        }
    }

    private void notifyStopped(String statusDisplayName) {
        if (listener != null) {
            listener.onTaskStopped(taskId, lineId, statusDisplayName);
        }
    }
}
