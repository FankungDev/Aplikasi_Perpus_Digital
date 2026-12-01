package com.perpustakaan.aplikasi_perpus_digital.repository;

import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiItem;

import java.util.List;

/**
 * Kontrak akses data transaksi peminjaman.
 */
public interface TransaksiRepository {

    List<TransaksiItem> findRecentTransactions();
}
