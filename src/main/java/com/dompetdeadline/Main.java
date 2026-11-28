package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.view.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.util.prefs.Preferences;

public class Main {
    public static final Preferences PREFS = Preferences.userNodeForPackage(Main.class);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                boolean dark = PREFS.getBoolean("dark_mode", true);
                UIManager.setLookAndFeel(dark ? new FlatDarkLaf() : new FlatLightLaf());
                UIManager.put("Button.arc", 10);
                UIManager.put("Component.arc", 10);
                UIManager.put("TextComponent.arc", 10);

                DatabaseManager.initDatabase();
                new MainFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Gagal memulai aplikasi: " + e.getMessage(),
                    "Error Fatal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}