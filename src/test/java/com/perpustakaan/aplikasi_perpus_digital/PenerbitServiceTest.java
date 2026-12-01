package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.model.Penerbit;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryBukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.impl.InMemoryPenerbitRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.PenerbitService;
import com.perpustakaan.aplikasi_perpus_digital.service.impl.PenerbitServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PenerbitServiceTest {

    private PenerbitService penerbitService;

    @BeforeEach
    void setUp() {
        penerbitService = new PenerbitServiceImpl(new InMemoryPenerbitRepository(), new InMemoryBukuRepository());
    }

    @Test
    void countsBooksAndSearchesPublishers() {
        assertEquals(5, penerbitService.getAll().size());
        assertEquals(2, penerbitService.countBooksByPublisher("Erlangga"));
        assertEquals(1, penerbitService.search("Yogyakarta").size());
    }

    @Test
    void createUpdateDeleteWorkWithValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                penerbitService.create("PB-01", "Duplikat", "Jakarta", "", ""));

        Penerbit created = penerbitService.create("PB-06", "Gramedia Pustaka", "Jakarta", "021-123", "hi@gramedia.id");
        assertEquals("PNB-006", created.id());
        assertEquals(6, penerbitService.getAll().size());

        Penerbit updated = penerbitService.update(created.id(), "PB-06", "Gramedia Pustaka Utama", "Jakarta Pusat", "021-123", "hi@gramedia.id");
        assertEquals("Jakarta Pusat", updated.kota());

        penerbitService.delete(created.id());
        assertEquals(5, penerbitService.getAll().size());
    }
}
