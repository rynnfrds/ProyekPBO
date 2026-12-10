package service;

import aksi.AksiBatalkanSelesai;
import aksi.AksiHapusRuangKerja;
import aksi.AksiHapusTugas;
import aksi.AksiSelesaikanTugas;
import aksi.AksiTambahTugas;
import aksi.RiwayatAksi;
import exception.InputTidakValidException;
import exception.RuangKerjaTidakDitemukanException;
import exception.TodoException;
import model.RuangKerja;
import model.StatusTugas;
import model.Tugas;
import model.TugasKelompok;
import repository.RuangKerjaRepository;
import strategi.StrategiPrioritas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Satu-satunya pintu masuk perubahan data dari GUI. Semua perubahan dibungkus
 * menjadi aksi supaya bisa dibatalkan dan diulang.
 */
public final class TugasService {

    private final RuangKerjaRepository repo;
    private final RiwayatAksi riwayat;
    private final AnalisisBeban analisis;

    public TugasService(RuangKerjaRepository repo, RiwayatAksi riwayat, AnalisisBeban analisis) {
        this.repo = repo;
        this.riwayat = riwayat;
        this.analisis = analisis;
    }

    public void buatRuangKerja(RuangKerja ruangKerja) {
        repo.simpan(ruangKerja);
    }

    public void hapusRuangKerja(String kode) throws TodoException {
        riwayat.eksekusi(new AksiHapusRuangKerja(repo, kode));
    }

    public void tambahTugas(String kodeRuangKerja, Tugas tugas) throws TodoException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        riwayat.eksekusi(new AksiTambahTugas(ruangKerja, tugas));
    }

    public void hapusTugas(String kodeRuangKerja, String idTugas) throws TodoException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        riwayat.eksekusi(new AksiHapusTugas(ruangKerja, idTugas));
    }

    public void selesaikanTugas(String kodeRuangKerja, String idTugas) throws TodoException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        Tugas tugas = ruangKerja.cariTugas(idTugas);
        if (tugas == null) {
            throw new RuangKerjaTidakDitemukanException(
                    "Tugas dengan ID " + idTugas + " tidak ada di ruang kerja " + ruangKerja.getNama() + ".");
        }
        riwayat.eksekusi(new AksiSelesaikanTugas(ruangKerja, tugas, buatIdTugas()));
    }

    /** Subtask tanpa deadline sendiri, deadline-nya ditentukan oleh Tugas. */
    public void tambahSubtask(String kodeRuangKerja, String idTugas, String judul) throws TodoException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        tugas.tambahSubtask(judul);
    }

    public void tambahSubtask(String kodeRuangKerja, String idTugas, String judul, LocalDate deadline)
            throws TodoException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        tugas.tambahSubtask(judul, deadline);
    }

    public void ubahStatusSubtask(String kodeRuangKerja, String idTugas, int nomor, boolean selesai)
            throws TodoException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        tugas.ubahStatusSubtask(nomor, selesai);
    }

    public void mulaiKerjakan(String kodeRuangKerja, String idTugas) throws TodoException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        tugas.mulaiKerjakan();
    }

    public void batalkanSelesai(String kodeRuangKerja, String idTugas) throws TodoException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        Tugas tugas = ruangKerja.cariTugas(idTugas);
        if (tugas == null) {
            throw new RuangKerjaTidakDitemukanException(
                    "Tugas dengan ID " + idTugas + " tidak ada di ruang kerja " + ruangKerja.getNama() + ".");
        }
        riwayat.eksekusi(new AksiBatalkanSelesai(ruangKerja, tugas));
    }

    public void tandaiBagianSelesai(String kodeRuangKerja, String idTugas, String idPengguna)
            throws TodoException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        if (!(tugas instanceof TugasKelompok)) {
            throw new InputTidakValidException("Tugas ini bukan tugas kelompok.");
        }
        ((TugasKelompok) tugas).tandaiBagianSelesai(idPengguna);
    }

    public void batalkanBagianSelesai(String kodeRuangKerja, String idTugas, String idPengguna)
            throws TodoException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        if (!(tugas instanceof TugasKelompok)) {
            throw new InputTidakValidException("Tugas ini bukan tugas kelompok.");
        }
        ((TugasKelompok) tugas).batalkanBagianSelesai(idPengguna);
    }

    public Tugas ambilTugas(String kodeRuangKerja, String idTugas) throws RuangKerjaTidakDitemukanException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        Tugas tugas = ruangKerja.cariTugas(idTugas);
        if (tugas == null) {
            throw new RuangKerjaTidakDitemukanException(
                    "Tugas dengan ID " + idTugas + " tidak ada di ruang kerja " + ruangKerja.getNama() + ".");
        }
        return tugas;
    }

    public String undo() throws TodoException {
        return riwayat.undo();
    }

    public String redo() throws TodoException {
        return riwayat.redo();
    }

    public boolean bisaUndo() {
        return riwayat.bisaUndo();
    }

    public boolean bisaRedo() {
        return riwayat.bisaRedo();
    }

    public List<Tugas> daftarTugas(String kodeRuangKerja, StrategiPrioritas strategi)
            throws RuangKerjaTidakDitemukanException {
        RuangKerja ruangKerja = repo.cari(kodeRuangKerja);
        return strategi.urutkan(ruangKerja.getDaftarTugas());
    }

    public List<String> cekBeban() {
        return analisis.buatPeringatan(semuaTugas());
    }

    /** Memakai polymorphism perluDiingatkan() dari interface Pengingat. */
    public List<String> daftarPengingat() {
        List<String> pengingat = new ArrayList<>();
        for (Tugas tugas : semuaTugas()) {
            if (tugas.perluDiingatkan()) {
                pengingat.add(tugas.pesanPengingat());
            }
        }
        return pengingat;
    }

    public List<Tugas> semuaTugas() {
        List<Tugas> semua = new ArrayList<>();
        for (RuangKerja ruangKerja : repo.semua()) {
            semua.addAll(ruangKerja.getDaftarTugas());
        }
        return semua;
    }

    public List<RuangKerja> semuaRuangKerja() {
        return repo.semua();
    }

    public RuangKerja cariRuangKerja(String kode) throws RuangKerjaTidakDitemukanException {
        return repo.cari(kode);
    }

    public int hitungTugasAktifTotal() {
        int jumlah = 0;
        for (Tugas tugas : semuaTugas()) {
            if (tugas.getStatus() != StatusTugas.SELESAI) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /** ID tugas berurutan, dihitung dari ID terbesar yang sudah dipakai. */
    public String buatIdTugas() {
        int terbesar = 0;
        for (Tugas tugas : semuaTugas()) {
            String id = tugas.getId().toUpperCase(Locale.ROOT);
            if (id.startsWith("TGS-")) {
                try {
                    terbesar = Math.max(terbesar, Integer.parseInt(id.substring(4)));
                } catch (NumberFormatException diabaikan) {
                    terbesar = Math.max(terbesar, 0);
                }
            }
        }
        return String.format("TGS-%03d", terbesar + 1);
    }

    public AnalisisBeban getAnalisis() {
        return analisis;
    }

    public RiwayatAksi getRiwayat() {
        return riwayat;
    }
}
