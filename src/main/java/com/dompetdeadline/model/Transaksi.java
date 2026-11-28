package com.dompetdeadline.model;

import java.time.LocalDate;

public class Transaksi {
    private int id;
    private LocalDate tanggal;
    private long jumlah;
    private int kategoriId;
    private String kategoriNama;
    private String kategoriJenis;
    private Integer tugasId; // boleh null
    private String tugasJudul;
    private String catatan;

    public Transaksi(int id, LocalDate tanggal, long jumlah, int kategoriId,
                     String kategoriNama, String kategoriJenis,
                     Integer tugasId, String tugasJudul, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategoriId = kategoriId;
        this.kategoriNama = kategoriNama;
        this.kategoriJenis = kategoriJenis;
        this.tugasId = tugasId;
        this.tugasJudul = tugasJudul;
        this.catatan = catatan;
    }

    public Transaksi(LocalDate tanggal, long jumlah, int kategoriId, Integer tugasId, String catatan) {
        this(0, tanggal, jumlah, kategoriId, "", "", tugasId, null, catatan);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public long getJumlah() { return jumlah; }
    public void setJumlah(long jumlah) { this.jumlah = jumlah; }
    public int getKategoriId() { return kategoriId; }
    public void setKategoriId(int kategoriId) { this.kategoriId = kategoriId; }
    public String getKategoriNama() { return kategoriNama; }
    public void setKategoriNama(String kategoriNama) { this.kategoriNama = kategoriNama; }
    public String getKategoriJenis() { return kategoriJenis; }
    public void setKategoriJenis(String kategoriJenis) { this.kategoriJenis = kategoriJenis; }
    public Integer getTugasId() { return tugasId; }
    public void setTugasId(Integer tugasId) { this.tugasId = tugasId; }
    public String getTugasJudul() { return tugasJudul; }
    public void setTugasJudul(String tugasJudul) { this.tugasJudul = tugasJudul; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}