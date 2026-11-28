package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.CsvService;
import com.dompetdeadline.view.components.RoundedCardPanel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

public class TransaksiPanel extends JPanel {
    private final TransaksiRepository transaksiRepo;
    private final KategoriRepository kategoriRepo;
    private final TugasRepository tugasRepo;
    private final CsvService csvService;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField txtCari;
    private final JComboBox<String> cbFilterJenis;

    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private List<Kategori> daftarKategori = new ArrayList<>();
    private List<Tugas> daftarTugas = new ArrayList<>();

    private static final Locale LOCALE_ID = new Locale("id", "ID");

    public TransaksiPanel(TransaksiRepository transaksiRepo, KategoriRepository kategoriRepo,
                          TugasRepository tugasRepo, CsvService csvService, Runnable onDataChanged) {
        this.transaksiRepo = transaksiRepo;
        this.kategoriRepo = kategoriRepo;
        this.tugasRepo = tugasRepo;
        this.csvService = csvService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Header & Tombol Aksi
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("Catatan Transaksi");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        header.add(title, BorderLayout.WEST);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setOpaque(false);

        JButton btnKategori = new JButton("Kelola Kategori");
        JButton btnImpor = new JButton("Impor CSV");
        JButton btnEkspor = new JButton("Ekspor CSV");
        JButton btnTambah = new JButton("+ Tambah Transaksi");
        btnTambah.putClientProperty("JButton.buttonType", "default");

        btnKategori.addActionListener(e -> bukaDialogKelolaKategori());
        btnImpor.addActionListener(e -> imporCsv());
        btnEkspor.addActionListener(e -> eksporCsv());
        btnTambah.addActionListener(e -> bukaDialogTransaksi(null));

        actionBar.add(btnKategori);
        actionBar.add(btnImpor);
        actionBar.add(btnEkspor);
        actionBar.add(btnTambah);
        header.add(actionBar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // 2. Kartu Tabel + Filter Pencarian
        RoundedCardPanel tableCard = new RoundedCardPanel(new BorderLayout(0, 12));

        JPanel filterBar = new JPanel(new BorderLayout(12, 0));
        filterBar.setOpaque(false);

        txtCari = new JTextField();
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kategori, tugas terkait, atau catatan...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });

        cbFilterJenis = new JComboBox<>(new String[]{"Semua Jenis", "PEMASUKAN", "PENGELUARAN"});
        cbFilterJenis.addActionListener(e -> terapkanFilter());

        JPanel rightFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilter.setOpaque(false);
        rightFilter.add(new JLabel("Filter:"));
        rightFilter.add(cbFilterJenis);

        filterBar.add(txtCari, BorderLayout.CENTER);
        filterBar.add(rightFilter, BorderLayout.EAST);
        tableCard.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Tanggal", "Kategori", "Jenis", "Jumlah (Rp)", "Tugas Terkait", "Catatan"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }

            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Integer.class;
                if (col == 4) return Long.class;
                return String.class;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(4).setCellRenderer((tbl, val, isSel, hasFoc, r, c) -> {
            JLabel lbl = new JLabel(formatRupiah((Long) val), SwingConstants.RIGHT);
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (isSel) {
                lbl.setBackground(tbl.getSelectionBackground());
                lbl.setForeground(tbl.getSelectionForeground());
            } else {
                lbl.setBackground(tbl.getBackground());
                String jenis = String.valueOf(tbl.getValueAt(r, 3));
                lbl.setForeground("PEMASUKAN".equals(jenis) ? new Color(16, 185, 129) : new Color(239, 68, 68));
            }
            return lbl;
        });

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // Tombol Ubah & Hapus di bawah tabel
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomBar.setOpaque(false);
        JButton btnUbah = new JButton("Ubah Terpilih");
        JButton btnHapus = new JButton("Hapus Terpilih");

        btnUbah.addActionListener(e -> ubahTerpilih());
        btnHapus.addActionListener(e -> hapusTerpilih());

        bottomBar.add(btnUbah);
        bottomBar.add(btnHapus);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                daftarTransaksi = transaksiRepo.findAll();
                daftarKategori = kategoriRepo.findAll();
                daftarTugas = tugasRepo.findAllWithTotalBiaya();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    tableModel.setRowCount(0);
                    for (Transaksi t : daftarTransaksi) {
                        tableModel.addRow(new Object[]{
                            t.getId(),
                            t.getTanggal().toString(),
                            t.getKategoriNama(),
                            t.getKategoriJenis(),
                            t.getJumlah(),
                            t.getTugasJudul() == null ? "-" : t.getTugasJudul(),
                            t.getCatatan() == null ? "" : t.getCatatan()
                        });
                    }
                    terapkanFilter();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                        "Gagal memuat transaksi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void terapkanFilter() {
        String keyword = txtCari.getText().trim().toLowerCase();
        String jenis = (String) cbFilterJenis.getSelectedItem();

        sorter.setRowFilter(new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (!"Semua Jenis".equals(jenis) && !entry.getStringValue(3).equals(jenis)) {
                    return false;
                }
                if (keyword.isEmpty()) return true;
                String gabungan = (entry.getStringValue(2) + " " + entry.getStringValue(5) + " " + entry.getStringValue(6)).toLowerCase();
                return gabungan.contains(keyword);
            }
        });
    }

    private void ubahTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu transaksi pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(table.convertRowIndexToModel(viewRow), 0);
        daftarTransaksi.stream().filter(t -> t.getId() == id).findFirst().ifPresent(this::bukaDialogTransaksi);
    }

    private void hapusTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        String kategori = String.valueOf(tableModel.getValueAt(modelRow, 2));

        int konfirmasi = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus transaksi kategori \"" + kategori + "\"?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                transaksiRepo.delete(id);
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TransaksiPanel.this, "Transaksi berhasil dihapus.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TransaksiPanel.this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void bukaDialogTransaksi(Transaksi existing) {
        if (daftarKategori.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu kategori terlebih dahulu.");
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
            existing == null ? "Tambah Transaksi" : "Ubah Transaksi", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtTanggal = new JTextField(existing == null ? LocalDate.now().toString() : existing.getTanggal().toString(), 18);
        JTextField txtJumlah = new JTextField(existing == null ? "" : String.valueOf(existing.getJumlah()), 18);

        JComboBox<Kategori> cbKategori = new JComboBox<>(daftarKategori.toArray(new Kategori[0]));
        if (existing != null) {
            for (int i = 0; i < daftarKategori.size(); i++) {
                if (daftarKategori.get(i).getId() == existing.getKategoriId()) {
                    cbKategori.setSelectedIndex(i);
                    break;
                }
            }
        }

        DefaultComboBoxModel<Object> tugasModel = new DefaultComboBoxModel<>();
        tugasModel.addElement("-- Tidak terkait tugas --");
        for (Tugas tg : daftarTugas) tugasModel.addElement(tg);
        JComboBox<Object> cbTugas = new JComboBox<>(tugasModel);
        if (existing != null && existing.getTugasId() != null) {
            for (int i = 1; i < tugasModel.getSize(); i++) {
                if (((Tugas) tugasModel.getElementAt(i)).getId() == existing.getTugasId()) {
                    cbTugas.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField txtCatatan = new JTextField(existing == null ? "" : existing.getCatatan(), 18);

        Object[][] rows = {
            {"Tanggal (YYYY-MM-DD):", txtTanggal},
            {"Jumlah (Rupiah):", txtJumlah},
            {"Kategori:", cbKategori},
            {"Tugas Terkait (Opsional):", cbTugas},
            {"Catatan:", txtCatatan}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.0;
            form.add(new JLabel((String) rows[i][0]), gbc);
            gbc.gridx = 1; gbc.weightx = 1.0;
            form.add((Component) rows[i][1], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan");
        btnBatal.addActionListener(e -> dialog.dispose());

        btnSimpan.addActionListener(e -> {
            LocalDate tanggal;
            try {
                tanggal = LocalDate.parse(txtTanggal.getText().trim());
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format tanggal salah. Gunakan YYYY-MM-DD, misalnya 2026-11-28.", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtTanggal.requestFocus();
                return;
            }

            long jumlah;
            try {
                jumlah = Long.parseLong(txtJumlah.getText().trim());
                if (jumlah <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Jumlah harus angka bulat positif tanpa titik/koma, misalnya 25000.", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtJumlah.requestFocus();
                return;
            }

            Kategori kat = (Kategori) cbKategori.getSelectedItem();
            Object selectedTugas = cbTugas.getSelectedItem();
            Integer tugasId = (selectedTugas instanceof Tugas tg) ? tg.getId() : null;
            String catatan = txtCatatan.getText().trim();

            Transaksi tr = new Transaksi(tanggal, jumlah, kat.getId(), tugasId, catatan);
            if (existing != null) tr.setId(existing.getId());

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (existing == null) transaksiRepo.insert(tr);
                    else transaksiRepo.update(tr);
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        dialog.dispose();
                        onDataChanged.run();
                        JOptionPane.showMessageDialog(TransaksiPanel.this, "Transaksi berhasil disimpan.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Gagal menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(btnSimpan);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void bukaDialogKelolaKategori() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Kelola Kategori", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.setSize(560, 440);

        String[] cols = {"ID", "Nama Kategori", "Jenis", "Anggaran Bulanan"};
        DefaultTableModel katModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tblKat = new JTable(katModel);
        tblKat.setRowHeight(28);
        tblKat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKat.getColumnModel().getColumn(0).setMaxWidth(50);

        Runnable muatTabelKategori = () -> {
            new SwingWorker<List<Kategori>, Void>() {
                @Override
                protected List<Kategori> doInBackground() throws Exception {
                    return kategoriRepo.findAll();
                }
                @Override
                protected void done() {
                    try {
                        daftarKategori = get();
                        katModel.setRowCount(0);
                        for (Kategori k : daftarKategori) {
                            katModel.addRow(new Object[]{
                                k.getId(),
                                k.getNama(),
                                k.getJenis(),
                                k.getAnggaranBulanan() == 0 ? "Bebas" : formatRupiah(k.getAnggaranBulanan())
                            });
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Gagal memuat kategori: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        };

        // Form Tambah Kategori di bagian atas
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNama = new JTextField(14);
        JComboBox<String> cbJenis = new JComboBox<>(new String[]{"PENGELUARAN", "PEMASUKAN"});
        JTextField txtAnggaran = new JTextField("0", 10);
        JButton btnTambah = new JButton("Tambah");
        btnTambah.putClientProperty("JButton.buttonType", "default");

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; formPanel.add(txtNama, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; formPanel.add(new JLabel("Jenis:"), gbc);
        gbc.gridx = 3; formPanel.add(cbJenis, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Anggaran (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; formPanel.add(txtAnggaran, gbc);
        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 0.0; formPanel.add(btnTambah, gbc);

        btnTambah.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama kategori tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long anggaran;
            try {
                anggaran = Long.parseLong(txtAnggaran.getText().trim());
                if (anggaran < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Anggaran harus berupa angka bulat >= 0.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Kategori baru = new Kategori(nama, (String) cbJenis.getSelectedItem(), anggaran);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    kategoriRepo.insert(baru);
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        txtNama.setText("");
                        txtAnggaran.setText("0");
                        muatTabelKategori.run();
                        onDataChanged.run();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Gagal menambah kategori (pastikan nama belum dipakai).", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        // Tabel daftar kategori di tengah
        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));
        tableWrap.add(new JScrollPane(tblKat), BorderLayout.CENTER);

        // Tombol Hapus & Tutup di bawah
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        JButton btnHapus = new JButton("Hapus Kategori Terpilih");
        JButton btnTutup = new JButton("Tutup");

        btnTutup.addActionListener(e -> dialog.dispose());
        btnHapus.addActionListener(e -> {
            int row = tblKat.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Pilih kategori yang ingin dihapus terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int id = (Integer) katModel.getValueAt(row, 0);
            String nama = String.valueOf(katModel.getValueAt(row, 1));

            int konfirmasi = JOptionPane.showConfirmDialog(dialog,
                "Yakin ingin menghapus kategori \"" + nama + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (konfirmasi != JOptionPane.YES_OPTION) return;

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    kategoriRepo.delete(id);
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        muatTabelKategori.run();
                        onDataChanged.run();
                        JOptionPane.showMessageDialog(dialog, "Kategori \"" + nama + "\" berhasil dihapus.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog,
                            "Kategori \"" + nama + "\" tidak bisa dihapus karena masih dipakai oleh transaksi.\nHapus atau ubah transaksi terkait terlebih dahulu.",
                            "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }.execute();
        });

        bottomPanel.add(btnHapus);
        bottomPanel.add(btnTutup);

        dialog.add(formPanel, BorderLayout.NORTH);
        dialog.add(tableWrap, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(btnTambah);

        muatTabelKategori.run();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void eksporCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Transaksi sebagai CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("dompet_deadline_transaksi.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                csvService.exportTransaksi(daftarTransaksi, file);
                JOptionPane.showMessageDialog(this, "Berhasil mengekspor " + daftarTransaksi.size() + " transaksi ke:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void imporCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Berkas CSV untuk Diimpor");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    return csvService.importTransaksi(file, kategoriRepo, transaksiRepo);
                }
                @Override
                protected void done() {
                    try {
                        int count = get();
                        onDataChanged.run();
                        JOptionPane.showMessageDialog(TransaksiPanel.this, "Berhasil mengimpor " + count + " transaksi.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(TransaksiPanel.this, "Gagal impor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    private String formatRupiah(long nominal) {
        return NumberFormat.getCurrencyInstance(LOCALE_ID).format(nominal);
    }
}