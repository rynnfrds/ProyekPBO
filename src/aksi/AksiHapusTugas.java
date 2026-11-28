package aksi;

import exception.InputTidakValidException;
import exception.TodoException;
import model.RuangKerja;
import model.Tugas;

/**
 * Menghapus tugas dari ruang kerja. Objek yang dihapus disimpan dulu supaya
 * pembatalan mengembalikan tugas yang sama, bukan salinannya.
 */
public final class AksiHapusTugas implements Aksi {

    private final RuangKerja ruangKerja;
    private final String idTugas;
    private Tugas tugasTerhapus;

    public AksiHapusTugas(RuangKerja ruangKerja, String idTugas) {
        this.ruangKerja = ruangKerja;
        this.idTugas = idTugas;
    }

    @Override
    public void jalankan() throws TodoException {
        Tugas tugas = ruangKerja.hapusTugas(idTugas);
        if (tugas == null) {
            throw new InputTidakValidException("Tugas dengan ID " + idTugas + " tidak ada di ruang kerja ini.");
        }
        tugasTerhapus = tugas;
    }

    @Override
    public void batalkan() throws TodoException {
        if (tugasTerhapus != null) {
            ruangKerja.tambahTugas(tugasTerhapus);
        }
    }

    @Override
    public String getDeskripsi() {
        String judul = tugasTerhapus == null ? idTugas : tugasTerhapus.getJudul();
        return "Hapus tugas \"" + judul + "\"";
    }
}
