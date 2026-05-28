package com.mycompany.project_3_v2.utils;

import javax.swing.*;
import java.util.Timer;
import java.util.TimerTask;





public class DataRefreshService {
    private Timer timer;
    private int refreshInterval; 
    
    public DataRefreshService(int refreshInterval) {
        this.refreshInterval = refreshInterval;
        this.timer = new Timer(true);
    }
    
    



    public void registerDataRefresh(Runnable refreshTask) {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                
                SwingUtilities.invokeLater(refreshTask);
            }
        }, 0, refreshInterval);
    }
    
    


    public void stop() {
        if (timer != null) {
            timer.cancel();
        }
    }
    
    


    public void restart() {
        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer(true);
    }
}
