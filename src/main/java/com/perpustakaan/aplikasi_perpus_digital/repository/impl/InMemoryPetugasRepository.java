package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.repository.PetugasRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi berbasis memori untuk manajemen akun petugas dan autentikasi.
 */
public class InMemoryPetugasRepository implements PetugasRepository {

    private final Map<String, Petugas> storage = new LinkedHashMap<>();

    public InMemoryPetugasRepository() {
        seed(new Petugas("PTG-001", "admin", "Rizky Maulana", "Administrator", "123456", true));
        seed(new Petugas("PTG-002", "putri", "Putri Maharani", "Pustakawan", "putri123", true));
        seed(new Petugas("PTG-003", "hendra", "Hendra Wijaya", "Staf Sirkulasi", "hendra123", false));
    }

    private void seed(Petugas petugas) {
        storage.put(petugas.id(), petugas);
    }

    @Override
    public List<Petugas> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Petugas> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Petugas> findByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        String target = username.trim();
        return storage.values().stream()
                .filter(p -> p.username().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public Petugas save(Petugas petugas) {
        storage.put(petugas.id(), petugas);
        return petugas;
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
