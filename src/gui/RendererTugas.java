package gui;

import model.StatusTugas;
import model.Tugas;

import javax.swing.JTable;
import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Menggambar satu baris tabel tugas di atas kertas hangat: judul tetap mudah
 * dibaca, tenggat terlambat ditandai merah pada tanggal dan cap pengingat,
 * dan baris selesai diredupkan tenang.
 */
final class RendererTugas extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;
    private static final Color LATAR_TERLAMBAT = new Color(0xFCF4F1);
    private static final Color LATAR_SELESAI = new Color(0xF8F5EE);
    private static final Color TEKS_SELESAI = new Color(0x6C645B);
    private static final Color LENCANA_TERLAMBAT = new Color(0xF7E6E2);
    private static final Color TITIK_BELUM = new Color(0xA89F92);

    private final transient TabelTugasModel model;
    private boolean garisFokus;
    private transient String lencana;
    private transient Color lencanaLatar;
    private transient Color lencanaGaris;
    private transient Color lencanaTeks;
    private transient Color titikStatus;

    RendererTugas(TabelTugasModel model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                   boolean fokus, int baris, int kolom) {
        super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
        garisFokus = fokus;
        kolom = tabel.convertColumnIndexToModel(kolom);
        int barisModel = tabel.convertRowIndexToModel(baris);
        Tugas tugas = model.getTugas(barisModel);
        boolean terlambat = tugas != null && tugas.isTerlambat();
        boolean selesai = tugas != null && tugas.getStatus() == StatusTugas.SELESAI;

        Color latar = Gaya.PANEL;
        Color teks = Gaya.TINTA;
        if (terlambat) {
            latar = LATAR_TERLAMBAT;
        } else if (selesai) {
            latar = LATAR_SELESAI;
            teks = TEKS_SELESAI;
        }
        if (terpilih) {
            latar = Gaya.TERPILIH;
            teks = Gaya.TINTA;
        }
        setBackground(latar);
        setForeground(teks);
        setBorder(Gaya.jarak(0, 12, 0, 12));
        setHorizontalAlignment(LEFT);
        setToolTipText(nilai == null ? null : String.valueOf(nilai));

        getAccessibleContext().setAccessibleName(null);
        lencana = null;
        titikStatus = null;

        if (kolom == 5) {
            String nilaiTeks = nilai == null ? "-" : String.valueOf(nilai);
            if (!"-".equals(nilaiTeks) && tugas != null && !selesai) {
                setText("");
                getAccessibleContext().setAccessibleName(nilaiTeks);
                lencana = nilaiTeks;
                lencanaLatar = terlambat ? LENCANA_TERLAMBAT : Gaya.KUNING_LEMBUT;
                lencanaGaris = terlambat ? Gaya.MERAH_GARIS : Gaya.KUNING_GARIS;
                lencanaTeks = terlambat ? Gaya.MERAH_TEKS : Gaya.KUNING_TEKS;
            } else {
                setText("-");
                getAccessibleContext().setAccessibleName("Tidak ada pengingat");
                setForeground(Gaya.TINTA_MUDA);
                setFont(Gaya.teks());
            }
            return this;
        }

        if (kolom == 4 && tugas != null) {
            titikStatus = switch (tugas.getStatus()) {
                case SEDANG_DIKERJAKAN -> Gaya.PROSES;
                case SELESAI -> Gaya.HIJAU;
                default -> TITIK_BELUM;
            };
            setBorder(Gaya.jarak(0, 24, 0, 12));
            setFont(Gaya.teks());
            if (!terpilih && !selesai) {
                setForeground(Gaya.TINTA_SEKUNDER);
            }
            return this;
        }

        if (kolom == TabelTugasModel.KOLOM_SKOR) {
            setText(nilai == null ? "-" : String.format(Locale.ROOT, "%.2f", nilai));
            setBorder(Gaya.jarak(0, 4, 0, 4));
            setToolTipText(getText());
            setHorizontalAlignment(CENTER);
            setFont(Gaya.mono());
        } else if (kolom == 3) {
            setHorizontalAlignment(CENTER);
            setFont(Gaya.monoTebal());
        } else if (kolom == 2) {
            setText(Gaya.formatTanggalLengkap(tugas.getDeadline()));
            setToolTipText(getText());
            setFont(terlambat ? Gaya.teksTebal() : Gaya.teks());
            if (terlambat) {
                setForeground(Gaya.MERAH_TEKS);
            } else if (!terpilih && !selesai) {
                setForeground(Gaya.TINTA_SEKUNDER);
            }
        } else if (kolom == 0) {
            setFont(Gaya.teksTebal());
        } else {
            setFont(Gaya.teks());
            if (!terpilih && !selesai) {
                setForeground(Gaya.TINTA_SEKUNDER);
            }
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (titikStatus != null) {
            p.setColor(titikStatus);
            int atas = (getHeight() - 6) / 2;
            p.fillOval(12, atas, 6, 6);
        }

        if (lencana != null) {
            p.setFont(Gaya.labelKecil());
            FontMetrics ukuran = p.getFontMetrics();
            int lebar = ukuran.stringWidth(lencana) + 14;
            int tinggi = 21;
            int kiri = 12;
            int atas = (getHeight() - tinggi) / 2;
            int busur = Gaya.RADIUS_KECIL * 2;
            p.setColor(lencanaLatar);
            p.fill(new RoundRectangle2D.Float(kiri, atas, lebar, tinggi, busur, busur));
            p.setColor(lencanaGaris);
            p.setStroke(new BasicStroke(1f));
            p.draw(new RoundRectangle2D.Float(kiri + 0.5f, atas + 0.5f, lebar - 1f, tinggi - 1f, busur, busur));
            p.setColor(lencanaTeks);
            p.drawString(lencana, kiri + 7, atas + (tinggi + ukuran.getAscent() - ukuran.getDescent()) / 2);
        }
        if (garisFokus) {
            p.setColor(Gaya.AKSEN);
            p.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
        }
        p.dispose();
    }
}
