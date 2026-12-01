package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi repository buku berbasis memori dengan 8 judul awal (56 eksemplar, 47 tersedia).
 */
public class InMemoryBukuRepository implements BukuRepository {

    private final Map<String, Buku> storage = new LinkedHashMap<>();

    public InMemoryBukuRepository() {
        seed(new Buku("BKU-001", "BK-001", "978-979-3062-79-2", "Laskar Pelangi", "Andrea Hirata", "Bentang Pustaka", "Fiksi", 2005, "Rak A1", 8, 6));
        seed(new Buku("BKU-002", "BK-002", "978-602-244-789-4", "Matematika Kelas XI", "Kemendikbud", "Erlangga", "Pelajaran", 2022, "Rak B2", 10, 8));
        seed(new Buku("BKU-003", "BK-003", "978-623-7131-52-6", "Pemrograman Java Modern", "Budi Raharjo", "Informatika", "Teknologi", 2023, "Rak C1", 6, 5));
        seed(new Buku("BKU-004", "BK-004", "978-979-9731-23-4", "Bumi Manusia", "Pramoedya Ananta Toer", "Lentera Dipantara", "Sastra", 2005, "Rak A2", 5, 4));
        seed(new Buku("BKU-005", "BK-005", "978-602-434-224-1", "Biologi SMA/MA Kelas X", "Irnaningtyas", "Erlangga", "Sains", 2021, "Rak B1", 9, 8));
        seed(new Buku("BKU-006", "BK-006", "978-979-407-189-2", "Kamus Besar Bahasa Indonesia", "Badan Bahasa", "Balai Pustaka", "Referensi", 2020, "Rak R1", 4, 4));
        seed(new Buku("BKU-007", "BK-007", "978-979-407-230-1", "Sejarah Nasional Indonesia", "Marwati Djoened", "Balai Pustaka", "Sejarah", 2019, "Rak D1", 7, 5));
        seed(new Buku("BKU-008", "BK-008", "978-602-6232-89-4", "Algoritma & Struktur Data", "Rinaldi Munir", "Informatika", "Teknologi", 2021, "Rak C2", 7, 7));
    }

    private void seed(Buku buku) {
        storage.put(buku.id(), buku);
    }

    @Override
    public List<Buku> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Buku> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Buku> findByKodeBuku(String kodeBuku) {
        if (kodeBuku == null) {
            return Optional.empty();
        }
        String target = kodeBuku.trim();
        return storage.values().stream()
                .filter(b -> b.kodeBuku().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public Buku save(Buku buku) {
        storage.put(buku.id(), buku);
        return buku;
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
