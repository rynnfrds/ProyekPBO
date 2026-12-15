package gui;

import model.Pengguna;
import model.TugasKelompok;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * model tabel anggota tugas kelompok. perubahan kotak centang bagian selesai
 * dikirim ke service lewat pendengar, seperti pada tabel subtask.
 */
public final class TabelAnggotaModel extends AbstractTableModel {

    /** penghubung dari klik kotak centang ke service. */
    public interface PendengarCentang {
        void ubah(String idPengguna, boolean selesai);
    }

    private static final long serialVersionUID = 1L;

    private static final String[] KOLOM = {"Anggota", "Bagian selesai"};

    private transient TugasKelompok tugas;
    private transient List<Pengguna> daftar = new ArrayList<>();
    private transient PendengarCentang pendengar;

    public void pasangData(TugasKelompok tugasKelompok) {
        this.tugas = tugasKelompok;
        this.daftar = tugasKelompok == null ? new ArrayList<>() : new ArrayList<>(tugasKelompok.getAnggota());
        fireTableDataChanged();
    }

    public void setPendengar(PendengarCentang pendengar) {
        this.pendengar = pendengar;
    }

    public Pengguna getAnggota(int baris) {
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

    @Override
    public Class<?> getColumnClass(int kolom) {
        return kolom == 1 ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int baris, int kolom) {
        return kolom == 1 && tugas != null && !tugas.isSelesai() && pendengar != null;
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Pengguna pengguna = daftar.get(baris);
        if (kolom == 0) {
            return pengguna.getNama();
        }
        return tugas != null && tugas.isBagianSelesai(pengguna.getId());
    }

    @Override
    public void setValueAt(Object nilai, int baris, int kolom) {
        if (kolom != 1 || pendengar == null) {
            return;
        }
        PendengarCentang tujuan = pendengar;
        tujuan.ubah(daftar.get(baris).getId(), Boolean.TRUE.equals(nilai));
    }
}
