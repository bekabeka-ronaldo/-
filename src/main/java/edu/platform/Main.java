package edu.platform;

import edu.platform.service.Services;
import edu.platform.ui.LoginFrame;
import edu.platform.ui.UiUtil;
import edu.platform.util.DatabaseManager;
import edu.platform.util.DemoData;
import javax.swing.*;

/** Қосымшаның кіру нүктесі. */
public class Main {
    public static void main(String[] args) {
        try {
            DatabaseManager.getInstance().init();
            Services services = new Services();
            DemoData.seedIfEmpty(services);
            SwingUtilities.invokeLater(() -> {
                UiUtil.applyLookAndFeel();
                new LoginFrame(services).setVisible(true);
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Қосымшаны іске қосу мүмкін болмады:\n" + e.getMessage(),
                    "Қате", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
