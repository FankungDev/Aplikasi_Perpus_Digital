package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data anggota perpustakaan.
 */
public interface AnggotaRepository {

    List<Anggota> findAll();

    Optional<Anggota> findById(String id);

    Optional<Anggota> findByNomorAnggota(String nomorAnggota);

    Anggota save(Anggota anggota);

    void deleteById(String id);
}
