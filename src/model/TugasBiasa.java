package model;

import java.time.LocalDate;

/** tugas yang cukup dikerjakan sekali. */
public final class TugasBiasa extends Tugas {

    /** patokan pengali prioritas untuk jenis tugas lain (BR-10). */
    private static final double PENGALI_BOBOT = 10.0;

    public TugasBiasa(String id, String judul, LocalDate deadline, int bobot, double estimasiJam) {
        super(id, judul, deadline, bobot, estimasiJam);
    }

    @Override
    public double hitungPrioritas() {
        return getBobot() * PENGALI_BOBOT / getSisaHariEfektif();
    }

    @Override
    public String getJenis() {
        return "Biasa";
    }

    @Override
    public Tugas salinDetail() {
        return new TugasBiasa(getId(), getJudul(), getDeadline(), getBobot(), getEstimasiJam());
    }

    @Override
    public String getKodeJenis() {
        return Konstanta.KODE_TUGAS_BIASA;
    }
}
