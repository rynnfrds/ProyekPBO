package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Satu sumber untuk warna, huruf, dan jarak. Bahasa visualnya neo-brutalis:
 * kertas hangat, garis hitam tebal, bayangan blok tanpa blur, dan satu warna
 * aksen yang dipakai hemat supaya tetap jadi penekanan.
 */
public final class Gaya {

    public static final Color KERTAS = new Color(0xF1EADA);
    public static final Color PANEL = new Color(0xFFFDF6);
    public static final Color TINTA = new Color(0x121110);
    public static final Color TINTA_MUDA = new Color(0x4C473C);
    public static final Color GARIS = new Color(0x121110);
    public static final Color AKSEN = new Color(0xFFD23F);
    public static final Color MERAH = new Color(0xFF3B1F);
    public static final Color MERAH_LEMBUT = new Color(0xFFD8CD);
    public static final Color MERAH_TEKS = new Color(0xA81400);
    public static final Color HIJAU = new Color(0x0A6B33);
    public static final Color HIJAU_LEMBUT = new Color(0xD6EFDF);
    public static final Color ABU = new Color(0xE2DBCA);

    /** Tebal garis tepi dan jarak bayangan blok, dipakai semua komponen. */
    public static final int TEBAL = 3;
    public static final int BAYANG = 5;

    private static final Font ARCHIVO = muat("ArchivoBlack-Regular.ttf", Font.BOLD);
    private static final Font BARLOW = muat("Barlow-Regular.ttf", Font.PLAIN);
    private static final Font BARLOW_MEDIUM = muat("Barlow-Medium.ttf", Font.PLAIN);
    private static final Font BARLOW_TEBAL = muat("Barlow-Bold.ttf", Font.BOLD);
    private static final Font MONO = muat("SpaceMono-Regular.ttf", Font.PLAIN);
    private static final Font MONO_TEBAL = muat("SpaceMono-Bold.ttf", Font.BOLD);

    static {
        GraphicsEnvironment lingkungan = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Font[] daftar = {ARCHIVO, BARLOW, BARLOW_MEDIUM, BARLOW_TEBAL, MONO, MONO_TEBAL};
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
            return new Font("Segoe UI", gayaCadangan, 12);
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

    public static Font judulBesar() {
        return ARCHIVO.deriveFont(32f);
    }

    public static Font judulSedang() {
        return ARCHIVO.deriveFont(19f);
    }

    public static Font judulKecil() {
        return ARCHIVO.deriveFont(14f);
    }

    public static Font teks() {
        return BARLOW.deriveFont(14f);
    }

    public static Font teksMedium() {
        return BARLOW_MEDIUM.deriveFont(14f);
    }

    public static Font teksTebal() {
        return BARLOW_TEBAL.deriveFont(13.5f);
    }

    public static Font teksBesar() {
        return BARLOW_TEBAL.deriveFont(17f);
    }

    public static Font mono() {
        return MONO.deriveFont(12f);
    }

    public static Font monoKecil() {
        return MONO.deriveFont(10.5f);
    }

    public static Font monoTebal() {
        return MONO_TEBAL.deriveFont(12f);
    }

    /** Label kecil semua kapital untuk judul bagian. */
    public static Font labelKecil() {
        return MONO_TEBAL.deriveFont(10.5f);
    }

    public static Font huruf(int gaya, int ukuran) {
        return BARLOW.deriveFont(gaya, (float) ukuran);
    }

    public static Border jarak(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }

    public static JButton tombol(String teks) {
        return new TombolKotak(teks, null, PANEL);
    }

    public static JButton tombol(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, PANEL);
    }

    public static JButton tombolUtama(String teks) {
        return new TombolKotak(teks, null, AKSEN);
    }

    public static JButton tombolUtama(String teks, Ikon ikon) {
        return new TombolKotak(teks, ikon, AKSEN);
    }

    public static JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(teks());
        label.setForeground(TINTA);
        return label;
    }

    public static JLabel labelKecil(String teks) {
        JLabel label = new JLabel(teks.toUpperCase());
        label.setFont(labelKecil());
        label.setForeground(TINTA_MUDA);
        return label;
    }

    /** Satu baris form: label kiri selebar tetap, isian di kanan. */
    public static JPanel baris(String teksLabel, JComponent komponen) {
        JPanel baris = new JPanel(new BorderLayout(14, 0));
        baris.setOpaque(false);
        JLabel label = new JLabel(teksLabel);
        label.setFont(teksMedium());
        label.setForeground(TINTA);
        label.setPreferredSize(new Dimension(150, 34));
        baris.add(label, BorderLayout.WEST);
        baris.add(komponen, BorderLayout.CENTER);
        return baris;
    }

    public static JTextField isian(int lebar) {
        JTextField isian = new JTextField();
        isian.setFont(teks());
        isian.setForeground(TINTA);
        isian.setBackground(PANEL);
        isian.setCaretColor(TINTA);
        isian.setSelectionColor(AKSEN);
        isian.setSelectedTextColor(TINTA);
        isian.setPreferredSize(new Dimension(lebar, 34));
        isian.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TINTA, 2),
                jarak(6, 10, 6, 10)));
        return isian;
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
        return kecerahan(latar) < 0.55 ? PANEL : TINTA;
    }

    public static Color lebihTerang(Color warna) {
        float[] hsb = Color.RGBtoHSB(warna.getRed(), warna.getGreen(), warna.getBlue(), null);
        return Color.getHSBColor(hsb[0], hsb[1], Math.min(1f, hsb[2] + 0.09f));
    }

    public static Color lebihGelap(Color warna) {
        float[] hsb = Color.RGBtoHSB(warna.getRed(), warna.getGreen(), warna.getBlue(), null);
        return Color.getHSBColor(hsb[0], hsb[1], Math.max(0f, hsb[2] - 0.1f));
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
        UIManager.put("OptionPane.messageFont", teks());
        UIManager.put("OptionPane.buttonFont", teksTebal());
        UIManager.put("TabbedPane.font", teksTebal());
    }

    /** Angka jam tanpa nol yang tidak perlu: 2 bukan 2,0. */
    public static String formatJam(double jam) {
        if (jam == Math.rint(jam)) {
            return String.format(Locale.ROOT, "%.0f jam", jam);
        }
        return String.format(Locale.ROOT, "%.1f jam", jam);
    }

    public static String formatPersen(double nilai) {
        return String.format("%.0f%%", nilai);
    }
}