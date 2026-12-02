package model;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Seluruh batas dan format disimpan di satu tempat supaya mudah diubah
 * tanpa menyisir banyak class.
 */
public final class Konstanta {

    /** Hari dianggap padat bila berisi lebih dari nilai ini deadline tugas belum selesai. */
    public static final int BATAS_DEADLINE_PER_HARI = 3;

    /** Batas tugas aktif ruang kerja jenis Proyek. */
    public static final int BATAS_TUGAS_PROYEK = 10;

    /** Batas tugas aktif Mata Kuliah dihitung dari jumlah SKS dikali nilai ini. */
    public static final int TUGAS_PER_SKS = 2;

    public static final int BOBOT_MIN = 1;
    public static final int BOBOT_MAKS = 5;

    public static final int SKS_MIN = 1;
    public static final int SKS_MAKS = 6;

    public static final int INTERVAL_MIN = 1;

    public static final int MIN_ANGGOTA_KELOMPOK = 2;

    /** Subtask bawaan "Persiapan" jatuh tempo sekian hari sebelum deadline tugas. */
    public static final int JARAK_SUBTASK_PERSIAPAN = 1;

    // Isian awal form: hanya saran yang bisa diubah pengguna, bukan aturan bisnis.
    public static final int ISIAN_AWAL_BOBOT = 3;
    public static final int ISIAN_AWAL_ESTIMASI_JAM = 2;
    public static final int ISIAN_AWAL_INTERVAL_HARI = 7;
    public static final int ISIAN_AWAL_DEADLINE_HARI = 7;
    public static final int ISIAN_AWAL_TARGET_PROYEK_HARI = 30;

    // Kode jenis untuk berkas simpanan; berupa konstanta supaya bisa dipakai sebagai label case pada switch.
    public static final String KODE_TUGAS_BIASA = "BIASA";
    public static final String KODE_TUGAS_BERULANG = "BERULANG";
    public static final String KODE_TUGAS_KELOMPOK = "KELOMPOK";
    public static final String KODE_PROYEK = "PROYEK";
    public static final String KODE_MATA_KULIAH = "MATKUL";

    /** Pola tanggal untuk pengguna. uuuu dipakai supaya parsing berlaku ketat. */
    public static final String POLA_TANGGAL = "dd-MM-uuuu";

    public static final String POLA_WAKTU = "dd-MM-uuuu HH:mm";

    public static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern(POLA_TANGGAL).withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern(POLA_WAKTU).withResolverStyle(ResolverStyle.STRICT);

    private Konstanta() {
        throw new IllegalStateException("Class konstanta tidak untuk diinstansiasi.");
    }
}
