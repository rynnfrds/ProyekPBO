package model;

import exception.InputTidakValidException;

import java.time.LocalDate;

/** tugas rutin yang dibuat lagi dengan deadline baru setiap kali selesai. */
public final class TugasBerulang extends Tugas {

    /** setengah dari tugas biasa karena tugas rutin sudah terjadwal dan akan muncul lagi (BR-10). */
    private static final double PENGALI_BOBOT = 5.0;

    private int intervalHari;

    public TugasBerulang(String id, String judul, LocalDate deadline, int bobot, double estimasiJam,
                         int intervalHari) {
        super(id, judul, deadline, bobot, estimasiJam);
        if (intervalHari < Konstanta.INTERVAL_MIN) {
            throw new InputTidakValidException(
                    "Interval tugas berulang minimal " + Konstanta.INTERVAL_MIN + " hari.");
        }
        this.intervalHari = intervalHari;
    }

    @Override
    public double hitungPrioritas() {
        return getBobot() * PENGALI_BOBOT / getSisaHariEfektif();
    }

    @Override
    public String getJenis() {
        return "Berulang (" + intervalHari + " hari)";
    }

    /** periode berikutnya memakai deadline lama ditambah interval, sesuai BR-09. */
    public TugasBerulang buatPeriodeBerikutnya(String idBaru) {
        return new TugasBerulang(idBaru, getJudul(), getDeadline().plusDays(intervalHari),
                getBobot(), getEstimasiJam(), intervalHari);
    }

    @Override
    public Tugas salinDetail() {
        return new TugasBerulang(getId(), getJudul(), getDeadline(), getBobot(), getEstimasiJam(), intervalHari);
    }

    @Override
    protected void ubahKhusus(Tugas rancangan) {
        this.intervalHari = ((TugasBerulang) rancangan).intervalHari;
    }

    public int getIntervalHari() {
        return intervalHari;
    }

    @Override
    public String getKodeJenis() {
        return Konstanta.KODE_TUGAS_BERULANG;
    }
}
