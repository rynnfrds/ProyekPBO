package model;

import exception.BatasTugasTerlampauiException;
import exception.InputTidakValidException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Wadah tugas. Setiap ruang kerja punya aturan sendiri tentang berapa tugas
 * aktif yang boleh ditampung, sehingga batas itu diserahkan ke subclass.
 */
public abstract class RuangKerja implements Pengingat {

    private final String kode;
    private final String nama;
    private final List<Tugas> daftarTugas = new ArrayList<>();

    protected RuangKerja(String kode, String nama) {
        if (kode == null || kode.isBlank()) {
            throw new InputTidakValidException("Kode ruang kerja wajib diisi.");
        }
        if (nama == null || nama.isBlank()) {
            throw new InputTidakValidException("Nama ruang kerja wajib diisi.");
        }
        this.kode = kode.trim().toUpperCase();
        this.nama = nama.trim();
    }

    public void tambahTugas(Tugas tugas) throws BatasTugasTerlampauiException {
        if (tugas == null) {
            throw new InputTidakValidException("Tugas yang ditambahkan tidak boleh kosong.");
        }
        if (cariTugas(tugas.getId()) != null) {
            throw new InputTidakValidException("ID tugas " + tugas.getId() + " sudah dipakai di ruang kerja ini.");
        }
        if (!tugas.isSelesai() && hitungTugasAktif() >= getBatasTugasAktif()) {
            throw new BatasTugasTerlampauiException(
                    "Ruang kerja " + nama + " sudah menampung " + hitungTugasAktif()
                            + " tugas aktif. Selesaikan atau hapus salah satu tugas dulu (batas "
                            + getBatasTugasAktif() + ").");
        }
        daftarTugas.add(tugas);
    }

    public Tugas hapusTugas(String idTugas) {
        Tugas tugas = cariTugas(idTugas);
        if (tugas != null) {
            daftarTugas.remove(tugas);
        }
        return tugas;
    }

    public Tugas cariTugas(String idTugas) {
        if (idTugas == null) {
            return null;
        }
        for (Tugas tugas : daftarTugas) {
            if (tugas.getId().equalsIgnoreCase(idTugas.trim())) {
                return tugas;
            }
        }
        return null;
    }

    /** Salinan baca saja supaya daftar tugas hanya berubah lewat method ruang kerja. */
    public List<Tugas> getDaftarTugas() {
        return Collections.unmodifiableList(new ArrayList<>(daftarTugas));
    }

    public int hitungTugasAktif() {
        int jumlah = 0;
        for (Tugas tugas : daftarTugas) {
            if (tugas.getStatus() != StatusTugas.SELESAI) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public int hitungTugasSelesai() {
        int jumlah = 0;
        for (Tugas tugas : daftarTugas) {
            if (tugas.getStatus() == StatusTugas.SELESAI) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public double hitungProgres() {
        if (daftarTugas.isEmpty()) {
            return 0.0;
        }
        return hitungTugasSelesai() * 100.0 / daftarTugas.size();
    }

    public abstract int getBatasTugasAktif();

    public abstract String tampilkanInfo();

    /** Kode jenis yang tetap untuk penyimpanan, di-override tiap subclass. */
    public abstract String getKodeJenis();

    @Override
    public boolean perluDiingatkan() {
        for (Tugas tugas : daftarTugas) {
            if (tugas.perluDiingatkan()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String pesanPengingat() {
        int jumlah = 0;
        for (Tugas tugas : daftarTugas) {
            if (tugas.perluDiingatkan()) {
                jumlah++;
            }
        }
        if (jumlah == 0) {
            return nama + ": tidak ada tugas mendesak";
        }
        return nama + ": " + jumlah + " tugas mendesak";
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public String toString() {
        return nama;
    }
}
