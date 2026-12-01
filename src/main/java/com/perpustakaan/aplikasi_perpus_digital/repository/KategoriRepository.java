package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data kategori buku.
 */
public interface KategoriRepository {

    List<Kategori> findAll();

    Optional<Kategori> findById(String id);

    Optional<Kategori> findByKode(String kode);

    Optional<Kategori> findByNama(String nama);

    Kategori save(Kategori kategori);

    void deleteById(String id);
}
