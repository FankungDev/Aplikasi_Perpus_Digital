package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.repository.PetugasRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthResult;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthService;

import java.util.Optional;

/**
 * Implementasi autentikasi yang memisahkan validasi input, lookup repository, dan pencatatan sesi.
 */
public class AuthServiceImpl implements AuthService {

    private final PetugasRepository petugasRepository;
    private final SessionManager sessionManager;

    public AuthServiceImpl(PetugasRepository petugasRepository, SessionManager sessionManager) {
        this.petugasRepository = petugasRepository;
        this.sessionManager = sessionManager;
    }

    @Override
    public AuthResult login(String username, String password) {
        String normalizedUser = username == null ? "" : username.trim();
        String rawPassword = password == null ? "" : password;

        if (normalizedUser.isEmpty() || rawPassword.isEmpty()) {
            return AuthResult.failure("Username / Email dan Password wajib diisi");
        }

        Optional<Petugas> found = petugasRepository.findByUsername(normalizedUser);
        if (found.isEmpty()) {
            return AuthResult.failure("Akun tidak ada");
        }

        Petugas petugas = found.get();
        if (!petugas.passwordHash().equals(rawPassword)) {
            return AuthResult.failure("Password salah");
        }
        if (!petugas.aktif()) {
            return AuthResult.failure("Akun petugas sedang nonaktif");
        }

        sessionManager.setCurrentUser(petugas);
        return AuthResult.ok(petugas);
    }

    @Override
    public void logout() {
        sessionManager.clear();
    }
}
