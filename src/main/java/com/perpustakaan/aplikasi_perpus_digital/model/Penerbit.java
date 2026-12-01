package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Model domain penerbit buku perpustakaan.
 */
public record Penerbit(
        String id,
        String kode,
        String nama,
        String kota,
        String telepon,
        String email
) {
}
