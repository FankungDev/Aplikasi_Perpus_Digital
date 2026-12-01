package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data transaksi peminjaman dan pengembalian buku.
 */
public interface PeminjamanRepository {

    List<Peminjaman> findAll();

    Optional<Peminjaman> findById(String id);

    Peminjaman save(Peminjaman peminjaman);
}
