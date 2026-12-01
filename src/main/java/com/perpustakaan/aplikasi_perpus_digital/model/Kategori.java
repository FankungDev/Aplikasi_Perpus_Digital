package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Model domain kategori buku perpustakaan.
 */
public record Kategori(
        String id,
        String kode,
        String nama,
        String deskripsi
) {
}
