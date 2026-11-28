package com.dompetdeadline.view.components;

import com.dompetdeadline.Main;
import javax.swing.*;
import java.awt.*;

public class RoundedCardPanel extends JPanel {
    private final int radius = 16;

    public RoundedCardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        String theme = Main.PREFS.get("app_theme", "GIRLY");
        Color cardBg;
        Color borderColor;

        switch (theme) {
            case "DARK" -> {
                cardBg = new Color(38, 41, 50);
                borderColor = new Color(72, 76, 92);
            }
            case "GIRLY" -> {
                cardBg = Color.WHITE;
                borderColor = new Color(249, 168, 212);
            }
            case "BOYS" -> {
                cardBg = Color.WHITE;
                borderColor = new Color(147, 197, 253);
            }
            default -> {
                cardBg = Color.WHITE;
                borderColor = new Color(216, 222, 232);
            }
        }

        g2.setColor(cardBg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.setColor(borderColor);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}