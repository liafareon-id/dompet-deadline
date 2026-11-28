package com.dompetdeadline.repository;

import com.dompetdeadline.model.Transaksi;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class TransaksiRepository {

    public List<Transaksi> findAll() throws SQLException {
        String sql = """
            SELECT tr.id, tr.tanggal, tr.jumlah, tr.kategori_id,
                   k.nama AS kategori_nama, k.jenis AS kategori_jenis,
                   tr.tugas_id, t.judul AS tugas_judul, tr.catatan
            FROM transaksi tr
            JOIN kategori k ON k.id = tr.kategori_id
            LEFT JOIN tugas t ON t.id = tr.tugas_id
            ORDER BY tr.tanggal DESC, tr.id DESC
        """;
        List<Transaksi> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int tugasIdRaw = rs.getInt("tugas_id");
                Integer tugasId = rs.wasNull() ? null : tugasIdRaw;

                list.add(new Transaksi(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("tanggal")),
                    rs.getLong("jumlah"),
                    rs.getInt("kategori_id"),
                    rs.getString("kategori_nama"),
                    rs.getString("kategori_jenis"),
                    tugasId,
                    rs.getString("tugas_judul"),
                    rs.getString("catatan")
                ));
            }
        }
        return list;
    }

    public void insert(Transaksi tr) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tr.getTanggal().toString());
            ps.setLong(2, tr.getJumlah());
            ps.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, tr.getTugasId());
            }
            ps.setString(5, tr.getCatatan());
            ps.executeUpdate();
        }
    }

    public void update(Transaksi tr) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tr.getTanggal().toString());
            ps.setLong(2, tr.getJumlah());
            ps.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, tr.getTugasId());
            }
            ps.setString(5, tr.getCatatan());
            ps.setInt(6, tr.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}