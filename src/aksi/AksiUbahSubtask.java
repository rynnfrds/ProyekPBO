package aksi;

import exception.RuangKerjaTidakDitemukanException;
import exception.TodoException;
import model.RuangKerja;
import model.Subtask;
import model.Tugas;
import repository.RuangKerjaRepository;

import java.time.LocalDate;

/** Mengubah judul atau deadline sebuah subtask dengan dukungan undo dan redo. */
public final class AksiUbahSubtask implements Aksi {

    private final RuangKerjaRepository repo;
    private final String kodeRuangKerja;
    private final String idTugas;
    private final int nomor;
    private final String judulBaru;
    private final LocalDate deadlineBaru;
    private final String judulLama;
    private final LocalDate deadlineLama;

    public AksiUbahSubtask(RuangKerjaRepository repo, String kodeRuangKerja, String idTugas, int nomor,
                           Subtask sebelum, String judulBaru, LocalDate deadlineBaru) {
        this.repo = repo;
        this.kodeRuangKerja = kodeRuangKerja;
        this.idTugas = idTugas;
        this.nomor = nomor;
        this.judulBaru = judulBaru;
        this.deadlineBaru = deadlineBaru;
        this.judulLama = sebelum.getJudul();
        this.deadlineLama = sebelum.getDeadline();
    }

    @Override
    public void jalankan() throws TodoException {
        ambilTugas().ubahSubtask(nomor, judulBaru, deadlineBaru);
    }

    @Override
    public void batalkan() throws TodoException {
        ambilTugas().ubahSubtask(nomor, judulLama, deadlineLama);
    }

    private Tugas ambilTugas() throws RuangKerjaTidakDitemukanException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        Tugas tugas = ruangKerja.cariTugas(idTugas);
        if (tugas == null) {
            throw new RuangKerjaTidakDitemukanException(
                    "Tugas dengan ID " + idTugas + " tidak ada di ruang kerja " + ruangKerja.getNama() + ".");
        }
        return tugas;
    }

    @Override
    public String getDeskripsi() {
        return "Ubah subtask \"" + judulLama + "\"";
    }
}
