package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;

import java.util.List;

/**
 * Kontrak layanan bisnis untuk manajemen penerbit buku.
 */
public interface PenerbitService {

    List<Penerbit> getAll();

    List<Penerbit> search(String keyword);

    long countBooksByPublisher(String namaPenerbit);

    Penerbit create(String kode, String nama, String kota, String telepon, String email);

    Penerbit update(String id, String kode, String nama, String kota, String telepon, String email);

    void delete(String id);
}
