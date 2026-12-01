package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Ringkasan statistik sirkulasi peminjaman dan pengembalian.
 */
public record PeminjamanSummary(
        int totalTransaksi,
        int transaksiAktif,
        int bukuBelumKembali,
        int transaksiTerlambat,
        int bukuTerlambat
) {
}
