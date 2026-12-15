package aksi;

import exception.RuangKerjaTidakDitemukanException;
import exception.TodoException;
import model.RuangKerja;
import model.Subtask;
import model.Tugas;
import repository.RuangKerjaRepository;

import java.time.LocalDate;

/** menambah subtask ke tugas; saat dibatalkan, subtask yang sama dihapus supaya undo dan redo tetap konsisten. */
public final class AksiTambahSubtask implements Aksi {

    private final RuangKerjaRepository repo;
    private final String kodeRuangKerja;
    private final String idTugas;
    private final String judul;
    private final LocalDate deadline;
    private int nomor;
    private Subtask subtask;

    public AksiTambahSubtask(RuangKerjaRepository repo, String kodeRuangKerja, String idTugas,
                             String judul, LocalDate deadline) {
        this.repo = repo;
        this.kodeRuangKerja = kodeRuangKerja;
        this.idTugas = idTugas;
        this.judul = judul;
        this.deadline = deadline;
    }

    @Override
    public void jalankan() throws TodoException {
        Tugas tugas = ambilTugas();
        if (subtask == null) {
            nomor = tugas.getDaftarSubtask().size();
            tugas.tambahSubtask(judul, deadline);
        } else {
            tugas.pulihkanSubtask(nomor, subtask);
        }
    }

    @Override
    public void batalkan() throws TodoException {
        subtask = ambilTugas().hapusSubtask(nomor);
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
        String teksJudul = judul == null ? "" : judul.trim();
        return "Tambah subtask \"" + teksJudul + "\"";
    }
}
