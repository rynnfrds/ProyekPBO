package repository;

import exception.BerkasRusakException;
import exception.TodoException;
import model.Konstanta;
import model.MataKuliah;
import model.PemulihTugas;
import model.Pengguna;
import model.Proyek;
import model.RiwayatStatus;
import model.RuangKerja;
import model.StatusTugas;
import model.Subtask;
import model.Tugas;
import model.TugasBerulang;
import model.TugasBiasa;
import model.TugasKelompok;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mengubah objek domain menjadi baris teks dan sebaliknya. Satu baris satu data,
 * kolom dipisah '|'. Urusan teks sengaja dikumpulkan di sini supaya model tidak
 * tercampur urusan berkas.
 */
public final class FormatBerkas {

    private static final String PENANDA = "DUELIVRA";
    private static final String VERSI = "1";
    private static final String PEMISAH = "|";
    private static final String BOM = "\uFEFF";

    private static final String BARIS_KONTAK = "KONTAK";
    private static final String BARIS_RUANG = "RUANG";
    private static final String BARIS_TUGAS = "TUGAS";
    private static final String BARIS_SUBTASK = "SUBTASK";
    private static final String BARIS_ANGGOTA = "ANGGOTA";
    private static final String BARIS_RIWAYAT = "RIWAYAT";

    private static final String YA = "1";
    private static final String TIDAK = "0";

    private FormatBerkas() {
        throw new IllegalStateException("Class format tidak untuk diinstansiasi.");
    }

    // ---------------------------------------------------------------- menulis

    public static void tulis(BufferedWriter penulis, List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja)
            throws IOException {
        tulisBaris(penulis, PENANDA, VERSI);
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
            tulisBaris(penulis, BARIS_KONTAK, pengguna.getId(), pengguna.getNama());
        }
        for (RuangKerja ruangKerja : daftarRuangKerja) {
            tulisRuangKerja(penulis, ruangKerja);
            for (Tugas tugas : ruangKerja.getDaftarTugas()) {
                tulisTugas(penulis, tugas);
            }
        }
    }

    private static void tulisRuangKerja(BufferedWriter penulis, RuangKerja ruangKerja) throws IOException {
        // Kode jenis didapat lewat polymorphism; downcast hanya untuk atribut khusus subclass.
        switch (ruangKerja.getKodeJenis()) {
            case Konstanta.KODE_PROYEK:
                Proyek proyek = (Proyek) ruangKerja;
                tulisBaris(penulis, BARIS_RUANG, Konstanta.KODE_PROYEK, proyek.getKode(), proyek.getNama(),
                        proyek.getDeskripsi(), proyek.getTargetSelesai().toString());
                break;
            case Konstanta.KODE_MATA_KULIAH:
                MataKuliah mataKuliah = (MataKuliah) ruangKerja;
                tulisBaris(penulis, BARIS_RUANG, Konstanta.KODE_MATA_KULIAH, mataKuliah.getKode(),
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
        tulisBaris(penulis, BARIS_TUGAS, tugas.getKodeJenis(), tugas.getId(), tugas.getJudul(),
                tugas.getDeadline().toString(), String.valueOf(tugas.getBobot()),
                String.valueOf(tugas.getEstimasiJam()), tugas.getStatus().name(), interval);
        for (Subtask subtask : tugas.getDaftarSubtask()) {
            tulisBaris(penulis, BARIS_SUBTASK, subtask.getJudul(), subtask.getDeadline().toString(),
                    subtask.isSelesai() ? YA : TIDAK);
        }
        if (Konstanta.KODE_TUGAS_KELOMPOK.equals(tugas.getKodeJenis())) {
            TugasKelompok kelompok = (TugasKelompok) tugas;
            for (Pengguna anggota : kelompok.getAnggota()) {
                tulisBaris(penulis, BARIS_ANGGOTA, anggota.getId(),
                        kelompok.isBagianSelesai(anggota.getId()) ? YA : TIDAK);
            }
        }
        for (RiwayatStatus riwayat : tugas.getRiwayat()) {
            tulisBaris(penulis, BARIS_RIWAYAT, riwayat.getWaktu().toString(), riwayat.getKeterangan());
        }
    }

    private static void tulisBaris(BufferedWriter penulis, String... kolom) throws IOException {
        StringBuilder baris = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                baris.append(PEMISAH);
            }
            baris.append(amankan(kolom[i]));
        }
        penulis.write(baris.toString());
        penulis.write('\n');
    }

    /** Mengganti karakter yang bisa merusak struktur baris, sehingga '|' asli tidak pernah ada di dalam kolom. */
    static String amankan(String teks) {
        StringBuilder hasil = new StringBuilder();
        for (char huruf : teks.toCharArray()) {
            switch (huruf) {
                case '\\':
                    hasil.append("\\\\");
                    break;
                case '|':
                    hasil.append("\\p");
                    break;
                case '\n':
                    hasil.append("\\n");
                    break;
                case '\r':
                    hasil.append("\\r");
                    break;
                default:
                    hasil.append(huruf);
            }
        }
        return hasil.toString();
    }

    static String kembalikan(String teks) {
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < teks.length(); i++) {
            char huruf = teks.charAt(i);
            if (huruf != '\\') {
                hasil.append(huruf);
                continue;
            }
            if (i + 1 >= teks.length()) {
                throw new IllegalArgumentException("tanda \\ di akhir kolom");
            }
            i++;
            switch (teks.charAt(i)) {
                case '\\':
                    hasil.append('\\');
                    break;
                case 'p':
                    hasil.append('|');
                    break;
                case 'n':
                    hasil.append('\n');
                    break;
                case 'r':
                    hasil.append('\r');
                    break;
                default:
                    throw new IllegalArgumentException("urutan \\" + teks.charAt(i) + " tidak dikenal");
            }
        }
        return hasil.toString();
    }

    private static String[] pecah(String baris) {
        String[] kolom = baris.split("\\" + PEMISAH, -1);
        for (int i = 0; i < kolom.length; i++) {
            kolom[i] = kembalikan(kolom[i]);
        }
        return kolom;
    }

    // ---------------------------------------------------------------- membaca

    /** Mengisi kedua daftar dari berkas; seluruh isi berkas ditolak bila satu baris saja rusak. */
    public static void baca(BufferedReader pembaca, List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja)
            throws IOException, BerkasRusakException {
        new Perakitan(kontak, daftarRuangKerja).baca(pembaca);
    }

    /** Menyimpan keadaan selama membaca: ruang kerja dan tugas yang sedang dirakit. */
    private static final class Perakitan {

        private final List<Pengguna> kontak;
        private final List<RuangKerja> daftarRuangKerja;
        private final Map<String, Pengguna> kontakPerId = new LinkedHashMap<>();
        private RuangKerja ruangSekarang;
        private Tugas tugasSekarang;
        private StatusTugas statusSekarang;
        private int barisTugasSekarang;
        private final List<LocalDateTime> waktuRiwayat = new ArrayList<>();
        private final List<String> keteranganRiwayat = new ArrayList<>();

        Perakitan(List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja) {
            this.kontak = kontak;
            this.daftarRuangKerja = daftarRuangKerja;
        }

        void baca(BufferedReader pembaca) throws IOException, BerkasRusakException {
            String baris;
            int nomor = 0;
            while ((baris = pembaca.readLine()) != null) {
                nomor++;
                if (nomor == 1) {
                    // Notepad Windows bisa menambahkan BOM saat menyimpan ulang; pembaca UTF-8 Java tidak membuangnya.
                    if (baris.startsWith(BOM)) {
                        baris = baris.substring(BOM.length());
                    }
                    periksaPenanda(baris);
                    continue;
                }
                if (baris.isEmpty()) {
                    continue;
                }
                try {
                    prosesBaris(pecah(baris), nomor);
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
            String[] kolom = baris.split("\\" + PEMISAH, -1);
            if (kolom.length != 2 || !PENANDA.equals(kolom[0]) || !VERSI.equals(kolom[1])) {
                throw new BerkasRusakException("Baris 1: berkas ini bukan berkas simpanan Duelivra versi " + VERSI + ".");
            }
        }

        private void prosesBaris(String[] kolom, int nomor) throws TodoException {
            switch (kolom[0]) {
                case BARIS_KONTAK:
                    periksaJumlah(kolom, 3);
                    Pengguna pengguna = new Pengguna(kolom[1], kolom[2]);
                    if (kontakPerId.containsKey(pengguna.getId())) {
                        throw new BerkasRusakException("Baris " + nomor + ": kontak " + pengguna.getId() + " ganda.");
                    }
                    kontakPerId.put(pengguna.getId(), pengguna);
                    kontak.add(pengguna);
                    break;
                case BARIS_RUANG:
                    selesaikanTugas();
                    ruangSekarang = buatRuangKerja(kolom, nomor);
                    daftarRuangKerja.add(ruangSekarang);
                    break;
                case BARIS_TUGAS:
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
                case BARIS_SUBTASK:
                    periksaJumlah(kolom, 4);
                    butuhTugas(nomor).tambahSubtask(kolom[1], LocalDate.parse(kolom[2]));
                    if (bacaYaTidak(kolom[3], nomor)) {
                        tugasSekarang.ubahStatusSubtask(tugasSekarang.getDaftarSubtask().size() - 1, true);
                    }
                    break;
                case BARIS_ANGGOTA:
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
                case BARIS_RIWAYAT:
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
                    throw new BerkasRusakException("Baris " + nomor + ": jenis ruang kerja \"" + kolom[1] + "\" tidak dikenal.");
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
         * Status dipulihkan dengan menjalankan ulang perilaku publik, sehingga aturan bisnis
         * ikut memeriksa isi berkas. Riwayat dipulihkan terakhir karena langkah ini menambah riwayat baru.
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
            if (YA.equals(nilai)) {
                return true;
            }
            if (TIDAK.equals(nilai)) {
                return false;
            }
            throw new BerkasRusakException("Baris " + nomor + ": nilai \"" + nilai + "\" harus 1 atau 0.");
        }

        /** Unchecked supaya dibungkus baca() bersama nomor barisnya. */
        private static void periksaJumlah(String[] kolom, int jumlah) {
            if (kolom.length != jumlah) {
                throw new IllegalArgumentException("baris " + kolom[0] + " harus punya " + jumlah
                        + " kolom, ditemukan " + kolom.length + ".");
            }
        }

        /** Pesan parse bawaan Java berbahasa Inggris dan teknis, jadi diganti dengan pesan yang bisa dibaca pengguna. */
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
}
