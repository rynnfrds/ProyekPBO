package gui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Lembar panel bersudut tajam dengan garis tepi tipis 1px dan opsi garis tinta
 * tipis di sisi atas untuk menandai lembar utama atau kartu inspeksi.
 */
public class Kotak extends JPanel {

    private static final long serialVersionUID = 1L;

    private Color latar;
    private final int radius;
    private int tebal;
    private Color garis;
    private Color garisAtas;
    private int tebalAtas;

    public Kotak(LayoutManager susunan) {
        this(susunan, Gaya.PANEL, Gaya.RADIUS_PANEL, Gaya.TEBAL, Gaya.GARIS);
    }

    public Kotak(LayoutManager susunan, Color latar, int radius) {
        this(susunan, latar, radius, Gaya.TEBAL, Gaya.GARIS);
    }

    public Kotak(LayoutManager susunan, Color latar, int radius, int tebal, Color garis) {
        super(susunan);
        this.latar = latar;
        this.radius = Math.max(0, radius);
        this.tebal = Math.max(0, tebal);
        this.garis = garis;
    }

    @Override
    public boolean isOpaque() {
        return false;
    }

    public int getRadius() {
        return radius;
    }

    public void setLatar(Color warna) {
        this.latar = warna;
        repaint();
    }

    public void setBingkai(Color latar, int tebal, Color garis) {
        this.latar = latar;
        this.tebal = Math.max(0, tebal);
        this.garis = garis;
        repaint();
    }

    /** Menambahkan aturan tinta tipis di bagian atas panel sebagai penekanan editorial. */
    public void setGarisAtas(Color warna, int tebal) {
        this.garisAtas = warna;
        this.tebalAtas = Math.max(0, tebal);
        repaint();
    }

    public Color getLatar() {
        return latar;
    }

    @Override
    protected void paintComponent(Graphics g) {
        int lebar = getWidth();
        int tinggi = getHeight();
        if (lebar <= 0 || tinggi <= 0 || latar == null) {
            return;
        }
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(latar);
        int busur = radius * 2;
        if (radius > 0) {
            p.fill(new RoundRectangle2D.Float(0, 0, lebar, tinggi, busur, busur));
        } else {
            p.fillRect(0, 0, lebar, tinggi);
        }
        p.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        if (radius <= 0) {
            super.paintChildren(g);
            return;
        }
        int lebar = getWidth();
        int tinggi = getHeight();
        int sisip = Math.min(tebal, 2);
        int busurDalam = Math.max(0, (radius - sisip) * 2);
        Graphics2D q = (Graphics2D) g.create();
        q.clip(new RoundRectangle2D.Float(sisip, sisip,
                Math.max(0, lebar - sisip * 2), Math.max(0, tinggi - sisip * 2), busurDalam, busurDalam));
        super.paintChildren(q);
        q.dispose();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        int lebar = getWidth();
        int tinggi = getHeight();
        if (tebalAtas > 0 && garisAtas != null && lebar > 0 && tinggi > 0) {
            Graphics2D q = (Graphics2D) g.create();
            q.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (radius > 0) {
                int busur = radius * 2;
                q.clip(new RoundRectangle2D.Float(0, 0, lebar, tinggi, busur, busur));
            }
            q.setColor(garisAtas);
            q.fillRect(0, 0, lebar, tebalAtas);
            q.dispose();
        }
        if (tebal <= 0 || garis == null || lebar <= tebal || tinggi <= tebal) {
            return;
        }
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(garis);
        p.setStroke(new BasicStroke(tebal));
        float geser = tebal / 2f;
        int busur = radius * 2;
        if (radius > 0) {
            p.draw(new RoundRectangle2D.Float(geser, geser, lebar - tebal, tinggi - tebal, busur, busur));
        } else {
            p.drawRect(0, 0, lebar - tebal, tinggi - tebal);
        }
        p.dispose();
    }
}
