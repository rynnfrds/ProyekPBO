package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** mengganti bilah gulir bawaan sistem dengan batang tipis berwarna hangat yang menyatu dengan kertas. */
public final class Gulir {

    private static final Color WARNA_BATANG = new Color(0x82786B);

    private Gulir() {
        throw new IllegalStateException("Class gulir tidak untuk diinstansiasi.");
    }

    public static JScrollPane bungkus(JComponent isi) {
        JScrollPane gulungan = new JScrollPane(isi);
        gulungan.setUI(new BasicScrollPaneUI());
        gulungan.setBorder(BorderFactory.createEmptyBorder());
        gulungan.setViewportBorder(null);
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(true);
        gulungan.getViewport().setBackground(Gaya.PANEL);
        gulungan.getVerticalScrollBar().setUnitIncrement(18);
        pasang(gulungan.getVerticalScrollBar());
        pasang(gulungan.getHorizontalScrollBar());
        return gulungan;
    }

    public static void pasang(JScrollBar batang) {
        batang.setOpaque(false);
        batang.setPreferredSize(new Dimension(14, 14));
        batang.setUI(new BatangDatar());
        batang.setBorder(BorderFactory.createEmptyBorder());
    }

    private static final class BatangDatar extends BasicScrollBarUI {

        private static final long serialVersionUID = 1L;

        @Override
        protected void configureScrollBarColors() {
            thumbColor = WARNA_BATANG;
            trackColor = Gaya.PANEL;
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
            // jalur ini dibiarkan transparan supaya menyatu dengan panel induk.
        }

        @Override
        protected void paintThumb(Graphics g, JComponent komponen, Rectangle ibu) {
            if (ibu.width <= 0 || ibu.height <= 0) {
                return;
            }
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(WARNA_BATANG);
            boolean tegak = komponen instanceof JScrollBar
                    && ((JScrollBar) komponen).getOrientation() == JScrollBar.VERTICAL;
            if (tegak) {
                int w = Math.max(4, ibu.width - 2);
                int busur = Math.min(4, w);
                p.fill(new RoundRectangle2D.Float(ibu.x + 1, ibu.y + 2, w, Math.max(8, ibu.height - 4), busur, busur));
            } else {
                int h = Math.max(4, ibu.height - 2);
                int busur = Math.min(4, h);
                p.fill(new RoundRectangle2D.Float(ibu.x + 2, ibu.y + 1, Math.max(8, ibu.width - 4), h, busur, busur));
            }
            p.dispose();
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(24, 24);
        }
    }
}
