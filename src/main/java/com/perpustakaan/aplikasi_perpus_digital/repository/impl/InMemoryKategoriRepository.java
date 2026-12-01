package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;
import com.perpustakaan.aplikasi_perpus_digital.repository.KategoriRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi repository kategori berbasis memori yang selaras dengan koleksi buku awal.
 */
public class InMemoryKategoriRepository implements KategoriRepository {

    private final Map<String, Kategori> storage = new LinkedHashMap<>();

    public InMemoryKategoriRepository() {
        seed(new Kategori("KAT-001", "KT-01", "Fiksi", "Novel, cerita pendek, dan karya imajinatif populer."));
        seed(new Kategori("KAT-002", "KT-02", "Pelajaran", "Buku teks kurikulum sekolah dan latihan soal."));
        seed(new Kategori("KAT-003", "KT-03", "Teknologi", "Pemrograman, komputer, algoritma, dan rekayasa."));
        seed(new Kategori("KAT-004", "KT-04", "Sastra", "Karya sastra klasik Indonesia dan dunia."));
        seed(new Kategori("KAT-005", "KT-05", "Sains", "Ilmu pengetahuan alam, biologi, fisika, dan kimia."));
        seed(new Kategori("KAT-006", "KT-06", "Referensi", "Kamus, ensiklopedia, dan panduan rujukan."));
        seed(new Kategori("KAT-007", "KT-07", "Sejarah", "Dokumentasi sejarah nasional, dunia, dan biografi."));
    }

    private void seed(Kategori kategori) {
        storage.put(kategori.id(), kategori);
    }

    @Override
    public List<Kategori> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Kategori> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Kategori> findByKode(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        String target = kode.trim();
        return storage.values().stream()
                .filter(k -> k.kode().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public Optional<Kategori> findByNama(String nama) {
        if (nama == null) {
            return Optional.empty();
        }
        String target = nama.trim();
        return storage.values().stream()
                .filter(k -> k.nama().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public Kategori save(Kategori kategori) {
        storage.put(kategori.id(), kategori);
        return kategori;
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
