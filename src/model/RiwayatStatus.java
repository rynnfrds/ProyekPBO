package model;

import java.time.LocalDateTime;

/**
 * Satu entri jejak perubahan status tugas. Dibuat hanya oleh {@link Tugas}
 * karena riwayat ikut hidup dan hilang bersama tugasnya (composition).
 */
public final class RiwayatStatus {

    private final LocalDateTime waktu;
    private final String keterangan;

    RiwayatStatus(String keterangan) {
        this.waktu = LocalDateTime.now();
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
