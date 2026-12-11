package gui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Locale;

/**
 * Token visual terpusat bergaya Editorial Ink & Paper:
 * rel arang gelap di kiri, meja kertas gading hangat di kanan,
 * garis tipis presisi, sudut cetak tajam, dan satu aksen tinta vermilion.
 */
public final class Gaya {

    // Rel sidebar arang hangat.
    public static final Color REL = new Color(0x1A1916);
    public static final Color REL_HOVER = new Color(0x23211D);
    public static final Color REL_AKTIF = new Color(0x2B2823);
    public static final Color REL_GARIS = new Color(0x332F29);
    public static final Color REL_GARIS_AKTIF = new Color(0x4A443B);
    public static final Color REL_TEKS = new Color(0xF4F0E8);
    public static final Color REL_SEKUNDER = new Color(0xC2BAB0);
    public static final Color REL_MUDA = new Color(0x948B7E);
    public static final Color SIDEBAR = REL;

    // Permukaan kertas hangat.
    public static final Color KERTAS = new Color(0xF5F1E8);
    public static final Color PANEL = new Color(0xFDFBF7);
    public static final Color PANEL_REDUP = new Color(0xEDE7DB);
    public static final Color HOVER = new Color(0xEAE3D5);
    public static final Color TERPILIH = new Color(0xF1E6D6);
    public static final Color ABU = new Color(0xEAE4D9);

    // Garis struktur cetak (hairline dan aturan tinta).
    public static final Color GARIS = new Color(0xDCD4C6);
    public static final Color GARIS_KUAT = new Color(0xB8AE9C);
    public static final Color GARIS_TINTA = new Color(0x23201C);
    public static final Color GARIS_TABEL = new Color(0xECE6DA);

    // Tiga peran teks tinta pada kertas hangat (kontras >= 4.5:1).
    public static final Color TINTA = new Color(0x181613);
    public static final Color TINTA_SEKUNDER = new Color(0x4D473E);
    public static final Color TINTA_MUDA = new Color(0x665E52);

    // Satu warna aksen: tinta stempel vermilion.
    public static final Color AKSEN = new Color(0xB53822);
    public static final Color AKSEN_HOVER = new Color(0x992D1A);
    public static final Color AKSEN_TEKAN = new Color(0x7D2313);
    public static final Color AKSEN_LEMBUT = new Color(0xF7E6E2);
    public static final Color AKSEN_TEKS = new Color(0x992D1A);

    // Warna semantik yang diselaraskan ke palet Ink & Paper.
    public static final Color MERAH = new Color(0xB53822);
    public static final Color MERAH_LEMBUT = new Color(0xF9EAE6);
    public static final Color MERAH_GARIS = new Color(0xDFB5AB);
    public static final Color MERAH_TEKS = new Color(0x8C2414);

    public static final Color KUNING = new Color(0x9A6408);
    public static final Color KUNING_LEMBUT = new Color(0xF7EED8);
    public static final Color KUNING_GARIS = new Color(0xDFC68E);
    public static final Color KUNING_TEKS = new Color(0x754A04);

    public static final Color HIJAU = new Color(0x2E6444);
    public static final Color HIJAU_LEMBUT = new Color(0xE6EFE9);
    public static final Color HIJAU_GARIS = new Color(0xB8D4C2);
    public static final Color PROSES = new Color(0x2C5282);

    // Skala sudut cetak tajam dan garis tipis.
    public static final int TEBAL = 1;
    public static final int BAYANG = 0;
    public static final int RADIUS_PANEL = 4;
    public static final int RADIUS_KONTROL = 4;
    public static final int RADIUS_KECIL = 2;

    private static final String[] HARI = {
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    };
    private static final String[] HARI_SINGKAT = {
            "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    };
    private static final String[] BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] BULAN_SINGKAT = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private static final Font ARCHIVO = muat("ArchivoBlack-Regular.ttf", Font.BOLD);
    private static final Font BARLOW = muat("Barlow-Regular.ttf", Font.PLAIN);
    private static final Font BARLOW_MEDIUM = muat("Barlow-Medium.ttf", Font.PLAIN);
    private static final Font BARLOW_SEMIBOLD = muat("Barlow-SemiBold.ttf", Font.BOLD);
    private static final Font BARLOW_TEBAL = muat("Barlow-Bold.ttf", Font.BOLD);
    private static final Font MONO = muat("SpaceMono-Regular.ttf", Font.PLAIN);
    private static final Font MONO_TEBAL = muat("SpaceMono-Bold.ttf", Font.BOLD);

    static {
        GraphicsEnvironment lingkungan = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Font[] daftar = {ARCHIVO, BARLOW, BARLOW_MEDIUM, BARLOW_SEMIBOLD, BARLOW_TEBAL, MONO, MONO_TEBAL};
        for (Font huruf : daftar) {
            lingkungan.registerFont(huruf);
        }
    }

    private Gaya() {
        throw new IllegalStateException("Class gaya tidak untuk diinstansiasi.");
    }

    /**
     * Huruf dibaca dari folder huruf di dalam package supaya tampilan sama di
     * semua komputer. Kalau berkas tidak ditemukan, dipakai huruf sistem.
     */
    private static Font muat(String nama, int gayaCadangan) {
        Font hasil = bacaDariClasspath(nama);
        if (hasil == null) {
            hasil = bacaDariBerkas(nama);
        }
        if (hasil == null) {
            return new Font("Segoe UI", gayaCadangan, 13);
        }
        return hasil;
    }

    private static Font bacaDariClasspath(String nama) {
        try (InputStream aliran = Gaya.class.getResourceAsStream("/gui/huruf/" + nama)) {
            if (aliran == null) {
                return null;
            }
            return Font.createFont(Font.TRUETYPE_FONT, aliran);
        } catch (IOException | FontFormatException gagal) {
            return null;
        }
    }

    private static Font bacaDariBerkas(String nama) {
        File berkas = new File("src/gui/huruf/" + nama);
        if (!berkas.isFile()) {
            return null;
        }
        try {
            return Font.createFont(Font.TRUETYPE_FONT, berkas);
        } catch (IOException | FontFormatException gagal) {
            return null;
        }
    }

    public static Font judulMerek() {
        return ARCHIVO.deriveFont(16f);
    }

    public static Font angkaBesar() {
        return ARCHIVO.deriveFont(24f);
    }

    public static Font judulBesar() {
        return BARLOW_TEBAL.deriveFont(26f);
    }

    public static Font judulSedang() {
        return BARLOW_TEBAL.deriveFont(19f);
    }

    public static Font judulKecil() {
        return BARLOW_SEMIBOLD.deriveFont(15f);
    }

    public static Font teks() {
        return BARLOW.deriveFont(13f);
    }

    public static Font teksMedium() {
        return BARLOW_MEDIUM.deriveFont(13f);
    }

    public static Font teksTebal() {
        return BARLOW_SEMIBOLD.deriveFont(13f);
    }

    public static Font teksBesar() {
        return BARLOW_SEMIBOLD.deriveFont(15f);
    }

    public static Font mono() {
        return MONO.deriveFont(12f);
    }

    public static Font monoKecil() {
        return MONO.deriveFont(12f);
    }

    public static Font monoTebal() {
        return MONO_TEBAL.deriveFont(13f);
    }

    public static Font labelKecil() {
        return BARLOW_MEDIUM.deriveFont(12f);
    }

    public static Border jarak(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }

    public static JButton tombol(String teks) {
        return new TombolKotak(teks, null, TombolKotak.Varian.SEKUNDER);
    }

    public static JButton tombol(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, TombolKotak.Varian.SEKUNDER);
    }

    public static JButton tombolUtama(String teks) {
        return new TombolKotak(teks, null, TombolKotak.Varian.UTAMA);
    }

    public static JButton tombolUtama(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, TombolKotak.Varian.UTAMA);
    }

    public static JButton tombolBahaya(String teks) {
        return new TombolKotak(teks, null, TombolKotak.Varian.BAHAYA);
    }

    public static JButton tombolBahaya(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, TombolKotak.Varian.BAHAYA);
    }

    public static JButton tombolGelap(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, TombolKotak.Varian.GELAP);
    }

    public static JButton tombolBahayaGelap(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, TombolKotak.Varian.BAHAYA_GELAP);
    }

    /** Tombol kotak kecil 34px untuk tombol - / + angka dan navigasi ringkas. */
    public static JButton tombolLangkah(String simbol) {
        return new TombolKotak(simbol, 34);
    }

    /** Wadah pesan kesalahan sebaris di dalam form agar tidak perlu pop-up mengganggu. */
    public static Kotak buatBannerGalat(JLabel labelPesan) {
        Kotak banner = new Kotak(new BorderLayout(), MERAH_LEMBUT, RADIUS_KONTROL, TEBAL, MERAH_GARIS);
        banner.setBorder(jarak(8, 12, 8, 12));
        labelPesan.setFont(teksMedium());
        labelPesan.setForeground(MERAH_TEKS);
        banner.add(labelPesan, BorderLayout.CENTER);
        banner.setVisible(false);
        return banner;
    }

    public static JLabel labelKecil(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(labelKecil());
        label.setForeground(TINTA_MUDA);
        return label;
    }

    /** Lencana tombol pintas bergaya keycap untuk penunjuk keyboard seperti Ctrl+S. */
    public static JLabel kunci(String teks) {
        JLabel lencana = new JLabel(teks) {
            private static final long serialVersionUID = 1L;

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
                int busur = RADIUS_KECIL * 2;
                p.setColor(PANEL_REDUP);
                p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
                p.setColor(GARIS_KUAT);
                p.setStroke(new BasicStroke(1f));
                p.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, busur, busur));
                p.dispose();
                super.paintComponent(g);
            }
        };
        lencana.setOpaque(false);
        lencana.setFont(monoKecil());
        lencana.setForeground(TINTA_SEKUNDER);
        lencana.setBorder(jarak(2, 6, 2, 6));
        return lencana;
    }

    /** Pemisah tipis tegak 1px di toolbar agar kelompok tombol mudah dibaca. */
    public static JPanel sekatVertikal() {
        JPanel sekat = new JPanel();
        sekat.setOpaque(true);
        sekat.setBackground(GARIS_KUAT);
        Dimension ukuran = new Dimension(1, 20);
        sekat.setPreferredSize(ukuran);
        sekat.setMinimumSize(ukuran);
        sekat.setMaximumSize(ukuran);
        return sekat;
    }

    /** Menyusun komponen mendatar dengan jarak pasti di antaranya tanpa celah samping. */
    public static JPanel deret(int jarak, JComponent... komponen) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < komponen.length; i++) {
            if (i > 0) {
                panel.add(Box.createHorizontalStrut(jarak));
            }
            panel.add(komponen[i]);
        }
        return panel;
    }

    /** Satu baris form: label kiri selebar tetap, isian di kanan. */
    public static JPanel baris(String teksLabel, JComponent komponen) {
        JPanel baris = new JPanel(new BorderLayout(16, 0));
        baris.setOpaque(false);
        JLabel label = new JLabel(teksLabel);
        JComponent tujuan = komponen instanceof PilihTanggal kalender ? kalender.tombolIsian() : komponen;
        label.setLabelFor(tujuan);
        if (tujuan instanceof javax.swing.AbstractButton) {
            tujuan.getAccessibleContext().setAccessibleName(teksLabel);
        }
        label.setFont(teksMedium());
        label.setForeground(TINTA_SEKUNDER);
        label.setPreferredSize(new Dimension(136, 34));
        label.setVerticalAlignment(SwingConstants.TOP);
        label.setBorder(jarak(8, 0, 0, 0));
        baris.add(label, BorderLayout.WEST);
        baris.add(komponen, BorderLayout.CENTER);
        return baris;
    }

    public static JTextField isian(int lebar) {
        return isian(lebar, null);
    }

    /** Kolom teks dengan petunjuk samar saat kosong supaya pengguna tahu isi yang diharapkan. */
    public static JTextField isian(int lebar, String petunjuk) {
        JTextField isian = new JTextField() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(isEnabled() ? getBackground() : ABU);
                int busur = RADIUS_KONTROL * 2;
                p.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, busur, busur));
                p.dispose();
                super.paintComponent(g);
                if (petunjuk != null && !petunjuk.isEmpty() && getText().isEmpty()) {
                    Graphics2D q = (Graphics2D) g.create();
                    q.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    q.setFont(getFont());
                    q.setColor(TINTA_MUDA);
                    Insets batas = getInsets();
                    FontMetrics ukuran = q.getFontMetrics();
                    q.drawString(petunjuk, batas.left,
                            (getHeight() + ukuran.getAscent() - ukuran.getDescent()) / 2);
                    q.dispose();
                }
            }
        };
        isian.setOpaque(false);
        isian.setFont(teks());
        isian.setForeground(TINTA);
        isian.setDisabledTextColor(TINTA_MUDA);
        isian.setBackground(PANEL);
        isian.setCaretColor(TINTA);
        isian.setSelectionColor(AKSEN_LEMBUT);
        isian.setSelectedTextColor(TINTA);
        isian.setPreferredSize(new Dimension(lebar, 34));
        isian.setBorder(new BingkaiIsian());
        isian.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent kejadian) {
                isian.repaint();
            }

            @Override
            public void focusLost(FocusEvent kejadian) {
                isian.repaint();
            }
        });
        return isian;
    }

    /** Garis tepi cetak untuk kolom input dengan sorotan tinta vermilion saat fokus. */
    private static final class BingkaiIsian extends AbstractBorder {

        private static final long serialVersionUID = 1L;

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean fokus = c.isFocusOwner() && c.isEnabled();
            p.setColor(!c.isEnabled() ? GARIS : (fokus ? AKSEN : GARIS_KUAT));
            float tebal = fokus ? 1.5f : 1f;
            float offset = tebal / 2f;
            int busur = RADIUS_KONTROL * 2;
            p.setStroke(new BasicStroke(tebal));
            p.draw(new RoundRectangle2D.Float(x + offset, y + offset, width - tebal, height - tebal, busur, busur));
            p.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(5, 12, 5, 12);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(5, 12, 5, 12);
            return insets;
        }
    }

    /** Dialog konfirmasi bergaya Editorial Ink & Paper sebagai pengganti JOptionPane bawaan. */
    public static boolean konfirmasi(Window induk, String judul, String pesan, String labelYa) {
        return tampilkanDialogPesan(induk, judul, pesan, "Batal", labelYa);
    }

    /** Dialog pemberitahuan atau peringatan bergaya Editorial Ink & Paper. */
    public static void peringatan(Window induk, String judul, String pesan) {
        tampilkanDialogPesan(induk, judul, pesan, null, "Mengerti");
    }

    private static boolean tampilkanDialogPesan(Window induk, String judul, String pesan,
                                                String labelBatal, String labelUtama) {
        final boolean[] setuju = {false};
        JDialog dialog = new JDialog(induk, judul, Dialog.ModalityType.APPLICATION_MODAL);
        JPanel akar = new JPanel(new BorderLayout(0, 16));
        akar.setBackground(KERTAS);
        akar.setBorder(jarak(22, 24, 20, 24));

        JPanel tanda = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(8, 22);
            }

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(AKSEN);
                g.fillRect(0, (getHeight() - 8) / 2, 8, 8);
            }
        };
        tanda.setOpaque(false);

        JLabel kepalaJudul = new JLabel(judul);
        kepalaJudul.setFont(judulSedang());
        kepalaJudul.setForeground(TINTA);

        JPanel kepala = new JPanel(new BorderLayout(10, 0));
        kepala.setOpaque(false);
        kepala.add(tanda, BorderLayout.WEST);
        kepala.add(kepalaJudul, BorderLayout.CENTER);

        JTextArea teksPesan = new JTextArea(pesan);
        teksPesan.setEditable(false);
        teksPesan.setFocusable(false);
        teksPesan.setOpaque(false);
        teksPesan.setBackground(KERTAS);
        teksPesan.setLineWrap(true);
        teksPesan.setWrapStyleWord(true);
        teksPesan.setFont(teks());
        teksPesan.setForeground(TINTA_SEKUNDER);
        teksPesan.setBorder(null);
        teksPesan.setSize(380, Short.MAX_VALUE);
        Dimension ukuranTeks = teksPesan.getPreferredSize();
        teksPesan.setPreferredSize(new Dimension(380, ukuranTeks.height));

        JPanel kaki = new JPanel(new BorderLayout());
        kaki.setOpaque(false);
        kaki.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GARIS),
                jarak(16, 0, 0, 0)));

        JButton tombolUtama = tombolUtama(labelUtama);
        tombolUtama.addActionListener(e -> {
            setuju[0] = true;
            dialog.dispose();
        });
        if (labelBatal != null) {
            JButton tombolBatal = tombol(labelBatal);
            tombolBatal.addActionListener(e -> dialog.dispose());
            kaki.add(deret(8, tombolBatal, tombolUtama), BorderLayout.EAST);
        } else {
            kaki.add(deret(8, tombolUtama), BorderLayout.EAST);
        }
        dialog.getRootPane().setDefaultButton(tombolUtama);

        akar.add(kepala, BorderLayout.NORTH);
        akar.add(teksPesan, BorderLayout.CENTER);
        akar.add(kaki, BorderLayout.SOUTH);

        dialog.setContentPane(akar);
        dialog.setResizable(false);
        pasangTutupEscape(dialog);
        dialog.setMinimumSize(new Dimension(420, 0));
        dialog.pack();
        dialog.setLocationRelativeTo(induk);
        muatkanKeLayar(dialog);
        dialog.setVisible(true);
        return setuju[0];
    }

    /** Memungkinkan dialog ditutup cepat dengan tombol Escape. */
    public static void pasangTutupEscape(JDialog dialog) {
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "tutupDialog");
        dialog.getRootPane().getActionMap().put("tutupDialog", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent kejadian) {
                dialog.dispose();
            }
        });
    }

    public static JScrollPane gulungan(JComponent isi) {
        return Gulir.bungkus(isi);
    }

    /** Area layar tanpa taskbar; di layar 1080p berskala 150% hanya sekitar 1280x672. */
    public static Rectangle areaLayar() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }

    /** Memperkecil dan menggeser jendela seperlunya supaya seluruhnya berada di area layar. */
    public static void muatkanKeLayar(Window jendela) {
        Rectangle area = areaLayar();
        int lebar = Math.min(jendela.getWidth(), area.width);
        int tinggi = Math.min(jendela.getHeight(), area.height);
        int x = Math.max(area.x, Math.min(jendela.getX(), area.x + area.width - lebar));
        int y = Math.max(area.y, Math.min(jendela.getY(), area.y + area.height - tinggi));
        jendela.setBounds(x, y, lebar, tinggi);
    }

    /** Warna teks yang tetap terbaca di atas warna latar tertentu. */
    public static Color warnaTeks(Color latar) {
        return kecerahan(latar) < 0.50 ? PANEL : TINTA;
    }

    public static Color lebihTerang(Color warna) {
        float[] hsb = Color.RGBtoHSB(warna.getRed(), warna.getGreen(), warna.getBlue(), null);
        return Color.getHSBColor(hsb[0], hsb[1], Math.min(1f, hsb[2] + 0.06f));
    }

    public static Color lebihGelap(Color warna) {
        float[] hsb = Color.RGBtoHSB(warna.getRed(), warna.getGreen(), warna.getBlue(), null);
        return Color.getHSBColor(hsb[0], hsb[1], Math.max(0f, hsb[2] - 0.08f));
    }

    public static double kecerahan(Color warna) {
        double merah = saluran(warna.getRed() / 255.0);
        double hijau = saluran(warna.getGreen() / 255.0);
        double biru = saluran(warna.getBlue() / 255.0);
        return 0.2126 * merah + 0.7152 * hijau + 0.0722 * biru;
    }

    private static double saluran(double nilai) {
        return nilai <= 0.03928 ? nilai / 12.92 : Math.pow((nilai + 0.055) / 1.055, 2.4);
    }

    public static void pasangTampilan() {
        UIManager.put("Label.font", teks());
        UIManager.put("Button.font", teksTebal());
        UIManager.put("Table.font", teks());
        UIManager.put("TableHeader.font", labelKecil());
        UIManager.put("ComboBox.font", teks());
        UIManager.put("TextField.font", teks());
        UIManager.put("CheckBox.font", teks());
        UIManager.put("RadioButton.font", teks());
        UIManager.put("List.font", teks());
        UIManager.put("ToolTip.font", teks());
        UIManager.put("ToolTip.background", PANEL);
        UIManager.put("ToolTip.foreground", TINTA);
        UIManager.put("OptionPane.background", KERTAS);
        UIManager.put("Panel.background", KERTAS);
        UIManager.put("OptionPane.messageForeground", TINTA);
        UIManager.put("OptionPane.messageFont", teks());
        UIManager.put("OptionPane.buttonFont", teksTebal());
        UIManager.put("TabbedPane.font", teksTebal());
        UIManager.put("PopupMenu.background", PANEL);
        UIManager.put("MenuItem.font", teks());
        UIManager.put("MenuItem.background", PANEL);
        UIManager.put("MenuItem.foreground", TINTA);
        UIManager.put("MenuItem.selectionBackground", TERPILIH);
        UIManager.put("MenuItem.selectionForeground", TINTA);
    }

    /** Angka jam tanpa nol yang tidak perlu: 2 bukan 2.0. */
    public static String formatJam(double jam) {
        if (jam == Math.rint(jam)) {
            return String.format(Locale.ROOT, "%.0f jam", jam);
        }
        return String.format(Locale.ROOT, "%.1f jam", jam);
    }

    public static String formatPersen(double nilai) {
        return String.format(Locale.ROOT, "%.0f%%", nilai);
    }

    /** Tanggal lengkap Indonesia: hari, tanggal, bulan penuh, tahun (contoh: Jumat, 18 Desember 2026). */
    static String formatWaktu(java.time.LocalDateTime waktu) {
        return formatTanggalLengkap(waktu.toLocalDate()) + " · "
                + waktu.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
    }

    static String alasanBelumBisaSelesai(model.Tugas tugas) {
        if (tugas.getDaftarSubtask().stream().anyMatch(subtask -> !subtask.isSelesai())) {
            return "Selesaikan semua subtask terlebih dahulu";
        }
        if (tugas instanceof model.TugasKelompok kelompok) {
            if (kelompok.getAnggota().size() < model.Konstanta.MIN_ANGGOTA_KELOMPOK) {
                return "Tugas kelompok butuh minimal " + model.Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota";
            }
            if (kelompok.hitungBagianSelesai() < kelompok.getAnggota().size()) {
                return "Centang bagian semua anggota terlebih dahulu";
            }
        }
        return null;
    }

    public static String formatTanggalLengkap(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return HARI[tanggal.getDayOfWeek().getValue() - 1]
                + ", " + tanggal.getDayOfMonth()
                + " " + BULAN[tanggal.getMonthValue() - 1]
                + " " + tanggal.getYear();
    }

    public static String formatBulanTahun(YearMonth bulan) {
        if (bulan == null) {
            return "";
        }
        return BULAN[bulan.getMonthValue() - 1] + " " + bulan.getYear();
    }
}
