package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.BukuSummary;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryBukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.BukuService;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.BukuServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BukuServiceTest {

    private BukuService bukuService;

    @BeforeEach
    void setUp() {
        bukuService = new BukuServiceImpl(new InMemoryBukuRepository());
    }

    @Test
    void returnsSeededSummaryAndFiltersByKeywordCategoryAndStatus() {
        BukuSummary summary = bukuService.getSummary();
        assertEquals(8, summary.totalJudul());
        assertEquals(56, summary.totalEksemplar());
        assertEquals(47, summary.eksemplarTersedia());
        assertEquals(9, summary.eksemplarDipinjam());

        assertEquals(2, bukuService.search(null, "Teknologi", null).size());
        assertEquals(1, bukuService.search("Java", "Teknologi", BukuStatus.TERSEDIA).size());
    }

    @Test
    void createUpdateAndDeleteWorkWithValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                bukuService.create("BK-001", "", "Duplikat", "Penulis", "Penerbit", "Fiksi", 2024, "Rak A1", 3, 3));
        assertThrows(IllegalArgumentException.class, () ->
                bukuService.create("BK-009", "", "Stok Invalid", "Penulis", "Penerbit", "Fiksi", 2024, "Rak A1", 2, 5));

        Buku created = bukuService.create("BK-009", "978-111", "Clean Code", "Robert Martin", "Pearson", "Teknologi", 2022, "Rak C3", 3, 2);
        assertEquals("BKU-009", created.id());
        assertEquals(BukuStatus.STOK_MENIPIS, created.status());
        assertEquals(9, bukuService.getSummary().totalJudul());

        Buku updated = bukuService.update(created.id(), "BK-009", "978-111", "Clean Code Ed. 2", "Robert Martin", "Pearson", "Teknologi", 2023, "Rak C3", 3, 0);
        assertEquals(BukuStatus.HABIS, updated.status());
        assertEquals(1, bukuService.search(null, null, BukuStatus.HABIS).size());

        bukuService.delete(created.id());
        assertEquals(8, bukuService.getSummary().totalJudul());
    }
}
