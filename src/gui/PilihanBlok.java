package gui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JRadioButton;
import javax.swing.JPanel;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Kontrol segmen pilihan tunggal di atas jalur perkamen hangat. Pilihan aktif
 * tampil sebagai kartu kertas terangkat berbingkai hairline.
 */
public final class PilihanBlok extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color JALUR = Gaya.PANEL_REDUP;
    private static final Color HOVER_SEGMEN = Gaya.HOVER;

    private final transient List<TombolSegmen> tombol = new ArrayList<>();
    private final ButtonGroup grup = new ButtonGroup();
    private transient Consumer<Integer> saatUbah;
    private int terpilih = -1;

    public PilihanBlok() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);
        setBorder(Gaya.jarak(3, 3, 3, 3));
    }

    public void tambah(String teks, Ikon ikon) {
        final int indeks = tombol.size();
        TombolSegmen segmen = new TombolSegmen(teks, ikon);
        segmen.addActionListener(e -> pilih(indeks, true));
        if (!tombol.isEmpty()) {
            add(Box.createHorizontalStrut(2));
        }
        tombol.add(segmen);
        grup.add(segmen);
        add(segmen);
        if (terpilih < 0) {
            pilih(0, false);
        }
    }

    /** Dipanggil setiap kali pilihan berubah karena klik pengguna. */
    public void saatUbah(Consumer<Integer> pendengar) {
        this.saatUbah = pendengar;
    }

    public void pilih(int indeks) {
        pilih(indeks, true);
    }

    private void pilih(int indeks, boolean beriTahu) {
        if (indeks < 0 || indeks >= tombol.size()) {
            return;
        }
        terpilih = indeks;
        for (int i = 0; i < tombol.size(); i++) {
            tombol.get(i).setAktif(i == indeks);
        }
        if (beriTahu && saatUbah != null) {
            saatUbah.accept(indeks);
        }
    }

    void kosongkanPilihan() {
        terpilih = -1;
        grup.clearSelection();
        for (TombolSegmen segmen : tombol) {
            segmen.setAktif(false);
        }
    }

    public int getTerpilih() {
        return terpilih;
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int busur = Gaya.RADIUS_KONTROL * 2;
        p.setColor(JALUR);
        p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
        p.setColor(Gaya.GARIS);
        p.setStroke(new BasicStroke(1f));
        p.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
        p.dispose();
    }

    private static final class TombolSegmen extends JRadioButton {

        private static final long serialVersionUID = 1L;
        private static final int IKON_SISI = 13;
        private static final int JARAK_IKON = 6;

        private final transient Ikon ikon;
        private transient boolean kena;

        TombolSegmen(String teks, Ikon ikon) {
            super(teks);
            this.ikon = ikon;
            setFont(Gaya.teksMedium());
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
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

        void setAktif(boolean nilai) {
            if (nilai) {
                setSelected(true);
            }
            setFont(nilai ? Gaya.teksTebal() : Gaya.teksMedium());
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics ukuran = getFontMetrics(Gaya.teksTebal());
            int ruangIkon = ikon == null ? 0 : IKON_SISI + JARAK_IKON;
            return new Dimension(ukuran.stringWidth(getText()) + ruangIkon + 22, 28);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int busur = Gaya.RADIUS_KECIL * 2;
            if (isSelected()) {
                p.setColor(Gaya.PANEL);
                p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
                p.setColor(Gaya.GARIS_KUAT);
                p.setStroke(new BasicStroke(1f));
                p.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
            } else if (kena) {
                p.setColor(HOVER_SEGMEN);
                p.fill(new RoundRectangle2D.Float(0, 0, w, h, busur, busur));
            }

            if (isFocusOwner()) {
                p.setColor(Gaya.AKSEN);
                p.setStroke(new BasicStroke(1.5f));
                p.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, busur, busur));
            }

            Color warnaTeks = isSelected() ? Gaya.TINTA : Gaya.TINTA_SEKUNDER;
            Color warnaIkon = isSelected() ? Gaya.AKSEN : Gaya.TINTA_MUDA;
            p.setFont(getFont());
            FontMetrics ukuran = p.getFontMetrics();
            int ruangIkon = ikon == null ? 0 : IKON_SISI + JARAK_IKON;
            int total = ukuran.stringWidth(getText()) + ruangIkon;
            int awal = (w - total) / 2;
            if (ikon != null) {
                Graphics2D q = (Graphics2D) p.create();
                q.translate(awal, (h - IKON_SISI) / 2);
                ikon.gambar(q, IKON_SISI, warnaIkon);
                q.dispose();
            }
            p.setColor(warnaTeks);
            p.drawString(getText(), awal + ruangIkon, (h + ukuran.getAscent() - ukuran.getDescent()) / 2);
            p.dispose();
        }
    }
}
