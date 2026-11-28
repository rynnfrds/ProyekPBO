package gui;

import model.StatusTugas;
import model.Tugas;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Menggambar satu baris tabel tugas. Baris terlambat diberi latar merah lembut,
 * tugas selesai diredupkan, dan kolom pengingat tampil sebagai lencana.
 */
final class RendererTugas extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private final transient TabelTugasModel model;
    private transient String lencana;
    private transient Color lencanaLatar;
    private transient Color lencanaTeks;

    RendererTugas(TabelTugasModel model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                   boolean fokus, int baris, int kolom) {
        super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
        int barisModel = tabel.convertRowIndexToModel(baris);
        Tugas tugas = model.getTugas(barisModel);
        boolean terlambat = tugas != null && tugas.isTerlambat();
        boolean selesai = tugas != null && tugas.getStatus() == StatusTugas.SELESAI;

        Color latar = Gaya.PANEL;
        Color teks = Gaya.TINTA;
        if (terlambat) {
            latar = Gaya.MERAH_LEMBUT;
            teks = Gaya.MERAH_TEKS;
        } else if (selesai) {
            latar = Gaya.ABU;
            teks = Gaya.TINTA_MUDA;
        }
        if (terpilih) {
            latar = Gaya.AKSEN;
            teks = Gaya.TINTA;
        }
        setBackground(latar);
        setForeground(teks);
        setBorder(Gaya.jarak(0, 12, 0, 12));
        setHorizontalAlignment(LEFT);

        lencana = null;
        if (kolom == 5) {
            String nilaiTeks = nilai == null ? "-" : String.valueOf(nilai);
            setText("");
            if (!"-".equals(nilaiTeks) && tugas != null && !selesai) {
                lencana = nilaiTeks.toUpperCase(java.util.Locale.ROOT);
                lencanaLatar = terlambat ? Gaya.MERAH : Gaya.AKSEN;
                lencanaTeks = terlambat ? Gaya.PANEL : Gaya.TINTA;
            }
            setFont(Gaya.labelKecil());
            return this;
        }

        if (kolom == 3) {
            setHorizontalAlignment(CENTER);
            setFont(Gaya.monoTebal());
        } else if (kolom == 2) {
            setFont(Gaya.mono());
        } else if (kolom == 0) {
            setFont(Gaya.teksBesar());
        } else {
            setFont(Gaya.teks());
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        p.setColor(Gaya.ABU);
        p.fillRect(0, getHeight() - 1, getWidth(), 1);

        if (lencana != null) {
            p.setFont(Gaya.labelKecil());
            FontMetrics ukuran = p.getFontMetrics();
            int lebar = ukuran.stringWidth(lencana) + 16;
            int tinggi = 20;
            int kiri = 12;
            int atas = (getHeight() - tinggi) / 2;
            p.setColor(lencanaLatar);
            p.fillRect(kiri, atas, lebar, tinggi);
            p.setColor(Gaya.TINTA);
            p.setStroke(new BasicStroke(1.6f));
            p.drawRect(kiri, atas, lebar, tinggi);
            p.setColor(lencanaTeks);
            p.drawString(lencana, kiri + 8, atas + (tinggi + ukuran.getAscent() - ukuran.getDescent()) / 2);
        }
        p.dispose();
    }
}