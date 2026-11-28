package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.view.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import java.util.prefs.Preferences;

public class Main {
    public static final Preferences PREFS = Preferences.userNodeForPackage(Main.class);

    private static final String[] CUSTOM_KEYS = {
        "Panel.background", "Viewport.background", "ScrollPane.background",
        "OptionPane.background", "OptionPane.messageForeground",
        "Label.foreground", "Label.disabledForeground",
        "MenuBar.background", "Menu.background", "Menu.foreground",
        "MenuItem.background", "MenuItem.foreground", "PopupMenu.background",
        "Button.background", "Button.foreground",
        "Button.default.background", "Button.default.foreground",
        "Button.hoverBackground", "Button.focusedBorderColor",
        "Component.focusColor", "Component.borderColor",
        "TextField.background", "TextField.foreground", "TextField.caretForeground",
        "TextField.placeholderForeground",
        "ComboBox.background", "ComboBox.foreground",
        "ComboBox.buttonBackground", "ComboBox.buttonArrowColor",
        "ComboBox.selectionBackground", "ComboBox.selectionForeground",
        "List.background", "List.foreground",
        "List.selectionBackground", "List.selectionForeground",
        "Table.background", "Table.foreground",
        "Table.selectionBackground", "Table.selectionForeground",
        "TableHeader.background", "TableHeader.foreground",
        "TitlePane.background", "TitlePane.foreground"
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

    private static ColorUIResource c(int r, int g, int b) {
        return new ColorUIResource(r, g, b);
    }

    public static void applyTheme(String theme, boolean updateUI) throws UnsupportedLookAndFeelException {
        // 1. Bersihkan seluruh warna kustom sebelumnya agar tidak campur
        for (String key : CUSTOM_KEYS) {
            UIManager.put(key, null);
        }

        // 2. Pasang Look & Feel dasar
        if ("DARK".equals(theme)) {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } else {
            UIManager.setLookAndFeel(new FlatLightLaf());
        }

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);

        ColorUIResource white = c(255, 255, 255);

        // 3. Terapkan palet murni per tema
        switch (theme) {
            case "GIRLY" -> {
                // Pink pastel + Putih bersih (tanpa warna gelap)
                ColorUIResource bgPink = c(255, 236, 245);
                ColorUIResource softPink = c(255, 220, 238);
                ColorUIResource accentPink = c(236, 72, 153);
                ColorUIResource borderPink = c(249, 168, 212);
                ColorUIResource textPlum = c(74, 25, 52);
                ColorUIResource textMuted = c(140, 75, 110);

                terapkanPalet(bgPink, white, softPink, accentPink, borderPink, textPlum, textMuted, white);
            }
            case "BOYS" -> {
                // Biru pastel terang + Putih bersih (tanpa pink & tanpa gelap)
                ColorUIResource bgBlue = c(232, 244, 255);
                ColorUIResource softBlue = c(210, 233, 255);
                ColorUIResource accentBlue = c(59, 130, 246);
                ColorUIResource borderBlue = c(147, 197, 253);
                ColorUIResource textNavy = c(23, 47, 84);
                ColorUIResource textMuted = c(75, 108, 148);

                terapkanPalet(bgBlue, white, softBlue, accentBlue, borderBlue, textNavy, textMuted, white);
            }
            case "DARK" -> {
                // Hitam & Abu-abu gelap + Teks putih terang (tanpa pink)
                ColorUIResource bgDark = c(24, 26, 32);
                ColorUIResource surfaceGray = c(38, 41, 50);
                ColorUIResource hoverGray = c(55, 59, 72);
                ColorUIResource accentGray = c(90, 98, 118);
                ColorUIResource borderGray = c(72, 76, 92);
                ColorUIResource textBright = c(242, 244, 248);
                ColorUIResource textMuted = c(175, 182, 198);

                terapkanPalet(bgDark, surfaceGray, hoverGray, accentGray, borderGray, textBright, textMuted, white);
            }
            default -> {
                // LIGHT: Putih & Abu-abu sangat terang (tanpa pink & tanpa gelap)
                ColorUIResource bgLight = c(244, 246, 250);
                ColorUIResource softGray = c(230, 235, 242);
                ColorUIResource accentBlue = c(37, 99, 235);
                ColorUIResource borderGray = c(203, 213, 225);
                ColorUIResource textDark = c(30, 41, 59);
                ColorUIResource textMuted = c(100, 116, 139);

                terapkanPalet(bgLight, white, softGray, accentBlue, borderGray, textDark, textMuted, white);
            }
        }

        PREFS.put("app_theme", theme);
        if (updateUI) {
            FlatLaf.updateUI();
        }
    }

    private static void terapkanPalet(ColorUIResource bg, ColorUIResource surface, ColorUIResource soft,
                                      ColorUIResource accent, ColorUIResource border,
                                      ColorUIResource text, ColorUIResource textMuted,
                                      ColorUIResource accentText) {
        UIManager.put("Panel.background", bg);
        UIManager.put("ScrollPane.background", bg);
        UIManager.put("OptionPane.background", bg);
        UIManager.put("OptionPane.messageForeground", text);

        UIManager.put("Viewport.background", surface);
        UIManager.put("Label.foreground", text);
        UIManager.put("Label.disabledForeground", textMuted);

        UIManager.put("TitlePane.background", soft);
        UIManager.put("TitlePane.foreground", text);
        UIManager.put("MenuBar.background", soft);
        UIManager.put("Menu.background", soft);
        UIManager.put("Menu.foreground", text);
        UIManager.put("MenuItem.background", surface);
        UIManager.put("MenuItem.foreground", text);
        UIManager.put("PopupMenu.background", surface);

        UIManager.put("Button.background", surface);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.hoverBackground", soft);
        UIManager.put("Button.default.background", accent);
        UIManager.put("Button.default.foreground", accentText);

        UIManager.put("Component.borderColor", border);
        UIManager.put("Component.focusColor", accent);

        UIManager.put("TextField.background", surface);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretForeground", text);
        UIManager.put("TextField.placeholderForeground", textMuted);

        UIManager.put("ComboBox.background", surface);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.buttonBackground", surface);
        UIManager.put("ComboBox.buttonArrowColor", text);
        UIManager.put("ComboBox.selectionBackground", soft);
        UIManager.put("ComboBox.selectionForeground", text);

        UIManager.put("List.background", surface);
        UIManager.put("List.foreground", text);
        UIManager.put("List.selectionBackground", soft);
        UIManager.put("List.selectionForeground", text);

        UIManager.put("Table.background", surface);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.selectionBackground", soft);
        UIManager.put("Table.selectionForeground", text);
        UIManager.put("TableHeader.background", soft);
        UIManager.put("TableHeader.foreground", text);
    }
}