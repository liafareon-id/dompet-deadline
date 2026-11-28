package com.dompetdeadline.repository;

import java.io.IOException;
import java.nio.file.*;
import java.sql.*;

public class DatabaseManager {
    private static final Path DB_DIR = Paths.get(System.getProperty("user.home"), ".dompet-deadline");
    private static final Path DB_PATH = DB_DIR.resolve("dompet_deadline.db");
    private static final String URL = "jdbc:sqlite:" + DB_PATH.toAbsolutePath();

    public static Connection getConnection() throws SQLException {
        try {
            if (!Files.exists(DB_DIR)) {
                Files.createDirectories(DB_DIR);
            }
        } catch (IOException e) {
            throw new SQLException("Gagal membuat folder database di direktori pengguna.", e);
        }
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initDatabase() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS kategori (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama TEXT NOT NULL UNIQUE,
                    jenis TEXT NOT NULL CHECK(jenis IN ('PEMASUKAN', 'PENGELUARAN')),
                    anggaran_bulanan INTEGER DEFAULT 0
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS tugas (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    judul TEXT NOT NULL,
                    mata_kuliah TEXT NOT NULL,
                    tenggat TEXT NOT NULL,
                    prioritas TEXT NOT NULL CHECK(prioritas IN ('TINGGI', 'SEDANG', 'RENDAH')),
                    selesai INTEGER NOT NULL DEFAULT 0
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS transaksi (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tanggal TEXT NOT NULL,
                    jumlah INTEGER NOT NULL,
                    kategori_id INTEGER NOT NULL,
                    tugas_id INTEGER NULL,
                    catatan TEXT,
                    FOREIGN KEY (kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT,
                    FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE SET NULL
                );
            """);

            seedDefaultKategori(conn);
        }
    }

    private static void seedDefaultKategori(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM kategori";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        String insertSql = "INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES (?, ?, ?)";
        Object[][] defaults = {
            {"Kiriman Orang Tua", "PEMASUKAN", 0L},
            {"Asisten Lab / Freelance", "PEMASUKAN", 0L},
            {"Print & Jilid Laporan", "PENGELUARAN", 150000L},
            {"Komponen Praktikum", "PENGELUARAN", 250000L},
            {"Kopi & Nugas", "PENGELUARAN", 300000L},
            {"Makan Harian", "PENGELUARAN", 900000L},
            {"Kuota & WiFi", "PENGELUARAN", 150000L},
            {"Transportasi Kampus", "PENGELUARAN", 200000L}
        };

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (Object[] row : defaults) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setLong(3, (Long) row[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}