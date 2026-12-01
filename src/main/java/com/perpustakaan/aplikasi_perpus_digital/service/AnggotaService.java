package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaSummary;

import java.util.List;

/**
 * Kontrak layanan bisnis untuk manajemen data anggota perpustakaan.
 */
public interface AnggotaService {

    List<Anggota> getAll();

    List<Anggota> search(String keyword, AnggotaStatus statusFilter);

    AnggotaSummary getSummary();

    Anggota create(String nomorAnggota, String nama, String kelas, String telepon, String email, AnggotaStatus status);

    Anggota update(String id, String nomorAnggota, String nama, String kelas, String telepon, String email, AnggotaStatus status);

    Anggota toggleStatus(String id);

    void delete(String id);
}
