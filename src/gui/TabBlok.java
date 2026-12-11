package gui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.util.ArrayList;
import java.util.List;

/** Tab garis bawah rata kiri penuh dengan penunjuk tinta vermilion pada tab aktif. */
public final class TabBlok extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel isi = new JPanel(new BorderLayout());
    private final JPanel kepala = new JPanel() {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Gaya.GARIS);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
        }
    };
    private final transient List<TombolTab> tombol = new ArrayList<>();
    private final transient List<Component> pemisah = new ArrayList<>();
    private final transient List<JComponent> halaman = new ArrayList<>();
    private int terpilih = -1;

    public TabBlok() {
        super(new BorderLayout(0, 12));
        setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.X_AXIS));
        kepala.setOpaque(false);
        isi.setOpaque(false);
        add(kepala, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    public void tambahTab(String judul, Ikon ikon, JComponent komponen) {
        final int indeks = tombol.size();
        TombolTab tombolTab = new TombolTab(judul, ikon);
        tombolTab.addActionListener(e -> pilih(indeks));
        Component jarak = tombol.isEmpty() ? null : Box.createHorizontalStrut(20);
        if (jarak != null) {
            kepala.add(jarak);
        }
        pemisah.add(jarak);
        tombol.add(tombolTab);
        kepala.add(tombolTab);
        halaman.add(komponen);
        if (terpilih < 0) {
            pilih(0);
        }
    }

    public void pilih(int indeks) {
        if (indeks < 0 || indeks >= tombol.size()) {
            return;
        }
        terpilih = indeks;
        for (int i = 0; i < tombol.size(); i++) {
            tombol.get(i).setAktif(i == indeks);
        }
        isi.removeAll();
        isi.add(halaman.get(indeks), BorderLayout.CENTER);
        isi.revalidate();
        isi.repaint();
    }

    /**
     * Menyembunyikan atau memunculkan satu tab tanpa mengubah pilihan aktif,
     * dipakai saat tab anggota hanya relevan untuk tugas kelompok.
     */
    public void tampilkanTab(int indeks, boolean tampil) {
        if (indeks < 0 || indeks >= tombol.size()) {
            return;
        }
        tombol.get(indeks).setVisible(tampil);
        Component jarak = pemisah.get(indeks);
        if (jarak != null) {
            jarak.setVisible(tampil);
        }
        kepala.revalidate();
        kepala.repaint();
    }

    /** Mengubah label salah satu tab secara langsung, misalnya untuk menampilkan jumlah item. */
    public void setJudul(int indeks, String judul) {
        if (indeks < 0 || indeks >= tombol.size()) {
            return;
        }
        tombol.get(indeks).setText(judul);
        kepala.revalidate();
        kepala.repaint();
    }

    public int indeksTerpilih() {
        return terpilih;
    }

    public int jumlahTab() {
        return tombol.size();
    }

    private static final class TombolTab extends JButton {

        private static final long serialVersionUID = 1L;
        private static final int IKON_SISI = 14;
        private static final int JARAK_IKON = 6;

        private final transient Ikon ikon;
        private boolean aktif;
        private transient boolean kena;

        TombolTab(String teks, Ikon ikon) {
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
            this.aktif = nilai;
            setFont(nilai ? Gaya.teksTebal() : Gaya.teksMedium());
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics ukuran = getFontMetrics(Gaya.teksTebal());
            int ruangIkon = ikon == null ? 0 : IKON_SISI + JARAK_IKON;
            return new Dimension(ukuran.stringWidth(getText()) + ruangIkon + 4, 34);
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

            Color warnaTeks = aktif ? Gaya.TINTA : (kena ? Gaya.TINTA_SEKUNDER : Gaya.TINTA_MUDA);
            Color warnaIkon = aktif ? Gaya.AKSEN : Gaya.TINTA_MUDA;
            p.setFont(getFont());
            FontMetrics ukuran = p.getFontMetrics();
            int ruangIkon = ikon == null ? 0 : IKON_SISI + JARAK_IKON;
            int total = ukuran.stringWidth(getText()) + ruangIkon;
            int awal = Math.max(0, (w - total) / 2);
            if (ikon != null) {
                Graphics2D q = (Graphics2D) p.create();
                q.translate(awal, (h - IKON_SISI) / 2 - 1);
                ikon.gambar(q, IKON_SISI, warnaIkon);
                q.dispose();
            }
            p.setColor(warnaTeks);
            p.drawString(getText(), awal + ruangIkon, (h + ukuran.getAscent() - ukuran.getDescent()) / 2 - 1);

            if (aktif) {
                p.setColor(Gaya.AKSEN);
                p.fillRect(0, h - 2, w, 2);
            } else if (isFocusOwner()) {
                p.setColor(Gaya.GARIS_KUAT);
                p.fillRect(0, h - 2, w, 2);
            }
            p.dispose();
        }
    }
}
