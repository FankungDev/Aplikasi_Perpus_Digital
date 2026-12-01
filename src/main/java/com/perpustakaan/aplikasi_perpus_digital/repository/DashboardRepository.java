package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.DashboardSummary;

/**
 * Kontrak pengambilan metrik ringkasan dashboard.
 */
public interface DashboardRepository {

    DashboardSummary fetchSummary();
}
