package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryPetugasRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthResult;
import com.perpustakaan.aplikasi_perpus_digital.service.AuthService;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private SessionManager sessionManager;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManager();
        authService = new AuthServiceImpl(new InMemoryPetugasRepository(), sessionManager);
    }

    @Test
    void loginFailsWhenCredentialsBlank() {
        AuthResult result = authService.login("  ", "");
        assertFalse(result.success());
        assertEquals("Username / Email dan Password wajib diisi", result.errorMessage());
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void loginFailsWhenUserUnknown() {
        AuthResult result = authService.login("unknown", "123456");
        assertFalse(result.success());
        assertEquals("Akun tidak ada", result.errorMessage());
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void loginFailsWhenPasswordWrong() {
        AuthResult result = authService.login("admin", "salah");
        assertFalse(result.success());
        assertEquals("Password salah", result.errorMessage());
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void loginFailsWhenAccountInactive() {
        AuthResult result = authService.login("hendra", "hendra123");
        assertFalse(result.success());
        assertEquals("Akun petugas sedang nonaktif", result.errorMessage());
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void loginSucceedsAndLogoutClearsSession() {
        AuthResult result = authService.login("admin", "123456");
        assertTrue(result.success());
        assertNotNull(result.petugas());
        assertEquals("Rizky Maulana", result.petugas().namaLengkap());
        assertTrue(sessionManager.isLoggedIn());

        authService.logout();
        assertFalse(sessionManager.isLoggedIn());
    }
}
