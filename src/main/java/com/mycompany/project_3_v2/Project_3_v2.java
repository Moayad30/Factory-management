



package com.mycompany.project_3_v2;

import com.mycompany.project_3_v2.views.LoginFrame;
import javax.swing.SwingUtilities;



public class Project_3_v2 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
