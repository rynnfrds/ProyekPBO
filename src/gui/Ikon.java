package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * Ikon digambar sendiri dengan Graphics2D supaya bentuknya satu keluarga:
 * garis tebal, ujung membulat, tanpa berkas gambar dan tanpa karakter unicode.
 */
public enum Ikon {
    TAMBAH, HAPUS, UNDO, REDO, PANAH_KANAN, PANAH_BAWAH, CENTANG, SILANG, JAM, ORANG,
    LAPISAN, TARGET, PENSIL, TITIK, MINIM, KALENDER;

    /** Menggambar ikon ke dalam kotak bersisi tertentu. */
    public void gambar(Graphics2D g, int sisi, Color warna) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        p.setColor(warna);
        float tebal = Math.max(1.5f, sisi * 0.095f);
        p.setStroke(new BasicStroke(tebal, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (this) {
            case TAMBAH:
                p.drawLine(5 * sisi / 20, 10 * sisi / 20, 15 * sisi / 20, 10 * sisi / 20);
                p.drawLine(10 * sisi / 20, 5 * sisi / 20, 10 * sisi / 20, 15 * sisi / 20);
                break;
            case HAPUS:
                p.drawLine(6 * sisi / 20, 6 * sisi / 20, 14 * sisi / 20, 6 * sisi / 20);
                p.drawLine(8 * sisi / 20, 6 * sisi / 20, 8 * sisi / 20, 4 * sisi / 20);
                p.drawLine(12 * sisi / 20, 6 * sisi / 20, 12 * sisi / 20, 4 * sisi / 20);
                p.drawLine(8 * sisi / 20, 4 * sisi / 20, 12 * sisi / 20, 4 * sisi / 20);
                Path2D wadah = new Path2D.Float();
                wadah.moveTo(7 * sisi / 20.0, 6 * sisi / 20.0);
                wadah.lineTo(8 * sisi / 20.0, 16 * sisi / 20.0);
                wadah.lineTo(12 * sisi / 20.0, 16 * sisi / 20.0);
                wadah.lineTo(13 * sisi / 20.0, 6 * sisi / 20.0);
                p.draw(wadah);
                p.drawLine(9 * sisi / 20, 9 * sisi / 20, 9 * sisi / 20, 13 * sisi / 20);
                p.drawLine(11 * sisi / 20, 9 * sisi / 20, 11 * sisi / 20, 13 * sisi / 20);
                break;
            case UNDO:
                p.draw(new Arc2D.Float(5 * sisi / 20f, 6 * sisi / 20f, 10 * sisi / 20f, 10 * sisi / 20f,
                        30, 240, Arc2D.OPEN));
                p.drawLine(6 * sisi / 20, 6 * sisi / 20, 6 * sisi / 20, 10 * sisi / 20);
                p.drawLine(6 * sisi / 20, 6 * sisi / 20, 10 * sisi / 20, 6 * sisi / 20);
                break;
            case REDO:
                p.draw(new Arc2D.Float(5 * sisi / 20f, 6 * sisi / 20f, 10 * sisi / 20f, 10 * sisi / 20f,
                        -90, 240, Arc2D.OPEN));
                p.drawLine(15 * sisi / 20, 6 * sisi / 20, 15 * sisi / 20, 10 * sisi / 20);
                p.drawLine(15 * sisi / 20, 6 * sisi / 20, 11 * sisi / 20, 6 * sisi / 20);
                break;
            case PANAH_KANAN:
                p.drawLine(8 * sisi / 20, 5 * sisi / 20, 12 * sisi / 20, 10 * sisi / 20);
                p.drawLine(12 * sisi / 20, 10 * sisi / 20, 8 * sisi / 20, 15 * sisi / 20);
                break;
            case PANAH_BAWAH:
                p.drawLine(6 * sisi / 20, 8 * sisi / 20, 10 * sisi / 20, 12 * sisi / 20);
                p.drawLine(10 * sisi / 20, 12 * sisi / 20, 14 * sisi / 20, 8 * sisi / 20);
                break;
            case CENTANG:
                p.drawLine(5 * sisi / 20, 10 * sisi / 20, 9 * sisi / 20, 14 * sisi / 20);
                p.drawLine(9 * sisi / 20, 14 * sisi / 20, 15 * sisi / 20, 6 * sisi / 20);
                break;
            case SILANG:
                p.drawLine(6 * sisi / 20, 6 * sisi / 20, 14 * sisi / 20, 14 * sisi / 20);
                p.drawLine(14 * sisi / 20, 6 * sisi / 20, 6 * sisi / 20, 14 * sisi / 20);
                break;
            case JAM:
                p.draw(new Ellipse2D.Float(5 * sisi / 20f, 5 * sisi / 20f, 10 * sisi / 20f, 10 * sisi / 20f));
                p.drawLine(10 * sisi / 20, 10 * sisi / 20, 10 * sisi / 20, 6 * sisi / 20);
                p.drawLine(10 * sisi / 20, 10 * sisi / 20, 13 * sisi / 20, 11 * sisi / 20);
                break;
            case ORANG:
                p.draw(new Ellipse2D.Float(8 * sisi / 20f, 4 * sisi / 20f, 4 * sisi / 20f, 4 * sisi / 20f));
                p.draw(new Arc2D.Float(5 * sisi / 20f, 9 * sisi / 20f, 10 * sisi / 20f, 9 * sisi / 20f,
                        0, 180, Arc2D.OPEN));
                break;
            case LAPISAN:
                p.drawLine(4 * sisi / 20, 8 * sisi / 20, 10 * sisi / 20, 5 * sisi / 20);
                p.drawLine(10 * sisi / 20, 5 * sisi / 20, 16 * sisi / 20, 8 * sisi / 20);
                p.drawLine(4 * sisi / 20, 12 * sisi / 20, 10 * sisi / 20, 9 * sisi / 20);
                p.drawLine(10 * sisi / 20, 9 * sisi / 20, 16 * sisi / 20, 12 * sisi / 20);
                p.drawLine(4 * sisi / 20, 16 * sisi / 20, 10 * sisi / 20, 13 * sisi / 20);
                p.drawLine(10 * sisi / 20, 13 * sisi / 20, 16 * sisi / 20, 16 * sisi / 20);
                break;
            case TARGET:
                p.draw(new Ellipse2D.Float(4 * sisi / 20f, 4 * sisi / 20f, 12 * sisi / 20f, 12 * sisi / 20f));
                p.fill(new Ellipse2D.Float(8 * sisi / 20f, 8 * sisi / 20f, 4 * sisi / 20f, 4 * sisi / 20f));
                break;
            case PENSIL:
                p.drawLine(5 * sisi / 20, 15 * sisi / 20, 14 * sisi / 20, 6 * sisi / 20);
                p.drawLine(5 * sisi / 20, 15 * sisi / 20, 4 * sisi / 20, 16 * sisi / 20);
                p.drawLine(4 * sisi / 20, 16 * sisi / 20, 7 * sisi / 20, 15 * sisi / 20);
                break;
            case TITIK:
                p.fill(new Ellipse2D.Float(7 * sisi / 20f, 7 * sisi / 20f, 6 * sisi / 20f, 6 * sisi / 20f));
                break;
            case MINIM:
                p.drawLine(5 * sisi / 20, 14 * sisi / 20, 15 * sisi / 20, 14 * sisi / 20);
                break;
            case KALENDER:
                p.drawRect(5 * sisi / 20, 6 * sisi / 20, 10 * sisi / 20, 9 * sisi / 20);
                p.drawLine(5 * sisi / 20, 9 * sisi / 20, 15 * sisi / 20, 9 * sisi / 20);
                p.drawLine(8 * sisi / 20, 4 * sisi / 20, 8 * sisi / 20, 7 * sisi / 20);
                p.drawLine(12 * sisi / 20, 4 * sisi / 20, 12 * sisi / 20, 7 * sisi / 20);
                break;
            default:
                break;
        }
        p.dispose();
    }
}