package com.perpustakaan.aplikasi_perpus_digital.model;

import java.time.LocalDate;

/**
 * Detail satu judul buku dalam sebuah transaksi peminjaman beserta jumlah eksemplar yang dipinjam
 * dan jumlah eksemplar yang sudah dikembalikan.
 */
public record DetailPeminjaman(
        String bukuId,
        String kodeBuku,
        String judulBuku,
        int jumlah,
        int jumlahKembali,
        LocalDate tanggalKembali
) {
    public DetailPeminjaman {
        jumlah = Math.max(1, jumlah);
        jumlahKembali = Math.min(Math.max(0, jumlahKembali), jumlah);
    }

    public boolean sudahKembali() {
        return jumlahKembali >= jumlah;
    }

    public int sisaBelumKembali() {
        return Math.max(0, jumlah - jumlahKembali);
    }

    public DetailPeminjaman tambahPengembalian(int jumlahDikembalikan, LocalDate tanggal) {
        int berikutnya = Math.min(jumlah, jumlahKembali + Math.max(0, jumlahDikembalikan));
        return new DetailPeminjaman(bukuId, kodeBuku, judulBuku, jumlah, berikutnya, tanggal);
    }
}
