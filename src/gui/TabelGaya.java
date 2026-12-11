package gui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.DefaultCellEditor;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Menyeragamkan tampilan tabel: kepala perkamen hangat, garis rambut, dan baris yang lega. */
public final class TabelGaya {

    private static final Color LATAR_KEPALA = Gaya.PANEL_REDUP;
    private static final Color GARIS_CENTANG = Gaya.TINTA_MUDA;

    private TabelGaya() {
        throw new IllegalStateException("Class tabel gaya tidak untuk diinstansiasi.");
    }

    public static void pasang(JTable tabel) {
        tabel.setFont(Gaya.teks());
        tabel.setForeground(Gaya.TINTA);
        tabel.setBackground(Gaya.PANEL);
        tabel.setRowHeight(40);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(Gaya.GARIS_TABEL);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionBackground(Gaya.TERPILIH);
        tabel.setSelectionForeground(Gaya.TINTA);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        tabel.setFocusable(true);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setDefaultRenderer(new KepalaTabel(SwingConstants.LEFT));
        tabel.getTableHeader().setPreferredSize(new Dimension(10, 34));
        tabel.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS_KUAT));
        tabel.getTableHeader().setBackground(LATAR_KEPALA);
        tabel.getTableHeader().setOpaque(true);
    }

    /** Memasang checkbox tinta karbon yang sejajar dengan judul kolomnya pada kolom Boolean. */
    public static void pasangCentang(JTable tabel, int kolomCentang) {
        if (kolomCentang < 0 || kolomCentang >= tabel.getColumnModel().getColumnCount()) {
            return;
        }
        TableColumn kolom = tabel.getColumnModel().getColumn(kolomCentang);
        kolom.setPreferredWidth(120);
        kolom.setMaxWidth(140);
        kolom.setHeaderRenderer(new KepalaTabel(SwingConstants.CENTER));

        Icon ikonKosong = new IkonCentang(false);
        Icon ikonTerpilih = new IkonCentang(true);

        kolom.setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean terpilih,
                                                           boolean fokus, int baris, int col) {
                JLabel sel = (JLabel) super.getTableCellRendererComponent(t, "", terpilih, fokus, baris, col);
                sel.setHorizontalAlignment(SwingConstants.CENTER);
                sel.setIcon(Boolean.TRUE.equals(nilai) ? ikonTerpilih : ikonKosong);
                sel.setBackground(terpilih ? Gaya.TERPILIH : Gaya.PANEL);
                sel.setBorder(fokus ? BorderFactory.createLineBorder(Gaya.AKSEN) : Gaya.jarak(0, 0, 0, 0));
                sel.getAccessibleContext().setAccessibleName(Boolean.TRUE.equals(nilai) ? "Selesai" : "Belum selesai");
                return sel;
            }
        });

        JCheckBox editorBox = new JCheckBox();
        editorBox.setHorizontalAlignment(SwingConstants.CENTER);
        editorBox.setOpaque(true);
        editorBox.setBackground(Gaya.TERPILIH);
        editorBox.setBorderPainted(false);
        editorBox.setFocusPainted(false);
        editorBox.setIcon(ikonKosong);
        editorBox.setSelectedIcon(ikonTerpilih);
        editorBox.getAccessibleContext().setAccessibleName(String.valueOf(kolom.getHeaderValue()));
        kolom.setCellEditor(new DefaultCellEditor(editorBox));
        String aksi = "ubahCentang";
        tabel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), aksi);
        tabel.getActionMap().put(aksi, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                int baris = tabel.getSelectedRow();
                if (baris >= 0 && tabel.isCellEditable(baris, kolomCentang)) {
                    boolean sebelum = Boolean.TRUE.equals(tabel.getValueAt(baris, kolomCentang));
                    tabel.setValueAt(!sebelum, baris, kolomCentang);
                    tabel.changeSelection(baris, kolomCentang, false, false);
                }
            }
        });
    }

    /** Meratakan judul kolom ke tengah agar sejajar dengan isi angka yang dirata tengah. */
    public static void rataTengahKepala(JTable tabel, int indeksKolom) {
        if (indeksKolom < 0 || indeksKolom >= tabel.getColumnModel().getColumnCount()) {
            return;
        }
        tabel.getColumnModel().getColumn(indeksKolom).setHeaderRenderer(new KepalaTabel(SwingConstants.CENTER));
    }

    /** Menampilkan sel teks tanggal atau waktu dengan font monospace yang seragam. */
    public static void pasangMono(JTable tabel, int indeksKolom) {
        if (indeksKolom < 0 || indeksKolom >= tabel.getColumnModel().getColumnCount()) {
            return;
        }
        tabel.getColumnModel().getColumn(indeksKolom).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean terpilih,
                                                           boolean fokus, int baris, int col) {
                JLabel sel = (JLabel) super.getTableCellRendererComponent(t, nilai, terpilih, fokus, baris, col);
                sel.setFont(Gaya.mono());
                sel.setForeground(terpilih ? Gaya.TINTA : Gaya.TINTA_SEKUNDER);
                sel.setBackground(terpilih ? Gaya.TERPILIH : Gaya.PANEL);
                sel.setBorder(Gaya.jarak(0, 12, 0, 12));
                return sel;
            }
        });
    }

    /** Kepala kolom: latar perkamen hangat, huruf medium, garis bawah tipis. */
    private static final class KepalaTabel extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final int rata;

        KepalaTabel(int rata) {
            this.rata = rata;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                       boolean fokus, int baris, int kolom) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
            label.setOpaque(true);
            label.setBackground(LATAR_KEPALA);
            label.setForeground(Gaya.TINTA_SEKUNDER);
            label.setFont(Gaya.labelKecil());
            label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            label.setHorizontalAlignment(rata);
            label.setIcon(null);
            label.setText(nilai == null ? "" : String.valueOf(nilai));
            if (tabel.getRowSorter() != null) {
                for (var kunci : tabel.getRowSorter().getSortKeys()) {
                    if (kunci.getColumn() == tabel.convertColumnIndexToModel(kolom)) {
                        boolean naik = kunci.getSortOrder() == javax.swing.SortOrder.ASCENDING;
                        label.setIcon(new PanahUrutan(naik));
                        label.getAccessibleContext().setAccessibleName(label.getText()
                                + (naik ? ", urutan naik" : ", urutan turun"));
                        return label;
                    }
                }
            }
            label.getAccessibleContext().setAccessibleName(null);
            return label;
        }
    }

    private record PanahUrutan(boolean naik) implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            int puncak = y + (naik ? 2 : 8);
            int dasar = y + (naik ? 7 : 3);
            g.setColor(Gaya.TINTA_SEKUNDER);
            g.fillPolygon(new int[]{x + 1, x + 5, x + 9}, new int[]{dasar, puncak, dasar}, 3);
        }

        @Override
        public int getIconWidth() {
            return 10;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }
    }

    private static final class IkonCentang implements Icon {

        private static final int SISI = 18;
        private final boolean terpilih;

        IkonCentang(boolean terpilih) {
            this.terpilih = terpilih;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float busur = 6f;
            if (terpilih) {
                p.setColor(Gaya.TINTA);
                p.fill(new RoundRectangle2D.Float(x, y, SISI, SISI, busur, busur));
                Graphics2D q = (Graphics2D) p.create();
                q.translate(x + 1, y + 1);
                Ikon.CENTANG.gambar(q, SISI - 2, Gaya.PANEL);
                q.dispose();
            } else {
                p.setColor(Gaya.PANEL);
                p.fill(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, SISI - 1f, SISI - 1f, busur, busur));
                p.setColor(GARIS_CENTANG);
                p.setStroke(new BasicStroke(1.2f));
                p.draw(new RoundRectangle2D.Float(x + 0.75f, y + 0.75f, SISI - 1.5f, SISI - 1.5f, busur, busur));
            }
            p.dispose();
        }

        @Override
        public int getIconWidth() {
            return SISI;
        }

        @Override
        public int getIconHeight() {
            return SISI;
        }
    }
}
