package gui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Bilah progres bergaya blok: bingkai tebal, jejak abu, isi penuh warna. Jejak
 * tetap terlihat saat nilainya nol supaya bentuk bilahnya masih terbaca.
 */
public final class Bilah extends JComponent {

    private static final long serialVersionUID = 1L;

    private double nilai;
    private final Color isi;
    private final int tinggi;

    public Bilah(Color isi, int tinggi) {
        this.isi = isi;
        this.tinggi = tinggi;
    }

    public void pasangNilai(double nilaiBaru) {
        this.nilai = Math.max(0, Math.min(1, nilaiBaru));
        repaint();
    }

    @Override
    public boolean isOpaque() {
        return false;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, tinggi);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, tinggi);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        int lebar = getWidth();
        int tebal = this.tinggi;
        if (lebar <= 4 || tebal <= 4) {
            p.dispose();
            return;
        }
        p.setColor(Gaya.ABU);
        p.fillRect(0, 0, lebar, tebal);
        p.setColor(isi);
        p.fillRect(2, 2, (int) Math.round((lebar - 4) * nilai), tebal - 4);
        p.setColor(Gaya.TINTA);
        p.fillRect(0, 0, lebar, 2);
        p.fillRect(0, tebal - 2, lebar, 2);
        p.fillRect(0, 0, 2, tebal);
        p.fillRect(lebar - 2, 0, 2, tebal);
        p.dispose();
    }
}