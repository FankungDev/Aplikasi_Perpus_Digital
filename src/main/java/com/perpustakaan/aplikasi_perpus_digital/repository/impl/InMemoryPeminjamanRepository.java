package com.perpustakaan.aplikasi_perpus_digital.repository.impl;

import com.perpustakaan.aplikasi_perpus_digital.model.DetailPeminjaman;
import com.perpustakaan.aplikasi_perpus_digital.model.Peminjaman;
import com.perpustakaan.aplikasi_perpus_digital.repository.PeminjamanRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi repository peminjaman berbasis memori dengan 6 transaksi awal yang selaras dengan stok buku dan anggota.
 */
public class InMemoryPeminjamanRepository implements PeminjamanRepository {

    private final Map<String, Peminjaman> storage = new LinkedHashMap<>();

    public InMemoryPeminjamanRepository() {
        this(LocalDate.now());
    }

    public InMemoryPeminjamanRepository(LocalDate today) {
        seed(new Peminjaman(
                "TRX-006", "PJM-202611-004",
                "AGT-005", "20250129", "Rara Sekar Larasati", "X IPA 2",
                "Rizky Maulana", today.minusDays(2), today.plusDays(5),
                List.of(
                        new DetailPeminjaman("BKU-001", "BK-001", "Laskar Pelangi", 1, 0, null),
                        new DetailPeminjaman("BKU-005", "BK-005", "Biologi SMA/MA Kelas X", 1, 0, null)
                )
        ));
        seed(new Peminjaman(
                "TRX-005", "PJM-202611-003",
                "AGT-004", "20250114", "Dimas Adi Nugroho", "XI RPL 1",
                "Rizky Maulana", today.minusDays(3), today.plusDays(4),
                List.of(
                        new DetailPeminjaman("BKU-003", "BK-003", "Pemrograman Java Modern", 1, 0, null),
                        new DetailPeminjaman("BKU-002", "BK-002", "Matematika Kelas XI", 1, 0, null)
                )
        ));
        seed(new Peminjaman(
                "TRX-004", "PJM-202611-001",
                "AGT-002", "20240102", "Bagus Pratama Putra", "XII RPL 2",
                "Putri Maharani", today.minusDays(5), today.plusDays(2),
                List.of(
                        new DetailPeminjaman("BKU-006", "BK-006", "Kamus Besar Bahasa Indonesia", 1, 1, today.minusDays(1)),
                        new DetailPeminjaman("BKU-002", "BK-002", "Matematika Kelas XI", 1, 0, null),
                        new DetailPeminjaman("BKU-007", "BK-007", "Sejarah Nasional Indonesia", 1, 0, null)
                )
        ));
        seed(new Peminjaman(
                "TRX-003", "PJM-202611-002",
                "AGT-001", "20240101", "Nadia Kusuma Wardani", "XII IPA 1",
                "Rizky Maulana", today.minusDays(14), today.minusDays(7),
                List.of(
                        new DetailPeminjaman("BKU-001", "BK-001", "Laskar Pelangi", 1, 0, null),
                        new DetailPeminjaman("BKU-004", "BK-004", "Bumi Manusia", 1, 0, null)
                )
        ));
        seed(new Peminjaman(
                "TRX-002", "PJM-202610-014",
                "AGT-003", "20240205", "Siti Aisyah Rahmawati", "XI IPS 3",
                "Putri Maharani", today.minusDays(35), today.minusDays(28),
                List.of(
                        new DetailPeminjaman("BKU-007", "BK-007", "Sejarah Nasional Indonesia", 1, 1, today.minusDays(29)),
                        new DetailPeminjaman("BKU-008", "BK-008", "Algoritma & Struktur Data", 1, 1, today.minusDays(29))
                )
        ));
        seed(new Peminjaman(
                "TRX-001", "PJM-202609-008",
                "AGT-001", "20240101", "Nadia Kusuma Wardani", "XII IPA 1",
                "Rizky Maulana", today.minusDays(65), today.minusDays(58),
                List.of(
                        new DetailPeminjaman("BKU-004", "BK-004", "Bumi Manusia", 1, 1, today.minusDays(59))
                )
        ));
    }

    private void seed(Peminjaman peminjaman) {
        storage.put(peminjaman.id(), peminjaman);
    }

    @Override
    public List<Peminjaman> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Peminjaman> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(storage.get(id));
    }

    @Override
    public Peminjaman save(Peminjaman peminjaman) {
        storage.put(peminjaman.id(), peminjaman);
        return peminjaman;
    }
}
