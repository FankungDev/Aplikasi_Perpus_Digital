package com.perpustakaan.aplikasi_perpus_digital.service.impl;

import com.perpustakaan.aplikasi_perpus_digital.config.SessionManager;
import com.perpustakaan.aplikasi_perpus_digital.model.Anggota;
import com.perpustakaan.aplikasi_perpus_digital.model.AnggotaStatus;
import com.perpustakaan.aplikasi_perpus_digital.model.Buku;
import com.perpustakaan.aplikasi_perpus_digital.model.DetailPeminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.PeminjamanSummary;
import com.perpustakaan.aplikasi_perpus_digital.model.Petugas;
import com.perpustakaan.aplikasi_perpus_digital.model.TransaksiStatus;
import com.perpustakaan.aplikasi_perpus_digital.repository.AnggotaRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.BukuRepository;
import com.perpustakaan.aplikasi_perpus_digital.repository.PeminjamanRepository;
import com.perpustakaan.aplikasi_perpus_digital.service.PeminjamanService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Implementasi layanan sirkulasi yang menyinkronkan stok buku secara otomatis saat peminjaman dan pengembalian.
 */
public class PeminjamanServiceImpl implements PeminjamanService {

    private static final DateTimeFormatter CODE_MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    private final PeminjamanRepository peminjamanRepository;
    private final AnggotaRepository anggotaRepository;
    private final BukuRepository bukuRepository;
    private final SessionManager sessionManager;
    private final Clock clock;

    public PeminjamanServiceImpl(
            PeminjamanRepository peminjamanRepository,
            AnggotaRepository anggotaRepository,
            BukuRepository bukuRepository,
            SessionManager sessionManager
    ) {
        this(peminjamanRepository, anggotaRepository, bukuRepository, sessionManager, Clock.systemDefaultZone());
    }

    public PeminjamanServiceImpl(
            PeminjamanRepository peminjamanRepository,
            AnggotaRepository anggotaRepository,
            BukuRepository bukuRepository,
            SessionManager sessionManager,
            Clock clock
    ) {
        this.peminjamanRepository = peminjamanRepository;
        this.anggotaRepository = anggotaRepository;
        this.bukuRepository = bukuRepository;
        this.sessionManager = sessionManager;
        this.clock = clock;
    }

    @Override
    public List<Peminjaman> getAll() {
        return peminjamanRepository.findAll().stream()
                .sorted(Comparator.comparing(Peminjaman::tanggalPinjam).reversed()
                        .thenComparing(Peminjaman::kodeTransaksi, Comparator.reverseOrder()))
                .toList();
    }

    @Override
    public List<Peminjaman> search(String keyword, TransaksiStatus statusFilter) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        LocalDate today = currentDate();

        return getAll().stream()
                .filter(p -> statusFilter == null || p.statusOn(today) == statusFilter)
                .filter(p -> matchesKeyword(p, query))
                .toList();
    }

    @Override
    public List<Peminjaman> getOpenTransactions(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return getAll().stream()
                .filter(p -> !p.isSelesai())
                .filter(p -> matchesKeyword(p, query))
                .toList();
    }

    @Override
    public PeminjamanSummary getSummary() {
        LocalDate today = currentDate();
        List<Peminjaman> all = peminjamanRepository.findAll();

        int aktif = (int) all.stream().filter(p -> !p.isSelesai()).count();
        int bukuBelumKembali = all.stream().mapToInt(Peminjaman::belumKembali).sum();
        int transaksiTerlambat = (int) all.stream()
                .filter(p -> p.statusOn(today) == TransaksiStatus.TERLAMBAT)
                .count();
        int bukuTerlambat = all.stream()
                .filter(p -> p.statusOn(today) == TransaksiStatus.TERLAMBAT)
                .mapToInt(Peminjaman::belumKembali)
                .sum();

        return new PeminjamanSummary(all.size(), aktif, bukuBelumKembali, transaksiTerlambat, bukuTerlambat);
    }

    @Override
    public Peminjaman createLoan(String anggotaId, Map<String, Integer> jumlahPerBuku, int lamaPinjamHari) {
        if (anggotaId == null || anggotaId.isBlank()) {
            throw new IllegalArgumentException("Pilih anggota peminjam terlebih dahulu");
        }
        Anggota anggota = anggotaRepository.findById(anggotaId)
                .orElseThrow(() -> new IllegalArgumentException("Data anggota tidak ditemukan"));
        if (anggota.status() != AnggotaStatus.AKTIF) {
            throw new IllegalArgumentException("Anggota berstatus nonaktif tidak dapat melakukan peminjaman");
        }
        if (lamaPinjamHari < 1 || lamaPinjamHari > 30) {
            throw new IllegalArgumentException("Lama peminjaman harus antara 1 - 30 hari");
        }
        if (jumlahPerBuku == null || jumlahPerBuku.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal 1 buku untuk dipinjam");
        }

        Map<String, Integer> permintaan = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : jumlahPerBuku.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank()) {
                throw new IllegalArgumentException("Data buku tidak ditemukan");
            }
            int jumlah = entry.getValue() == null ? 0 : entry.getValue();
            if (jumlah < 1) {
                throw new IllegalArgumentException("Jumlah eksemplar yang dipinjam minimal 1");
            }
            permintaan.merge(entry.getKey(), jumlah, Integer::sum);
        }

        List<Buku> bukuDipinjam = new ArrayList<>();
        List<Integer> jumlahEksemplar = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : permintaan.entrySet()) {
            Buku buku = bukuRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Data buku tidak ditemukan"));
            int jumlah = entry.getValue();
            if (buku.jumlahTersedia() < jumlah) {
                throw new IllegalArgumentException("Stok buku \"" + buku.judul() + "\" hanya "
                        + buku.jumlahTersedia() + " eksemplar, tidak cukup untuk meminjam "
                        + jumlah + " eksemplar");
            }
            bukuDipinjam.add(buku);
            jumlahEksemplar.add(jumlah);
        }

        for (int i = 0; i < bukuDipinjam.size(); i++) {
            Buku buku = bukuDipinjam.get(i);
            Buku updatedBook = new Buku(
                    buku.id(), buku.kodeBuku(), buku.isbn(), buku.judul(), buku.penulis(),
                    buku.penerbit(), buku.kategori(), buku.tahunTerbit(), buku.rak(),
                    buku.jumlahTotal(), buku.jumlahTersedia() - jumlahEksemplar.get(i)
            );
            bukuRepository.save(updatedBook);
        }

        LocalDate today = currentDate();
        String petugasNama = sessionManager.getCurrentUser()
                .map(Petugas::namaLengkap)
                .orElse("Petugas");

        List<DetailPeminjaman> details = new ArrayList<>();
        for (int i = 0; i < bukuDipinjam.size(); i++) {
            Buku buku = bukuDipinjam.get(i);
            details.add(new DetailPeminjaman(
                    buku.id(), buku.kodeBuku(), buku.judul(), jumlahEksemplar.get(i), 0, null));
        }

        Peminjaman created = new Peminjaman(
                generateNextId(),
                generateNextKode(today),
                anggota.id(),
                anggota.nomorAnggota(),
                anggota.nama(),
                anggota.kelas(),
                petugasNama,
                today,
                today.plusDays(lamaPinjamHari),
                details
        );
        return peminjamanRepository.save(created);
    }

    @Override
    public Peminjaman returnBooks(String peminjamanId, Map<String, Integer> jumlahKembaliPerBuku) {
        Peminjaman existing = peminjamanRepository.findById(peminjamanId)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi peminjaman tidak ditemukan"));

        if (existing.isSelesai()) {
            throw new IllegalArgumentException("Semua buku pada transaksi ini sudah dikembalikan");
        }
        if (jumlahKembaliPerBuku == null || jumlahKembaliPerBuku.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal 1 buku yang akan dikembalikan");
        }

        Map<String, Integer> permintaan = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : jumlahKembaliPerBuku.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank()) {
                throw new IllegalArgumentException("Data buku tidak ditemukan");
            }
            int jumlah = entry.getValue() == null ? 0 : entry.getValue();
            if (jumlah < 1) {
                throw new IllegalArgumentException("Jumlah eksemplar yang dikembalikan minimal 1");
            }
            permintaan.merge(entry.getKey(), jumlah, Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : permintaan.entrySet()) {
            int sisa = existing.items().stream()
                    .filter(detail -> detail.bukuId().equals(entry.getKey()))
                    .mapToInt(DetailPeminjaman::sisaBelumKembali)
                    .sum();
            if (sisa <= 0) {
                throw new IllegalArgumentException("Buku yang dipilih sudah dikembalikan seluruhnya");
            }
            if (entry.getValue() > sisa) {
                throw new IllegalArgumentException("Jumlah pengembalian melebihi sisa pinjaman ("
                        + sisa + " eksemplar)");
            }
        }

        LocalDate today = currentDate();
        int totalDikembalikan = 0;
        List<DetailPeminjaman> updatedDetails = new ArrayList<>();

        for (DetailPeminjaman detail : existing.items()) {
            int diminta = permintaan.getOrDefault(detail.bukuId(), 0);
            int sisa = detail.sisaBelumKembali();
            if (diminta <= 0 || sisa <= 0) {
                updatedDetails.add(detail);
                continue;
            }

            int diterima = Math.min(diminta, sisa);
            permintaan.put(detail.bukuId(), diminta - diterima);
            updatedDetails.add(detail.tambahPengembalian(diterima, today));
            totalDikembalikan += diterima;

            bukuRepository.findById(detail.bukuId()).ifPresent(buku -> {
                int nextAvailable = Math.min(buku.jumlahTotal(), buku.jumlahTersedia() + diterima);
                bukuRepository.save(new Buku(
                        buku.id(), buku.kodeBuku(), buku.isbn(), buku.judul(), buku.penulis(),
                        buku.penerbit(), buku.kategori(), buku.tahunTerbit(), buku.rak(),
                        buku.jumlahTotal(), nextAvailable
                ));
            });
        }

        if (totalDikembalikan == 0) {
            throw new IllegalArgumentException("Tidak ada buku belum kembali yang dipilih");
        }

        Peminjaman updated = new Peminjaman(
                existing.id(),
                existing.kodeTransaksi(),
                existing.anggotaId(),
                existing.nomorAnggota(),
                existing.namaAnggota(),
                existing.kelasAnggota(),
                existing.petugasNama(),
                existing.tanggalPinjam(),
                existing.jatuhTempo(),
                updatedDetails
        );
        return peminjamanRepository.save(updated);
    }

    @Override
    public long calculateLateDays(Peminjaman peminjaman) {
        if (peminjaman == null || peminjaman.isSelesai()) {
            return 0;
        }
        LocalDate today = currentDate();
        if (!today.isAfter(peminjaman.jatuhTempo())) {
            return 0;
        }
        return ChronoUnit.DAYS.between(peminjaman.jatuhTempo(), today);
    }

    @Override
    public long estimateFine(Peminjaman peminjaman, int jumlahBukuDikembalikan) {
        if (jumlahBukuDikembalikan <= 0) {
            return 0;
        }
        return calculateLateDays(peminjaman) * jumlahBukuDikembalikan * DENDA_PER_HARI_PER_BUKU;
    }

    @Override
    public LocalDate currentDate() {
        return LocalDate.now(clock);
    }

    private boolean matchesKeyword(Peminjaman p, String query) {
        if (query.isEmpty()) {
            return true;
        }
        return p.kodeTransaksi().toLowerCase(Locale.ROOT).contains(query)
                || p.namaAnggota().toLowerCase(Locale.ROOT).contains(query)
                || p.nomorAnggota().toLowerCase(Locale.ROOT).contains(query)
                || p.kelasAnggota().toLowerCase(Locale.ROOT).contains(query)
                || p.ringkasanBuku().toLowerCase(Locale.ROOT).contains(query);
    }

    private String generateNextId() {
        int maxNum = peminjamanRepository.findAll().stream()
                .map(Peminjaman::id)
                .filter(id -> id != null && id.startsWith("TRX-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("TRX-%03d", maxNum + 1);
    }

    private String generateNextKode(LocalDate today) {
        String prefix = "PJM-" + CODE_MONTH_FORMAT.format(today) + "-";
        int maxSeq = peminjamanRepository.findAll().stream()
                .map(Peminjaman::kodeTransaksi)
                .filter(kode -> kode != null && kode.startsWith(prefix))
                .mapToInt(kode -> {
                    try {
                        return Integer.parseInt(kode.substring(prefix.length()));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("%s%03d", prefix, maxSeq + 1);
    }
}
