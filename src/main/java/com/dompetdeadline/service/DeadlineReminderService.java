package com.dompetdeadline.service;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.TugasRepository;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;

public class DeadlineReminderService {
    private final TugasRepository tugasRepo;
    private final DashboardService dashboardService;
    private final Set<Integer> notifiedTaskIds = new HashSet<>();
    private javax.swing.Timer timer;
    private TrayIcon trayIcon;

    public DeadlineReminderService(TugasRepository tugasRepo, DashboardService dashboardService) {
        this.tugasRepo = tugasRepo;
        this.dashboardService = dashboardService;
        setupSystemTray();
    }

    private void setupSystemTray() {
        if (!SystemTray.isSupported()) return;
        try {
            BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(99, 102, 241));
            g.fillOval(1, 1, 14, 14);
            g.dispose();

            trayIcon = new TrayIcon(img, "Dompet Deadline");
            trayIcon.setImageAutoSize(true);
            SystemTray.getSystemTray().add(trayIcon);
        } catch (Exception ignored) {}
    }

    public void start() {
        cekTenggat();
        timer = new javax.swing.Timer(60_000 * 5, e -> cekTenggat());
        timer.start();
    }

    private void cekTenggat() {
        new SwingWorker<List<Tugas>, Void>() {
            @Override
            protected List<Tugas> doInBackground() throws Exception {
                return dashboardService.cariTugasMendesak24Jam(
                    tugasRepo.findAllWithTotalBiaya(), LocalDateTime.now()
                );
            }

            @Override
            protected void done() {
                try {
                    for (Tugas t : get()) {
                        if (notifiedTaskIds.add(t.getId())) {
                            kirimNotifikasi("Tenggat < 24 Jam: " + t.getJudul(),
                                    "Mata Kuliah: " + t.getMataKuliah() + " | Prioritas: " + t.getPrioritas());
                        }
                    }
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void kirimNotifikasi(String judul, String pesan) {
        if (trayIcon != null) {
            trayIcon.displayMessage(judul, pesan, TrayIcon.MessageType.WARNING);
        } else {
            JOptionPane.showMessageDialog(null, pesan, judul, JOptionPane.WARNING_MESSAGE);
        }
    }
}