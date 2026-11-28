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

        if ("DARK".equals(theme)) {
            cardBg = new Color(36, 38, 50);
            borderColor = new Color(65, 68, 86);
        } else if ("GIRLY".equals(theme)) {
            cardBg = Color.WHITE;
            borderColor = new Color(249, 168, 212);
        } else if ("BOYS".equals(theme)) {
            cardBg = Color.WHITE;
            borderColor = new Color(147, 197, 253);
        } else {
            cardBg = Color.WHITE;
            borderColor = new Color(226, 232, 240);
        }

        g2.setColor(cardBg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.setColor(borderColor);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}