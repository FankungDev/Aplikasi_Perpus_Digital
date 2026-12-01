package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;

/**
 * Hasil proses autentikasi pengguna.
 */
public record AuthResult(boolean success, Petugas petugas, String errorMessage) {

    public static AuthResult ok(Petugas petugas) {
        return new AuthResult(true, petugas, null);
    }

    public static AuthResult failure(String message) {
        return new AuthResult(false, null, message);
    }
}
