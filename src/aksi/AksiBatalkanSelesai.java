package aksi;

import exception.TodoException;
import model.Tugas;

/** Mengembalikan tugas selesai menjadi belum dikerjakan; pembatalannya menandai tugas selesai lagi. */
public final class AksiBatalkanSelesai implements Aksi {

    private final Tugas tugas;

    public AksiBatalkanSelesai(Tugas tugas) {
        this.tugas = tugas;
    }

    @Override
    public void jalankan() throws TodoException {
        tugas.batalkanSelesai();
    }

    /** Lewat tandaiSelesai() supaya aturan subtask dan anggota tetap dicek saat undo. */
    @Override
    public void batalkan() throws TodoException {
        tugas.tandaiSelesai();
    }

    @Override
    public String getDeskripsi() {
        return "Batalkan selesai \"" + tugas.getJudul() + "\"";
    }
}
