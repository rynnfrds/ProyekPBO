package aksi;

import exception.TodoException;
import model.RuangKerja;
import model.Tugas;

/** menambah tugas ke ruang kerja; saat dibatalkan, tugas yang sama dihapus. */
public final class AksiTambahTugas implements Aksi {

    private final RuangKerja ruangKerja;
    private final Tugas tugas;

    public AksiTambahTugas(RuangKerja ruangKerja, Tugas tugas) {
        this.ruangKerja = ruangKerja;
        this.tugas = tugas;
    }

    @Override
    public void jalankan() throws TodoException {
        ruangKerja.tambahTugas(tugas);
    }

    @Override
    public void batalkan() {
        ruangKerja.hapusTugas(tugas.getId());
    }

    @Override
    public String getDeskripsi() {
        return "Tambah tugas \"" + tugas.getJudul() + "\"";
    }
}
