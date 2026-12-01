package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.model.PetugasSummary;

import java.util.List;

/**
 * Kontrak layanan bisnis untuk manajemen akun dan hak akses petugas perpustakaan.
 */
public interface PetugasService {

    List<Petugas> getAll();

    List<Petugas> search(String keyword, Boolean aktifFilter);

    PetugasSummary getSummary();

    Petugas create(String username, String namaLengkap, String role, String password, boolean aktif);

    Petugas update(String id, String username, String namaLengkap, String role, String passwordOptional, boolean aktif);

    Petugas toggleStatus(String id);

    void delete(String id);
}
