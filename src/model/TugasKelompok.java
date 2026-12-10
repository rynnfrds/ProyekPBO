package model;

import exception.InputTidakValidException;
import exception.TugasBelumLengkapException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Tugas bersama yang baru boleh selesai kalau semua bagian anggota sudah beres. */
public final class TugasKelompok extends Tugas {

    /** Sama dengan tugas biasa (BR-10). */
    private static final double PENGALI_BOBOT = 10.0;
    /** Didahulukan karena anggota lain ikut bergantung pada tugas ini (BR-10). */
    private static final double PENGALI_KELOMPOK = 1.5;

    private final List<Pengguna> anggota = new ArrayList<>();
    private final Set<String> anggotaSelesai = new LinkedHashSet<>();

    public TugasKelompok(String id, String judul, LocalDate deadline, int bobot, double estimasiJam) {
        super(id, judul, deadline, bobot, estimasiJam);
    }

    public void tambahAnggota(Pengguna pengguna) {
        tolakJikaSelesai("anggota");
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota yang ditambahkan tidak boleh kosong.");
        }
        if (!anggota.contains(pengguna)) {
            anggota.add(pengguna);
            riwayatAnggota("Anggota " + pengguna.getNama() + " ditambahkan ke tugas kelompok");
        }
    }

    public void tandaiBagianSelesai(String idPengguna) {
        tolakJikaSelesai("bagian anggota");
        Pengguna pengguna = cariAnggota(idPengguna);
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ada di tugas ini.");
        }
        if (anggotaSelesai.add(pengguna.getId())) {
            riwayatAnggota("Bagian " + pengguna.getNama() + " ditandai selesai");
        }
    }

    public void batalkanBagianSelesai(String idPengguna) {
        tolakJikaSelesai("bagian anggota");
        Pengguna pengguna = cariAnggota(idPengguna);
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ada di tugas ini.");
        }
        if (anggotaSelesai.remove(pengguna.getId())) {
            riwayatAnggota("Bagian " + pengguna.getNama() + " dibatalkan selesainya");
        }
    }

    @Override
    public void tandaiSelesai() throws TugasBelumLengkapException {
        tolakJikaSudahSelesai();
        validasiSubtaskSelesai();
        validasiAnggotaLengkap();
        simpanStatusSelesai();
    }

    private void validasiAnggotaLengkap() throws TugasBelumLengkapException {
        if (anggota.size() < Konstanta.MIN_ANGGOTA_KELOMPOK) {
            throw new TugasBelumLengkapException(
                    "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota.");
        }
        for (Pengguna pengguna : anggota) {
            if (!anggotaSelesai.contains(pengguna.getId())) {
                throw new TugasBelumLengkapException(
                        "Bagian " + pengguna.getNama() + " belum selesai, tugas kelompok belum bisa ditutup.");
            }
        }
    }

    @Override
    public double hitungPrioritas() {
        return getBobot() * PENGALI_BOBOT / getSisaHariEfektif() * PENGALI_KELOMPOK;
    }

    @Override
    public String getJenis() {
        return "Kelompok (" + anggota.size() + " anggota)";
    }

    public Pengguna cariAnggota(String idPengguna) {
        if (idPengguna == null) {
            return null;
        }
        for (Pengguna pengguna : anggota) {
            if (pengguna.getId().equalsIgnoreCase(idPengguna.trim())) {
                return pengguna;
            }
        }
        return null;
    }

    public List<Pengguna> getAnggota() {
        return Collections.unmodifiableList(new ArrayList<>(anggota));
    }

    public boolean isBagianSelesai(String idPengguna) {
        // Lewat cariAnggota supaya ID dengan huruf kecil atau spasi tetap cocok.
        Pengguna pengguna = cariAnggota(idPengguna);
        return pengguna != null && anggotaSelesai.contains(pengguna.getId());
    }

    public int hitungBagianSelesai() {
        return anggotaSelesai.size();
    }

    private void riwayatAnggota(String keterangan) {
        catatRiwayat(keterangan);
    }

    @Override
    public String getKodeJenis() {
        return Konstanta.KODE_TUGAS_KELOMPOK;
    }
}
