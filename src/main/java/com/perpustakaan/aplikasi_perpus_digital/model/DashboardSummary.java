package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Ringkasan metrik KPI untuk halaman dashboard.
 */
public record DashboardSummary(
        int totalJudulBuku,
        int bukuTersedia,
        int totalEksemplar,
        int totalAnggota,
        int anggotaAktif,
        int anggotaNonaktif,
        int pinjamanAktif,
        int eksemplarBelumKembali,
        double rasioPinjamanAktif,
        int bukuTerlambat,
        int transaksiTerlambat,
        double rasioTerlambat
) {
    public double rasioKetersediaanBuku() {
        return totalEksemplar <= 0 ? 0.0 : (double) bukuTersedia / totalEksemplar;
    }

    public double rasioAnggotaAktif() {
        return totalAnggota <= 0 ? 0.0 : (double) anggotaAktif / totalAnggota;
    }
}
