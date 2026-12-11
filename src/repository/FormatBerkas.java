package repository;

import exception.BerkasRusakException;
import model.Pengguna;
import model.RuangKerja;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.List;

/**
 * Kontrak format berkas teks Duelivra: konstanta penanda kolom, pengaman pemisah
 * '|', serta pintu masuk ke {@link PenulisBerkas} dan {@link PembacaBerkas}.
 */
public final class FormatBerkas {

    static final String PENANDA = "DUELIVRA";
    static final String VERSI = "1";
    static final String PEMISAH = "|";
    static final String BOM = "\uFEFF";

    static final String BARIS_KONTAK = "KONTAK";
    static final String BARIS_RUANG = "RUANG";
    static final String BARIS_TUGAS = "TUGAS";
    static final String BARIS_SUBTASK = "SUBTASK";
    static final String BARIS_ANGGOTA = "ANGGOTA";
    static final String BARIS_RIWAYAT = "RIWAYAT";

    static final String YA = "1";
    static final String TIDAK = "0";

    private FormatBerkas() {
        throw new IllegalStateException("Class format tidak untuk diinstansiasi.");
    }

    public static void tulis(BufferedWriter penulis, List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja)
            throws IOException {
        PenulisBerkas.tulis(penulis, kontak, daftarRuangKerja);
    }

    /** Mengisi kedua daftar dari berkas; seluruh isi berkas ditolak bila satu baris saja rusak. */
    public static void baca(BufferedReader pembaca, List<Pengguna> kontak, List<RuangKerja> daftarRuangKerja)
            throws IOException, BerkasRusakException {
        PembacaBerkas.baca(pembaca, kontak, daftarRuangKerja);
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

    static String[] pecah(String baris) {
        String[] kolom = baris.split("\\" + PEMISAH, -1);
        for (int i = 0; i < kolom.length; i++) {
            kolom[i] = kembalikan(kolom[i]);
        }
        return kolom;
    }
}
