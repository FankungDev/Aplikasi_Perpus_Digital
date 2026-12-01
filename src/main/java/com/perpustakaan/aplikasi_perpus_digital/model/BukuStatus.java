package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Status ketersediaan stok buku beserta label tampilan dan kelas CSS.
 */
public enum BukuStatus {
    TERSEDIA("● Tersedia", "status-selesai"),
    STOK_MENIPIS("● Stok Menipis", "status-sebagian"),
    HABIS("● Habis", "status-terlambat");

    private final String displayText;
    private final String styleClass;

    BukuStatus(String displayText, String styleClass) {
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
