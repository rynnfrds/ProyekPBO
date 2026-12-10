package gui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** Kotak centang digambar sendiri: bingkai hitam tebal, isi aksen saat dipilih. */
public final class Centang extends JComponent {

    private static final long serialVersionUID = 1L;

    private final String teks;
    private boolean terpilih;
    private transient Consumer<Boolean> saatUbah;

    public Centang(String teks) {
        this.teks = teks;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent kejadian) {
                setTerpilih(!terpilih);
            }
        });
    }

    public void saatUbah(Consumer<Boolean> pendengar) {
        this.saatUbah = pendengar;
    }

    public boolean isTerpilih() {
        return terpilih;
    }

    public void setTerpilih(boolean nilai) {
        if (this.terpilih == nilai) {
            return;
        }
        this.terpilih = nilai;
        repaint();
        if (saatUbah != null) {
            saatUbah.accept(nilai);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics ukuran = getFontMetrics(Gaya.teks());
        return new Dimension(24 + 10 + ukuran.stringWidth(teks), 26);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int sisi = 20;
        int atas = (getHeight() - sisi) / 2;
        p.setColor(Gaya.PANEL);
        p.fillRect(0, atas, sisi, sisi);
        p.setColor(Gaya.TINTA);
        p.fillRect(0, atas, sisi, 2);
        p.fillRect(0, atas + sisi - 2, sisi, 2);
        p.fillRect(0, atas, 2, sisi);
        p.fillRect(sisi - 2, atas, 2, sisi);
        if (terpilih) {
            p.setColor(Gaya.AKSEN);
            p.fillRect(3, atas + 3, sisi - 6, sisi - 6);
            Graphics2D q = (Graphics2D) p.create();
            q.translate(1, atas + 1);
            Ikon.CENTANG.gambar(q, sisi - 2, Gaya.TINTA);
            q.dispose();
        }
        p.setFont(Gaya.teks());
        p.setColor(Gaya.TINTA);
        FontMetrics ukuran = p.getFontMetrics();
        p.drawString(teks, sisi + 10, (getHeight() + ukuran.getAscent() - ukuran.getDescent()) / 2);
        p.dispose();
    }
}