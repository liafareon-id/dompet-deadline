package com.dompetdeadline.service;

import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DashboardServiceTest {
    private final DashboardService service = new DashboardService();

    @Test
    void testHitungSisaUangBulan() {
        YearMonth nov = YearMonth.of(2026, 11);
        List<Transaksi> data = List.of(
            new Transaksi(1, LocalDate.of(2026, 11, 1), 1_500_000L, 1, "Kiriman", "PEMASUKAN", null, null, ""),
            new Transaksi(2, LocalDate.of(2026, 11, 5), 250_000L, 2, "Print", "PENGELUARAN", 1, "Laporan PBO", ""),
            new Transaksi(3, LocalDate.of(2026, 10, 28), 500_000L, 2, "Bulan Lalu", "PENGELUARAN", null, null, "")
        );
        assertEquals(1_250_000L, service.hitungSisaUangBulan(data, nov));
    }

    @Test
    void testCariTugasMendesak24Jam() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 20, 10, 0);
        List<Tugas> tugas = List.of(
            new Tugas(1, "Laporan PBO", "PBO", now.plusHours(12), "TINGGI", false, 50_000L),
            new Tugas(2, "Makalah Etika", "Etika", now.plusHours(48), "SEDANG", false, 0L),
            new Tugas(3, "Quiz Sudah Selesai", "Basis Data", now.plusHours(5), "TINGGI", true, 0L)
        );
        List<Tugas> mendesak = service.cariTugasMendesak24Jam(tugas, now);
        assertEquals(1, mendesak.size());
        assertEquals("Laporan PBO", mendesak.get(0).getJudul());
    }

    @Test
    void testHitungTotalBiayaTugasAktif() {
        LocalDateTime now = LocalDateTime.now();
        List<Tugas> tugas = List.of(
            new Tugas(1, "Aktif 1", "PBO", now.plusDays(2), "TINGGI", false, 75_000L),
            new Tugas(2, "Aktif 2", "Jarkom", now.plusDays(5), "SEDANG", false, 125_000L),
            new Tugas(3, "Selesai", "Algo", now.minusDays(1), "RENDAH", true, 500_000L)
        );
        assertEquals(200_000L, service.hitungTotalBiayaTugasAktif(tugas));
    }
}