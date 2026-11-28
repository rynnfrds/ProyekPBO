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

    private final List<Pengguna> anggota = new ArrayList<>();
    private final Set<String> anggotaSelesai = new LinkedHashSet<>();

    public TugasKelompok(String id, String judul, LocalDate deadline, int bobot, double estimasiJam) {
        super(id, judul, deadline, bobot, estimasiJam);
    }

    public void tambahAnggota(Pengguna pengguna) {
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota yang ditambahkan tidak boleh kosong.");
        }
        if (!anggota.contains(pengguna)) {
            anggota.add(pengguna);
            riwayatAnggota("Anggota " + pengguna.getNama() + " ditambahkan ke tugas kelompok");
        }
    }

    public void tandaiBagianSelesai(String idPengguna) {
        Pengguna pengguna = cariAnggota(idPengguna);
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ada di tugas ini.");
        }
        if (anggotaSelesai.add(pengguna.getId())) {
            riwayatAnggota("Bagian " + pengguna.getNama() + " ditandai selesai");
        }
    }

    public void batalkanBagianSelesai(String idPengguna) {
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
        return getBobot() * 10.0 / getSisaHariEfektif() * 1.5;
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
        return anggotaSelesai.contains(idPengguna);
    }

    public int hitungBagianSelesai() {
        return anggotaSelesai.size();
    }

    private void riwayatAnggota(String keterangan) {
        catatRiwayat(keterangan);
    }

}
