package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiItem;
import com.perpustakaan.aplikasi_perpus_digital.repository.PeminjamanRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.TransaksiRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Mengadaptasi data Peminjaman menjadi ringkasan TransaksiItem terbaru untuk tabel dashboard.
 */
public class InMemoryTransaksiRepository implements TransaksiRepository {

    private final PeminjamanRepository peminjamanRepository;

    public InMemoryTransaksiRepository() {
        this(new InMemoryPeminjamanRepository());
    }

    public InMemoryTransaksiRepository(PeminjamanRepository peminjamanRepository) {
        this.peminjamanRepository = peminjamanRepository;
    }

    @Override
    public List<TransaksiItem> findRecentTransactions() {
        LocalDate today = LocalDate.now();
        return peminjamanRepository.findAll().stream()
                .sorted(Comparator.comparing(Peminjaman::tanggalPinjam).reversed()
                        .thenComparing(Peminjaman::kodeTransaksi, Comparator.reverseOrder()))
                .limit(10)
                .map(p -> p.toTransaksiItem(today))
                .toList();
    }
}
