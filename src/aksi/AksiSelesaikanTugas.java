package aksi;

import exception.BatasTugasTerlampauiException;
import exception.InputTidakValidException;
import exception.TodoException;
import model.RuangKerja;
import model.StatusTugas;
import model.Tugas;
import model.TugasBerulang;

/**
 * Menyelesaikan tugas. Kalau tugasnya berulang, periode berikutnya langsung
 * dibuat dan ikut dibatalkan saat undo.
 */
public final class AksiSelesaikanTugas implements Aksi {

    private final RuangKerja ruangKerja;
    private final Tugas tugas;
    private final String idPeriodeBaru;
    private Tugas tugasPeriodeBaru;
    private StatusTugas statusSebelumnya;

    public AksiSelesaikanTugas(RuangKerja ruangKerja, Tugas tugas, String idPeriodeBaru) {
        this.ruangKerja = ruangKerja;
        this.tugas = tugas;
        this.idPeriodeBaru = idPeriodeBaru;
    }

    @Override
    public void jalankan() throws TodoException {
        TugasBerulang periodeBaru = null;
        if (tugas instanceof TugasBerulang) {
            periodeBaru = ((TugasBerulang) tugas).buatPeriodeBerikutnya(idPeriodeBaru);
            if (ruangKerja.cariTugas(periodeBaru.getId()) != null) {
                throw new InputTidakValidException(
                        "ID tugas " + periodeBaru.getId() + " sudah dipakai di ruang kerja ini.");
            }
            if (ruangKerja.hitungTugasAktif() > ruangKerja.getBatasTugasAktif()) {
                throw new BatasTugasTerlampauiException(
                        "Ruang kerja " + ruangKerja.getNama() + " sudah melebihi batas tugas aktif.");
            }
        }
        statusSebelumnya = tugas.getStatus();
        tugas.tandaiSelesai();
        if (periodeBaru != null) {
            ruangKerja.tambahTugas(periodeBaru);
            tugasPeriodeBaru = periodeBaru;
        }
    }

    @Override
    public void batalkan() throws TodoException {
        int aktifNanti = ruangKerja.hitungTugasAktif();
        if (tugasPeriodeBaru != null && !tugasPeriodeBaru.isSelesai()) {
            aktifNanti--;
        }
        if (aktifNanti >= ruangKerja.getBatasTugasAktif()) {
            throw new BatasTugasTerlampauiException(
                    "Ruang kerja " + ruangKerja.getNama() + " sudah penuh, undo selesai tidak bisa dilakukan.");
        }
        if (tugasPeriodeBaru != null) {
            ruangKerja.hapusTugas(tugasPeriodeBaru.getId());
            tugasPeriodeBaru = null;
        }
        tugas.batalkanSelesai();
        if (statusSebelumnya == StatusTugas.SEDANG_DIKERJAKAN) {
            tugas.mulaiKerjakan();
        }
    }

    @Override
    public String getDeskripsi() {
        return "Selesaikan tugas \"" + tugas.getJudul() + "\"";
    }
}
