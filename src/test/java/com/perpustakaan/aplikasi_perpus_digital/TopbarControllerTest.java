package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.config.AppRoute;
import com.perpustakaan.aplikasi_perpus_digital.controller.layout.TopbarController;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TopbarControllerTest {

    @Test
    void extractsInitialsCorrectly() {
        assertEquals("RM", TopbarController.extractInitials("Rizky Maulana"));
        assertEquals("RM", TopbarController.extractInitials("Rizky Maulana, S.I.Pust"));
        assertEquals("AD", TopbarController.extractInitials("admin"));
        assertEquals("PT", TopbarController.extractInitials("  "));
    }

    @Test
    void formatsDateAndTimeInIndonesianLocale() {
        LocalDateTime sample = LocalDateTime.of(2026, 11, 28, 1, 7, 0);
        assertEquals("Sabtu, 28 Nov 2026", TopbarController.formatDate(sample));
        assertEquals("01:07:00", TopbarController.formatTime(sample));
    }

    @Test
    void everyRouteDefinesBreadcrumbSection() {
        for (AppRoute route : AppRoute.values()) {
            assertNotNull(route.getSection());
            assertFalse(route.getSection().isBlank());
        }
    }
}
