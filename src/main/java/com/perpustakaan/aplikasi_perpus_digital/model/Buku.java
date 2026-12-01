package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Model domain koleksi buku perpustakaan.
 */
public record Buku(
        String id,
        String kodeBuku,
        String isbn,
        String judul,
        String penulis,
        String penerbit,
        String kategori,
        int tahunTerbit,
        String rak,
        int jumlahTotal,
        int jumlahTersedia
) {
    public int jumlahDipinjam() {
        return Math.max(0, jumlahTotal - jumlahTersedia);
    }

    public BukuStatus status() {
        if (jumlahTersedia <= 0) {
            return BukuStatus.HABIS;
        }
        if (jumlahTersedia <= 2) {
            return BukuStatus.STOK_MENIPIS;
        }
        return BukuStatus.TERSEDIA;
    }
}
