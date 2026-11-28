package com.dompetdeadline.service;

import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public class DashboardService {

    public long hitungSisaUangBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        long pemasukan = 0;
        long pengeluaran = 0;
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)) {
                if ("PEMASUKAN".equals(t.getKategoriJenis())) {
                    pemasukan += t.getJumlah();
                } else {
                    pengeluaran += t.getJumlah();
                }
            }
        }
        return pemasukan - pengeluaran;
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .mapToLong(Tugas::getTotalBiaya)
                .sum();
    }

    public List<Tugas> ambilTigaTenggatTerdekat(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .collect(Collectors.toList());
    }

    public List<Tugas> cariTugasMendesak24Jam(List<Tugas> daftarTugas, LocalDateTime sekarang) {
        LocalDateTime batas = sekarang.plusHours(24);
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .filter(t -> !t.getTenggat().isBefore(sekarang) && !t.getTenggat().isAfter(batas))
                .collect(Collectors.toList());
    }

    public Map<String, Long> hitungPengeluaranPerKategori(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan) && "PENGELUARAN".equals(t.getKategoriJenis())) {
                hasil.merge(t.getKategoriNama(), t.getJumlah(), Long::sum);
            }
        }
        return hasil;
    }
}