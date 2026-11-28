package com.dompetdeadline.repository;

import com.dompetdeadline.model.Kategori;
import java.sql.*;
import java.util.*;

public class KategoriRepository {

    public List<Kategori> findAll() throws SQLException {
        String sql = "SELECT id, nama, jenis, anggaran_bulanan FROM kategori ORDER BY jenis ASC, nama ASC";
        List<Kategori> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("jenis"),
                    rs.getLong("anggaran_bulanan")
                ));
            }
        }
        return list;
    }

    public void insert(Kategori k) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis, anggaran_bulanan) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getJenis());
            ps.setLong(3, k.getAnggaranBulanan());
            ps.executeUpdate();
        }
    }

    public void updateAnggaran(int id, long anggaran) throws SQLException {
        String sql = "UPDATE kategori SET anggaran_bulanan = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, anggaran);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}