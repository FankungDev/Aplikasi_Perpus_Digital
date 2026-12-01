package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryPetugasRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.PetugasService;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.PetugasServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PetugasServiceTest {

    private SessionManager sessionManager;
    private PetugasService petugasService;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManager();
        InMemoryPetugasRepository repository = new InMemoryPetugasRepository();
        petugasService = new PetugasServiceImpl(repository, sessionManager);
        sessionManager.setCurrentUser(repository.findByUsername("admin").orElseThrow());
    }

    @Test
    void summaryFiltersAndSelfProtectionWork() {
        assertEquals(3, petugasService.getSummary().total());
        assertEquals(2, petugasService.getSummary().aktif());
        assertEquals(1, petugasService.getSummary().nonaktif());
        assertEquals(1, petugasService.search("Hendra", Boolean.FALSE).size());

        assertThrows(IllegalArgumentException.class, () -> petugasService.toggleStatus("PTG-001"));
        assertThrows(IllegalArgumentException.class, () -> petugasService.delete("PTG-001"));
    }

    @Test
    void createUpdatePreservePasswordWhenBlankAndToggleDelete() {
        assertThrows(IllegalArgumentException.class, () ->
                petugasService.create("admin", "Duplikat", "Pustakawan", "pass12", true));

        Petugas created = petugasService.create("ahmad", "Ahmad Fauzi", "Pustakawan", "secret", true);
        assertEquals("PTG-004", created.id());

        Petugas updated = petugasService.update(created.id(), "ahmad", "Ahmad Fauzi S.I.Pust", "Kepala Perpus", "", true);
        assertEquals("secret", updated.passwordHash());
        assertEquals("Kepala Perpus", updated.role());

        Petugas toggled = petugasService.toggleStatus(created.id());
        assertFalse(toggled.aktif());

        petugasService.delete(created.id());
        assertEquals(3, petugasService.getSummary().total());
    }
}
