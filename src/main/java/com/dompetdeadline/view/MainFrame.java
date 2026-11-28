package com.dompetdeadline.view;

import com.dompetdeadline.Main;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.CsvService;
import com.dompetdeadline.service.DashboardService;
import com.dompetdeadline.service.DeadlineReminderService;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final DashboardPanel dashboardPanel;
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;

    private final JButton btnNavDashboard;
    private final JButton btnNavTransaksi;
    private final JButton btnNavTugas;
    private final JComboBox<String> cbTema;

    public MainFrame() {
        super("Dompet Digital Mahasiswa");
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

        setJMenuBar(buatMenuBar());

        // Sidebar Kiri (garis pemisah netral abu-abu halus agar cocok di semua tema)
        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(128, 128, 128, 50)),
            BorderFactory.createEmptyBorder(20, 14, 20, 14)
        ));

        // Judul Aplikasi di Sidebar
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 12, 6));

        JLabel lblBrand = new JLabel("✿ Dompet Digital");
        lblBrand.setFont(lblBrand.getFont().deriveFont(Font.BOLD, 17f));
        JLabel lblSub = new JLabel("Mahasiswa (｡•̀ᴗ-)✧");
        lblSub.setFont(lblSub.getFont().deriveFont(Font.PLAIN, 12.5f));
        brandPanel.add(lblBrand);
        brandPanel.add(lblSub);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Tombol Navigasi
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        btnNavDashboard = buatTombolNav("★  Dashboard", "DASHBOARD");
        btnNavTransaksi = buatTombolNav("♡  Transaksi", "TRANSAKSI");
        btnNavTugas = buatTombolNav("✿  Tugas Kuliah", "TUGAS");

        navList.add(btnNavDashboard);
        navList.add(Box.createVerticalStrut(8));
        navList.add(btnNavTransaksi);
        navList.add(Box.createVerticalStrut(8));
        navList.add(btnNavTugas);
        sidebar.add(navList, BorderLayout.CENTER);

        // Bagian Bawah Sidebar: Maskot + Pilihan 4 Tema
        JPanel bottomSidebar = new JPanel(new BorderLayout(0, 10));
        bottomSidebar.setOpaque(false);

        JLabel lblMascot = buatLabelMaskot();
        if (lblMascot != null) {
            bottomSidebar.add(lblMascot, BorderLayout.CENTER);
        }

        JPanel themeBox = new JPanel(new BorderLayout(0, 4));
        themeBox.setOpaque(false);
        JLabel lblTema = new JLabel("Tema Tampilan:");
        lblTema.setFont(lblTema.getFont().deriveFont(Font.PLAIN, 11.5f));

        cbTema = new JComboBox<>(new String[]{"✿ Girly", "★ Boys", "☀ Terang", "☾ Gelap"});
        String saved = Main.PREFS.get("app_theme", "GIRLY");
        cbTema.setSelectedIndex(switch (saved) {
            case "BOYS" -> 1;
            case "LIGHT" -> 2;
            case "DARK" -> 3;
            default -> 0;
        });
        cbTema.addActionListener(e -> {
            String kodeTema = switch (cbTema.getSelectedIndex()) {
                case 1 -> "BOYS";
                case 2 -> "LIGHT";
                case 3 -> "DARK";
                default -> "GIRLY";
            };
            gantiTema(kodeTema);
        });

        themeBox.add(lblTema, BorderLayout.NORTH);
        themeBox.add(cbTema, BorderLayout.CENTER);
        bottomSidebar.add(themeBox, BorderLayout.SOUTH);

        sidebar.add(bottomSidebar, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Pengingat tenggat 24 jam
        new DeadlineReminderService(tugasRepo, dashboardService).start();

        pilihHalaman("DASHBOARD");
        refreshAll();
    }

    private JLabel buatLabelMaskot() {
        URL imgUrl = getClass().getResource("/images/mascot.png");
        if (imgUrl == null) {
            JLabel fallback = new JLabel("<html><center>✧ Semangat nugas!<br>Jangan boros ya ♡</center></html>", SwingConstants.CENTER);
            fallback.setFont(fallback.getFont().deriveFont(Font.ITALIC, 11.5f));
            fallback.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
            return fallback;
        }
        ImageIcon raw = new ImageIcon(imgUrl);
        Image scaled = raw.getImage().getScaledInstance(145, 145, Image.SCALE_SMOOTH);
        JLabel lbl = new JLabel(new ImageIcon(scaled), SwingConstants.CENTER);
        lbl.setToolTipText("Semangat nugasnya! (ﾉ◕ヮ◕)ﾉ*:･ﾟ✧");
        return lbl;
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
        JMenuItem itemTentang = new JMenuItem("Tentang Aplikasi");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Dompet Digital Mahasiswa v1.0 ✿\nPencatat keuangan harian dan tenggat tugas kuliah.",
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
        btn.setPreferredSize(new Dimension(195, 40));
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

    private void gantiTema(String kodeTema) {
        try {
            Main.applyTheme(kodeTema, true);
            SwingUtilities.updateComponentTreeUI(this);
            refreshAll();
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