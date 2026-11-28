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

    private static final String[] CUSTOM_KEYS = {
        "Panel.background", "Viewport.background", "ScrollPane.background",
        "Label.foreground", "Label.disabledForeground",
        "MenuBar.background", "Menu.foreground",
        "Button.background", "Button.foreground",
        "Button.default.background", "Button.default.foreground",
        "Component.focusColor",
        "Table.background", "Table.foreground",
        "Table.selectionBackground", "Table.selectionForeground",
        "TableHeader.background", "TableHeader.foreground",
        "TextField.background", "TextField.foreground",
        "ComboBox.background", "ComboBox.foreground"
    };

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
        // 1. Reset semua warna kustom agar tidak terbawa ke tema lain
        for (String key : CUSTOM_KEYS) {
            UIManager.put(key, null);
        }

        // 2. Pasang base Look & Feel
        if ("DARK".equals(theme)) {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } else {
            UIManager.setLookAndFeel(new FlatLightLaf());
        }

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);

        // 3. Terapkan palet warna masing-masing tema
        switch (theme) {
            case "DARK" -> {
                Color bgDark = new Color(24, 25, 34);
                Color surfaceDark = new Color(36, 38, 50);
                Color textBright = new Color(245, 247, 255);
                Color textMuted = new Color(185, 194, 214);
                Color accentIndigo = new Color(99, 102, 241);

                UIManager.put("Panel.background", bgDark);
                UIManager.put("Viewport.background", surfaceDark);
                UIManager.put("ScrollPane.background", bgDark);
                UIManager.put("Label.foreground", textBright);
                UIManager.put("Label.disabledForeground", textMuted);
                UIManager.put("MenuBar.background", surfaceDark);
                UIManager.put("Menu.foreground", textBright);
                UIManager.put("Button.background", surfaceDark);
                UIManager.put("Button.foreground", textBright);
                UIManager.put("Button.default.background", accentIndigo);
                UIManager.put("Button.default.foreground", Color.WHITE);
                UIManager.put("Table.background", surfaceDark);
                UIManager.put("Table.foreground", textBright);
                UIManager.put("Table.selectionBackground", new Color(67, 70, 110));
                UIManager.put("Table.selectionForeground", Color.WHITE);
                UIManager.put("TableHeader.background", bgDark);
                UIManager.put("TableHeader.foreground", textBright);
                UIManager.put("TextField.background", surfaceDark);
                UIManager.put("TextField.foreground", textBright);
                UIManager.put("ComboBox.background", surfaceDark);
                UIManager.put("ComboBox.foreground", textBright);
            }
            case "GIRLY" -> {
                Color bgPink = new Color(255, 236, 245);
                Color softPink = new Color(255, 218, 236);
                Color accentPink = new Color(236, 72, 153);
                Color deepPlum = new Color(74, 25, 52);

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
            case "BOYS" -> {
                Color bgBlue = new Color(232, 244, 255);
                Color softBlue = new Color(210, 233, 255);
                Color accentBlue = new Color(59, 130, 246);
                Color deepNavy = new Color(23, 47, 84);

                UIManager.put("Panel.background", bgBlue);
                UIManager.put("Viewport.background", Color.WHITE);
                UIManager.put("ScrollPane.background", bgBlue);
                UIManager.put("Label.foreground", deepNavy);
                UIManager.put("MenuBar.background", softBlue);
                UIManager.put("Menu.foreground", deepNavy);
                UIManager.put("Button.background", Color.WHITE);
                UIManager.put("Button.foreground", deepNavy);
                UIManager.put("Button.default.background", accentBlue);
                UIManager.put("Button.default.foreground", Color.WHITE);
                UIManager.put("Component.focusColor", new Color(96, 165, 250));
                UIManager.put("Table.selectionBackground", new Color(191, 219, 254));
                UIManager.put("Table.selectionForeground", deepNavy);
                UIManager.put("TableHeader.background", softBlue);
                UIManager.put("TableHeader.foreground", deepNavy);
            }
            default -> { // LIGHT (Putih bersih)
                UIManager.put("Panel.background", new Color(248, 250, 252));
                UIManager.put("Viewport.background", Color.WHITE);
                UIManager.put("Button.default.background", new Color(37, 99, 235));
                UIManager.put("Button.default.foreground", Color.WHITE);
            }
        }

        PREFS.put("app_theme", theme);
        if (updateUI) {
            FlatLaf.updateUI();
        }
    }
}