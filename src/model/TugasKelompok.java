package model;

import exception.InputTidakValidException;
import exception.TugasBelumLengkapException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** tugas bersama yang baru bisa selesai setelah semua bagian anggota beres. */
public final class TugasKelompok extends Tugas {

    /** pengalinya sama dengan tugas biasa (BR-10). */
    private static final double PENGALI_BOBOT = 10.0;
    /** prioritasnya lebih tinggi karena anggota lain bergantung pada tugas ini (BR-10). */
    private static final double PENGALI_KELOMPOK = 1.5;

    private final List<Pengguna> anggota = new ArrayList<>();
    private final Set<String> anggotaSelesai = new LinkedHashSet<>();

    public TugasKelompok(String id, String judul, LocalDate deadline, int bobot, double estimasiJam) {
        super(id, judul, deadline, bobot, estimasiJam);
    }

    @Override
    public Tugas salinDetail() {
        TugasKelompok salinan = new TugasKelompok(getId(), getJudul(), getDeadline(), getBobot(), getEstimasiJam());
        salinan.anggota.addAll(anggota);
        salinan.anggotaSelesai.addAll(anggotaSelesai);
        return salinan;
    }

    @Override
    protected void ubahKhusus(Tugas rancangan) {
        TugasKelompok perubahan = (TugasKelompok) rancangan;
        if (new LinkedHashSet<>(anggota).equals(new LinkedHashSet<>(perubahan.anggota))) {
            return;
        }
        if (perubahan.anggota.size() < Konstanta.MIN_ANGGOTA_KELOMPOK) {
            throw new InputTidakValidException(
                    "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota.");
        }
        tolakJikaSelesai("anggota");
        Set<String> selesaiBaru = new LinkedHashSet<>();
        for (Pengguna pengguna : perubahan.anggota) {
            String idAnggota = pengguna.getId();
            boolean selesai = anggota.contains(pengguna)
                    ? anggotaSelesai.contains(idAnggota) : perubahan.anggotaSelesai.contains(idAnggota);
            if (selesai) {
                selesaiBaru.add(idAnggota);
            }
        }
        anggota.clear();
        anggota.addAll(perubahan.anggota);
        anggotaSelesai.clear();
        anggotaSelesai.addAll(selesaiBaru);
        catatRiwayat("Daftar anggota diperbarui");
    }

    public void tambahAnggota(Pengguna pengguna) {
        tolakJikaSelesai("anggota");
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota yang ditambahkan tidak boleh kosong.");
        }
        if (!anggota.contains(pengguna)) {
            anggota.add(pengguna);
            catatRiwayat("Anggota " + pengguna.getNama() + " ditambahkan ke tugas kelompok");
        }
    }

    public void hapusAnggota(String idPengguna) {
        tolakJikaSelesai("anggota");
        Pengguna pengguna = cariAnggota(idPengguna);
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ada di tugas ini.");
        }
        if (anggota.size() <= Konstanta.MIN_ANGGOTA_KELOMPOK) {
            throw new InputTidakValidException(
                    "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota.");
        }
        anggota.remove(pengguna);
        anggotaSelesai.remove(pengguna.getId());
        catatRiwayat("Anggota " + pengguna.getNama() + " dikeluarkan dari tugas kelompok");
    }

    public void tandaiBagianSelesai(String idPengguna) {
        tolakJikaSelesai("bagian anggota");
        Pengguna pengguna = cariAnggota(idPengguna);
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ada di tugas ini.");
        }
        if (anggotaSelesai.add(pengguna.getId())) {
            catatRiwayat("Bagian " + pengguna.getNama() + " ditandai selesai");
        }
    }

    public void batalkanBagianSelesai(String idPengguna) {
        tolakJikaSelesai("bagian anggota");
        Pengguna pengguna = cariAnggota(idPengguna);
        if (pengguna == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ada di tugas ini.");
        }
        if (anggotaSelesai.remove(pengguna.getId())) {
            catatRiwayat("Bagian " + pengguna.getNama() + " dibatalkan selesainya");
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
        // pakai cariAnggota supaya ID dengan huruf kecil atau spasi tetap cocok.
        Pengguna pengguna = cariAnggota(idPengguna);
        return pengguna != null && anggotaSelesai.contains(pengguna.getId());
    }

    public int hitungBagianSelesai() {
        return anggotaSelesai.size();
    }

    @Override
    public String getKodeJenis() {
        return Konstanta.KODE_TUGAS_KELOMPOK;
    }
}
