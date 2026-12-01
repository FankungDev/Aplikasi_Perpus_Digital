package com.perpustakaan.aplikasi_perpus_digital.service;

import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.PeminjamanSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Kontrak layanan sirkulasi peminjaman dan pengembalian buku.
 */
public interface PeminjamanService {

    int DENDA_PER_HARI_PER_BUKU = 1000;

    List<Peminjaman> getAll();

    List<Peminjaman> search(String keyword, TransaksiStatus statusFilter);

    List<Peminjaman> getOpenTransactions(String keyword);

    PeminjamanSummary getSummary();

    Peminjaman createLoan(String anggotaId, Map<String, Integer> jumlahPerBuku, int lamaPinjamHari);

    Peminjaman returnBooks(String peminjamanId, Map<String, Integer> jumlahKembaliPerBuku);

    long calculateLateDays(Peminjaman peminjaman);

    long estimateFine(Peminjaman peminjaman, int jumlahBukuDikembalikan);

    LocalDate currentDate();
}
