package com.dompetdeadline.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

public class Isometric3DBarChartPanel extends JPanel {
    private Map<String, Long> data = new LinkedHashMap<>();
    private final List<Rectangle2D> hitBoxes = new ArrayList<>();
    private final List<String> keys = new ArrayList<>();
    private int hoveredIndex = -1;
    private float animProgress = 0f;
    private javax.swing.Timer animTimer;

    private static final Color[] PALETTE = {
        new Color(99, 102, 241),   // Indigo
        new Color(16, 185, 129),   // Emerald
        new Color(245, 158, 11),   // Amber
        new Color(236, 72, 153),   // Pink
        new Color(14, 165, 233),   // Sky
        new Color(139, 92, 246)    // Violet
    };

    public Isometric3DBarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(560, 320));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int found = -1;
                for (int i = 0; i < hitBoxes.size(); i++) {
                    if (hitBoxes.get(i).contains(e.getPoint())) {
                        found = i;
                        break;
                    }
                }
                if (found != hoveredIndex) {
                    hoveredIndex = found;
                    setCursor(found >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredIndex = -1;
                repaint();
            }
        });
    }

    public void setData(Map<String, Long> newData) {
        this.data = new LinkedHashMap<>(newData);
        this.animProgress = 0f;
        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
        animTimer = new javax.swing.Timer(16, e -> {
            animProgress = Math.min(1f, animProgress + 0.07f);
            repaint();
            if (animProgress >= 1f) animTimer.stop();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int w = getWidth();
        int h = getHeight();
        Color textColor = UIManager.getColor("Label.foreground");
        Color gridColor = new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 30);

        if (data.isEmpty()) {
            g2.setColor(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 140));
            g2.setFont(getFont().deriveFont(Font.PLAIN, 14f));
            String emptyMsg = "Belum ada pengeluaran pada bulan ini.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyMsg, (w - fm.stringWidth(emptyMsg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int padLeft = 72, padRight = 32, padTop = 36, padBottom = 54;
        int chartW = w - padLeft - padRight;
        int chartH = h - padTop - padBottom;
        int depthX = 14, depthY = 10; // Kedalaman 3D isometrik

        long maxVal = data.values().stream().mapToLong(Long::longValue).max().orElse(100_000L);
        long niceMax = ((maxVal / 50_000L) + 1) * 50_000L;

        // 1. Gambar garis bantu (grid) & label sumbu Y
        int steps = 4;
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        Stroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4, 4}, 0);
        for (int i = 0; i <= steps; i++) {
            int y = padTop + chartH - (int) ((chartH * i) / (double) steps);
            g2.setColor(gridColor);
            g2.setStroke(dashed);
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            long val = (niceMax * i) / steps;
            String label = formatSingkat(val);
            g2.setColor(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 180));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, padLeft - fm.stringWidth(label) - 10, y + 4);
        }

        // 2. Gambar alas 3D tipis (floor plane)
        Path2D floor = new Path2D.Double();
        floor.moveTo(padLeft, padTop + chartH);
        floor.lineTo(padLeft + depthX, padTop + chartH - depthY);
        floor.lineTo(padLeft + chartW + depthX, padTop + chartH - depthY);
        floor.lineTo(padLeft + chartW, padTop + chartH);
        floor.closePath();
        g2.setColor(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 15));
        g2.fill(floor);

        // 3. Gambar setiap batang 3D isometrik
        hitBoxes.clear();
        keys.clear();
        int count = data.size();
        int slotW = Math.max(40, chartW / count);
        int barW = Math.min(54, (int) (slotW * 0.52));

        // Easing cubic out agar animasi terasa mewah
        float eased = 1f - (float) Math.pow(1f - animProgress, 3);

        int idx = 0;
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            keys.add(entry.getKey());
            long value = entry.getValue();
            double ratio = (double) value / niceMax;
            int barH = Math.max(4, (int) (chartH * ratio * eased));

            int x = padLeft + idx * slotW + (slotW - barW) / 2;
            int y = padTop + chartH - barH;
            boolean hovered = (idx == hoveredIndex);

            Color base = PALETTE[idx % PALETTE.length];
            if (hovered) base = base.brighter();
            Color topColor = blend(base, Color.WHITE, 0.28f);
            Color sideColor = blend(base, Color.BLACK, 0.26f);

            // Bayangan halus di bawah batang
            g2.setColor(new Color(0, 0, 0, hovered ? 45 : 22));
            g2.fillOval(x + 4, padTop + chartH - 3, barW + depthX - 4, 8);

            // Sisi kanan 3D (lebih gelap)
            Path2D rightFace = new Path2D.Double();
            rightFace.moveTo(x + barW, y);
            rightFace.lineTo(x + barW + depthX, y - depthY);
            rightFace.lineTo(x + barW + depthX, padTop + chartH - depthY);
            rightFace.lineTo(x + barW, padTop + chartH);
            rightFace.closePath();
            g2.setColor(sideColor);
            g2.fill(rightFace);

            // Sisi atas 3D (lebih terang)
            Path2D topFace = new Path2D.Double();
            topFace.moveTo(x, y);
            topFace.lineTo(x + depthX, y - depthY);
            topFace.lineTo(x + barW + depthX, y - depthY);
            topFace.lineTo(x + barW, y);
            topFace.closePath();
            g2.setColor(topColor);
            g2.fill(topFace);

            // Sisi depan (gradasi vertikal)
            GradientPaint frontGrad = new GradientPaint(x, y, base, x, padTop + chartH, blend(base, Color.BLACK, 0.15f));
            g2.setPaint(frontGrad);
            Rectangle2D frontRect = new Rectangle2D.Double(x, y, barW, barH);
            g2.fill(frontRect);

            // Garis tepi halus (highlight 3D)
            g2.setStroke(new BasicStroke(0.8f));
            g2.setColor(new Color(255, 255, 255, 70));
            g2.drawLine(x, y, x + barW, y);

            hitBoxes.add(new Rectangle2D.Double(x, y - depthY, barW + depthX, barH + depthY));

            // Label nilai di atas batang
            g2.setFont(getFont().deriveFont(Font.BOLD, 11f));
            String valStr = formatSingkat(value);
            FontMetrics fmVal = g2.getFontMetrics();
            g2.setColor(textColor);
            g2.drawString(valStr, x + (barW + depthX - fmVal.stringWidth(valStr)) / 2, y - depthY - 6);

            // Label kategori di sumbu X (dipotong rapi agar tidak bertumpuk)
            g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
            String catLabel = potongTeks(entry.getKey(), g2.getFontMetrics(), slotW - 8);
            FontMetrics fmCat = g2.getFontMetrics();
            g2.setColor(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 210));
            g2.drawString(catLabel, x + (barW - fmCat.stringWidth(catLabel)) / 2, padTop + chartH + 22);

            idx++;
        }

        // 4. Tooltip melayang saat mouse hover
        if (hoveredIndex >= 0 && hoveredIndex < keys.size()) {
            String key = keys.get(hoveredIndex);
            long val = data.get(key);
            Rectangle2D hb = hitBoxes.get(hoveredIndex);
            String tip = key + ": " + formatRupiah(val);

            g2.setFont(getFont().deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(tip) + 20;
            int th = 28;
            int tx = (int) Math.max(8, Math.min(w - tw - 8, hb.getCenterX() - tw / 2.0));
            int ty = (int) Math.max(6, hb.getY() - th - 14);

            g2.setColor(new Color(24, 24, 37, 230));
            g2.fillRoundRect(tx, ty, tw, th, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawString(tip, tx + 10, ty + 18);
        }

        g2.dispose();
    }

    private String formatSingkat(long val) {
        if (val >= 1_000_000) return String.format("Rp %.1fjt", val / 1_000_000.0);
        if (val >= 1_000) return String.format("Rp %dk", val / 1_000);
        return "Rp " + val;
    }

    private String formatRupiah(long val) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(val);
    }

    private String potongTeks(String text, FontMetrics fm, int maxW) {
        if (fm.stringWidth(text) <= maxW) return text;
        while (text.length() > 3 && fm.stringWidth(text + "...") > maxW) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }

    private Color blend(Color c1, Color c2, float ratio) {
        float ir = 1f - ratio;
        return new Color(
            (int) (c1.getRed() * ir + c2.getRed() * ratio),
            (int) (c1.getGreen() * ir + c2.getGreen() * ratio),
            (int) (c1.getBlue() * ir + c2.getBlue() * ratio)
        );
    }
}