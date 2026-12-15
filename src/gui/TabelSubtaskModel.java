package gui;

import model.Subtask;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * model tabel subtask. kotak centang bisa diklik langsung, tetapi perubahan
 * tetap dikirim ke service lewat pendengar supaya GUI tidak mengubah data tugas
 * secara langsung.
 */
public final class TabelSubtaskModel extends AbstractTableModel {

    /** penghubung dari klik kotak centang ke service. */
    public interface PendengarCentang {
        void ubah(int nomorSubtask, boolean selesai);
    }

    private static final long serialVersionUID = 1L;

    private static final String[] KOLOM = {"Subtask", "Deadline", "Selesai"};

    private transient List<Subtask> daftar = new ArrayList<>();
    private transient PendengarCentang pendengar;
    private boolean bisaDiubah = true;

    public void pasangData(List<Subtask> daftarSubtask) {
        this.daftar = new ArrayList<>(daftarSubtask);
        fireTableDataChanged();
    }

    public void setPendengar(PendengarCentang pendengar) {
        this.pendengar = pendengar;
    }

    public Subtask getSubtask(int baris) {
        if (baris < 0 || baris >= daftar.size()) {
            return null;
        }
        return daftar.get(baris);
    }

    void setBisaDiubah(boolean nilai) {
        bisaDiubah = nilai;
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

    @Override
    public Class<?> getColumnClass(int kolom) {
        return kolom == 2 ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int baris, int kolom) {
        return kolom == 2 && bisaDiubah && pendengar != null;
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Subtask subtask = daftar.get(baris);
        switch (kolom) {
            case 0:
                return subtask.getJudul();
            case 1:
                return Gaya.formatTanggalLengkap(subtask.getDeadline());
            case 2:
                return subtask.isSelesai();
            default:
                return "";
        }
    }

    @Override
    public void setValueAt(Object nilai, int baris, int kolom) {
        if (kolom != 2 || pendengar == null) {
            return;
        }
        pendengar.ubah(baris, Boolean.TRUE.equals(nilai));
    }
}
