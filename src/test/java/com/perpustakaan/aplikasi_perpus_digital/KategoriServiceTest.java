package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.model.Kategori;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryBukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryKategoriRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.KategoriService;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.KategoriServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KategoriServiceTest {

    private KategoriService kategoriService;

    @BeforeEach
    void setUp() {
        kategoriService = new KategoriServiceImpl(new InMemoryKategoriRepository(), new InMemoryBukuRepository());
    }

    @Test
    void countsBooksAndSearchesCategories() {
        assertEquals(7, kategoriService.getAll().size());
        assertEquals(2, kategoriService.countBooksInCategory("Teknologi"));
        assertEquals(1, kategoriService.search("algoritma").size());
    }

    @Test
    void createUpdateDeleteValidateDuplicates() {
        assertThrows(IllegalArgumentException.class, () ->
                kategoriService.create("KT-01", "Kategori Lain", ""));
        assertThrows(IllegalArgumentException.class, () ->
                kategoriService.create("KT-99", "Fiksi", ""));

        Kategori created = kategoriService.create("KT-08", "Biografi", "Kisah tokoh penting");
        assertEquals("KAT-008", created.id());
        assertEquals(8, kategoriService.getAll().size());

        Kategori updated = kategoriService.update(created.id(), "KT-08", "Biografi & Memoar", "Tokoh nasional");
        assertEquals("Biografi & Memoar", updated.nama());

        kategoriService.delete(created.id());
        assertEquals(7, kategoriService.getAll().size());
    }
}
