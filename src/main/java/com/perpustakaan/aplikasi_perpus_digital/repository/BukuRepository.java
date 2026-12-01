package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.Buku;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data koleksi buku perpustakaan.
 */
public interface BukuRepository {

    List<Buku> findAll();

    Optional<Buku> findById(String id);

    Optional<Buku> findByKodeBuku(String kodeBuku);

    Buku save(Buku buku);

    void deleteById(String id);
}
