package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.KategoriRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.KategoriService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementasi layanan kategori dengan validasi keunikan kode/nama dan perhitungan jumlah judul buku terkait.
 */
public class KategoriServiceImpl implements KategoriService {

    private final KategoriRepository kategoriRepository;
    private final BukuRepository bukuRepository;

    public KategoriServiceImpl(KategoriRepository kategoriRepository, BukuRepository bukuRepository) {
        this.kategoriRepository = kategoriRepository;
        this.bukuRepository = bukuRepository;
    }

    @Override
    public List<Kategori> getAll() {
        return kategoriRepository.findAll();
    }

    @Override
    public List<Kategori> search(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return kategoriRepository.findAll().stream()
                .filter(k -> query.isEmpty()
                        || k.kode().toLowerCase(Locale.ROOT).contains(query)
                        || k.nama().toLowerCase(Locale.ROOT).contains(query)
                        || k.deskripsi().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    @Override
    public long countBooksInCategory(String namaKategori) {
        if (namaKategori == null || namaKategori.isBlank()) {
            return 0;
        }
        return bukuRepository.findAll().stream()
                .filter(b -> namaKategori.equalsIgnoreCase(b.kategori()))
                .count();
    }

    @Override
    public Kategori create(String kode, String nama, String deskripsi) {
        String cleanKode = requireNonBlank(kode, "Kode kategori wajib diisi");
        String cleanNama = requireNonBlank(nama, "Nama kategori wajib diisi");
        String cleanDeskripsi = deskripsi == null ? "" : deskripsi.trim();

        if (kategoriRepository.findByKode(cleanKode).isPresent()) {
            throw new IllegalArgumentException("Kode kategori " + cleanKode + " sudah terdaftar");
        }
        if (kategoriRepository.findByNama(cleanNama).isPresent()) {
            throw new IllegalArgumentException("Kategori " + cleanNama + " sudah terdaftar");
        }

        return kategoriRepository.save(new Kategori(generateNextId(), cleanKode, cleanNama, cleanDeskripsi));
    }

    @Override
    public Kategori update(String id, String kode, String nama, String deskripsi) {
        if (kategoriRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data kategori tidak ditemukan");
        }

        String cleanKode = requireNonBlank(kode, "Kode kategori wajib diisi");
        String cleanNama = requireNonBlank(nama, "Nama kategori wajib diisi");
        String cleanDeskripsi = deskripsi == null ? "" : deskripsi.trim();

        Optional<Kategori> dupKode = kategoriRepository.findByKode(cleanKode);
        if (dupKode.isPresent() && !dupKode.get().id().equals(id)) {
            throw new IllegalArgumentException("Kode kategori " + cleanKode + " sudah digunakan kategori lain");
        }
        Optional<Kategori> dupNama = kategoriRepository.findByNama(cleanNama);
        if (dupNama.isPresent() && !dupNama.get().id().equals(id)) {
            throw new IllegalArgumentException("Kategori " + cleanNama + " sudah digunakan");
        }

        return kategoriRepository.save(new Kategori(id, cleanKode, cleanNama, cleanDeskripsi));
    }

    @Override
    public void delete(String id) {
        if (kategoriRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data kategori tidak ditemukan");
        }
        kategoriRepository.deleteById(id);
    }

    private String generateNextId() {
        int maxNum = kategoriRepository.findAll().stream()
                .map(Kategori::id)
                .filter(id -> id != null && id.startsWith("KAT-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("KAT-%03d", maxNum + 1);
    }

    private static String requireNonBlank(String value, String message) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }
}
