package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaSummary;
import com.perpustakaan.aplikasi_perpus_digital.repository.AnggotaRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.AnggotaService;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementasi layanan anggota dengan validasi field wajib dan keunikan nomor anggota.
 */
public class AnggotaServiceImpl implements AnggotaService {

    private final AnggotaRepository repository;

    public AnggotaServiceImpl(AnggotaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Anggota> getAll() {
        return repository.findAll();
    }

    @Override
    public List<Anggota> search(String keyword, AnggotaStatus statusFilter) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(a -> statusFilter == null || a.status() == statusFilter)
                .filter(a -> query.isEmpty()
                        || a.nomorAnggota().toLowerCase(Locale.ROOT).contains(query)
                        || a.nama().toLowerCase(Locale.ROOT).contains(query)
                        || a.kelas().toLowerCase(Locale.ROOT).contains(query)
                        || a.email().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    @Override
    public AnggotaSummary getSummary() {
        List<Anggota> all = repository.findAll();
        int aktif = (int) all.stream().filter(a -> a.status() == AnggotaStatus.AKTIF).count();
        int total = all.size();
        return new AnggotaSummary(total, aktif, total - aktif);
    }

    @Override
    public Anggota create(String nomorAnggota, String nama, String kelas, String telepon, String email, AnggotaStatus status) {
        String cleanNomor = requireNonBlank(nomorAnggota, "Nomor anggota / NIS wajib diisi");
        String cleanNama = requireNonBlank(nama, "Nama lengkap wajib diisi");
        String cleanKelas = requireNonBlank(kelas, "Kelas / Jabatan wajib diisi");
        String cleanTelepon = safeTrim(telepon);
        String cleanEmail = safeTrim(email);

        if (repository.findByNomorAnggota(cleanNomor).isPresent()) {
            throw new IllegalArgumentException("Nomor anggota " + cleanNomor + " sudah terdaftar");
        }

        String nextId = generateNextId();
        AnggotaStatus effectiveStatus = status == null ? AnggotaStatus.AKTIF : status;
        Anggota baru = new Anggota(nextId, cleanNomor, cleanNama, cleanKelas, cleanTelepon, cleanEmail, LocalDate.now(), effectiveStatus);
        return repository.save(baru);
    }

    @Override
    public Anggota update(String id, String nomorAnggota, String nama, String kelas, String telepon, String email, AnggotaStatus status) {
        Anggota existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data anggota tidak ditemukan"));

        String cleanNomor = requireNonBlank(nomorAnggota, "Nomor anggota / NIS wajib diisi");
        String cleanNama = requireNonBlank(nama, "Nama lengkap wajib diisi");
        String cleanKelas = requireNonBlank(kelas, "Kelas / Jabatan wajib diisi");
        String cleanTelepon = safeTrim(telepon);
        String cleanEmail = safeTrim(email);

        Optional<Anggota> duplicate = repository.findByNomorAnggota(cleanNomor);
        if (duplicate.isPresent() && !duplicate.get().id().equals(id)) {
            throw new IllegalArgumentException("Nomor anggota " + cleanNomor + " sudah digunakan anggota lain");
        }

        Anggota updated = new Anggota(
                existing.id(),
                cleanNomor,
                cleanNama,
                cleanKelas,
                cleanTelepon,
                cleanEmail,
                existing.tanggalDaftar(),
                status == null ? existing.status() : status
        );
        return repository.save(updated);
    }

    @Override
    public Anggota toggleStatus(String id) {
        Anggota existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data anggota tidak ditemukan"));
        AnggotaStatus nextStatus = existing.status() == AnggotaStatus.AKTIF
                ? AnggotaStatus.NONAKTIF
                : AnggotaStatus.AKTIF;
        return repository.save(existing.withStatus(nextStatus));
    }

    @Override
    public void delete(String id) {
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data anggota tidak ditemukan");
        }
        repository.deleteById(id);
    }

    private String generateNextId() {
        int maxNum = repository.findAll().stream()
                .map(Anggota::id)
                .filter(id -> id != null && id.startsWith("AGT-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("AGT-%03d", maxNum + 1);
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
