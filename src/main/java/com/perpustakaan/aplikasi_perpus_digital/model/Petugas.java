package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Merepresentasikan akun petugas yang dapat masuk ke aplikasi.
 */
public record Petugas(
        String id,
        String username,
        String namaLengkap,
        String role,
        String passwordHash,
        boolean aktif
) {
    public Petugas(String id, String username, String namaLengkap, String role, String passwordHash) {
        this(id, username, namaLengkap, role, passwordHash, true);
    }

    public Petugas withAktif(boolean newAktif) {
        return new Petugas(id, username, namaLengkap, role, passwordHash, newAktif);
    }
}
