package service;

import model.Konstanta;
import model.StatusTugas;
import model.Tugas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Mendeteksi tanggal yang deadline-nya menumpuk. */
public final class AnalisisBeban {

    private final int batasPerHari;

    public AnalisisBeban(int batasPerHari) {
        if (batasPerHari < 1) {
            throw new IllegalArgumentException("Batas deadline per hari minimal 1.");
        }
        this.batasPerHari = batasPerHari;
    }

    public AnalisisBeban() {
        this(Konstanta.BATAS_DEADLINE_PER_HARI);
    }

    /** Menghitung jumlah deadline tugas yang belum selesai untuk setiap tanggal. */
    public Map<LocalDate, Integer> hitungPerTanggal(List<Tugas> daftar) {
        Map<LocalDate, Integer> hitungan = new TreeMap<>();
        for (Tugas tugas : daftar) {
            if (tugas.getStatus() == StatusTugas.SELESAI) {
                continue;
            }
            hitungan.merge(tugas.getDeadline(), 1, Integer::sum);
        }
        return hitungan;
    }

    public List<LocalDate> cariHariBentrok(List<Tugas> daftar) {
        List<LocalDate> hasil = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entri : hitungPerTanggal(daftar).entrySet()) {
            if (entri.getValue() > batasPerHari) {
                hasil.add(entri.getKey());
            }
        }
        return hasil;
    }

    public List<String> buatPeringatan(List<Tugas> daftar) {
        List<String> peringatan = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entri : hitungPerTanggal(daftar).entrySet()) {
            if (entri.getValue() > batasPerHari) {
                peringatan.add("Tanggal " + Konstanta.FORMAT_TANGGAL.format(entri.getKey())
                        + " ada " + entri.getValue() + " deadline, cicil dari sekarang.");
            }
        }
        return peringatan;
    }

    public int getBatasPerHari() {
        return batasPerHari;
    }
}
