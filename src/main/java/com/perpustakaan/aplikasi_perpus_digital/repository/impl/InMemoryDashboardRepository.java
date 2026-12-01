package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.model.DashboardSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiStatus;
import com.perpustakaan.aplikasi_perpus_digital.repository.AnggotaRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.DashboardRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.PeminjamanRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementasi metrik dashboard yang membaca data buku, anggota, dan peminjaman secara langsung.
 */
public class InMemoryDashboardRepository implements DashboardRepository {

    private final AnggotaRepository anggotaRepository;
    private final BukuRepository bukuRepository;
    private final PeminjamanRepository peminjamanRepository;

    public InMemoryDashboardRepository() {
        this(new InMemoryAnggotaRepository(), new InMemoryBukuRepository(), new InMemoryPeminjamanRepository());
    }

    public InMemoryDashboardRepository(
            AnggotaRepository anggotaRepository,
            BukuRepository bukuRepository,
            PeminjamanRepository peminjamanRepository
    ) {
        this.anggotaRepository = anggotaRepository;
        this.bukuRepository = bukuRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    @Override
    public DashboardSummary fetchSummary() {
        List<Buku> semuaBuku = bukuRepository.findAll();
        int totalJudulBuku = semuaBuku.size();
        int totalEksemplar = semuaBuku.stream().mapToInt(Buku::jumlahTotal).sum();
        int bukuTersedia = semuaBuku.stream().mapToInt(Buku::jumlahTersedia).sum();

        List<Anggota> semuaAnggota = anggotaRepository.findAll();
        int totalAnggota = semuaAnggota.size();
        int anggotaAktif = (int) semuaAnggota.stream()
                .filter(a -> a.status() == AnggotaStatus.AKTIF)
                .count();
        int anggotaNonaktif = totalAnggota - anggotaAktif;

        LocalDate today = LocalDate.now();
        List<Peminjaman> semuaPeminjaman = peminjamanRepository.findAll();
        int pinjamanAktif = (int) semuaPeminjaman.stream()
                .filter(p -> !p.isSelesai())
                .count();
        int eksemplarBelumKembali = semuaPeminjaman.stream()
                .mapToInt(Peminjaman::belumKembali)
                .sum();
        int transaksiTerlambat = (int) semuaPeminjaman.stream()
                .filter(p -> p.statusOn(today) == TransaksiStatus.TERLAMBAT)
                .count();
        int bukuTerlambat = semuaPeminjaman.stream()
                .filter(p -> p.statusOn(today) == TransaksiStatus.TERLAMBAT)
                .mapToInt(Peminjaman::belumKembali)
                .sum();

        double rasioPinjam = totalEksemplar <= 0 ? 0.0 : Math.min(1.0, (double) eksemplarBelumKembali / totalEksemplar);
        double rasioTerlambat = eksemplarBelumKembali <= 0 ? 0.0 : Math.min(1.0, (double) bukuTerlambat / eksemplarBelumKembali);

        return new DashboardSummary(
                totalJudulBuku, bukuTersedia, totalEksemplar,
                totalAnggota, anggotaAktif, anggotaNonaktif,
                pinjamanAktif, eksemplarBelumKembali, rasioPinjam,
                bukuTerlambat, transaksiTerlambat, rasioTerlambat
        );
    }
}
