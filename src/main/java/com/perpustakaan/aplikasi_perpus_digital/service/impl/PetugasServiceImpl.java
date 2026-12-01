package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.model.PetugasSummary;
import com.perpustakaan.aplikasi_perpus_digital.repository.PetugasRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.PetugasService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementasi layanan petugas dengan proteksi terhadap penghapusan/penonaktifan akun yang sedang login.
 */
public class PetugasServiceImpl implements PetugasService {

    private final PetugasRepository repository;
    private final SessionManager sessionManager;

    public PetugasServiceImpl(PetugasRepository repository, SessionManager sessionManager) {
        this.repository = repository;
        this.sessionManager = sessionManager;
    }

    @Override
    public List<Petugas> getAll() {
        return repository.findAll();
    }

    @Override
    public List<Petugas> search(String keyword, Boolean aktifFilter) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(p -> aktifFilter == null || p.aktif() == aktifFilter)
                .filter(p -> query.isEmpty()
                        || p.id().toLowerCase(Locale.ROOT).contains(query)
                        || p.username().toLowerCase(Locale.ROOT).contains(query)
                        || p.namaLengkap().toLowerCase(Locale.ROOT).contains(query)
                        || p.role().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    @Override
    public PetugasSummary getSummary() {
        List<Petugas> all = repository.findAll();
        int aktif = (int) all.stream().filter(Petugas::aktif).count();
        int total = all.size();
        return new PetugasSummary(total, aktif, total - aktif);
    }

    @Override
    public Petugas create(String username, String namaLengkap, String role, String password, boolean aktif) {
        String cleanUser = requireNonBlank(username, "Username wajib diisi").toLowerCase(Locale.ROOT);
        String cleanNama = requireNonBlank(namaLengkap, "Nama lengkap wajib diisi");
        String cleanRole = requireNonBlank(role, "Jabatan / Role wajib diisi");
        String cleanPass = requireNonBlank(password, "Password wajib diisi");

        if (cleanPass.length() < 4) {
            throw new IllegalArgumentException("Password minimal 4 karakter");
        }
        if (repository.findByUsername(cleanUser).isPresent()) {
            throw new IllegalArgumentException("Username " + cleanUser + " sudah terdaftar");
        }

        Petugas baru = new Petugas(generateNextId(), cleanUser, cleanNama, cleanRole, cleanPass, aktif);
        return repository.save(baru);
    }

    @Override
    public Petugas update(String id, String username, String namaLengkap, String role, String passwordOptional, boolean aktif) {
        Petugas existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data petugas tidak ditemukan"));

        String cleanUser = requireNonBlank(username, "Username wajib diisi").toLowerCase(Locale.ROOT);
        String cleanNama = requireNonBlank(namaLengkap, "Nama lengkap wajib diisi");
        String cleanRole = requireNonBlank(role, "Jabatan / Role wajib diisi");

        Optional<Petugas> duplicate = repository.findByUsername(cleanUser);
        if (duplicate.isPresent() && !duplicate.get().id().equals(id)) {
            throw new IllegalArgumentException("Username " + cleanUser + " sudah digunakan petugas lain");
        }

        if (!aktif && isCurrentLoggedInUser(id)) {
            throw new IllegalArgumentException("Akun yang sedang digunakan login tidak dapat dinonaktifkan");
        }

        String nextPass = existing.passwordHash();
        if (passwordOptional != null && !passwordOptional.isBlank()) {
            if (passwordOptional.trim().length() < 4) {
                throw new IllegalArgumentException("Password baru minimal 4 karakter");
            }
            nextPass = passwordOptional.trim();
        }

        Petugas updated = new Petugas(existing.id(), cleanUser, cleanNama, cleanRole, nextPass, aktif);
        return repository.save(updated);
    }

    @Override
    public Petugas toggleStatus(String id) {
        Petugas existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data petugas tidak ditemukan"));
        if (existing.aktif() && isCurrentLoggedInUser(id)) {
            throw new IllegalArgumentException("Akun yang sedang digunakan login tidak dapat dinonaktifkan");
        }
        return repository.save(existing.withAktif(!existing.aktif()));
    }

    @Override
    public void delete(String id) {
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Data petugas tidak ditemukan");
        }
        if (isCurrentLoggedInUser(id)) {
            throw new IllegalArgumentException("Akun yang sedang digunakan login tidak dapat dihapus");
        }
        repository.deleteById(id);
    }

    private boolean isCurrentLoggedInUser(String id) {
        return sessionManager.getCurrentUser()
                .map(Petugas::id)
                .filter(currentId -> currentId.equals(id))
                .isPresent();
    }

    private String generateNextId() {
        int maxNum = repository.findAll().stream()
                .map(Petugas::id)
                .filter(id -> id != null && id.startsWith("PTG-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("PTG-%03d", maxNum + 1);
    }

    private static String requireNonBlank(String value, String message) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }
}
