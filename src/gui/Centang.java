package gui;

import javax.swing.JCheckBox;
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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/** Kotak centang cetak: latar kertas dengan bingkai tajam, terisi tinta karbon saat dicentang. */
public final class Centang extends JCheckBox {

    private static final long serialVersionUID = 1L;
    private static final Color GARIS_DIAM = Gaya.TINTA_MUDA;
    private static final Color GARIS_HOVER = Gaya.TINTA_SEKUNDER;

    private transient boolean kena;
    private transient Consumer<Boolean> saatUbah;

    public Centang(String teks) {
        super(teks);
        setFont(Gaya.teks());
        setAlignmentX(LEFT_ALIGNMENT);
        setFocusPainted(false);
        addItemListener(e -> {
            if (saatUbah != null) {
                saatUbah.accept(isSelected());
            }
        });
        setOpaque(false);
        setFocusable(true);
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
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent kejadian) {
                if (isEnabled() && kejadian.getKeyCode() == KeyEvent.VK_ENTER) {
                    doClick();
                    kejadian.consume();
                }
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

    public void saatUbah(Consumer<Boolean> pendengar) {
        this.saatUbah = pendengar;
    }

    public boolean isTerpilih() {
        return isSelected();
    }

    public void setTerpilih(boolean nilai) {
        setSelected(nilai);
    }

    @Override
    public void setEnabled(boolean aktif) {
        super.setEnabled(aktif);
        setFocusable(aktif);
        setCursor(aktif ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics ukuran = getFontMetrics(Gaya.teks());
        return new Dimension(18 + 10 + ukuran.stringWidth(getText()) + 4, 26);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int sisi = 18;
        int kiri = 2;
        int atas = (getHeight() - sisi) / 2;
        boolean aktif = isEnabled();
        float busur = 6f;

        if (isSelected()) {
            p.setColor(aktif ? Gaya.TINTA : Gaya.GARIS_KUAT);
            p.fill(new RoundRectangle2D.Float(kiri, atas, sisi, sisi, busur, busur));
            Graphics2D q = (Graphics2D) p.create();
            q.translate(kiri + 1, atas + 1);
            Ikon.CENTANG.gambar(q, sisi - 2, Gaya.PANEL);
            q.dispose();
        } else {
            p.setColor(aktif ? Gaya.PANEL : Gaya.ABU);
            p.fill(new RoundRectangle2D.Float(kiri + 0.5f, atas + 0.5f, sisi - 1f, sisi - 1f, busur, busur));
            p.setColor(!aktif ? Gaya.GARIS : (kena ? GARIS_HOVER : GARIS_DIAM));
            p.setStroke(new BasicStroke(1.25f));
            p.draw(new RoundRectangle2D.Float(kiri + 0.75f, atas + 0.75f, sisi - 1.5f, sisi - 1.5f, busur, busur));
        }

        if (isFocusOwner() && aktif) {
            p.setColor(Gaya.AKSEN);
            p.setStroke(new BasicStroke(1.5f));
            p.draw(new RoundRectangle2D.Float(0.5f, Math.max(0.5f, atas - 1.5f),
                    sisi + 3f, sisi + 3f, busur + 2f, busur + 2f));
        }

        p.setFont(Gaya.teks());
        p.setColor(aktif ? Gaya.TINTA : Gaya.TINTA_MUDA);
        FontMetrics ukuran = p.getFontMetrics();
        p.drawString(getText(), kiri + sisi + 10, (getHeight() + ukuran.getAscent() - ukuran.getDescent()) / 2);
        p.dispose();
    }
}
