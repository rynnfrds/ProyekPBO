package model;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * nilai validasi dan format dikumpulkan di sini supaya mudah diubah tanpa
 * mencari ke banyak class.
 */
public final class Konstanta {

    /** hari dianggap padat kalau jumlah deadline tugas yang belum selesai melebihi angka ini. */
    public static final int BATAS_DEADLINE_PER_HARI = 3;

    public static final int BOBOT_MIN = 1;
    public static final int BOBOT_MAKS = 5;

    public static final int SKS_MIN = 1;
    public static final int SKS_MAKS = 6;

    public static final int INTERVAL_MIN = 1;

    public static final int MIN_ANGGOTA_KELOMPOK = 2;

    /** subtask bawaan "persiapan" jatuh tempo sejumlah hari ini sebelum deadline tugas. */
    public static final int JARAK_SUBTASK_PERSIAPAN = 1;

    // isian awal di form cuma saran yang bisa diubah pengguna, bukan aturan bisnis.
    public static final int ISIAN_AWAL_BOBOT = 3;
    public static final int ISIAN_AWAL_ESTIMASI_JAM = 2;
    public static final int ISIAN_AWAL_INTERVAL_HARI = 7;
    public static final int ISIAN_AWAL_DEADLINE_HARI = 7;
    public static final int ISIAN_AWAL_TARGET_PROYEK_HARI = 30;

    // kode jenis untuk berkas simpanan disimpan sebagai konstanta agar bisa dipakai pada case switch.
    public static final String KODE_TUGAS_BIASA = "BIASA";
    public static final String KODE_TUGAS_BERULANG = "BERULANG";
    public static final String KODE_TUGAS_KELOMPOK = "KELOMPOK";
    public static final String KODE_PROYEK = "PROYEK";
    public static final String KODE_MATA_KULIAH = "MATKUL";

    /** pola tanggal untuk pengguna. uuuu dipakai supaya tanggal yang salah ditolak. */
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
