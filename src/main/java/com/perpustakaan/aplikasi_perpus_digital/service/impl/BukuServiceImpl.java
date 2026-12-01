package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuSummary;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.BukuService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementasi layanan manajemen buku dengan validasi field wajib, stok, dan keunikan kode buku.
 */
public class BukuServiceImpl implements BukuService {

    private final BukuRepository repository;

    public BukuServiceImpl(BukuRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Buku> getAll() {
        return repository.findAll();
    }

    @Override
    public List<String> getCategories() {
        return repository.findAll().stream()
                .map(Buku::kategori)
                .filter(k -> k != null && !k.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<Buku> search(String keyword, String kategoriFilter, BukuStatus statusFilter) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String kategori = kategoriFilter == null ? "" : kategoriFilter.trim();

        return repository.findAll().stream()
                .filter(b -> kategori.isEmpty() || b.kategori().equalsIgnoreCase(kategori))
                .filter(b -> statusFilter == null || b.status() == statusFilter)
                .filter(b -> query.isEmpty()
                        || b.kodeBuku().toLowerCase(Locale.ROOT).contains(query)
                        || b.judul().toLowerCase(Locale.ROOT).contains(query)
                        || b.penulis().toLowerCase(Locale.ROOT).contains(query)
                        || b.penerbit().toLowerCase(Locale.ROOT).contains(query)
                        || b.isbn().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    @Override
    public BukuSummary getSummary() {
        List<Buku> all = repository.findAll();
        int totalJudul = all.size();
        int totalEksemplar = all.stream().mapToInt(Buku::jumlahTotal).sum();
        int tersedia = all.stream().mapToInt(Buku::jumlahTersedia).sum();
        int dipinjam = Math.max(0, totalEksemplar - tersedia);
        return new BukuSummary(totalJudul, totalEksemplar, tersedia, dipinjam);
    }

    @Override
    public Buku create(String kodeBuku, String isbn, String judul, String penulis, String penerbit,
                       String kategori, int tahunTerbit, String rak, int jumlahTotal, int jumlahTersedia) {
        Buku validated = validateAndBuild(
                generateNextId(),
                kodeBuku, isbn, judul, penulis, penerbit, kategori,
                tahunTerbit, rak, jumlahTotal, jumlahTersedia
        );

        if (repository.findByKodeBuku(validated.kodeBuku()).isPresent()) {
            throw new IllegalArgumentException("Kode buku " + validated.kodeBuku() + " sudah terdaftar");
        }

        return repository.save(validated);
    }

    @Override
    public Buku update(String id, String kodeBuku, String isbn, String judul, String penulis, String penerbit,
                       String kategori, int tahunTerbit, String rak, int jumlahTotal, int jumlahTersedia) {
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data buku tidak ditemukan");
        }

        Buku validated = validateAndBuild(
                id,
                kodeBuku, isbn, judul, penulis, penerbit, kategori,
                tahunTerbit, rak, jumlahTotal, jumlahTersedia
        );

        Optional<Buku> duplicate = repository.findByKodeBuku(validated.kodeBuku());
        if (duplicate.isPresent() && !duplicate.get().id().equals(id)) {
            throw new IllegalArgumentException("Kode buku " + validated.kodeBuku() + " sudah digunakan buku lain");
        }

        return repository.save(validated);
    }

    @Override
    public void delete(String id) {
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data buku tidak ditemukan");
        }
        repository.deleteById(id);
    }

    private Buku validateAndBuild(String id, String kodeBuku, String isbn, String judul, String penulis,
                                  String penerbit, String kategori, int tahunTerbit, String rak,
                                  int jumlahTotal, int jumlahTersedia) {
        String cleanKode = requireNonBlank(kodeBuku, "Kode buku wajib diisi");
        String cleanJudul = requireNonBlank(judul, "Judul buku wajib diisi");
        String cleanPenulis = requireNonBlank(penulis, "Nama penulis wajib diisi");
        String cleanKategori = requireNonBlank(kategori, "Kategori buku wajib diisi");
        String cleanIsbn = safeTrim(isbn);
        String cleanPenerbit = safeTrim(penerbit);
        String cleanRak = safeTrim(rak);

        if (tahunTerbit < 1900 || tahunTerbit > 2100) {
            throw new IllegalArgumentException("Tahun terbit harus berada di antara 1900 - 2100");
        }
        if (jumlahTotal < 1) {
            throw new IllegalArgumentException("Jumlah total eksemplar minimal 1");
        }
        if (jumlahTersedia < 0 || jumlahTersedia > jumlahTotal) {
            throw new IllegalArgumentException("Jumlah tersedia harus antara 0 dan jumlah total eksemplar");
        }

        return new Buku(
                id, cleanKode, cleanIsbn, cleanJudul, cleanPenulis,
                cleanPenerbit, cleanKategori, tahunTerbit, cleanRak,
                jumlahTotal, jumlahTersedia
        );
    }

    private String generateNextId() {
        int maxNum = repository.findAll().stream()
                .map(Buku::id)
                .filter(id -> id != null && id.startsWith("BKU-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("BKU-%03d", maxNum + 1);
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
