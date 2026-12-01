package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuSummary;

import java.util.List;

/**
 * Kontrak layanan bisnis untuk manajemen koleksi buku perpustakaan.
 */
public interface BukuService {

    List<Buku> getAll();

    List<String> getCategories();

    List<Buku> search(String keyword, String kategoriFilter, BukuStatus statusFilter);

    BukuSummary getSummary();

    Buku create(String kodeBuku, String isbn, String judul, String penulis, String penerbit,
                String kategori, int tahunTerbit, String rak, int jumlahTotal, int jumlahTersedia);

    Buku update(String id, String kodeBuku, String isbn, String judul, String penulis, String penerbit,
                String kategori, int tahunTerbit, String rak, int jumlahTotal, int jumlahTersedia);

    void delete(String id);
}
