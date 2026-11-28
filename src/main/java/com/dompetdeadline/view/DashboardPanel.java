package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.DashboardService;
import com.dompetdeadline.view.components.Isometric3DBarChartPanel;
import com.dompetdeadline.view.components.RoundedCardPanel;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final TransaksiRepository transaksiRepo;
    private final TugasRepository tugasRepo;
    private final KategoriRepository kategoriRepo;
    private final DashboardService dashboardService;

    private final JComboBox<YearMonth> cbBulan;
    private final JLabel lblSisaUang;
    private final JLabel lblBiayaTugas;
    private final JLabel lblStatusAnggaran;
    private final Isometric3DBarChartPanel chartPanel;
    private final JPanel panelTenggatList;

    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter FMT_BULAN = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter FMT_TENGGAT = DateTimeFormatter.ofPattern("dd MMM, HH:mm", LOCALE_ID);

    public DashboardPanel(TransaksiRepository transaksiRepo, TugasRepository tugasRepo,
                          KategoriRepository kategoriRepo, DashboardService dashboardService) {
        this.transaksiRepo = transaksiRepo;
        this.tugasRepo = tugasRepo;
        this.kategoriRepo = kategoriRepo;
        this.dashboardService = dashboardService;

        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Header + Pemilih Bulan
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard Keuangan & Tenggat");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        header.add(title, BorderLayout.WEST);

        JPanel bulanBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bulanBox.setOpaque(false);
        bulanBox.add(new JLabel("Periode:"));

        cbBulan = new JComboBox<>();
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            cbBulan.addItem(now.minusMonths(i));
        }
        cbBulan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof YearMonth ym) {
                    setText(ym.format(FMT_BULAN));
                }
                return this;
            }
        });
        cbBulan.addActionListener(e -> refreshData());
        bulanBox.add(cbBulan);
        header.add(bulanBox, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // 2. Konten Utama (KPI Cards + Grafik 3D & Tenggat)
        JPanel mainContent = new JPanel(new BorderLayout(0, 18));
        mainContent.setOpaque(false);

        // Baris KPI (3 Kartu)
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);

        lblSisaUang = new JLabel("Rp 0");
        lblBiayaTugas = new JLabel("Rp 0");
        lblStatusAnggaran = new JLabel("Aman");

        kpiRow.add(buatKartuKpi("Sisa Uang Bulan Ini", lblSisaUang, new Color(16, 185, 129)));
        kpiRow.add(buatKartuKpi("Total Biaya Tugas Aktif", lblBiayaTugas, new Color(99, 102, 241)));
        kpiRow.add(buatKartuKpi("Peringatan Anggaran", lblStatusAnggaran, new Color(245, 158, 11)));

        mainContent.add(kpiRow, BorderLayout.NORTH);

        // Baris Bawah: Grafik 3D (kiri) + 3 Tenggat Terdekat (kanan)
        JPanel bottomGrid = new JPanel(new GridBagLayout());
        bottomGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Kiri: Kartu Grafik 3D Isometrik
        RoundedCardPanel chartCard = new RoundedCardPanel(new BorderLayout(0, 12));
        JLabel chartTitle = new JLabel("Pengeluaran per Kategori (Grafik 3D Interaktif)");
        chartTitle.setFont(chartTitle.getFont().deriveFont(Font.BOLD, 15f));
        chartCard.add(chartTitle, BorderLayout.NORTH);

        chartPanel = new Isometric3DBarChartPanel();
        chartCard.add(chartPanel, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.64;
        gbc.insets = new Insets(0, 0, 0, 16);
        bottomGrid.add(chartCard, gbc);

        // Kanan: Kartu 3 Tenggat Terdekat
        RoundedCardPanel deadlineCard = new RoundedCardPanel(new BorderLayout(0, 12));
        JLabel deadlineTitle = new JLabel("3 Tenggat Terdekat");
        deadlineTitle.setFont(deadlineTitle.getFont().deriveFont(Font.BOLD, 15f));
        deadlineCard.add(deadlineTitle, BorderLayout.NORTH);

        panelTenggatList = new JPanel();
        panelTenggatList.setLayout(new BoxLayout(panelTenggatList, BoxLayout.Y_AXIS));
        panelTenggatList.setOpaque(false);
        deadlineCard.add(panelTenggatList, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.36;
        gbc.insets = new Insets(0, 0, 0, 0);
        bottomGrid.add(deadlineCard, gbc);

        mainContent.add(bottomGrid, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private RoundedCardPanel buatKartuKpi(String judul, JLabel valueLabel, Color accentColor) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.PLAIN, 13f));
        lblJudul.setForeground(UIManager.getColor("Label.disabledForeground"));
        top.add(lblJudul, BorderLayout.WEST);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillOval(0, 2, 10, 10);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(12, 14));
        top.add(dot, BorderLayout.EAST);

        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 22f));
        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        YearMonth bulanDipilih = (YearMonth) cbBulan.getSelectedItem();
        if (bulanDipilih == null) bulanDipilih = YearMonth.now();
        final YearMonth targetBulan = bulanDipilih;

        new SwingWorker<DashboardSnapshot, Void>() {
            @Override
            protected DashboardSnapshot doInBackground() throws Exception {
                List<Transaksi> transaksi = transaksiRepo.findAll();
                List<Tugas> tugas = tugasRepo.findAllWithTotalBiaya();
                List<Kategori> kategori = kategoriRepo.findAll();

                long sisaUang = dashboardService.hitungSisaUangBulan(transaksi, targetBulan);
                long biayaAktif = dashboardService.hitungTotalBiayaTugasAktif(tugas);
                List<Tugas> top3 = dashboardService.ambilTigaTenggatTerdekat(tugas);
                Map<String, Long> perKategori = dashboardService.hitungPengeluaranPerKategori(transaksi, targetBulan);

                // Cek peringatan anggaran (>= 80% batas bulanan)
                int jumlahPeringatan = 0;
                String kategoriKritis = "";
                for (Kategori k : kategori) {
                    if ("PENGELUARAN".equals(k.getJenis()) && k.getAnggaranBulanan() > 0) {
                        long terpakai = perKategori.getOrDefault(k.getNama(), 0L);
                        double rasio = (double) terpakai / k.getAnggaranBulanan();
                        if (rasio >= 0.8) {
                            jumlahPeringatan++;
                            if (kategoriKritis.isEmpty()) {
                                kategoriKritis = k.getNama() + " (" + Math.round(rasio * 100) + "%)";
                            }
                        }
                    }
                }

                return new DashboardSnapshot(sisaUang, biayaAktif, top3, perKategori, jumlahPeringatan, kategoriKritis);
            }

            @Override
            protected void done() {
                try {
                    DashboardSnapshot snap = get();
                    lblSisaUang.setText(formatRupiah(snap.sisaUang));
                    lblSisaUang.setForeground(snap.sisaUang < 0 ? new Color(239, 68, 68) : new Color(16, 185, 129));

                    lblBiayaTugas.setText(formatRupiah(snap.biayaAktif));

                    if (snap.jumlahPeringatan == 0) {
                        lblStatusAnggaran.setText("Semua Aman");
                        lblStatusAnggaran.setForeground(new Color(16, 185, 129));
                        lblStatusAnggaran.setFont(lblStatusAnggaran.getFont().deriveFont(Font.BOLD, 20f));
                    } else {
                        lblStatusAnggaran.setText(snap.kategoriKritis);
                        lblStatusAnggaran.setForeground(new Color(245, 158, 11));
                        lblStatusAnggaran.setFont(lblStatusAnggaran.getFont().deriveFont(Font.BOLD, 16f));
                    }

                    chartPanel.setData(snap.perKategori);
                    renderTenggatList(snap.top3);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DashboardPanel.this,
                        "Gagal memuat dashboard: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void renderTenggatList(List<Tugas> daftar) {
        panelTenggatList.removeAll();
        if (daftar.isEmpty()) {
            JLabel kosong = new JLabel("Tidak ada tugas aktif. Santai dulu!");
            kosong.setForeground(UIManager.getColor("Label.disabledForeground"));
            panelTenggatList.add(kosong);
        } else {
            for (Tugas t : daftar) {
                JPanel item = new JPanel(new BorderLayout(8, 4));
                item.setOpaque(false);
                item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(128, 128, 128, 45)),
                    BorderFactory.createEmptyBorder(10, 4, 10, 4)
                ));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

                JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
                left.setOpaque(false);
                JLabel lblJudul = new JLabel(t.getJudul());
                lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 13.5f));
                JLabel lblSub = new JLabel(t.getMataKuliah() + " • " + t.getTenggat().format(FMT_TENGGAT));
                lblSub.setFont(lblSub.getFont().deriveFont(Font.PLAIN, 11.5f));
                lblSub.setForeground(UIManager.getColor("Label.disabledForeground"));
                left.add(lblJudul);
                left.add(lblSub);

                JPanel right = new JPanel(new GridLayout(2, 1, 0, 2));
                right.setOpaque(false);
                JLabel lblPrioritas = new JLabel(t.getPrioritas(), SwingConstants.RIGHT);
                lblPrioritas.setFont(lblPrioritas.getFont().deriveFont(Font.BOLD, 11f));
                lblPrioritas.setForeground(warnaPrioritas(t.getPrioritas()));

                JLabel lblSisaWaktu = new JLabel(formatSisaWaktu(t.getTenggat()), SwingConstants.RIGHT);
                lblSisaWaktu.setFont(lblSisaWaktu.getFont().deriveFont(Font.PLAIN, 11f));
                right.add(lblPrioritas);
                right.add(lblSisaWaktu);

                item.add(left, BorderLayout.CENTER);
                item.add(right, BorderLayout.EAST);
                panelTenggatList.add(item);
            }
        }
        panelTenggatList.revalidate();
        panelTenggatList.repaint();
    }

    private Color warnaPrioritas(String p) {
        return switch (p) {
            case "TINGGI" -> new Color(239, 68, 68);
            case "SEDANG" -> new Color(245, 158, 11);
            default -> new Color(16, 185, 129);
        };
    }

    private String formatSisaWaktu(LocalDateTime tenggat) {
        Duration d = Duration.between(LocalDateTime.now(), tenggat);
        if (d.isNegative()) return "Terlewat!";
        long jam = d.toHours();
        if (jam < 24) return jam + " jam lagi";
        return (jam / 24) + " hari lagi";
    }

    private String formatRupiah(long nominal) {
        return NumberFormat.getCurrencyInstance(LOCALE_ID).format(nominal);
    }

    private record DashboardSnapshot(long sisaUang, long biayaAktif, List<Tugas> top3,
                                     Map<String, Long> perKategori, int jumlahPeringatan, String kategoriKritis) {}
}