package gui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/**
 * Panel bergaris tebal dengan bayangan blok. Dipakai sebagai wadah utama supaya
 * seluruh layar memakai satu bahasa bentuk.
 */
public class Kotak extends JPanel {

    private static final long serialVersionUID = 1L;

    private Color latar;
    private final int bayang;
    private final int tebal;
    private final Color garis;

    public Kotak(LayoutManager susunan) {
        this(susunan, Gaya.PANEL, Gaya.BAYANG, Gaya.TEBAL, Gaya.TINTA);
    }

    public Kotak(LayoutManager susunan, Color latar, int bayang) {
        this(susunan, latar, bayang, Gaya.TEBAL, Gaya.TINTA);
    }

    public Kotak(LayoutManager susunan, Color latar, int bayang, int tebal, Color garis) {
        super(susunan);
        this.latar = latar;
        this.bayang = bayang;
        this.tebal = tebal;
        this.garis = garis;
    }

    @Override
    public boolean isOpaque() {
        return false;
    }

    public int getBayang() {
        return bayang;
    }

    public void setLatar(Color warna) {
        this.latar = warna;
        repaint();
    }

    public Color getLatar() {
        return latar;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        int lebar = getWidth() - bayang;
        int tinggi = getHeight() - bayang;
        if (lebar <= 0 || tinggi <= 0) {
            p.dispose();
            return;
        }
        if (bayang > 0) {
            p.setColor(garis);
            p.fillRect(bayang, bayang, lebar, tinggi);
        }
        p.setColor(latar);
        p.fillRect(0, 0, lebar, tinggi);
        p.setColor(garis);
        p.fillRect(0, 0, lebar, tebal);
        p.fillRect(0, tinggi - tebal, lebar, tebal);
        p.fillRect(0, 0, tebal, tinggi);
        p.fillRect(lebar - tebal, 0, tebal, tinggi);
        p.dispose();
    }
}