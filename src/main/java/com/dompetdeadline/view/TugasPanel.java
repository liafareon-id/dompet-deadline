package com.dompetdeadline.view;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.view.components.RoundedCardPanel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

public class TugasPanel extends JPanel {
    private final TugasRepository tugasRepo;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField txtCari;
    private final JComboBox<String> cbFilterStatus;

    private List<Tugas> daftarTugas = new ArrayList<>();

    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter FMT_INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public TugasPanel(TugasRepository tugasRepo, Runnable onDataChanged) {
        this.tugasRepo = tugasRepo;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Daftar Tugas & Biaya Kuliah");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        header.add(title, BorderLayout.WEST);

        JButton btnTambah = new JButton("+ Tambah Tugas");
        btnTambah.putClientProperty("JButton.buttonType", "default");
        btnTambah.addActionListener(e -> bukaDialogTugas(null));
        header.add(btnTambah, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // 2. Kartu Tabel
        RoundedCardPanel tableCard = new RoundedCardPanel(new BorderLayout(0, 12));

        JPanel filterBar = new JPanel(new BorderLayout(12, 0));
        filterBar.setOpaque(false);

        txtCari = new JTextField();
        txtCari.putClientProperty("JTextField.placeholderText", "Cari judul tugas atau mata kuliah...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });

        cbFilterStatus = new JComboBox<>(new String[]{"Semua Status", "Aktif", "Selesai"});
        cbFilterStatus.addActionListener(e -> terapkanFilter());

        JPanel rightFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilter.setOpaque(false);
        rightFilter.add(new JLabel("Status:"));
        rightFilter.add(cbFilterStatus);

        filterBar.add(txtCari, BorderLayout.CENTER);
        filterBar.add(rightFilter, BorderLayout.EAST);
        tableCard.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Total Biaya", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }

            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Integer.class;
                if (col == 5) return Long.class;
                return String.class;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(55);

        // Renderer warna prioritas
        table.getColumnModel().getColumn(4).setCellRenderer((tbl, val, isSel, hasFoc, r, c) -> {
            String p = String.valueOf(val);
            JLabel lbl = new JLabel(p, SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11.5f));
            if (isSel) {
                lbl.setBackground(tbl.getSelectionBackground());
                lbl.setForeground(tbl.getSelectionForeground());
            } else {
                lbl.setBackground(tbl.getBackground());
                lbl.setForeground(switch (p) {
                    case "TINGGI" -> new Color(239, 68, 68);
                    case "SEDANG" -> new Color(245, 158, 11);
                    default -> new Color(16, 185, 129);
                });
            }
            return lbl;
        });

        // Renderer total biaya Rupiah
        table.getColumnModel().getColumn(5).setCellRenderer((tbl, val, isSel, hasFoc, r, c) -> {
            JLabel lbl = new JLabel(formatRupiah((Long) val), SwingConstants.RIGHT);
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (isSel) {
                lbl.setBackground(tbl.getSelectionBackground());
                lbl.setForeground(tbl.getSelectionForeground());
            } else {
                lbl.setBackground(tbl.getBackground());
                lbl.setForeground(tbl.getForeground());
            }
            return lbl;
        });

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // Tombol aksi bawah
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomBar.setOpaque(false);
        JButton btnToggle = new JButton("Tandai Selesai / Aktif");
        JButton btnUbah = new JButton("Ubah Terpilih");
        JButton btnHapus = new JButton("Hapus Terpilih");

        btnToggle.addActionListener(e -> toggleSelesaiTerpilih());
        btnUbah.addActionListener(e -> ubahTerpilih());
        btnHapus.addActionListener(e -> hapusTerpilih());

        bottomBar.add(btnToggle);
        bottomBar.add(btnUbah);
        bottomBar.add(btnHapus);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        new SwingWorker<List<Tugas>, Void>() {
            @Override
            protected List<Tugas> doInBackground() throws Exception {
                return tugasRepo.findAllWithTotalBiaya();
            }

            @Override
            protected void done() {
                try {
                    daftarTugas = get();
                    tableModel.setRowCount(0);
                    for (Tugas t : daftarTugas) {
                        tableModel.addRow(new Object[]{
                            t.getId(),
                            t.getJudul(),
                            t.getMataKuliah(),
                            t.getTenggat().format(FMT_INPUT),
                            t.getPrioritas(),
                            t.getTotalBiaya(),
                            t.isSelesai() ? "Selesai" : "Aktif"
                        });
                    }
                    terapkanFilter();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TugasPanel.this,
                        "Gagal memuat tugas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void terapkanFilter() {
        String keyword = txtCari.getText().trim().toLowerCase();
        String status = (String) cbFilterStatus.getSelectedItem();

        sorter.setRowFilter(new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (!"Semua Status".equals(status) && !entry.getStringValue(6).equals(status)) {
                    return false;
                }
                if (keyword.isEmpty()) return true;
                String gabungan = (entry.getStringValue(1) + " " + entry.getStringValue(2)).toLowerCase();
                return gabungan.contains(keyword);
            }
        });
    }

    private Optional<Tugas> ambilTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu tugas pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return Optional.empty();
        }
        int id = (Integer) tableModel.getValueAt(table.convertRowIndexToModel(viewRow), 0);
        return daftarTugas.stream().filter(t -> t.getId() == id).findFirst();
    }

    private void ubahTerpilih() {
        ambilTerpilih().ifPresent(this::bukaDialogTugas);
    }

    private void toggleSelesaiTerpilih() {
        ambilTerpilih().ifPresent(t -> new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tugasRepo.toggleSelesai(t.getId(), !t.isSelesai());
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    onDataChanged.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TugasPanel.this, "Gagal memperbarui status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute());
    }

    private void hapusTerpilih() {
        ambilTerpilih().ifPresent(t -> {
            int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus tugas \"" + t.getJudul() + "\"?\n(Transaksi terkait tetap tersimpan tanpa tautan tugas.)",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (konfirmasi != JOptionPane.YES_OPTION) return;

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    tugasRepo.delete(t.getId());
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        onDataChanged.run();
                        JOptionPane.showMessageDialog(TugasPanel.this, "Tugas berhasil dihapus.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(TugasPanel.this, "Gagal menghapus tugas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });
    }

    private void bukaDialogTugas(Tugas existing) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
            existing == null ? "Tambah Tugas Baru" : "Ubah Tugas", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtJudul = new JTextField(existing == null ? "" : existing.getJudul(), 20);
        JTextField txtMatkul = new JTextField(existing == null ? "" : existing.getMataKuliah(), 20);
        String defaultTenggat = existing == null
            ? LocalDateTime.now().plusDays(2).withHour(23).withMinute(59).format(FMT_INPUT)
            : existing.getTenggat().format(FMT_INPUT);
        JTextField txtTenggat = new JTextField(defaultTenggat, 20);
        JComboBox<String> cbPrioritas = new JComboBox<>(new String[]{"TINGGI", "SEDANG", "RENDAH"});
        if (existing != null) cbPrioritas.setSelectedItem(existing.getPrioritas());

        Object[][] rows = {
            {"Judul Tugas:", txtJudul},
            {"Mata Kuliah:", txtMatkul},
            {"Tenggat (YYYY-MM-DD HH:mm):", txtTenggat},
            {"Prioritas:", cbPrioritas}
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
            String judul = txtJudul.getText().trim();
            String matkul = txtMatkul.getText().trim();
            if (judul.isEmpty() || matkul.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Judul tugas dan mata kuliah wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDateTime tenggat;
            try {
                tenggat = LocalDateTime.parse(txtTenggat.getText().trim(), FMT_INPUT);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format tenggat salah. Gunakan YYYY-MM-DD HH:mm, misalnya 2026-12-01 23:59.", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtTenggat.requestFocus();
                return;
            }

            String prioritas = (String) cbPrioritas.getSelectedItem();
            Tugas tugas = new Tugas(judul, matkul, tenggat, prioritas);
            if (existing != null) {
                tugas.setId(existing.getId());
                tugas.setSelesai(existing.isSelesai());
            }

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (existing == null) tugasRepo.insert(tugas);
                    else tugasRepo.update(tugas);
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        dialog.dispose();
                        onDataChanged.run();
                        JOptionPane.showMessageDialog(TugasPanel.this, "Tugas berhasil disimpan.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Gagal menyimpan tugas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private String formatRupiah(long nominal) {
        return NumberFormat.getCurrencyInstance(LOCALE_ID).format(nominal);
    }
}