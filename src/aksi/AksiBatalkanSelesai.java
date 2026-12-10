package aksi;

import exception.BatasTugasTerlampauiException;
import exception.TodoException;
import model.RuangKerja;
import model.Tugas;

/** Mengembalikan tugas selesai menjadi belum dikerjakan; pembatalannya menandai tugas selesai lagi. */
public final class AksiBatalkanSelesai implements Aksi {

    private final RuangKerja ruangKerja;
    private final Tugas tugas;

    public AksiBatalkanSelesai(RuangKerja ruangKerja, Tugas tugas) {
        this.ruangKerja = ruangKerja;
        this.tugas = tugas;
    }

    @Override
    public void jalankan() throws TodoException {
        if (tugas.isSelesai() && ruangKerja.hitungTugasAktif() >= ruangKerja.getBatasTugasAktif()) {
            throw new BatasTugasTerlampauiException(
                    "Ruang kerja " + ruangKerja.getNama() + " sudah menampung "
                            + ruangKerja.hitungTugasAktif()
                            + " tugas aktif. Selesaikan atau hapus salah satu tugas dulu (batas "
                            + ruangKerja.getBatasTugasAktif() + ").");
        }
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
