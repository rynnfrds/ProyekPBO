package aksi;

import exception.RuangKerjaTidakDitemukanException;
import exception.TodoException;
import model.RuangKerja;
import model.Tugas;
import repository.RuangKerjaRepository;

/**
 * Mengubah detail tugas di dalam objek yang sama supaya ID, subtask, dan riwayat
 * tetap terjaga; pembatalan mengembalikan detail sebelum diubah.
 */
public final class AksiUbahTugas implements Aksi {

    private final RuangKerjaRepository repo;
    private final String kodeRuangKerja;
    private final String idTugas;
    private final String deskripsi;
    private Tugas sebelum;
    private Tugas sesudah;

    public AksiUbahTugas(RuangKerjaRepository repo, String kodeRuangKerja, Tugas rancangan, String judulLama) {
        this.repo = repo;
        this.kodeRuangKerja = kodeRuangKerja;
        this.idTugas = rancangan.getId();
        this.deskripsi = "Ubah tugas \"" + judulLama + "\"";
        this.sesudah = rancangan.salinDetail();
    }

    @Override
    public void jalankan() throws TodoException {
        Tugas item = ambilTugas();
        Tugas salinan = item.salinDetail();
        item.ubahDetail(sesudah);
        sebelum = salinan;
    }

    @Override
    public void batalkan() throws TodoException {
        Tugas item = ambilTugas();
        Tugas salinan = item.salinDetail();
        item.ubahDetail(sebelum);
        sesudah = salinan;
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
        return deskripsi;
    }
}
