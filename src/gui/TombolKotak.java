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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Tombol bergaya blok: garis hitam tebal, bayangan padat di kanan bawah, dan
 * turun dua piksel saat ditekan sehingga terasa seperti tombol fisik.
 */
final class TombolKotak extends JButton {

    private static final long serialVersionUID = 1L;

    private final transient Ikon ikon;
    private Color latar;
    private Color latarHover;
    private transient boolean kena;

    TombolKotak(String teks, Ikon ikon, Color latar) {
        super(teks);
        this.ikon = ikon;
        this.latar = latar;
        this.latarHover = Gaya.lebihTerang(latar);
        setFont(Gaya.teksTebal());
        setForeground(Gaya.TINTA);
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
    }

    /** Mengganti warna isi tombol, dipakai untuk menandai tab yang sedang aktif. */
    void setLatar(Color warna) {
        this.latar = warna;
        this.latarHover = Gaya.lebihTerang(warna);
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
        FontMetrics ukuran = getFontMetrics(getFont());
        int ruangIkon = ikon == null ? 0 : ukuran.getHeight() + 7;
        int lebar = ukuran.stringWidth(getText()) + ruangIkon + 30 + Gaya.BAYANG;
        int tinggi = ukuran.getHeight() + 16 + Gaya.BAYANG;
        return new Dimension(lebar, tinggi);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean tekan = getModel().isArmed() && getModel().isPressed();
        int bayang = Gaya.BAYANG;
        int geser = tekan ? 2 : 0;
        int lebar = getWidth() - bayang;
        int tinggi = getHeight() - bayang;
        boolean aktif = isEnabled();
        Color isi = !aktif ? Gaya.ABU : (kena ? latarHover : latar);
        Color garis = aktif ? Gaya.TINTA : Gaya.TINTA_MUDA;

        p.setColor(garis);
        p.fillRect(geser + bayang, geser + bayang, lebar, tinggi);
        p.setColor(isi);
        p.fillRect(geser, geser, lebar, tinggi);

        p.setColor(garis);
        p.setStroke(new BasicStroke(Gaya.TEBAL));
        p.drawRect(geser + Gaya.TEBAL / 2, geser + Gaya.TEBAL / 2,
                lebar - Gaya.TEBAL, tinggi - Gaya.TEBAL);

        Color warnaTeks = aktif ? Gaya.warnaTeks(isi) : Gaya.TINTA_MUDA;
        p.setFont(getFont());
        FontMetrics ukuran = p.getFontMetrics();
        int ruangIkon = ikon == null ? 0 : ukuran.getHeight() + 7;
        int total = ukuran.stringWidth(getText()) + ruangIkon;
        int awal = geser + (lebar - total) / 2;
        int tengah = geser + tinggi / 2;
        if (ikon != null) {
            int sisi = ukuran.getHeight();
            Graphics2D q = (Graphics2D) p.create();
            q.translate(awal, tengah - sisi / 2);
            ikon.gambar(q, sisi, warnaTeks);
            q.dispose();
        }
        p.setColor(warnaTeks);
        p.drawString(getText(), awal + ruangIkon, tengah + (ukuran.getAscent() - ukuran.getDescent()) / 2);
        p.dispose();
    }
}