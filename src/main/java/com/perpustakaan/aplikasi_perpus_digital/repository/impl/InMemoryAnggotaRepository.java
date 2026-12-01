package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.repository.AnggotaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi repository anggota berbasis memori dengan data awal yang selaras dengan transaksi dashboard.
 */
public class InMemoryAnggotaRepository implements AnggotaRepository {

    private final Map<String, Anggota> storage = new LinkedHashMap<>();

    public InMemoryAnggotaRepository() {
        seed(new Anggota("AGT-001", "20240101", "Nadia Kusuma Wardani", "XII IPA 1", "0812-3456-7801", "nadia.wardani@sekolah.sch.id", LocalDate.of(2024, 7, 15), AnggotaStatus.AKTIF));
        seed(new Anggota("AGT-002", "20240102", "Bagus Pratama Putra", "XII RPL 2", "0813-4567-8902", "bagus.pratama@sekolah.sch.id", LocalDate.of(2024, 7, 16), AnggotaStatus.AKTIF));
        seed(new Anggota("AGT-003", "20240205", "Siti Aisyah Rahmawati", "XI IPS 3", "0856-7890-1203", "siti.aisyah@sekolah.sch.id", LocalDate.of(2024, 8, 2), AnggotaStatus.AKTIF));
        seed(new Anggota("AGT-004", "20250114", "Dimas Adi Nugroho", "XI RPL 1", "0857-8901-2304", "dimas.nugroho@sekolah.sch.id", LocalDate.of(2025, 7, 14), AnggotaStatus.AKTIF));
        seed(new Anggota("AGT-005", "20250129", "Rara Sekar Larasati", "X IPA 2", "0819-9012-3405", "rara.sekar@sekolah.sch.id", LocalDate.of(2025, 7, 29), AnggotaStatus.AKTIF));
        seed(new Anggota("AGT-006", "20230118", "Fajar Ramadhan", "XII IPS 1", "0821-0123-4506", "fajar.ramadhan@sekolah.sch.id", LocalDate.of(2023, 7, 18), AnggotaStatus.NONAKTIF));
    }

    private void seed(Anggota anggota) {
        storage.put(anggota.id(), anggota);
    }

    @Override
    public List<Anggota> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Anggota> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Anggota> findByNomorAnggota(String nomorAnggota) {
        if (nomorAnggota == null) {
            return Optional.empty();
        }
        String target = nomorAnggota.trim();
        return storage.values().stream()
                .filter(a -> a.nomorAnggota().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public Anggota save(Anggota anggota) {
        storage.put(anggota.id(), anggota);
        return anggota;
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
