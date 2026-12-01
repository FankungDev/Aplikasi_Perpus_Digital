package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data akun petugas.
 */
public interface PetugasRepository {

    List<Petugas> findAll();

    Optional<Petugas> findById(String id);

    Optional<Petugas> findByUsername(String username);

    Petugas save(Petugas petugas);

    void deleteById(String id);
}
