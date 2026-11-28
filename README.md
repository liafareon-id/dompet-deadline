# Dompet Digital Mahasiswa

Aplikasi desktop berbasis Java Swing untuk membantu mahasiswa mencatat keuangan harian sekaligus mengelola tenggat tugas kuliah dalam satu tempat.

## Masalah yang Diselesaikan
Mahasiswa sering kehabisan uang dan waktu bersamaan di akhir bulan. Aplikasi ini menghubungkan catatan pengeluaran langsung ke tugas kuliah terkait (misalnya biaya cetak laporan atau komponen praktikum), sehingga total biaya nyata dari setiap tugas dapat dipantau dengan jelas.

## Tampilan Aplikasi
docs/screenshot-dashboard.png

## Fitur Utama
- **Manajemen Transaksi:** Tambah, ubah, hapus, urutkan, cari, dan filter transaksi pemasukan/pengeluaran, serta kelola kategori kustom.
- **Manajemen Tugas Kuliah:** Catat judul, mata kuliah, tenggat, prioritas, status selesai, dan pantau akumulasi biaya per tugas secara otomatis.
- **Dashboard Satu Layar:** Menampilkan sisa uang bulan berjalan, total biaya tugas aktif, peringatan anggaran, dan 3 tenggat terdekat.
- **Grafik Batang 3D Interaktif:** Visualisasi pengeluaran per kategori yang digambar langsung lewat `paintComponent` (`Graphics2D`) tanpa pustaka grafik tambahan.
- **Pengingat Tenggat 24 Jam:** Notifikasi otomatis melalui System Tray (dengan cadangan dialog) untuk tugas yang mendekati tenggat.
- **Ekspor & Impor CSV:** Simpan seluruh transaksi ke berkas `.csv` dan impor kembali dengan mudah.
- **4 Pilihan Tema Modern (FlatLaf):** Mendukung tema **Girly**, **Boys**, **Terang**, dan **Gelap** yang pilihannya tersimpan otomatis.
- **Penyimpanan Permanen:** Menggunakan SQLite JDBC yang tersimpan otomatis di direktori pengguna (`~/.dompet-deadline/`).

## Cara Menjalankan
1. Pastikan **Java JDK 11 atau lebih baru** sudah terpasang.
2. Unduh file `DompetDeadline-1.0.0.jar` dari halaman **Releases**.
3. Jalankan lewat terminal/CMD:
   ```bash
   java -jar DompetDeadline-1.0.0.jar