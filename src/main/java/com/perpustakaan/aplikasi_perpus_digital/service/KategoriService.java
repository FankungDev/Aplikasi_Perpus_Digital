package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;

import java.util.List;

/**
 * Kontrak layanan bisnis untuk manajemen kategori buku.
 */
public interface KategoriService {

    List<Kategori> getAll();

    List<Kategori> search(String keyword);

    long countBooksInCategory(String namaKategori);

    Kategori create(String kode, String nama, String deskripsi);

    Kategori update(String id, String kode, String nama, String deskripsi);

    void delete(String id);
}
