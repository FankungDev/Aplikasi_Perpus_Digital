package com.perpustakaan.aplikasi_perpus_digital.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Model transaksi peminjaman buku beserta daftar detail buku yang dipinjam.
 */
public record Peminjaman(
        String id,
        String kodeTransaksi,
        String anggotaId,
        String nomorAnggota,
        String namaAnggota,
        String kelasAnggota,
        String petugasNama,
        LocalDate tanggalPinjam,
        LocalDate jatuhTempo,
        List<DetailPeminjaman> items
) {
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    public Peminjaman {
        items = items == null ? List.of() : List.copyOf(items);
    }

    public int totalBuku() {
        return items.stream().mapToInt(DetailPeminjaman::jumlah).sum();
    }

    public int jumlahKembali() {
        return items.stream().mapToInt(DetailPeminjaman::jumlahKembali).sum();
    }

    public int belumKembali() {
        return Math.max(0, totalBuku() - jumlahKembali());
    }

    public boolean isSelesai() {
        return belumKembali() == 0;
    }

    public TransaksiStatus statusOn(LocalDate referenceDate) {
        if (isSelesai()) {
            return TransaksiStatus.SELESAI;
        }
        if (referenceDate != null && referenceDate.isAfter(jatuhTempo)) {
            return TransaksiStatus.TERLAMBAT;
        }
        if (jumlahKembali() > 0) {
            return TransaksiStatus.SEBAGIAN_KEMBALI;
        }
        return TransaksiStatus.AKTIF;
    }

    public String progresText() {
        return jumlahKembali() + "/" + totalBuku() + " buku";
    }

    public String ringkasanBuku() {
        return items.stream()
                .map(item -> item.jumlah() > 1
                        ? item.judulBuku() + " ×" + item.jumlah()
                        : item.judulBuku())
                .collect(Collectors.joining(", "));
    }

    public TransaksiItem toTransaksiItem(LocalDate referenceDate) {
        return new TransaksiItem(
                kodeTransaksi,
                namaAnggota,
                nomorAnggota + " · " + kelasAnggota,
                SHORT_DATE.format(tanggalPinjam),
                SHORT_DATE.format(jatuhTempo),
                progresText(),
                statusOn(referenceDate)
        );
    }
}
