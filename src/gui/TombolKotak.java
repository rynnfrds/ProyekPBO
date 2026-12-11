package gui;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Tombol cetak bersudut tajam dengan varian permukaan terang dan rel gelap:
 * utama (vermilion), sekunder (kertas putih hairline), bahaya, gelap, dan
 * bahaya gelap.
 */
final class TombolKotak extends JButton {

    enum Varian {
        UTAMA,
        SEKUNDER,
        BAHAYA,
        GELAP,
        BAHAYA_GELAP
    }

    private static final long serialVersionUID = 1L;
    private static final int UKURAN_IKON = 14;
    private static final int JARAK_IKON = 6;
    private static final int TINGGI = 34;

    private final transient Ikon ikon;
    private final Varian varian;
    private int lebarTetap = -1;
    private Color latarKustom;
    private transient boolean kena;

    TombolKotak(String teks, int lebarTetap) {
        this(teks, null, Varian.SEKUNDER);
        this.lebarTetap = lebarTetap;
    }

    TombolKotak(String teks, Ikon ikon, Color latar) {
        this(teks, ikon, Gaya.AKSEN.equals(latar) ? Varian.UTAMA : Varian.SEKUNDER);
        if (varian != Varian.UTAMA && !Gaya.PANEL.equals(latar)) {
            this.latarKustom = latar;
        }
    }

    TombolKotak(String teks, Ikon ikon, boolean utama, boolean bahaya) {
        this(teks, ikon, utama ? Varian.UTAMA : (bahaya ? Varian.BAHAYA : Varian.SEKUNDER));
    }

    TombolKotak(String teks, Ikon ikon, Varian varian) {
        super(teks);
        this.ikon = ikon;
        this.varian = varian;
        setFont(Gaya.teksTebal());
        setForeground(varian == Varian.UTAMA ? Gaya.PANEL : Gaya.TINTA);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent kejadian) {
                kena = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent kejadian) {
                kena = false;
                repaint();
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent kejadian) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent kejadian) {
                repaint();
            }
        });
    }

    /** Mengganti warna isi tombol bila diperlukan dari luar varian bawaan. */
    void setLatar(Color warna) {
        this.latarKustom = warna;
        repaint();
    }

    @Override
    public void setEnabled(boolean aktif) {
        super.setEnabled(aktif);
        setCursor(aktif ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (lebarTetap > 0) {
            return new Dimension(lebarTetap, TINGGI);
        }
        FontMetrics ukuran = getFontMetrics(getFont());
        int ruangIkon = ikon == null ? 0 : UKURAN_IKON + JARAK_IKON;
        int lebar = ukuran.stringWidth(getText()) + ruangIkon + 26;
        return new Dimension(lebar, TINGGI);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean aktif = isEnabled();
        boolean tekan = aktif && getModel().isArmed() && getModel().isPressed();
        boolean hover = aktif && kena;
        boolean gelap = varian == Varian.GELAP || varian == Varian.BAHAYA_GELAP;

        Color isi;
        Color garis;
        Color warnaTeks;
        Color warnaIkon;

        if (!aktif) {
            isi = gelap ? new Color(0x201E1B) : Gaya.ABU;
            garis = gelap ? new Color(0x2E2B26) : Gaya.GARIS;
            warnaTeks = gelap ? Gaya.REL_MUDA : Gaya.TINTA_MUDA;
            warnaIkon = warnaTeks;
        } else if (latarKustom != null) {
            isi = tekan ? Gaya.lebihGelap(latarKustom) : (hover ? Gaya.lebihTerang(latarKustom) : latarKustom);
            garis = Gaya.GARIS;
            warnaTeks = Gaya.warnaTeks(isi);
            warnaIkon = warnaTeks;
        } else if (varian == Varian.UTAMA) {
            isi = tekan ? Gaya.AKSEN_TEKAN : (hover ? Gaya.AKSEN_HOVER : Gaya.AKSEN);
            garis = null;
            warnaTeks = Gaya.PANEL;
            warnaIkon = Gaya.PANEL;
        } else if (varian == Varian.BAHAYA) {
            isi = tekan ? new Color(0xF2D5CE) : (hover ? Gaya.MERAH_LEMBUT : Gaya.PANEL);
            garis = hover || tekan ? Gaya.MERAH_GARIS : Gaya.GARIS_KUAT;
            warnaTeks = Gaya.MERAH_TEKS;
            warnaIkon = warnaTeks;
        } else if (varian == Varian.GELAP) {
            isi = tekan ? new Color(0x3B3730) : (hover ? new Color(0x312E28) : new Color(0x262420));
            garis = Gaya.REL_GARIS_AKTIF;
            warnaTeks = Gaya.REL_TEKS;
            warnaIkon = Gaya.REL_TEKS;
        } else if (varian == Varian.BAHAYA_GELAP) {
            isi = tekan ? new Color(0x462620) : (hover ? new Color(0x36201C) : Gaya.REL);
            garis = hover || tekan ? new Color(0x7D3B2E) : Gaya.REL_GARIS;
            warnaTeks = hover || tekan ? new Color(0xF7CFC6) : new Color(0xE2AAA0);
            warnaIkon = warnaTeks;
        } else {
            isi = tekan ? Gaya.PANEL_REDUP : (hover ? Gaya.HOVER : Gaya.PANEL);
            garis = hover || tekan ? Gaya.TINTA_MUDA : Gaya.GARIS_KUAT;
            warnaTeks = Gaya.TINTA;
            warnaIkon = Gaya.TINTA_SEKUNDER;
        }

        int w = getWidth();
        int h = getHeight();
        int busur = Gaya.RADIUS_KONTROL * 2;

        p.setColor(isi);
        p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));

        if (garis != null) {
            p.setColor(garis);
            p.setStroke(new BasicStroke(1f));
            p.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
        }

        if (isFocusOwner() && aktif) {
            p.setColor(varian == Varian.UTAMA ? Gaya.PANEL : Gaya.AKSEN);
            p.setStroke(new BasicStroke(1.5f));
            p.draw(new RoundRectangle2D.Float(2.5f, 2.5f, w - 5f, h - 5f,
                    Math.max(2, busur - 3), Math.max(2, busur - 3)));
        }

        p.setFont(getFont());
        FontMetrics ukuran = p.getFontMetrics();
        int ruangIkon = ikon == null ? 0 : UKURAN_IKON + JARAK_IKON;
        int total = ukuran.stringWidth(getText()) + ruangIkon;
        int awal = (w - total) / 2;
        if (ikon != null) {
            Graphics2D q = (Graphics2D) p.create();
            q.translate(awal, (h - UKURAN_IKON) / 2);
            ikon.gambar(q, UKURAN_IKON, warnaIkon);
            q.dispose();
        }
        p.setColor(warnaTeks);
        p.drawString(getText(), awal + ruangIkon, (h + ukuran.getAscent() - ukuran.getDescent()) / 2);
        p.dispose();
    }
}
