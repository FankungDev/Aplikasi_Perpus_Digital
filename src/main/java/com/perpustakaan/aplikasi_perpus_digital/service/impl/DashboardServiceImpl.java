package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.DashboardSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiItem;
import com.perpustakaan.aplikasi_perpus_digital.repository.DashboardRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.TransaksiRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.DashboardService;

import java.util.List;

/**
 * Implementasi layanan dashboard berbasis repository.
 */
public class DashboardServiceImpl implements DashboardService {

    private final DashboardRepository dashboardRepository;
    private final TransaksiRepository transaksiRepository;

    public DashboardServiceImpl(DashboardRepository dashboardRepository, TransaksiRepository transaksiRepository) {
        this.dashboardRepository = dashboardRepository;
        this.transaksiRepository = transaksiRepository;
    }

    @Override
    public DashboardSummary getSummary() {
        return dashboardRepository.fetchSummary();
    }

    @Override
    public List<TransaksiItem> getRecentTransactions() {
        return transaksiRepository.findRecentTransactions();
    }
}
