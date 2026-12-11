package repository;

import model.Konstanta;
import model.MataKuliah;
import model.Pengguna;
import model.Proyek;
import model.RiwayatStatus;
import model.RuangKerja;
import model.Subtask;
import model.Tugas;
import model.TugasBerulang;
import model.TugasKelompok;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Menulis daftar kontak, ruang kerja, tugas, subtask, dan riwayat ke berkas teks Duelivra. */
final class PenulisBerkas {

    private PenulisBerkas() {
        throw new IllegalStateException("Class penulis tidak untuk diinstansiasi.");
    }

    static void tulis(BufferedWriter penulis, List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja)
            throws IOException {
        tulisBaris(penulis, FormatBerkas.PENANDA, FormatBerkas.VERSI);
        // Anggota tugas kelompok ikut ditulis sebagai kontak supaya selalu bisa dicari saat dimuat.
        Set<Pengguna> semuaKontak = new LinkedHashSet<>(kontak);
        for (RuangKerja ruangKerja : daftarRuangKerja) {
            for (Tugas tugas : ruangKerja.getDaftarTugas()) {
                if (Konstanta.KODE_TUGAS_KELOMPOK.equals(tugas.getKodeJenis())) {
                    semuaKontak.addAll(((TugasKelompok) tugas).getAnggota());
                }
            }
        }
        for (Pengguna pengguna : semuaKontak) {
            tulisBaris(penulis, FormatBerkas.BARIS_KONTAK, pengguna.getId(), pengguna.getNama());
        }
        for (RuangKerja ruangKerja : daftarRuangKerja) {
            tulisRuangKerja(penulis, ruangKerja);
            for (Tugas tugas : ruangKerja.getDaftarTugas()) {
                tulisTugas(penulis, tugas);
            }
        }
    }

    private static void tulisRuangKerja(BufferedWriter penulis, RuangKerja ruangKerja) throws IOException {
        switch (ruangKerja.getKodeJenis()) {
            case Konstanta.KODE_PROYEK:
                Proyek proyek = (Proyek) ruangKerja;
                tulisBaris(penulis, FormatBerkas.BARIS_RUANG, Konstanta.KODE_PROYEK, proyek.getKode(),
                        proyek.getNama(), proyek.getDeskripsi(), proyek.getTargetSelesai().toString());
                break;
            case Konstanta.KODE_MATA_KULIAH:
                MataKuliah mataKuliah = (MataKuliah) ruangKerja;
                tulisBaris(penulis, FormatBerkas.BARIS_RUANG, Konstanta.KODE_MATA_KULIAH, mataKuliah.getKode(),
                        mataKuliah.getNama(), String.valueOf(mataKuliah.getSks()), mataKuliah.getDosen());
                break;
            default:
                throw new IllegalStateException("Jenis ruang kerja " + ruangKerja.getKodeJenis() + " belum didukung.");
        }
    }

    private static void tulisTugas(BufferedWriter penulis, Tugas tugas) throws IOException {
        String interval = "";
        if (Konstanta.KODE_TUGAS_BERULANG.equals(tugas.getKodeJenis())) {
            interval = String.valueOf(((TugasBerulang) tugas).getIntervalHari());
        }
        tulisBaris(penulis, FormatBerkas.BARIS_TUGAS, tugas.getKodeJenis(), tugas.getId(), tugas.getJudul(),
                tugas.getDeadline().toString(), String.valueOf(tugas.getBobot()),
                String.valueOf(tugas.getEstimasiJam()), tugas.getStatus().name(), interval);
        for (Subtask subtask : tugas.getDaftarSubtask()) {
            tulisBaris(penulis, FormatBerkas.BARIS_SUBTASK, subtask.getJudul(), subtask.getDeadline().toString(),
                    subtask.isSelesai() ? FormatBerkas.YA : FormatBerkas.TIDAK);
        }
        if (Konstanta.KODE_TUGAS_KELOMPOK.equals(tugas.getKodeJenis())) {
            TugasKelompok kelompok = (TugasKelompok) tugas;
            for (Pengguna anggota : kelompok.getAnggota()) {
                tulisBaris(penulis, FormatBerkas.BARIS_ANGGOTA, anggota.getId(),
                        kelompok.isBagianSelesai(anggota.getId()) ? FormatBerkas.YA : FormatBerkas.TIDAK);
            }
        }
        for (RiwayatStatus riwayat : tugas.getRiwayat()) {
            tulisBaris(penulis, FormatBerkas.BARIS_RIWAYAT, riwayat.getWaktu().toString(), riwayat.getKeterangan());
        }
    }

    private static void tulisBaris(BufferedWriter penulis, String... kolom) throws IOException {
        StringBuilder baris = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                baris.append(FormatBerkas.PEMISAH);
            }
            baris.append(FormatBerkas.amankan(kolom[i]));
        }
        penulis.write(baris.toString());
        penulis.write('\n');
    }
}
