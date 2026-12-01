package com.perpustakaan.aplikasi_perpus_digital.config;

import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;

import java.util.Optional;

/**
 * Menyimpan state sesi petugas yang sedang login di aplikasi.
 */
public class SessionManager {

    private Petugas currentUser;

    public void setCurrentUser(Petugas currentUser) {
        this.currentUser = currentUser;
    }

    public Optional<Petugas> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void clear() {
        this.currentUser = null;
    }
}
