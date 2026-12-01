package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data penerbit buku.
 */
public interface PenerbitRepository {

    List<Penerbit> findAll();

    Optional<Penerbit> findById(String id);

    Optional<Penerbit> findByKode(String kode);

    Penerbit save(Penerbit penerbit);

    void deleteById(String id);
}
