package model;

import exception.DeadlineTidakValidException;
import exception.InputTidakValidException;
import exception.TugasBelumLengkapException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Dasar semua jenis tugas. Siklus hidup status dan pencatatan riwayat dijaga
 * di sini, sedangkan cara menghitung prioritas diserahkan ke subclass.
 */
public abstract class Tugas implements Pengingat {

    private final String id;
    private final String judul;
    private final LocalDate deadline;
    private final int bobot;
    private final double estimasiJam;
    private StatusTugas status;
    private final List<Subtask> daftarSubtask = new ArrayList<>();
    private final List<RiwayatStatus> riwayat = new ArrayList<>();

    protected Tugas(String id, String judul, LocalDate deadline, int bobot, double estimasiJam) {
        if (id == null || id.isBlank()) {
            throw new InputTidakValidException("ID tugas wajib diisi.");
        }
        if (judul == null || judul.isBlank()) {
            throw new InputTidakValidException("Judul tugas wajib diisi.");
        }
        if (deadline == null) {
            throw new InputTidakValidException("Deadline tugas wajib diisi dengan format "
                    + Konstanta.POLA_TANGGAL + ".");
        }
        if (bobot < Konstanta.BOBOT_MIN || bobot > Konstanta.BOBOT_MAKS) {
            throw new InputTidakValidException(
                    "Bobot harus angka " + Konstanta.BOBOT_MIN + " sampai " + Konstanta.BOBOT_MAKS + ".");
        }
        // NaN dan Infinity lolos dari pembandingan <= 0, jadi ditolak terpisah.
        if (!Double.isFinite(estimasiJam) || estimasiJam <= 0) {
            throw new InputTidakValidException("Estimasi jam harus lebih dari 0.");
        }
        this.id = id.trim().toUpperCase();
        this.judul = judul.trim();
        this.deadline = deadline;
        this.bobot = bobot;
        this.estimasiJam = estimasiJam;
        this.status = StatusTugas.BELUM_DIKERJAKAN;
        this.riwayat.add(new RiwayatStatus("Tugas dibuat dengan status " + status.getLabel()));
    }

    public void tambahSubtask(String judulSubtask, LocalDate deadlineSubtask) throws DeadlineTidakValidException {
        tolakJikaSelesai("subtask");
        if (deadlineSubtask == null) {
            throw new InputTidakValidException("Deadline subtask wajib diisi.");
        }
        if (deadlineSubtask.isAfter(deadline)) {
            throw new DeadlineTidakValidException(
                    "Deadline subtask tidak boleh melewati deadline tugas ("
                            + Konstanta.FORMAT_TANGGAL.format(deadline) + ").");
        }
        daftarSubtask.add(new Subtask(judulSubtask, deadlineSubtask));
        riwayat.add(new RiwayatStatus("Subtask \"" + judulSubtask.trim() + "\" ditambahkan"));
    }

    /** Overload untuk subtask tanpa deadline sendiri: ikut deadline tugas induk. */
    public void tambahSubtask(String judulSubtask) throws DeadlineTidakValidException {
        tambahSubtask(judulSubtask, deadline);
    }

    /** Rencana kerja bawaan: persiapan sebelum deadline, lalu penyelesaian tepat di hari deadline. */
    public void tambahSubtaskBawaan() throws DeadlineTidakValidException {
        tambahSubtask("Persiapan", deadline.minusDays(Konstanta.JARAK_SUBTASK_PERSIAPAN));
        tambahSubtask("Penyelesaian", deadline);
    }

    public void ubahStatusSubtask(int nomor, boolean selesai) {
        if (nomor < 0 || nomor >= daftarSubtask.size()) {
            throw new InputTidakValidException("Subtask yang dipilih tidak ada.");
        }
        tolakJikaSelesai("subtask");
        Subtask subtask = daftarSubtask.get(nomor);
        if (subtask.isSelesai() == selesai) {
            return;
        }
        if (selesai) {
            subtask.tandaiSelesai();
        } else {
            subtask.batalkanSelesai();
        }
        riwayat.add(new RiwayatStatus("Subtask \"" + subtask.getJudul() + "\" "
                + (selesai ? "selesai" : "dibatalkan selesainya")));
    }

    public void mulaiKerjakan() {
        if (status != StatusTugas.BELUM_DIKERJAKAN) {
            throw new InputTidakValidException("Tugas ini sudah " + status.getLabel().toLowerCase() + ".");
        }
        status = StatusTugas.SEDANG_DIKERJAKAN;
        riwayat.add(new RiwayatStatus("Status diubah menjadi " + status.getLabel()));
    }

    public void tandaiSelesai() throws TugasBelumLengkapException {
        tolakJikaSudahSelesai();
        validasiSubtaskSelesai();
        simpanStatusSelesai();
    }

    public void batalkanSelesai() {
        if (status != StatusTugas.SELESAI) {
            throw new InputTidakValidException("Tugas ini belum selesai, jadi tidak bisa dibatalkan.");
        }
        status = StatusTugas.BELUM_DIKERJAKAN;
        riwayat.add(new RiwayatStatus("Status dikembalikan menjadi " + status.getLabel()));
    }

    /**
     * Menjaga BR-07 dan BR-08: tugas selesai berarti syarat selesainya terpenuhi, jadi
     * bagian yang menjadi syarat itu dikunci. Protected supaya TugasKelompok ikut memakainya.
     */
    protected final void tolakJikaSelesai(String yangDiubah) {
        if (status == StatusTugas.SELESAI) {
            throw new InputTidakValidException("Tugas ini sudah selesai. Batalkan status selesai dulu sebelum mengubah "
                    + yangDiubah + ".");
        }
    }

    protected final void tolakJikaSudahSelesai() {
        if (status == StatusTugas.SELESAI) {
            throw new InputTidakValidException("Tugas ini sudah selesai.");
        }
    }

    /** Dipakai subclass untuk menolak penyelesaian sebelum ada data yang berubah. */
    protected final void validasiSubtaskSelesai() throws TugasBelumLengkapException {
        for (Subtask subtask : daftarSubtask) {
            if (!subtask.isSelesai()) {
                throw new TugasBelumLengkapException(
                        "Subtask \"" + subtask.getJudul() + "\" belum selesai, tugas belum bisa ditutup.");
            }
        }
    }

    /** Dipakai subclass untuk menambah catatan riwayat tanpa membuka list aslinya. */
    protected final void catatRiwayat(String keterangan) {
        riwayat.add(new RiwayatStatus(keterangan));
    }

    /** Satu-satunya pintu perubahan status menjadi selesai, supaya riwayat selalu tercatat. */
    protected final void simpanStatusSelesai() {
        status = StatusTugas.SELESAI;
        riwayat.add(new RiwayatStatus("Status diubah menjadi " + status.getLabel()));
    }

    public long getSisaHari() {
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    /** Sisa hari untuk rumus prioritas, minimal 1 supaya tidak terjadi pembagian dengan nol. */
    public final long getSisaHariEfektif() {
        long sisa = getSisaHari();
        return sisa < 1 ? 1 : sisa;
    }

    public boolean isTerlambat() {
        return status != StatusTugas.SELESAI && deadline.isBefore(LocalDate.now());
    }

    public boolean isSelesai() {
        return status == StatusTugas.SELESAI;
    }

    public abstract double hitungPrioritas();

    public abstract String getJenis();

    /** Kode jenis yang tetap untuk penyimpanan; getJenis() berisi teks tampilan yang bisa berubah. */
    public abstract String getKodeJenis();

    /** Package-private: riwayat hanya boleh diganti dari dalam model, lewat PemulihTugas. */
    void gantiRiwayat(List<RiwayatStatus> riwayatBaru) {
        riwayat.clear();
        riwayat.addAll(riwayatBaru);
    }

    @Override
    public boolean perluDiingatkan() {
        if (status == StatusTugas.SELESAI) {
            return false;
        }
        // Sisa 0 berarti deadline hari ini, sisa 1 berarti besok.
        return isTerlambat() || getSisaHari() <= 1;
    }

    @Override
    public String pesanPengingat() {
        String tanggal = " (" + Konstanta.FORMAT_TANGGAL.format(deadline) + ")";
        if (isTerlambat()) {
            return judul + " sudah melewati deadline" + tanggal;
        }
        if (getSisaHari() == 0) {
            return judul + " deadline hari ini" + tanggal;
        }
        return judul + " deadline besok" + tanggal;
    }

    public String getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public int getBobot() {
        return bobot;
    }

    public double getEstimasiJam() {
        return estimasiJam;
    }

    public StatusTugas getStatus() {
        return status;
    }

    public List<Subtask> getDaftarSubtask() {
        return Collections.unmodifiableList(new ArrayList<>(daftarSubtask));
    }

    public List<RiwayatStatus> getRiwayat() {
        return Collections.unmodifiableList(new ArrayList<>(riwayat));
    }

    @Override
    public boolean equals(Object lain) {
        if (this == lain) {
            return true;
        }
        if (!(lain instanceof Tugas)) {
            return false;
        }
        Tugas tugasLain = (Tugas) lain;
        return Objects.equals(id, tugasLain.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return judul;
    }
}
