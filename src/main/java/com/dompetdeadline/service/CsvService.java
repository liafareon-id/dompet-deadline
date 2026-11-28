package com.dompetdeadline.service;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class CsvService {

    public void exportTransaksi(List<Transaksi> daftar, File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("tanggal,kategori,jenis,jumlah,tugas_terkait,catatan");
            for (Transaksi t : daftar) {
                writer.printf("%s,\"%s\",%s,%d,\"%s\",\"%s\"%n",
                    t.getTanggal(),
                    escapeCsv(t.getKategoriNama()),
                    t.getKategoriJenis(),
                    t.getJumlah(),
                    escapeCsv(t.getTugasJudul() == null ? "-" : t.getTugasJudul()),
                    escapeCsv(t.getCatatan() == null ? "" : t.getCatatan())
                );
            }
        }
    }

    public int importTransaksi(File file, KategoriRepository kategoriRepo, TransaksiRepository transaksiRepo)
            throws IOException, SQLException {
        List<Kategori> kategoriList = kategoriRepo.findAll();
        Map<String, Integer> mapKategori = new HashMap<>();
        for (Kategori k : kategoriList) {
            mapKategori.put(k.getNama().toLowerCase(), k.getId());
        }

        int imported = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = reader.readLine(); // lewati header
            if (line == null) return 0;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 4) continue;

                LocalDate tanggal = LocalDate.parse(cols.get(0).trim());
                String namaKategori = cols.get(1).trim();
                String jenis = cols.get(2).trim().toUpperCase();
                long jumlah = Long.parseLong(cols.get(3).trim());
                String catatan = cols.size() >= 6 ? cols.get(5).trim() : "";

                Integer kategoriId = mapKategori.get(namaKategori.toLowerCase());
                if (kategoriId == null) {
                    if (!jenis.equals("PEMASUKAN") && !jenis.equals("PENGELUARAN")) {
                        jenis = "PENGELUARAN";
                    }
                    kategoriRepo.insert(new Kategori(namaKategori, jenis, 0L));
                    for (Kategori k : kategoriRepo.findAll()) {
                        mapKategori.put(k.getNama().toLowerCase(), k.getId());
                    }
                    kategoriId = mapKategori.get(namaKategori.toLowerCase());
                }

                transaksiRepo.insert(new Transaksi(tanggal, jumlah, kategoriId, null, catatan));
                imported++;
            }
        }
        return imported;
    }

    private String escapeCsv(String val) {
        return val == null ? "" : val.replace("\"", "\"\"");
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result;
    }
}