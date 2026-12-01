package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Ringkasan statistik koleksi buku untuk halaman Manajemen Buku.
 */
public record BukuSummary(
        int totalJudul,
        int totalEksemplar,
        int eksemplarTersedia,
        int eksemplarDipinjam
) {
}
