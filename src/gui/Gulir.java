package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Mengganti scrollbar bawaan sistem dengan batang datar bergaris tegas. */
public final class Gulir {

    private Gulir() {
        throw new IllegalStateException("Class gulir tidak untuk diinstansiasi.");
    }

    public static JScrollPane bungkus(JComponent isi) {
        JScrollPane gulungan = new JScrollPane(isi);
        gulungan.setBorder(BorderFactory.createEmptyBorder());
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(true);
        gulungan.getViewport().setBackground(Gaya.PANEL);
        gulungan.getVerticalScrollBar().setUnitIncrement(18);
        pasang(gulungan.getVerticalScrollBar());
        pasang(gulungan.getHorizontalScrollBar());
        return gulungan;
    }

    public static void pasang(JScrollBar batang) {
        batang.setBackground(Gaya.ABU);
        batang.setPreferredSize(new Dimension(12, 12));
        batang.setUI(new BatangDatar());
        batang.setBorder(BorderFactory.createEmptyBorder());
    }

    private static final class BatangDatar extends BasicScrollBarUI {

        private static final long serialVersionUID = 1L;

        @Override
        protected void configureScrollBarColors() {
            thumbColor = Gaya.TINTA;
            trackColor = Gaya.ABU;
        }

        @Override
        protected JButton createDecreaseButton(int arah) {
            return tombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int arah) {
            return tombolKosong();
        }

        private JButton tombolKosong() {
            JButton tombol = new JButton();
            tombol.setPreferredSize(new Dimension(0, 0));
            tombol.setMinimumSize(new Dimension(0, 0));
            tombol.setMaximumSize(new Dimension(0, 0));
            return tombol;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent komponen, Rectangle jejak) {
            g.setColor(Gaya.ABU);
            g.fillRect(jejak.x, jejak.y, jejak.width, jejak.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent komponen, Rectangle ibu) {
            Graphics2D p = (Graphics2D) g.create();
            p.setColor(Gaya.TINTA);
            boolean tegak = komponen instanceof JScrollBar
                    && ((JScrollBar) komponen).getOrientation() == JScrollBar.VERTICAL;
            if (tegak) {
                p.fillRect(ibu.x + 2, ibu.y, ibu.width - 4, ibu.height);
            } else {
                p.fillRect(ibu.x, ibu.y + 2, ibu.width, ibu.height - 4);
            }
            p.dispose();
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(24, 24);
        }
    }

    /** Warna bantu untuk komponen yang tetap memakai scrollbar bawaan. */
    static Color warnaJejak() {
        return Gaya.ABU;
    }
}