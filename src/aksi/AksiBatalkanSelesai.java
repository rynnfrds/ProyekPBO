package aksi;

import exception.TodoException;
import model.Tugas;

/** mengembalikan tugas yang selesai menjadi belum dikerjakan; saat dibatalkan, tugas ditandai selesai lagi. */
public final class AksiBatalkanSelesai implements Aksi {

    private final Tugas tugas;

    public AksiBatalkanSelesai(Tugas tugas) {
        this.tugas = tugas;
    }

    @Override
    public void jalankan() throws TodoException {
        tugas.batalkanSelesai();
    }

    /** memanggil tandaiSelesai() supaya aturan subtask dan anggota tetap dicek saat undo. */
    @Override
    public void batalkan() throws TodoException {
        tugas.tandaiSelesai();
    }

    @Override
    public String getDeskripsi() {
        return "Batalkan selesai \"" + tugas.getJudul() + "\"";
    }
}
