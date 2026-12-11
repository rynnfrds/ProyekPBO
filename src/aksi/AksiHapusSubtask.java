package aksi;

import exception.RuangKerjaTidakDitemukanException;
import exception.TodoException;
import model.RuangKerja;
import model.Subtask;
import model.Tugas;
import repository.RuangKerjaRepository;

/** Menghapus subtask pada posisi tertentu dan menyimpannya supaya dapat dipulihkan saat undo. */
public final class AksiHapusSubtask implements Aksi {

    private final RuangKerjaRepository repo;
    private final String kodeRuangKerja;
    private final String idTugas;
    private final int nomor;
    private final String judulLama;
    private Subtask terhapus;

    public AksiHapusSubtask(RuangKerjaRepository repo, String kodeRuangKerja, String idTugas,
                            int nomor, String judulLama) {
        this.repo = repo;
        this.kodeRuangKerja = kodeRuangKerja;
        this.idTugas = idTugas;
        this.nomor = nomor;
        this.judulLama = judulLama;
    }

    @Override
    public void jalankan() throws TodoException {
        terhapus = ambilTugas().hapusSubtask(nomor);
    }

    @Override
    public void batalkan() throws TodoException {
        ambilTugas().pulihkanSubtask(nomor, terhapus);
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
        return "Hapus subtask \"" + judulLama + "\"";
    }
}
