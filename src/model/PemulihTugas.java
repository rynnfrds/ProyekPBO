package model;

import exception.InputTidakValidException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Satu-satunya pintu dari luar model untuk mengembalikan riwayat tugas yang tersimpan.
 * Class ini tidak tahu soal file; ia ada di package model supaya bisa memakai
 * constructor RiwayatStatus dan Tugas.gantiRiwayat yang package-private.
 */
public final class PemulihTugas {

    private PemulihTugas() {
        throw new IllegalStateException("Class pemulih tidak untuk diinstansiasi.");
    }

    public static void pulihkanRiwayat(Tugas tugas, List<LocalDateTime> daftarWaktu, List<String> daftarKeterangan) {
        if (tugas == null || daftarWaktu == null || daftarKeterangan == null
                || daftarWaktu.size() != daftarKeterangan.size()) {
            throw new InputTidakValidException("Data riwayat tidak lengkap.");
        }
        List<RiwayatStatus> riwayat = new ArrayList<>();
        for (int i = 0; i < daftarWaktu.size(); i++) {
            if (daftarWaktu.get(i) == null || daftarKeterangan.get(i) == null) {
                throw new InputTidakValidException("Data riwayat tidak lengkap.");
            }
            riwayat.add(new RiwayatStatus(daftarWaktu.get(i), daftarKeterangan.get(i)));
        }
        tugas.gantiRiwayat(riwayat);
    }
}
