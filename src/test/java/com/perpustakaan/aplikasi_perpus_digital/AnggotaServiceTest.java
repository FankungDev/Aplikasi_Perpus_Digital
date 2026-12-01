package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaSummary;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryAnggotaRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.AnggotaService;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.AnggotaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnggotaServiceTest {

    private AnggotaService anggotaService;

    @BeforeEach
    void setUp() {
        anggotaService = new AnggotaServiceImpl(new InMemoryAnggotaRepository());
    }

    @Test
    void returnsSeededSummaryAndSearchFiltersCorrectly() {
        AnggotaSummary summary = anggotaService.getSummary();
        assertEquals(6, summary.total());
        assertEquals(5, summary.aktif());
        assertEquals(1, summary.nonaktif());

        assertEquals(1, anggotaService.search("Fajar", AnggotaStatus.NONAKTIF).size());
        assertEquals(0, anggotaService.search("Fajar", AnggotaStatus.AKTIF).size());
        assertEquals(2, anggotaService.search("RPL", null).size());
    }

    @Test
    void createUpdateToggleAndDeleteWorkWithValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                anggotaService.create("", "Budi", "X IPA 1", "", "", AnggotaStatus.AKTIF));
        assertThrows(IllegalArgumentException.class, () ->
                anggotaService.create("20240101", "Duplikat", "X IPA 1", "", "", AnggotaStatus.AKTIF));

        Anggota created = anggotaService.create("20260001", "Budi Santoso", "X RPL 1", "08123", "budi@test.id", AnggotaStatus.AKTIF);
        assertEquals("AGT-007", created.id());
        assertEquals(7, anggotaService.getSummary().total());

        Anggota updated = anggotaService.update(created.id(), "20260001", "Budi Santoso S", "XI RPL 1", "08124", "budi@test.id", AnggotaStatus.AKTIF);
        assertEquals("Budi Santoso S", updated.nama());

        Anggota toggled = anggotaService.toggleStatus(created.id());
        assertEquals(AnggotaStatus.NONAKTIF, toggled.status());
        assertEquals(2, anggotaService.getSummary().nonaktif());

        anggotaService.delete(created.id());
        assertEquals(6, anggotaService.getSummary().total());
    }
}
