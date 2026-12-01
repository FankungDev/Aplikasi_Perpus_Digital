package com.perpustakaan.aplikasi_perpus_digital.config;

/**
 * Daftar rute navigasi pusat pada main shell.
 * Menambah modul baru cukup dengan mendaftarkan enum baru dan file FXML-nya.
 */
public enum AppRoute {
    DASHBOARD(
            "Master Data",
            "Dashboard",
            "Pantau sirkulasi koleksi, keterlambatan pengembalian, dan statistik keanggotaan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/dashboard/dashboard-center.fxml",
            true
    ),
    ANGGOTA(
            "Master Data",
            "Anggota",
            "Kelola data anggota perpustakaan, kelas, dan status keanggotaan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/anggota/anggota-center.fxml",
            true
    ),
    BUKU(
            "Master Data",
            "Manajemen Buku",
            "Kelola katalog judul buku, stok eksemplar, ISBN, dan lokasi rak.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/buku/buku-center.fxml",
            true
    ),
    KATEGORI(
            "Master Data",
            "Kategori",
            "Kelola kategori dan klasifikasi koleksi buku perpustakaan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/kategori/kategori-center.fxml",
            true
    ),
    PENERBIT(
            "Master Data",
            "Penerbit",
            "Kelola data penerbit buku yang terdaftar di perpustakaan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/penerbit/penerbit-center.fxml",
            true
    ),
    PETUGAS(
            "Master Data",
            "Petugas",
            "Kelola akun dan hak akses petugas perpustakaan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/petugas/petugas-center.fxml",
            true
    ),
    PEMINJAMAN(
            "Transaksi",
            "Peminjaman",
            "Catat transaksi peminjaman buku baru oleh anggota perpustakaan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/peminjaman/peminjaman-center.fxml",
            true
    ),
    PENGEMBALIAN(
            "Transaksi",
            "Pengembalian",
            "Proses pengembalian buku dan pencatatan keterlambatan.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/pengembalian/pengembalian-center.fxml",
            true
    ),
    LAPORAN_PEMINJAMAN(
            "Laporan",
            "Laporan Peminjaman",
            "Rekapitulasi transaksi peminjaman dan pengembalian per periode.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/common/module-placeholder.fxml",
            false
    ),
    LAPORAN_ANGGOTA(
            "Laporan",
            "Laporan Anggota",
            "Statistik keanggotaan dan riwayat aktivitas peminjaman anggota.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/common/module-placeholder.fxml",
            false
    ),
    LAPORAN_BUKU(
            "Laporan",
            "Laporan Buku",
            "Laporan ketersediaan, sirkulasi, dan kondisi koleksi buku.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/common/module-placeholder.fxml",
            false
    ),
    LAPORAN_PETUGAS(
            "Laporan",
            "Laporan Petugas",
            "Ringkasan aktivitas layanan transaksi oleh petugas.",
            "/com/perpustakaan/aplikasi_perpus_digital/fxml/common/module-placeholder.fxml",
            false
    );

    private final String section;
    private final String title;
    private final String description;
    private final String fxmlPath;
    private final boolean implemented;

    AppRoute(String section, String title, String description, String fxmlPath, boolean implemented) {
        this.section = section;
        this.title = title;
        this.description = description;
        this.fxmlPath = fxmlPath;
        this.implemented = implemented;
    }

    public String getSection() {
        return section;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public boolean isImplemented() {
        return implemented;
    }
}
