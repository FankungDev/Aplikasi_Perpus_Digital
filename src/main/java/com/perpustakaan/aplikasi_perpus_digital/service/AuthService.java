package com.perpustakaan.aplikasi_perpus_digital.service;

/**
 * Layanan autentikasi petugas dan manajemen sesi login.
 */
public interface AuthService {

    AuthResult login(String username, String password);

    void logout();
}
