package model;

import exception.InputTidakValidException;

import java.time.LocalDate;

/** Ruang kerja untuk kegiatan bebas seperti kepanitiaan atau proyek pribadi. */
public final class Proyek extends RuangKerja {

    private final String deskripsi;
    private final LocalDate targetSelesai;

    public Proyek(String kode, String nama, String deskripsi, LocalDate targetSelesai) {
        super(kode, nama);
        if (targetSelesai == null) {
            throw new InputTidakValidException("Target selesai proyek wajib diisi.");
        }
        this.deskripsi = deskripsi == null ? "" : deskripsi.trim();
        this.targetSelesai = targetSelesai;
    }

    @Override
    public int getBatasTugasAktif() {
        return Konstanta.BATAS_TUGAS_PROYEK;
    }

    @Override
    public String tampilkanInfo() {
        return "Proyek " + getNama()
                + " | target " + Konstanta.FORMAT_TANGGAL.format(targetSelesai)
                + (deskripsi.isEmpty() ? "" : " | " + deskripsi);
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public LocalDate getTargetSelesai() {
        return targetSelesai;
    }

    @Override
    public String getKodeJenis() {
        return Konstanta.KODE_PROYEK;
    }
}
