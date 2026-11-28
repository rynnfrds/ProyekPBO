package model;

import java.time.LocalDate;

/** Tugas sekali selesai. */
public final class TugasBiasa extends Tugas {

    public TugasBiasa(String id, String judul, LocalDate deadline, int bobot, double estimasiJam) {
        super(id, judul, deadline, bobot, estimasiJam);
    }

    @Override
    public double hitungPrioritas() {
        return getBobot() * 10.0 / getSisaHariEfektif();
    }

    @Override
    public String getJenis() {
        return "Biasa";
    }
}
