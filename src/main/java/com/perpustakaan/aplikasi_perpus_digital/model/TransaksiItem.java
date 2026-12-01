package com.perpustakaan.aplikasi_perpus_digital.model;

/**
 * Item ringkasan transaksi peminjaman untuk tampilan tabel.
 */
public record TransaksiItem(
        String kode,
        String namaAnggota,
        String infoAnggota,
        String tanggalPinjam,
        String jatuhTempo,
        String progresKembali,
        TransaksiStatus status
) {
}
