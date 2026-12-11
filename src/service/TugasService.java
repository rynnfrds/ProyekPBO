package service;

import aksi.AksiBatalkanSelesai;
import aksi.AksiHapusRuangKerja;
import aksi.AksiHapusSubtask;
import aksi.AksiHapusTugas;
import aksi.AksiSelesaikanTugas;
import aksi.AksiTambahSubtask;
import aksi.AksiTambahTugas;
import aksi.AksiUbahSubtask;
import aksi.AksiUbahTugas;
import aksi.RiwayatAksi;
import exception.InputTidakValidException;
import exception.RuangKerjaTidakDitemukanException;
import exception.TodoException;
import model.Pengguna;
import model.RuangKerja;
import model.Subtask;
import model.Tugas;
import model.TugasKelompok;
import repository.RuangKerjaRepository;
import strategi.StrategiPrioritas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Satu-satunya pintu masuk perubahan data dari GUI. Perubahan utama seperti
 * tambah, ubah, hapus, dan selesai dibungkus objek {@code Aksi} agar bisa
 * di-undo/redo, sedangkan perubahan ringan seperti mulai atau centang berlaku langsung.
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
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        riwayat.eksekusi(new AksiSelesaikanTugas(ruangKerja, tugas, buatIdTugas()));
    }

    public void ubahTugas(String kodeRuangKerja, Tugas rancangan) throws TodoException {
        if (rancangan == null) {
            throw new InputTidakValidException("Data perubahan tugas tidak boleh kosong.");
        }
        Tugas tugas = ambilTugas(kodeRuangKerja, rancangan.getId());
        riwayat.eksekusi(new AksiUbahTugas(repo, kodeRuangKerja, rancangan, tugas.getJudul()));
    }

    public void ubahSubtask(String kode, String id, int nomor, String judul, LocalDate deadline)
            throws TodoException {
        Subtask sebelum = ambilSubtask(kode, id, nomor);
        riwayat.eksekusi(new AksiUbahSubtask(repo, kode, id, nomor, sebelum, judul, deadline));
    }

    public void hapusSubtask(String kode, String id, int nomor) throws TodoException {
        Subtask sebelum = ambilSubtask(kode, id, nomor);
        riwayat.eksekusi(new AksiHapusSubtask(repo, kode, id, nomor, sebelum.getJudul()));
    }

    private Subtask ambilSubtask(String kode, String id, int nomor) throws TodoException {
        List<Subtask> subtask = ambilTugas(kode, id).getDaftarSubtask();
        if (nomor < 0 || nomor >= subtask.size()) {
            throw new InputTidakValidException("Subtask yang dipilih tidak ada.");
        }
        return subtask.get(nomor);
    }

    /** Subtask tanpa deadline sendiri, deadline-nya ditentukan oleh Tugas. */
    public void tambahSubtask(String kodeRuangKerja, String idTugas, String judul) throws TodoException {
        tambahSubtask(kodeRuangKerja, idTugas, judul,
                ambilTugas(kodeRuangKerja, idTugas).getDeadline());
    }

    public void tambahSubtask(String kodeRuangKerja, String idTugas, String judul, LocalDate deadline)
            throws TodoException {
        riwayat.eksekusi(new AksiTambahSubtask(repo, kodeRuangKerja, idTugas, judul, deadline));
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
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        riwayat.eksekusi(new AksiBatalkanSelesai(ruangKerja, tugas));
    }

    public void tandaiBagianSelesai(String kodeRuangKerja, String idTugas, String idPengguna)
            throws TodoException {
        ambilTugasKelompok(kodeRuangKerja, idTugas).tandaiBagianSelesai(idPengguna);
    }

    public void batalkanBagianSelesai(String kodeRuangKerja, String idTugas, String idPengguna)
            throws TodoException {
        ambilTugasKelompok(kodeRuangKerja, idTugas).batalkanBagianSelesai(idPengguna);
    }

    public List<Pengguna> semuaKontak() {
        return repo.semuaKontak();
    }

    public void daftarkanKontak(List<Pengguna> daftar) {
        if (daftar == null) {
            return;
        }
        List<Pengguna> tersimpan = repo.semuaKontak();
        for (Pengguna pengguna : daftar) {
            if (pengguna != null && !tersimpan.contains(pengguna)) {
                repo.simpanKontak(pengguna);
                tersimpan.add(pengguna);
            }
        }
    }

    /** ID kontak berurutan (P-01, P-02, dst.), dihitung dari ID terbesar yang sudah dipakai. */
    public String buatIdKontak() {
        int terbesar = 0;
        for (Pengguna pengguna : semuaPenggunaTerkumpul()) {
            String id = pengguna.getId().toUpperCase(Locale.ROOT);
            if (id.startsWith("P-")) {
                try {
                    terbesar = Math.max(terbesar, Integer.parseInt(id.substring(2)));
                } catch (NumberFormatException diabaikan) {
                    terbesar = Math.max(terbesar, 0);
                }
            }
        }
        return String.format("P-%02d", terbesar + 1);
    }

    public Pengguna tambahKontak(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new InputTidakValidException("Nama pengguna wajib diisi.");
        }
        String namaBersih = nama.trim();
        for (Pengguna pengguna : semuaPenggunaTerkumpul()) {
            if (pengguna.getNama().equalsIgnoreCase(namaBersih)) {
                throw new InputTidakValidException("Nama anggota \"" + namaBersih + "\" sudah ada di daftar.");
            }
        }
        Pengguna baru = new Pengguna(buatIdKontak(), namaBersih);
        repo.simpanKontak(baru);
        return baru;
    }

    public Pengguna ubahNamaKontak(String idPengguna, String namaBaru) {
        if (idPengguna == null || idPengguna.isBlank()) {
            throw new InputTidakValidException("ID pengguna wajib diisi.");
        }
        if (namaBaru == null || namaBaru.isBlank()) {
            throw new InputTidakValidException("Nama pengguna wajib diisi.");
        }
        String idDicari = idPengguna.trim().toUpperCase(Locale.ROOT);
        String namaBersih = namaBaru.trim();
        for (Pengguna pengguna : semuaPenggunaTerkumpul()) {
            if (!pengguna.getId().equals(idDicari) && pengguna.getNama().equalsIgnoreCase(namaBersih)) {
                throw new InputTidakValidException("Nama anggota \"" + namaBersih + "\" sudah dipakai.");
            }
        }
        Pengguna diperbarui = null;
        for (Pengguna pengguna : repo.semuaKontak()) {
            if (pengguna.getId().equals(idDicari)) {
                pengguna.setNama(namaBersih);
                diperbarui = pengguna;
            }
        }
        for (Tugas tugas : semuaTugas()) {
            if (tugas instanceof TugasKelompok kelompok) {
                Pengguna anggota = kelompok.cariAnggota(idDicari);
                if (anggota != null) {
                    anggota.setNama(namaBersih);
                    if (diperbarui == null) {
                        diperbarui = anggota;
                    }
                }
            }
        }
        if (diperbarui == null) {
            throw new InputTidakValidException("Anggota dengan ID " + idPengguna + " tidak ditemukan.");
        }
        return diperbarui;
    }

    public Pengguna tambahAnggotaTugas(String kodeRuangKerja, String idTugas, String namaAnggota)
            throws TodoException {
        TugasKelompok kelompok = ambilTugasKelompok(kodeRuangKerja, idTugas);
        if (kelompok.isSelesai()) {
            throw new InputTidakValidException(
                    "Tugas ini sudah selesai. Batalkan status selesai dulu sebelum mengubah anggota.");
        }
        if (namaAnggota == null || namaAnggota.isBlank()) {
            throw new InputTidakValidException("Nama anggota wajib diisi.");
        }
        String namaBersih = namaAnggota.trim();
        for (Pengguna ada : kelompok.getAnggota()) {
            if (ada.getNama().equalsIgnoreCase(namaBersih)) {
                throw new InputTidakValidException("Anggota \"" + ada.getNama() + "\" sudah ada di tugas ini.");
            }
        }
        Pengguna anggota = null;
        for (Pengguna pengguna : semuaPenggunaTerkumpul()) {
            if (pengguna.getNama().equalsIgnoreCase(namaBersih)) {
                anggota = pengguna;
                break;
            }
        }
        boolean kontakBaru = anggota == null;
        if (kontakBaru) {
            anggota = new Pengguna(buatIdKontak(), namaBersih);
        }
        TugasKelompok rancangan = (TugasKelompok) kelompok.salinDetail();
        rancangan.tambahAnggota(anggota);
        ubahTugas(kodeRuangKerja, rancangan);
        if (kontakBaru) {
            repo.simpanKontak(anggota);
        }
        return anggota;
    }

    public void hapusAnggotaTugas(String kodeRuangKerja, String idTugas, String idPengguna) throws TodoException {
        TugasKelompok kelompok = ambilTugasKelompok(kodeRuangKerja, idTugas);
        if (kelompok.isSelesai()) {
            throw new InputTidakValidException(
                    "Tugas ini sudah selesai. Batalkan status selesai dulu sebelum mengubah anggota.");
        }
        TugasKelompok rancangan = (TugasKelompok) kelompok.salinDetail();
        rancangan.hapusAnggota(idPengguna);
        ubahTugas(kodeRuangKerja, rancangan);
    }

    private TugasKelompok ambilTugasKelompok(String kodeRuangKerja, String idTugas)
            throws RuangKerjaTidakDitemukanException {
        Tugas tugas = ambilTugas(kodeRuangKerja, idTugas);
        if (!(tugas instanceof TugasKelompok)) {
            throw new InputTidakValidException("Tugas ini bukan tugas kelompok.");
        }
        return (TugasKelompok) tugas;
    }

    private List<Pengguna> semuaPenggunaTerkumpul() {
        Map<String, Pengguna> peta = new LinkedHashMap<>();
        for (Pengguna pengguna : repo.semuaKontak()) {
            peta.put(pengguna.getId(), pengguna);
        }
        for (Tugas tugas : semuaTugas()) {
            if (tugas instanceof TugasKelompok kelompok) {
                for (Pengguna anggota : kelompok.getAnggota()) {
                    peta.putIfAbsent(anggota.getId(), anggota);
                }
            }
        }
        return new ArrayList<>(peta.values());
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
