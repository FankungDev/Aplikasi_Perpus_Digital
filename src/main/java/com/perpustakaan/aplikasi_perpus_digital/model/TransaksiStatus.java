package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Status transaksi peminjaman buku beserta label tampilan dan kelas CSS.
 */
public enum TransaksiStatus {
    AKTIF("◔ Aktif", "status-aktif"),
    SEBAGIAN_KEMBALI("◔ Sebagian Kembali", "status-sebagian"),
    TERLAMBAT("⚠ Terlambat", "status-terlambat"),
    SELESAI("✔ Selesai", "status-selesai");

    private final String displayText;
    private final String styleClass;

    TransaksiStatus(String displayText, String styleClass) {
        this.displayText = displayText;
        this.styleClass = styleClass;
    }

    public String getDisplayText() {
        return displayText;
    }

    public String getStyleClass() {
        return styleClass;
    }
}
