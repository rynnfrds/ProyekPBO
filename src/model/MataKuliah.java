package model;

import exception.InputTidakValidException;

/** Ruang kerja untuk satu mata kuliah, dengan batas tugas aktif tergantung SKS. */
public final class MataKuliah extends RuangKerja {

    private final int sks;
    private final String dosen;

    public MataKuliah(String kode, String nama, int sks, String dosen) {
        super(kode, nama);
        if (sks < Konstanta.SKS_MIN || sks > Konstanta.SKS_MAKS) {
            throw new InputTidakValidException(
                    "SKS harus angka " + Konstanta.SKS_MIN + " sampai " + Konstanta.SKS_MAKS + ".");
        }
        if (dosen == null || dosen.isBlank()) {
            throw new InputTidakValidException("Nama dosen wajib diisi.");
        }
        this.sks = sks;
        this.dosen = dosen.trim();
    }

    @Override
    public int getBatasTugasAktif() {
        return sks * Konstanta.TUGAS_PER_SKS;
    }

    @Override
    public String tampilkanInfo() {
        return "Mata kuliah " + getNama() + " | " + sks + " SKS | " + dosen;
    }

    public int getSks() {
        return sks;
    }

    public String getDosen() {
        return dosen;
    }

    @Override
    public String getKodeJenis() {
        return Konstanta.KODE_MATA_KULIAH;
    }
}
