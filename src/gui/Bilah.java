package gui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

/**
 * Aturan progres datar bergaya garis cetak editorial: jejak krem batu dengan
 * garis isi tinta tajam berujung siku tanpa bentuk pil.
 */
public final class Bilah extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final Color JEJAK = Gaya.GARIS;

    private double nilai;
    private final Color isi;
    private final int tinggi;

    public Bilah(Color isi, int tinggi) {
        this.isi = isi;
        this.tinggi = Math.max(2, tinggi);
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
        int lebar = getWidth();
        int t = this.tinggi;
        if (lebar <= 2 || t <= 1) {
            return;
        }
        int atas = (getHeight() - t) / 2;
        g.setColor(JEJAK);
        g.fillRect(0, atas, lebar, t);

        if (nilai > 0) {
            int lebarIsi = Math.max(t, (int) Math.round(lebar * nilai));
            g.setColor(isi);
            g.fillRect(0, atas, Math.min(lebar, lebarIsi), t);
        }
    }
}
