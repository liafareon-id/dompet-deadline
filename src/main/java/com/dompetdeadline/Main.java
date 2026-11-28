package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.view.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class Main {
    public static final Preferences PREFS = Preferences.userNodeForPackage(Main.class);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                String savedTheme = PREFS.get("app_theme", "GIRLY");
                applyTheme(savedTheme, false);

                DatabaseManager.initDatabase();
                new MainFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Gagal memulai aplikasi: " + e.getMessage(),
                    "Error Fatal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void applyTheme(String theme, boolean updateUI) throws UnsupportedLookAndFeelException {
        // Reset warna kustom sebelum ganti Look & Feel
        if ("DARK".equals(theme)) {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } else {
            UIManager.setLookAndFeel(new FlatLightLaf());
        }

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);

        if ("GIRLY".equals(theme)) {
            // Palet Sakura Pastel (kontras tinggi, tetap nyaman dibaca)
            Color bgPink = new Color(255, 240, 246);
            Color softPink = new Color(255, 228, 240);
            Color accentPink = new Color(236, 72, 153);
            Color deepPlum = new Color(68, 25, 48);

            UIManager.put("Panel.background", bgPink);
            UIManager.put("Viewport.background", Color.WHITE);
            UIManager.put("ScrollPane.background", bgPink);
            UIManager.put("Label.foreground", deepPlum);
            UIManager.put("MenuBar.background", softPink);
            UIManager.put("Menu.foreground", deepPlum);
            UIManager.put("Button.background", Color.WHITE);
            UIManager.put("Button.foreground", deepPlum);
            UIManager.put("Button.default.background", accentPink);
            UIManager.put("Button.default.foreground", Color.WHITE);
            UIManager.put("Component.focusColor", new Color(244, 114, 182));
            UIManager.put("Table.selectionBackground", new Color(251, 207, 232));
            UIManager.put("Table.selectionForeground", deepPlum);
            UIManager.put("TableHeader.background", softPink);
            UIManager.put("TableHeader.foreground", deepPlum);
        }

        PREFS.put("app_theme", theme);
        if (updateUI) {
            FlatLaf.updateUI();
        }
    }
}