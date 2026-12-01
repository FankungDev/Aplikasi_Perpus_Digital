package com.perpustakaan.aplikasi_perpus_digital.model;

import java.time.LocalDate;

/**
 * Model domain anggota perpustakaan.
 */
public record Anggota(
        String id,
        String nomorAnggota,
        String nama,
        String kelas,
        String telepon,
        String email,
        LocalDate tanggalDaftar,
        AnggotaStatus status
) {
    public Anggota withStatus(AnggotaStatus newStatus) {
        return new Anggota(id, nomorAnggota, nama, kelas, telepon, email, tanggalDaftar, newStatus);
    }
}
