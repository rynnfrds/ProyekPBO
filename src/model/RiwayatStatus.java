package model;

import java.time.LocalDateTime;

/**
 * satu catatan perubahan status tugas. dibuat hanya oleh {@link Tugas} karena
 * riwayat ini menjadi bagian dari tugas, jadi ikut hilang bersamanya.
 */
public final class RiwayatStatus {

    private final LocalDateTime waktu;
    private final String keterangan;

    RiwayatStatus(String keterangan) {
        this(LocalDateTime.now(), keterangan);
    }

    /** dipakai saat memulihkan riwayat dari berkas supaya waktu aslinya tetap tersimpan; hanya bisa dipakai di package yang sama. */
    RiwayatStatus(LocalDateTime waktu, String keterangan) {
        this.waktu = waktu;
        this.keterangan = keterangan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getWaktuTampil() {
        return Konstanta.FORMAT_WAKTU.format(waktu);
    }

    @Override
    public String toString() {
        return getWaktuTampil() + " - " + keterangan;
    }
}
