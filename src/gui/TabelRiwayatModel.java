package gui;

import model.RiwayatStatus;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** model tabel untuk melihat perubahan status tugas. */
public final class TabelRiwayatModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] KOLOM = {"Waktu", "Keterangan"};

    private transient List<RiwayatStatus> daftar = new ArrayList<>();

    public void pasangData(List<RiwayatStatus> riwayat) {
        this.daftar = new ArrayList<>(riwayat);
        fireTableDataChanged();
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
    public Object getValueAt(int baris, int kolom) {
        RiwayatStatus entri = daftar.get(baris);
        if (kolom == 0) {
            return Gaya.formatWaktu(entri.getWaktu());
        }
        return entri.getKeterangan();
    }
}
