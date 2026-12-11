package gui;

import model.StatusTugas;
import model.Tugas;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Model tabel daftar tugas: judul, jenis, deadline, bobot, status, dan penanda pengingat. */
public final class TabelTugasModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] KOLOM = {"Judul", "Jenis", "Deadline", "Bobot", "Status", "Pengingat", "Skor", "Selesai"};

    private transient List<Tugas> daftar = new ArrayList<>();

    public void pasangData(List<Tugas> daftarTugas) {
        this.daftar = new ArrayList<>(daftarTugas);
        fireTableDataChanged();
    }

    public Tugas getTugas(int baris) {
        if (baris < 0 || baris >= daftar.size()) {
            return null;
        }
        return daftar.get(baris);
    }

    @Override
    public int getRowCount() {
        return daftar.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    static final int KOLOM_SKOR = 6;
    static final int KOLOM_SELESAI = 7;

    @Override
    public Class<?> getColumnClass(int kolom) {
        return switch (kolom) {
            case 2 -> LocalDate.class;
            case 3 -> Integer.class;
            case KOLOM_SKOR -> Double.class;
            case KOLOM_SELESAI -> Boolean.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Tugas tugas = daftar.get(baris);
        switch (kolom) {
            case 0:
                return tugas.getJudul();
            case 1:
                return tugas.getJenis();
            case 2:
                return tugas.getDeadline();
            case 3:
                return tugas.getBobot();
            case 4:
                return tugas.getStatus().getLabel();
            case 5:
                return penanda(tugas);
            case KOLOM_SKOR:
                return tugas.isSelesai() ? null : tugas.hitungPrioritas();
            case KOLOM_SELESAI:
                return tugas.isSelesai();
            default:
                return "";
        }
    }

    private String penanda(Tugas tugas) {
        if (tugas.getStatus() == StatusTugas.SELESAI) {
            return "-";
        }
        if (tugas.isTerlambat()) {
            return "Terlambat";
        }
        long sisa = tugas.getSisaHari();
        if (sisa == 1) {
            return "Besok";
        }
        if (sisa == 0) {
            return "Hari ini";
        }
        return "-";
    }
}
