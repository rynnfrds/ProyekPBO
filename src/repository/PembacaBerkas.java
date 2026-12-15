package repository;

import exception.BerkasRusakException;
import exception.TodoException;
import model.Konstanta;
import model.MataKuliah;
import model.PemulihTugas;
import model.Pengguna;
import model.Proyek;
import model.RuangKerja;
import model.StatusTugas;
import model.Tugas;
import model.TugasBerulang;
import model.TugasBiasa;
import model.TugasKelompok;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** membaca berkas teks duelivra baris demi baris menjadi objek yang sudah dicek. */
final class PembacaBerkas {

    private final List<Pengguna> kontak;
    private final List<RuangKerja> daftarRuangKerja;
    private final Map<String, Pengguna> kontakPerId = new LinkedHashMap<>();
    private RuangKerja ruangSekarang;
    private Tugas tugasSekarang;
    private StatusTugas statusSekarang;
    private int barisTugasSekarang;
    private final List<LocalDateTime> waktuRiwayat = new ArrayList<>();
    private final List<String> keteranganRiwayat = new ArrayList<>();

    private PembacaBerkas(List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja) {
        this.kontak = kontak;
        this.daftarRuangKerja = daftarRuangKerja;
    }

    static void baca(BufferedReader pembaca, List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja)
            throws IOException, BerkasRusakException {
        new PembacaBerkas(kontak, daftarRuangKerja).bacaSemua(pembaca);
    }

    private void bacaSemua(BufferedReader pembaca) throws IOException, BerkasRusakException {
        String baris;
        int nomor = 0;
        while ((baris = pembaca.readLine()) != null) {
            nomor++;
            if (nomor == 1) {
                // notepad windows kadang menambahkan BOM saat berkas disimpan ulang; pembaca UTF-8 di java tidak menghapusnya.
                if (baris.startsWith(FormatBerkas.BOM)) {
                    baris = baris.substring(FormatBerkas.BOM.length());
                }
                periksaPenanda(baris);
                continue;
            }
            if (baris.isEmpty()) {
                continue;
            }
            try {
                prosesBaris(FormatBerkas.pecah(baris), nomor);
            } catch (BerkasRusakException rusak) {
                throw rusak;
            } catch (TodoException | RuntimeException kesalahan) {
                throw rusak(nomor, kesalahan);
            }
        }
        if (nomor == 0) {
            throw new BerkasRusakException("Berkas simpanan kosong.");
        }
        selesaikanTugas();
    }

    private void periksaPenanda(String baris) throws BerkasRusakException {
        String[] kolom = baris.split("\\" + FormatBerkas.PEMISAH, -1);
        if (kolom.length != 2
                || !FormatBerkas.PENANDA.equals(kolom[0])
                || !FormatBerkas.VERSI.equals(kolom[1])) {
            throw new BerkasRusakException("Baris 1: berkas ini bukan berkas simpanan Duelivra versi "
                    + FormatBerkas.VERSI + ".");
        }
    }

    private void prosesBaris(String[] kolom, int nomor) throws TodoException {
        switch (kolom[0]) {
            case FormatBerkas.BARIS_KONTAK:
                periksaJumlah(kolom, 3);
                Pengguna pengguna = new Pengguna(kolom[1], kolom[2]);
                if (kontakPerId.containsKey(pengguna.getId())) {
                    throw new BerkasRusakException("Baris " + nomor + ": kontak " + pengguna.getId() + " ganda.");
                }
                kontakPerId.put(pengguna.getId(), pengguna);
                kontak.add(pengguna);
                break;
            case FormatBerkas.BARIS_RUANG:
                selesaikanTugas();
                ruangSekarang = buatRuangKerja(kolom, nomor);
                daftarRuangKerja.add(ruangSekarang);
                break;
            case FormatBerkas.BARIS_TUGAS:
                selesaikanTugas();
                if (ruangSekarang == null) {
                    throw new BerkasRusakException("Baris " + nomor + ": tugas muncul sebelum ruang kerja.");
                }
                periksaJumlah(kolom, 9);
                tugasSekarang = buatTugas(kolom, nomor);
                statusSekarang = StatusTugas.valueOf(kolom[7]);
                barisTugasSekarang = nomor;
                waktuRiwayat.clear();
                keteranganRiwayat.clear();
                break;
            case FormatBerkas.BARIS_SUBTASK:
                periksaJumlah(kolom, 4);
                butuhTugas(nomor).tambahSubtask(kolom[1], LocalDate.parse(kolom[2]));
                if (bacaYaTidak(kolom[3], nomor)) {
                    tugasSekarang.ubahStatusSubtask(tugasSekarang.getDaftarSubtask().size() - 1, true);
                }
                break;
            case FormatBerkas.BARIS_ANGGOTA:
                periksaJumlah(kolom, 3);
                if (!Konstanta.KODE_TUGAS_KELOMPOK.equals(butuhTugas(nomor).getKodeJenis())) {
                    throw new BerkasRusakException("Baris " + nomor + ": anggota untuk tugas yang bukan kelompok.");
                }
                TugasKelompok kelompok = (TugasKelompok) tugasSekarang;
                Pengguna anggota = kontakPerId.get(kolom[1].trim().toUpperCase());
                if (anggota == null) {
                    throw new BerkasRusakException("Baris " + nomor + ": kontak " + kolom[1] + " tidak ditemukan.");
                }
                kelompok.tambahAnggota(anggota);
                if (bacaYaTidak(kolom[2], nomor)) {
                    kelompok.tandaiBagianSelesai(anggota.getId());
                }
                break;
            case FormatBerkas.BARIS_RIWAYAT:
                periksaJumlah(kolom, 3);
                butuhTugas(nomor);
                waktuRiwayat.add(LocalDateTime.parse(kolom[1]));
                keteranganRiwayat.add(kolom[2]);
                break;
            default:
                throw new BerkasRusakException("Baris " + nomor + ": jenis baris \"" + kolom[0] + "\" tidak dikenal.");
        }
    }

    private RuangKerja buatRuangKerja(String[] kolom, int nomor) throws BerkasRusakException {
        periksaJumlah(kolom, 6);
        for (RuangKerja ruangKerja : daftarRuangKerja) {
            if (ruangKerja.getKode().equalsIgnoreCase(kolom[2].trim())) {
                throw new BerkasRusakException("Baris " + nomor + ": kode ruang kerja " + kolom[2] + " ganda.");
            }
        }
        switch (kolom[1]) {
            case Konstanta.KODE_PROYEK:
                return new Proyek(kolom[2], kolom[3], kolom[4], LocalDate.parse(kolom[5]));
            case Konstanta.KODE_MATA_KULIAH:
                return new MataKuliah(kolom[2], kolom[3], Integer.parseInt(kolom[4]), kolom[5]);
            default:
                throw new BerkasRusakException(
                        "Baris " + nomor + ": jenis ruang kerja \"" + kolom[1] + "\" tidak dikenal.");
        }
    }

    private Tugas buatTugas(String[] kolom, int nomor) throws BerkasRusakException {
        String id = kolom[2];
        String judul = kolom[3];
        LocalDate deadline = LocalDate.parse(kolom[4]);
        int bobot = Integer.parseInt(kolom[5]);
        double estimasi = Double.parseDouble(kolom[6]);
        switch (kolom[1]) {
            case Konstanta.KODE_TUGAS_BIASA:
                return new TugasBiasa(id, judul, deadline, bobot, estimasi);
            case Konstanta.KODE_TUGAS_BERULANG:
                return new TugasBerulang(id, judul, deadline, bobot, estimasi, Integer.parseInt(kolom[8]));
            case Konstanta.KODE_TUGAS_KELOMPOK:
                return new TugasKelompok(id, judul, deadline, bobot, estimasi);
            default:
                throw new BerkasRusakException("Baris " + nomor + ": jenis tugas \"" + kolom[1] + "\" tidak dikenal.");
        }
    }

    /**
     * status dipulihkan dengan menjalankan lagi method publik supaya aturan bisnis
     * ikut mengecek isi berkas. riwayat dipulihkan paling akhir karena langkah ini menambah riwayat baru.
     */
    private void selesaikanTugas() throws BerkasRusakException {
        if (tugasSekarang == null) {
            return;
        }
        try {
            switch (statusSekarang) {
                case SEDANG_DIKERJAKAN:
                    tugasSekarang.mulaiKerjakan();
                    break;
                case SELESAI:
                    tugasSekarang.tandaiSelesai();
                    break;
                default:
                    break;
            }
            if (!waktuRiwayat.isEmpty()) {
                PemulihTugas.pulihkanRiwayat(tugasSekarang, waktuRiwayat, keteranganRiwayat);
            }
            ruangSekarang.tambahTugas(tugasSekarang);
        } catch (TodoException | RuntimeException kesalahan) {
            throw rusak(barisTugasSekarang, kesalahan);
        }
        tugasSekarang = null;
    }

    private Tugas butuhTugas(int nomor) throws BerkasRusakException {
        if (tugasSekarang == null) {
            throw new BerkasRusakException("Baris " + nomor + ": data ini tidak didahului baris tugas.");
        }
        return tugasSekarang;
    }

    private boolean bacaYaTidak(String nilai, int nomor) throws BerkasRusakException {
        if (FormatBerkas.YA.equals(nilai)) {
            return true;
        }
        if (FormatBerkas.TIDAK.equals(nilai)) {
            return false;
        }
        throw new BerkasRusakException("Baris " + nomor + ": nilai \"" + nilai + "\" harus 1 atau 0.");
    }

    /** error dari method ini ditangani oleh bacaSemua() agar pesan bisa menyertakan nomor baris. */
    private static void periksaJumlah(String[] kolom, int jumlah) {
        if (kolom.length != jumlah) {
            throw new IllegalArgumentException("baris " + kolom[0] + " harus punya " + jumlah
                    + " kolom, ditemukan " + kolom.length + ".");
        }
    }

    /** pesan parse bawaan java memakai bahasa inggris dan istilah teknis, jadi diganti dengan pesan yang lebih mudah dibaca. */
    private static BerkasRusakException rusak(int nomor, Exception sebab) {
        String pesan;
        if (sebab instanceof DateTimeParseException) {
            pesan = "format tanggal tidak valid";
        } else if (sebab instanceof NumberFormatException) {
            pesan = "angka tidak valid";
        } else if (sebab.getMessage() == null) {
            pesan = sebab.getClass().getSimpleName();
        } else {
            pesan = sebab.getMessage();
        }
        return new BerkasRusakException("Baris " + nomor + ": " + pesan);
    }
}
