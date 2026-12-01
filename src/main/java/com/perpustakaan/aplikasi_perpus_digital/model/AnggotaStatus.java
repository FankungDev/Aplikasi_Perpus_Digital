package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Status keanggotaan perpustakaan beserta teks tampilan dan kelas CSS.
 */
public enum AnggotaStatus {
    AKTIF("● Aktif", "status-selesai"),
    NONAKTIF("● Nonaktif", "status-terlambat");

    private final String displayText;
    private final String styleClass;

    AnggotaStatus(String displayText, String styleClass) {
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
