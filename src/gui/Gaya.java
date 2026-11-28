package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Satu sumber untuk warna, huruf, dan jarak supaya semua layar terlihat satu keluarga. */
public final class Gaya {

    public static final Color KERTAS = new Color(0xFAFAF8);
    public static final Color PUTIH = Color.WHITE;
    public static final Color TINTA = new Color(0x111111);
    public static final Color TINTA_MUDA = new Color(0x5B5B5B);
    public static final Color GARIS = new Color(0xD9D9D9);
    public static final Color MERAH = new Color(0xE4002B);
    public static final Color MERAH_MUDA = new Color(0xFDECEF);
    public static final Color ABU = new Color(0xF0F0EE);
    public static final Color HIJAU = new Color(0x1B7F4B);

    private static final String[] PILIHAN_HURUF = {"Segoe UI", "Inter", "Helvetica Neue", "Dialog"};
    private static final String HURUF_UTAMA = pilihHuruf();

    private Gaya() {
        throw new IllegalStateException("Class gaya tidak untuk diinstansiasi.");
    }

    private static String pilihHuruf() {
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String kandidat : PILIHAN_HURUF) {
            if (tersedia.contains(kandidat)) {
                return kandidat;
            }
        }
        return Font.DIALOG;
    }

    public static Font huruf(int gaya, int ukuran) {
        return new Font(HURUF_UTAMA, gaya, ukuran);
    }

    public static Font teks() {
        return huruf(Font.PLAIN, 13);
    }

    public static Font teksTebal() {
        return huruf(Font.BOLD, 13);
    }

    public static Font judulBesar() {
        return huruf(Font.BOLD, 26);
    }

    public static Font subJudul() {
        return huruf(Font.PLAIN, 13);
    }

    public static Font labelKecil() {
        return huruf(Font.BOLD, 11);
    }

    public static Border jarak(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }

    /**
     * Tombol dasar. BasicButtonUI dipakai supaya warna latar yang kita tentukan
     * benar-benar digambar, bukan ditimpa tema bawaan sistem.
     */
    public static JButton tombol(String teks) {
        JButton tombol = new JButton(teks) {
            private static final long serialVersionUID = 1L;

            @Override
            public void setEnabled(boolean aktif) {
                super.setEnabled(aktif);
                if (aktif) {
                    setForeground(getBackground().getRed() < 128 ? PUTIH : TINTA);
                } else {
                    super.setForeground(TINTA_MUDA);
                }
            }
        };
        tombol.setUI(new BasicButtonUI());
        tombol.setFont(teksTebal());
        tombol.setForeground(TINTA);
        tombol.setBackground(PUTIH);
        tombol.setFocusPainted(false);
        tombol.setOpaque(true);
        tombol.setContentAreaFilled(true);
        tombol.setBorderPainted(true);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TINTA, 1),
                jarak(5, 12, 5, 12)));
        return tombol;
    }

    /** Tombol aksi utama: latar gelap dengan teks putih. */
    public static JButton tombolUtama(String teks) {
        JButton tombol = tombol(teks);
        tombol.setBackground(TINTA);
        tombol.setForeground(PUTIH);
        tombol.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent kejadian) {
                timpaLatar(tombol, tombol.isEnabled() ? new Color(0x333333) : ABU);
            }

            @Override
            public void mouseExited(MouseEvent kejadian) {
                timpaLatar(tombol, tombol.isEnabled() ? TINTA : ABU);
            }
        });
        return tombol;
    }

    public static void timpaLatar(JButton tombol, Color warna) {
        tombol.setBackground(warna);
        tombol.setForeground(warna.getRed() < 128 ? PUTIH : TINTA);
    }

    public static JLabel labelKecil(String teks) {
        JLabel label = new JLabel(teks.toUpperCase());
        label.setFont(labelKecil());
        label.setForeground(TINTA_MUDA);
        return label;
    }

    public static JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(teks());
        label.setForeground(TINTA);
        return label;
    }

    public static JPanel panelPutih() {
        JPanel panel = new JPanel();
        panel.setBackground(PUTIH);
        return panel;
    }

    /** Satu baris form: label kiri selebar tetap, isian di kanan. */
    public static JPanel baris(String teksLabel, JComponent komponen) {
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        JLabel label = label(teksLabel);
        label.setPreferredSize(new Dimension(140, 26));
        baris.add(label, BorderLayout.WEST);
        baris.add(komponen, BorderLayout.CENTER);
        return baris;
    }

    public static JTextField isian(int lebar) {
        JTextField isian = new JTextField();
        isian.setFont(teks());
        isian.setPreferredSize(new Dimension(lebar, 26));
        return isian;
    }

    public static JScrollPane gulungan(JComponent isi) {
        JScrollPane gulungan = new JScrollPane(isi);
        gulungan.setBorder(BorderFactory.createLineBorder(GARIS, 1));
        gulungan.getViewport().setBackground(PUTIH);
        return gulungan;
    }

    public static void pasangTampilan() {
        UIManager.put("Label.font", teks());
        UIManager.put("Button.font", teksTebal());
        UIManager.put("Table.font", teks());
        UIManager.put("TableHeader.font", teksTebal());
        UIManager.put("ComboBox.font", teks());
        UIManager.put("TextField.font", teks());
        UIManager.put("Spinner.font", teks());
        UIManager.put("CheckBox.font", teks());
        UIManager.put("List.font", teks());
    }

    public static String formatPersen(double nilai) {
        return String.format("%.0f%%", nilai);
    }
}
