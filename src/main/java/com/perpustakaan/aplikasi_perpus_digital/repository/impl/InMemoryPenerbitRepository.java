package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;
import com.perpustakaan.aplikasi_perpus_digital.repository.PenerbitRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi repository penerbit berbasis memori yang selaras dengan katalog buku awal.
 */
public class InMemoryPenerbitRepository implements PenerbitRepository {

    private final Map<String, Penerbit> storage = new LinkedHashMap<>();

    public InMemoryPenerbitRepository() {
        seed(new Penerbit("PNB-001", "PB-01", "Bentang Pustaka", "Yogyakarta", "0274-512345", "redaksi@bentangpustaka.co.id"));
        seed(new Penerbit("PNB-002", "PB-02", "Erlangga", "Jakarta", "021-8717006", "info@erlangga.co.id"));
        seed(new Penerbit("PNB-003", "PB-03", "Informatika", "Bandung", "022-2501234", "kontak@penerbit-informatika.id"));
        seed(new Penerbit("PNB-004", "PB-04", "Lentera Dipantara", "Jakarta", "021-7981234", "hello@lenteradipantara.id"));
        seed(new Penerbit("PNB-005", "PB-05", "Balai Pustaka", "Jakarta", "021-8583369", "layanan@balaipustaka.co.id"));
    }

    private void seed(Penerbit penerbit) {
        storage.put(penerbit.id(), penerbit);
    }

    @Override
    public List<Penerbit> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Penerbit> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Penerbit> findByKode(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        String target = kode.trim();
        return storage.values().stream()
                .filter(p -> p.kode().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public Penerbit save(Penerbit penerbit) {
        storage.put(penerbit.id(), penerbit);
        return penerbit;
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
