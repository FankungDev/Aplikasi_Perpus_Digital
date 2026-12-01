package com.perpustakaan.aplikasi_perpus_digital;

import com.perpustakaan.aplikasi_perpus_digital.config.AppContext;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.DashboardSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiItem;
import com.perpustakaan.aplikasi_perpus_digital.service.DashboardService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DashboardServiceTest {

    @Test
    void reflectsLiveMemberAndBookMetrics() {
        AppContext context = new AppContext();
        DashboardService dashboardService = context.getDashboardService();

        DashboardSummary initial = dashboardService.getSummary();
        assertEquals(8, initial.totalJudulBuku());
        assertEquals(56, initial.totalEksemplar());
        assertEquals(47, initial.bukuTersedia());
        assertEquals(6, initial.totalAnggota());
        assertEquals(5, initial.anggotaAktif());

        context.getAnggotaService().create("20260099", "Siswa Baru", "X IPA 1", "", "", AnggotaStatus.AKTIF);
        context.getBukuService().create("BK-099", "", "Buku Baru", "Penulis", "Penerbit", "Umum", 2025, "Rak Z1", 4, 4);

        DashboardSummary updated = dashboardService.getSummary();
        assertEquals(9, updated.totalJudulBuku());
        assertEquals(60, updated.totalEksemplar());
        assertEquals(51, updated.bukuTersedia());
        assertEquals(7, updated.totalAnggota());
        assertEquals(6, updated.anggotaAktif());

        List<TransaksiItem> items = dashboardService.getRecentTransactions();
        assertFalse(items.isEmpty());
        assertEquals("PJM-202611-004", items.getFirst().kode());
    }
}
