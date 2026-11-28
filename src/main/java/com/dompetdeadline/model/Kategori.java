package com.dompetdeadline.model;

public class Kategori {
    private int id;
    private String nama;
    private String jenis; // "PEMASUKAN" atau "PENGELUARAN"
    private long anggaranBulanan;

    public Kategori(int id, String nama, String jenis, long anggaranBulanan) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.anggaranBulanan = anggaranBulanan;
    }

    public Kategori(String nama, String jenis, long anggaranBulanan) {
        this(0, nama, jenis, anggaranBulanan);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
    public long getAnggaranBulanan() { return anggaranBulanan; }
    public void setAnggaranBulanan(long anggaranBulanan) { this.anggaranBulanan = anggaranBulanan; }

    @Override
    public String toString() {
        return nama + " (" + (jenis.equals("PEMASUKAN") ? "+" : "-") + ")";
    }
}