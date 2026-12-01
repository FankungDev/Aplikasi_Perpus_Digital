package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.PenerbitRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.PenerbitService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementasi layanan penerbit dengan validasi field wajib, keunikan kode, dan hitung buku terkait.
 */
public class PenerbitServiceImpl implements PenerbitService {

    private final PenerbitRepository penerbitRepository;
    private final BukuRepository bukuRepository;

    public PenerbitServiceImpl(PenerbitRepository penerbitRepository, BukuRepository bukuRepository) {
        this.penerbitRepository = penerbitRepository;
        this.bukuRepository = bukuRepository;
    }

    @Override
    public List<Penerbit> getAll() {
        return penerbitRepository.findAll();
    }

    @Override
    public List<Penerbit> search(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return penerbitRepository.findAll().stream()
                .filter(p -> query.isEmpty()
                        || p.kode().toLowerCase(Locale.ROOT).contains(query)
                        || p.nama().toLowerCase(Locale.ROOT).contains(query)
                        || p.kota().toLowerCase(Locale.ROOT).contains(query)
                        || p.email().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    @Override
    public long countBooksByPublisher(String namaPenerbit) {
        if (namaPenerbit == null || namaPenerbit.isBlank()) {
            return 0;
        }
        return bukuRepository.findAll().stream()
                .filter(b -> namaPenerbit.equalsIgnoreCase(b.penerbit()))
                .count();
    }

    @Override
    public Penerbit create(String kode, String nama, String kota, String telepon, String email) {
        String cleanKode = requireNonBlank(kode, "Kode penerbit wajib diisi");
        String cleanNama = requireNonBlank(nama, "Nama penerbit wajib diisi");
        String cleanKota = safeTrim(kota);
        String cleanTelepon = safeTrim(telepon);
        String cleanEmail = safeTrim(email);

        if (penerbitRepository.findByKode(cleanKode).isPresent()) {
            throw new IllegalArgumentException("Kode penerbit " + cleanKode + " sudah terdaftar");
        }

        return penerbitRepository.save(new Penerbit(generateNextId(), cleanKode, cleanNama, cleanKota, cleanTelepon, cleanEmail));
    }

    @Override
    public Penerbit update(String id, String kode, String nama, String kota, String telepon, String email) {
        if (penerbitRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data penerbit tidak ditemukan");
        }

        String cleanKode = requireNonBlank(kode, "Kode penerbit wajib diisi");
        String cleanNama = requireNonBlank(nama, "Nama penerbit wajib diisi");
        String cleanKota = safeTrim(kota);
        String cleanTelepon = safeTrim(telepon);
        String cleanEmail = safeTrim(email);

        Optional<Penerbit> duplicate = penerbitRepository.findByKode(cleanKode);
        if (duplicate.isPresent() && !duplicate.get().id().equals(id)) {
            throw new IllegalArgumentException("Kode penerbit " + cleanKode + " sudah digunakan penerbit lain");
        }

        return penerbitRepository.save(new Penerbit(id, cleanKode, cleanNama, cleanKota, cleanTelepon, cleanEmail));
    }

    @Override
    public void delete(String id) {
        if (penerbitRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data penerbit tidak ditemukan");
        }
        penerbitRepository.deleteById(id);
    }

    private String generateNextId() {
        int maxNum = penerbitRepository.findAll().stream()
                .map(Penerbit::id)
                .filter(id -> id != null && id.startsWith("PNB-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("PNB-%03d", maxNum + 1);
    }

    private static String requireNonBlank(String value, String message) {
        String trimmed = safeTrim(value);
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }

    private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
