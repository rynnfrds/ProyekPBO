package gui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.util.ArrayList;
import java.util.List;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Consumer;

/**
 * pemilih tanggal yang dibuat dengan java swing, dengan kalender bulanan pop-up
 * dan tombol cepat. menampilkan hari, tanggal, bulan, dan tahun.
 */
final class PilihTanggal extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] KEPALA_HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final Color TEKS_NONAKTIF = Gaya.TINTA_MUDA;

    private final boolean bolehKosong;
    private final String petunjukKosong;
    private final int lebar;

    private LocalDate tanggal;
    private LocalDate batasMaks;
    private YearMonth bulanTampil;
    private LocalDate tanggalFokus;
    private SelTanggal selFokus;
    private final JButton sebelum = buatTombolNav("<");
    private final JButton sesudah = buatTombolNav(">");
    private transient Consumer<LocalDate> saatUbah;

    private final TombolIsian tombolPilih = new TombolIsian();
    private final JPopupMenu popup = new JPopupMenu();
    private final JLabel labelBulan = new JLabel("", SwingConstants.CENTER);
    private final JPanel kisiHari = new JPanel(new GridLayout(6, 7, 2, 2));
    private final JPanel kakiPopup = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));

    private transient long terakhirTutup;

    PilihTanggal(LocalDate awal) {
        this(awal, false, "Pilih tanggal…", 280);
    }

    PilihTanggal(LocalDate awal, boolean bolehKosong, String petunjukKosong) {
        this(awal, bolehKosong, petunjukKosong, 280);
    }

    PilihTanggal(LocalDate awal, boolean bolehKosong, String petunjukKosong, int lebar) {
        super(new BorderLayout());
        this.bolehKosong = bolehKosong;
        this.petunjukKosong = petunjukKosong;
        this.lebar = lebar;
        this.tanggal = awal;
        this.bulanTampil = YearMonth.from(awal != null ? awal : LocalDate.now());

        setOpaque(false);
        add(tombolPilih, BorderLayout.CENTER);
        bangunPopup();
        perbaruiTampilanTombol();
    }

    private void bangunPopup() {
        popup.setBorder(BorderFactory.createLineBorder(Gaya.GARIS_KUAT, 1));
        popup.setBackground(Gaya.PANEL);
        popup.setFocusable(true);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBackground(Gaya.PANEL);
        isi.setBorder(Gaya.jarak(12, 12, 10, 12));

        sebelum.getAccessibleContext().setAccessibleName("Bulan sebelumnya");
        sesudah.getAccessibleContext().setAccessibleName("Bulan berikutnya");
        pasangTombolPopup(sebelum);
        pasangTombolPopup(sesudah);
        sebelum.addActionListener(e -> geserBulan(-1));
        sesudah.addActionListener(e -> geserBulan(1));

        labelBulan.setFont(Gaya.teksTebal());
        labelBulan.setForeground(Gaya.TINTA);

        JPanel kepala = new JPanel(new BorderLayout(6, 0));
        kepala.setOpaque(false);
        kepala.add(sebelum, BorderLayout.WEST);
        kepala.add(labelBulan, BorderLayout.CENTER);
        kepala.add(sesudah, BorderLayout.EAST);

        JPanel barisHari = new JPanel(new GridLayout(1, 7, 2, 0));
        barisHari.setOpaque(false);
        for (String nama : KEPALA_HARI) {
            JLabel lbl = new JLabel(nama, SwingConstants.CENTER);
            lbl.setFont(Gaya.labelKecil());
            lbl.setForeground(Gaya.TINTA_MUDA);
            barisHari.add(lbl);
        }

        kisiHari.setOpaque(false);

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setOpaque(false);
        tengah.add(barisHari);
        tengah.add(kisiHari);

        kakiPopup.setOpaque(false);
        kakiPopup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.GARIS),
                Gaya.jarak(8, 0, 0, 0)));

        isi.add(kepala, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);
        isi.add(kakiPopup, BorderLayout.SOUTH);
        popup.add(isi);

        popup.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                tombolPilih.repaint();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                terakhirTutup = System.currentTimeMillis();
                tombolPilih.repaint();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                terakhirTutup = System.currentTimeMillis();
                tombolPilih.repaint();
            }
        });
    }

    private void bukaPopup() {
        if (!isEnabled()) {
            return;
        }
        if (System.currentTimeMillis() - terakhirTutup < 150) {
            return;
        }
        LocalDate acuan = tanggal != null ? tanggal : (batasMaks != null && LocalDate.now().isAfter(batasMaks)
                ? batasMaks : LocalDate.now());
        tanggalFokus = acuan;
        bulanTampil = YearMonth.from(acuan);
        susunKalender();
        popup.show(this, 0, getHeight() + 4);
        SwingUtilities.invokeLater(() -> {
            if (popup.isVisible() && selFokus != null) {
                selFokus.requestFocusInWindow();
            }
        });
    }

    private void geserBulan(int delta) {
        pindahFokus(tanggalFokus.plusMonths(delta));
    }

    private void pindahFokus(LocalDate tujuan) {
        if (batasMaks != null && tujuan.isAfter(batasMaks)) {
            tujuan = batasMaks;
        }
        YearMonth bulanTujuan = YearMonth.from(tujuan);
        LocalDate fokusSebelumnya = tanggalFokus;
        tanggalFokus = tujuan;
        if (!bulanTujuan.equals(bulanTampil)) {
            bulanTampil = bulanTujuan;
            susunKalender();
        } else if (!tujuan.equals(fokusSebelumnya)) {
            for (Component komponen : kisiHari.getComponents()) {
                if (komponen instanceof SelTanggal sel) {
                    boolean fokus = sel.tgl.equals(tujuan);
                    sel.setFocusable(fokus);
                    if (fokus) {
                        selFokus = sel;
                    }
                }
            }
        }
        if (selFokus != null) {
            selFokus.requestFocusInWindow();
        }
    }

    private void pasangTombolPopup(JButton tombol) {
        pasangPintasan(tombol, KeyEvent.VK_ENTER, 0, tombol::doClick);
        pasangPintasan(tombol, KeyEvent.VK_ESCAPE, 0, this::tutupPopup);
        tombol.setFocusTraversalKeysEnabled(false);
        pasangPintasan(tombol, KeyEvent.VK_TAB, 0, () -> pindahKontrol(1));
        pasangPintasan(tombol, KeyEvent.VK_TAB, InputEvent.SHIFT_DOWN_MASK, () -> pindahKontrol(-1));
        tombol.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                tombol.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                tombol.repaint();
            }
        });
    }

    private void pindahKontrol(int arah) {
        List<Component> urutan = new ArrayList<>(List.of(sebelum, sesudah, selFokus));
        for (Component tombol : kakiPopup.getComponents()) {
            if (tombol.isEnabled()) {
                urutan.add(tombol);
            }
        }
        urutan.removeIf(tombol -> !tombol.isEnabled());
        int indeks = urutan.indexOf(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner());
        urutan.get(Math.floorMod(indeks + arah, urutan.size())).requestFocusInWindow();
    }

    private static void pasangPintasan(JButton tombol, int kode, int pengubah, Runnable aksi) {
        KeyStroke kunci = KeyStroke.getKeyStroke(kode, pengubah);
        tombol.getInputMap(WHEN_FOCUSED).put(kunci, kunci);
        tombol.getActionMap().put(kunci, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    private void susunKalender() {
        labelBulan.setText(Gaya.formatBulanTahun(bulanTampil));
        kisiHari.removeAll();
        selFokus = null;
        sesudah.setEnabled(batasMaks == null || bulanTampil.isBefore(YearMonth.from(batasMaks)));

        LocalDate awalBulan = bulanTampil.atDay(1);
        int geserAwal = awalBulan.getDayOfWeek().getValue() - 1;
        int totalHari = bulanTampil.lengthOfMonth();
        LocalDate hariIni = LocalDate.now();

        for (int sel = 0; sel < 42; sel++) {
            int hari = sel - geserAwal + 1;
            if (hari < 1 || hari > totalHari) {
                JLabel kosong = new JLabel();
                kosong.setPreferredSize(new Dimension(36, 32));
                kisiHari.add(kosong);
            } else {
                LocalDate tgl = bulanTampil.atDay(hari);
                boolean terpilih = tgl.equals(tanggal);
                boolean hariSekarang = tgl.equals(hariIni);
                boolean dilarang = batasMaks != null && tgl.isAfter(batasMaks);
                SelTanggal tombol = new SelTanggal(tgl, terpilih, hariSekarang, dilarang);
                if (tgl.equals(tanggalFokus)) {
                    selFokus = tombol;
                }
                kisiHari.add(tombol);
            }
        }

        kakiPopup.removeAll();
        kakiPopup.add(buatTombolCepat("Hari ini", hariIni));
        kakiPopup.add(buatTombolCepat("+3 hari", hariIni.plusDays(3)));
        kakiPopup.add(buatTombolCepat("+7 hari", hariIni.plusDays(7)));
        if (bolehKosong) {
            TombolCepat induk = new TombolCepat("Ikut induk", tanggal == null);
            induk.getAccessibleContext().setAccessibleDescription(
                    batasMaks == null ? null : Gaya.formatTanggalLengkap(batasMaks));
            pasangTombolPopup(induk);
            induk.addActionListener(e -> pilihTanggal(null));
            kakiPopup.add(induk);
        }

        kisiHari.revalidate();
        kisiHari.repaint();
        popup.pack();
    }

    private TombolCepat buatTombolCepat(String label, LocalDate tujuan) {
        boolean aktif = batasMaks == null || !tujuan.isAfter(batasMaks);
        TombolCepat tombol = new TombolCepat(label, tujuan.equals(tanggal));
        tombol.setEnabled(aktif);
        pasangTombolPopup(tombol);
        if (aktif) {
            tombol.addActionListener(e -> pilihTanggal(tujuan));
        }
        return tombol;
    }

    private void pilihTanggal(LocalDate baru) {
        setTanggal(baru);
        tutupPopup();
    }

    private void tutupPopup() {
        popup.setVisible(false);
        tombolPilih.requestFocusInWindow();
    }

    JButton tombolIsian() {
        return tombolPilih;
    }

    LocalDate getTanggal() {
        return tanggal;
    }

    void setTanggal(LocalDate tanggalBaru) {
        this.tanggal = tanggalBaru;
        if (tanggalBaru != null) {
            this.bulanTampil = YearMonth.from(tanggalBaru);
        }
        perbaruiTampilanTombol();
        if (saatUbah != null) {
            saatUbah.accept(tanggalBaru);
        }
    }

    void setBatasMaks(LocalDate batas) {
        this.batasMaks = batas;
        if (tanggal != null && batas != null && tanggal.isAfter(batas)) {
            setTanggal(bolehKosong ? null : batas);
        }
        perbaruiTampilanTombol();
    }

    void saatUbah(Consumer<LocalDate> pendengar) {
        this.saatUbah = pendengar;
    }

    @Override
    public void setEnabled(boolean aktif) {
        super.setEnabled(aktif);
        tombolPilih.setEnabled(aktif);
        if (!aktif && popup.isVisible()) {
            popup.setVisible(false);
        }
        perbaruiTampilanTombol();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(Math.max(lebar, tombolPilih.getMinimumSize().width), 34);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 34);
    }

    private void perbaruiTampilanTombol() {
        if (tanggal != null) {
            tombolPilih.setText(Gaya.formatTanggalLengkap(tanggal));
            tombolPilih.setKosong(false);
        } else {
            tombolPilih.setText(bolehKosong && batasMaks != null
                    ? Gaya.formatTanggalLengkap(batasMaks) + " · Ikut induk" : petunjukKosong);
            tombolPilih.getAccessibleContext().setAccessibleDescription(bolehKosong ? "Ikut deadline induk" : null);
            tombolPilih.setKosong(true);
        }
        if (tanggal != null) {
            tombolPilih.getAccessibleContext().setAccessibleDescription(null);
        }
        tombolPilih.setToolTipText(bolehKosong && tanggal == null ? "Ikut deadline induk" : tombolPilih.getText());
        tombolPilih.repaint();
    }

    private JButton buatTombolNav(String simbol) {
        JButton tombol = new JButton(simbol) {
            private static final long serialVersionUID = 1L;
            private transient boolean kena;

            {
                setFont(Gaya.monoTebal());
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        kena = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        kena = false;
                        repaint();
                    }
                });
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(32, 32);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int busur = Gaya.RADIUS_KECIL * 2;
                p.setColor(kena ? Gaya.HOVER : Gaya.PANEL);
                p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, busur, busur));
                p.setColor(isFocusOwner() ? Gaya.AKSEN : Gaya.GARIS_KUAT);
                p.setStroke(new BasicStroke(1f));
                p.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, busur, busur));
                p.setColor(isEnabled() ? Gaya.TINTA : Gaya.TINTA_MUDA);
                p.setFont(getFont());
                FontMetrics fm = p.getFontMetrics();
                p.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                p.dispose();
            }
        };
        return tombol;
    }

    private final class TombolIsian extends JButton {

        private static final long serialVersionUID = 1L;
        private transient boolean kena;
        private boolean kosong;

        TombolIsian() {
            setFont(Gaya.teksMedium());
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> bukaPopup());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    kena = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    kena = false;
                    repaint();
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN
                            || e.getKeyCode() == KeyEvent.VK_SPACE
                            || e.getKeyCode() == KeyEvent.VK_ENTER) {
                        bukaPopup();
                        e.consume();
                    }
                }
            });
        }

        void setKosong(boolean nilai) {
            this.kosong = nilai;
            setFont(nilai ? Gaya.teks() : Gaya.teksMedium());
        }

        @Override
        public void setEnabled(boolean aktif) {
            super.setEnabled(aktif);
            setCursor(aktif ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int busur = Gaya.RADIUS_KONTROL * 2;
            boolean aktif = isEnabled();
            boolean fokus = aktif && (isFocusOwner() || popup.isVisible());

            p.setColor(aktif ? Gaya.PANEL : Gaya.ABU);
            p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));

            p.setColor(!aktif ? Gaya.GARIS : (fokus ? Gaya.AKSEN : (kena ? Gaya.TINTA_MUDA : Gaya.GARIS_KUAT)));
            float tebal = fokus ? 1.5f : 1f;
            float geser = tebal / 2f;
            p.setStroke(new BasicStroke(tebal));
            p.draw(new RoundRectangle2D.Float(geser, geser, w - tebal, h - tebal, busur, busur));

            p.setFont(getFont());
            FontMetrics ukuran = p.getFontMetrics();
            Color warnaTeks = !aktif ? Gaya.TINTA_MUDA : (kosong ? Gaya.TINTA_MUDA : Gaya.TINTA);
            p.setColor(warnaTeks);
            String teks = getText() == null ? "" : getText();
            String teksTampil = BasicGraphicsUtils.getClippedString(this, ukuran, teks, Math.max(0, w - 46));
            p.drawString(teksTampil, 12, (h + ukuran.getAscent() - ukuran.getDescent()) / 2);

            int sisiIkon = 14;
            Graphics2D q = (Graphics2D) p.create();
            q.translate(w - 12 - sisiIkon, (h - sisiIkon) / 2);
            Ikon.KALENDER.gambar(q, sisiIkon,
                    !aktif ? Gaya.TINTA_MUDA : (fokus ? Gaya.AKSEN : Gaya.TINTA_SEKUNDER));
            q.dispose();
            p.dispose();
        }
    }

    private final class SelTanggal extends JButton {

        private static final long serialVersionUID = 1L;
        private final boolean terpilih;
        private final LocalDate tgl;
        private final boolean hariSekarang;
        private final boolean dilarang;
        private transient boolean kena;

        SelTanggal(LocalDate tgl, boolean terpilih, boolean hariSekarang, boolean dilarang) {
            super(String.valueOf(tgl.getDayOfMonth()));
            this.terpilih = terpilih;
            this.tgl = tgl;
            this.hariSekarang = hariSekarang;
            this.dilarang = dilarang;
            setFont(Gaya.monoTebal());
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setEnabled(!dilarang);
            setFocusable(!dilarang && tgl.equals(tanggalFokus));
            getAccessibleContext().setAccessibleName(Gaya.formatTanggalLengkap(tgl)
                    + (terpilih ? ", dipilih" : "") + (hariSekarang ? ", hari ini" : ""));
            if (!dilarang) {
                pasangTombolPopup(this);
                pasangPintasan(this, KeyEvent.VK_LEFT, 0, () -> pindahFokus(tgl.minusDays(1)));
                pasangPintasan(this, KeyEvent.VK_RIGHT, 0, () -> pindahFokus(tgl.plusDays(1)));
                pasangPintasan(this, KeyEvent.VK_UP, 0, () -> pindahFokus(tgl.minusWeeks(1)));
                pasangPintasan(this, KeyEvent.VK_DOWN, 0, () -> pindahFokus(tgl.plusWeeks(1)));
                pasangPintasan(this, KeyEvent.VK_HOME, 0, () -> pindahFokus(tgl.minusDays(tgl.getDayOfWeek().getValue() - 1)));
                pasangPintasan(this, KeyEvent.VK_END, 0, () -> pindahFokus(tgl.plusDays(7 - tgl.getDayOfWeek().getValue())));
                pasangPintasan(this, KeyEvent.VK_PAGE_UP, 0, () -> pindahFokus(tgl.minusMonths(1)));
                pasangPintasan(this, KeyEvent.VK_PAGE_DOWN, 0, () -> pindahFokus(tgl.plusMonths(1)));
            }
            setCursor(dilarang ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (!dilarang) {
                addActionListener(e -> pilihTanggal(tgl));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        kena = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        kena = false;
                        repaint();
                    }
                });
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(36, 32);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int busur = Gaya.RADIUS_KECIL * 2;

            if (terpilih) {
                p.setColor(Gaya.AKSEN);
                p.fill(new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, busur, busur));
            } else if (!dilarang && kena) {
                p.setColor(Gaya.HOVER);
                p.fill(new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, busur, busur));
            }

            if (hariSekarang && !terpilih) {
                p.setColor(Gaya.GARIS_TINTA);
                p.setStroke(new BasicStroke(1f));
                p.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, busur, busur));
            }

            if (isFocusOwner()) {
                p.setStroke(new BasicStroke(2f));
                p.setColor(terpilih ? Gaya.PANEL : Gaya.AKSEN);
                p.drawRoundRect(3, 3, w - 7, h - 7, busur, busur);
            }

            Color warnaTeks = terpilih ? Gaya.PANEL : (dilarang ? TEKS_NONAKTIF
                    : (hariSekarang ? Gaya.AKSEN_TEKS : Gaya.TINTA));
            p.setColor(warnaTeks);
            p.setFont(getFont());
            FontMetrics ukuran = p.getFontMetrics();
            p.drawString(getText(), (w - ukuran.stringWidth(getText())) / 2,
                    (h + ukuran.getAscent() - ukuran.getDescent()) / 2);
            p.dispose();
        }
    }

    private static final class TombolCepat extends JButton {

        private static final long serialVersionUID = 1L;
        private final boolean terpilih;
        private transient boolean kena;

        TombolCepat(String teks, boolean terpilih) {
            super(teks);
            this.terpilih = terpilih;
            setFont(Gaya.labelKecil());
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    kena = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    kena = false;
                    repaint();
                }
            });
        }

        @Override
        public void setEnabled(boolean aktif) {
            super.setEnabled(aktif);
            setCursor(aktif ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(getText()) + 14, 30);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int busur = Gaya.RADIUS_KECIL * 2;
            boolean aktif = isEnabled();

            p.setColor(!aktif ? Gaya.ABU : (terpilih ? Gaya.TERPILIH : (kena ? Gaya.HOVER : Gaya.PANEL_REDUP)));
            p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
            p.setColor(isFocusOwner() || terpilih ? Gaya.AKSEN : !aktif ? Gaya.GARIS : Gaya.GARIS_KUAT);
            p.setStroke(new BasicStroke(1f));
            p.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));

            p.setColor(!aktif ? TEKS_NONAKTIF : (terpilih ? Gaya.AKSEN_TEKS : Gaya.TINTA_SEKUNDER));
            p.setFont(getFont());
            FontMetrics fm = p.getFontMetrics();
            p.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h + fm.getAscent() - fm.getDescent()) / 2);
            p.dispose();
        }
    }
}
