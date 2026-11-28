package com.dompetdeadline.view;

import com.dompetdeadline.Main;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.CsvService;
import com.dompetdeadline.service.DashboardService;
import com.dompetdeadline.service.DeadlineReminderService;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final DashboardPanel dashboardPanel;
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;

    private final JButton btnNavDashboard;
    private final JButton btnNavTransaksi;
    private final JButton btnNavTugas;
    private final JToggleButton btnToggleTema;

    public MainFrame() {
        super("Dompet Deadline — Keuangan & Tenggat Mahasiswa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 660));
        setSize(1160, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Inisialisasi Repository & Service
        KategoriRepository kategoriRepo = new KategoriRepository();
        TugasRepository tugasRepo = new TugasRepository();
        TransaksiRepository transaksiRepo = new TransaksiRepository();
        DashboardService dashboardService = new DashboardService();
        CsvService csvService = new CsvService();

        // Inisialisasi Panel Utama
        dashboardPanel = new DashboardPanel(transaksiRepo, tugasRepo, kategoriRepo, dashboardService);
        transaksiPanel = new TransaksiPanel(transaksiRepo, kategoriRepo, tugasRepo, csvService, this::refreshAll);
        tugasPanel = new TugasPanel(tugasRepo, this::refreshAll);

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(transaksiPanel, "TRANSAKSI");
        contentPanel.add(tugasPanel, "TUGAS");

        // Menu Bar
        setJMenuBar(buatMenuBar());

        // Sidebar Kiri Modern
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(128, 128, 128, 45)),
            BorderFactory.createEmptyBorder(20, 14, 20, 14)
        ));

        // Logo / Judul Aplikasi di Sidebar
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 22, 6));

        JLabel lblBrand = new JLabel("Dompet Deadline");
        lblBrand.setFont(lblBrand.getFont().deriveFont(Font.BOLD, 18f));
        JLabel lblTag = new JLabel("Campus Finance & Tasks");
        lblTag.setFont(lblTag.getFont().deriveFont(Font.PLAIN, 11.5f));
        lblTag.setForeground(UIManager.getColor("Label.disabledForeground"));
        brandPanel.add(lblBrand);
        brandPanel.add(lblTag);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Tombol Navigasi
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        btnNavDashboard = buatTombolNav("Dashboard", "DASHBOARD");
        btnNavTransaksi = buatTombolNav("Transaksi", "TRANSAKSI");
        btnNavTugas = buatTombolNav("Tugas Kuliah", "TUGAS");

        navList.add(btnNavDashboard);
        navList.add(Box.createVerticalStrut(8));
        navList.add(btnNavTransaksi);
        navList.add(Box.createVerticalStrut(8));
        navList.add(btnNavTugas);
        sidebar.add(navList, BorderLayout.CENTER);

        // Toggle Tema Gelap / Terang di bawah Sidebar
        boolean isDark = Main.PREFS.getBoolean("dark_mode", true);
        btnToggleTema = new JToggleButton(isDark ? "Mode: Gelap" : "Mode: Terang", isDark);
        btnToggleTema.setFocusPainted(false);
        btnToggleTema.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnToggleTema.addActionListener(e -> gantiTema(btnToggleTema.isSelected()));
        sidebar.add(btnToggleTema, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Mulai pengingat tenggat 24 jam (SystemTray / Dialog)
        new DeadlineReminderService(tugasRepo, dashboardService).start();

        // Tampilkan Dashboard & muat data awal
        pilihHalaman("DASHBOARD");
        refreshAll();
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("Aplikasi");
        JMenuItem itemRefresh = new JMenuItem("Muat Ulang Data");
        itemRefresh.setAccelerator(KeyStroke.getKeyStroke("F5"));
        itemRefresh.addActionListener(e -> refreshAll());

        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.addActionListener(e -> dispose());

        menuFile.add(itemRefresh);
        menuFile.addSeparator();
        menuFile.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemTentang = new JMenuItem("Tentang Dompet Deadline");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Dompet Deadline v1.0.0\nAplikasi Keuangan & Tenggat Tugas Mahasiswa\nDibangun dengan Java Swing, SQLite JDBC, dan FlatLaf.",
            "Tentang Aplikasi", JOptionPane.INFORMATION_MESSAGE));
        menuBantuan.add(itemTentang);

        menuBar.add(menuFile);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private JButton buatTombolNav(String teks, String cardName) {
        JButton btn = new JButton(teks);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 13.5f));
        btn.addActionListener(e -> pilihHalaman(cardName));
        return btn;
    }

    private void pilihHalaman(String cardName) {
        cardLayout.show(contentPanel, cardName);
        btnNavDashboard.putClientProperty("JButton.buttonType", "DASHBOARD".equals(cardName) ? "default" : null);
        btnNavTransaksi.putClientProperty("JButton.buttonType", "TRANSAKSI".equals(cardName) ? "default" : null);
        btnNavTugas.putClientProperty("JButton.buttonType", "TUGAS".equals(cardName) ? "default" : null);
    }

    private void gantiTema(boolean dark) {
        try {
            UIManager.setLookAndFeel(dark ? new FlatDarkLaf() : new FlatLightLaf());
            FlatLaf.updateUI();
            Main.PREFS.putBoolean("dark_mode", dark);
            btnToggleTema.setText(dark ? "Mode: Gelap" : "Mode: Terang");
            repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengganti tema: " + ex.getMessage());
        }
    }

    private void refreshAll() {
        dashboardPanel.refreshData();
        transaksiPanel.refreshData();
        tugasPanel.refreshData();
    }
}