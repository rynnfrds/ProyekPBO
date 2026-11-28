package gui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/** Menyeragamkan tampilan tabel: kepala hitam, garis rambut, dan baris tebal. */
public final class TabelGaya {

    private TabelGaya() {
        throw new IllegalStateException("Class tabel gaya tidak untuk diinstansiasi.");
    }

    public static void pasang(JTable tabel) {
        tabel.setFont(Gaya.teks());
        tabel.setForeground(Gaya.TINTA);
        tabel.setBackground(Gaya.PANEL);
        tabel.setRowHeight(34);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(Gaya.ABU);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionBackground(Gaya.AKSEN);
        tabel.setSelectionForeground(Gaya.TINTA);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        tabel.setFocusable(false);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setDefaultRenderer(new KepalaTabel());
        tabel.getTableHeader().setPreferredSize(new Dimension(10, 36));
        tabel.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, Gaya.TEBAL, 0, Gaya.TINTA));
        tabel.getTableHeader().setBackground(Gaya.TINTA);
        tabel.getTableHeader().setOpaque(true);
    }

    /** Kepala kolom: latar hitam, huruf mono kapital, teks krem. */
    private static final class KepalaTabel extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                       boolean fokus, int baris, int kolom) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
            label.setOpaque(true);
            label.setBackground(Gaya.TINTA);
            label.setForeground(Gaya.PANEL);
            label.setFont(Gaya.labelKecil());
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            label.setHorizontalAlignment(LEFT);
            String teks = nilai == null ? "" : String.valueOf(nilai).toUpperCase(java.util.Locale.ROOT);
            label.setText(teks);
            return label;
        }
    }

    /** Warna latar bawaan untuk sel tabel biasa. */
    public static Color latarSel() {
        return Gaya.PANEL;
    }
}