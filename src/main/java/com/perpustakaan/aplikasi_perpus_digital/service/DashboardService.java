package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.DashboardSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiItem;

import java.util.List;

/**
 * Layanan data agregat dan aktivitas terbaru untuk dashboard.
 */
public interface DashboardService {

    DashboardSummary getSummary();

    List<TransaksiItem> getRecentTransactions();
}
