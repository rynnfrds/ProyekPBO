package gui;

import model.RuangKerja;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * Satu ruang kerja digambar sebagai kartu yang bisa diklik. Kartu terpilih
 * diberi latar aksen supaya posisi pengguna selalu terbaca.
 */
final class KartuRuangKerja extends Kotak {

    private static final long serialVersionUID = 1L;

    private final transient RuangKerja ruangKerja;
    private final JLabel labelNama;
    private final JLabel labelKode;
    private final JLabel labelJumlah;
    private final JLabel labelPersen;
    private final Bilah progres;
    private boolean terpilih;

    KartuRuangKerja(RuangKerja ruangKerja, Consumer<RuangKerja> saatDipilih) {
        super(new BorderLayout(0, 8), Gaya.PANEL, Gaya.BAYANG);
        this.ruangKerja = ruangKerja;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(284, 112));
        setBorder(Gaya.jarak(12, 14, 12, 14));

        labelNama = new JLabel(potong(ruangKerja.getNama(), 32));
        labelNama.setFont(Gaya.teksBesar());
        labelNama.setForeground(Gaya.TINTA);

        labelKode = new JLabel(ruangKerja.getKode());
        labelKode.setFont(Gaya.monoKecil());
        labelKode.setForeground(Gaya.TINTA_MUDA);

        labelJumlah = new JLabel(ruangKerja.getDaftarTugas().size() + " tugas");
        labelJumlah.setFont(Gaya.monoKecil());
        labelJumlah.setForeground(Gaya.TINTA_MUDA);

        labelPersen = new JLabel(Gaya.formatPersen(ruangKerja.hitungProgres()));
        labelPersen.setFont(Gaya.monoTebal());
        labelPersen.setForeground(Gaya.TINTA);

        progres = new Bilah(Gaya.TINTA, 14);
        progres.pasangNilai(ruangKerja.hitungProgres() / 100.0);

        JPanel atas = new JPanel();
        atas.setLayout(new javax.swing.BoxLayout(atas, javax.swing.BoxLayout.Y_AXIS));
        atas.setOpaque(false);
        labelNama.setAlignmentX(LEFT_ALIGNMENT);
        JPanel meta = new JPanel(new BorderLayout());
        meta.setOpaque(false);
        meta.setAlignmentX(LEFT_ALIGNMENT);
        meta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        meta.add(labelKode, BorderLayout.WEST);
        meta.add(labelJumlah, BorderLayout.EAST);
        atas.add(labelNama);
        atas.add(meta);

        progres.setPreferredSize(new Dimension(180, 14));
        JPanel bawah = new JPanel(new BorderLayout(10, 0));
        bawah.setOpaque(false);
        bawah.add(progres, BorderLayout.CENTER);
        bawah.add(labelPersen, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(bawah, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent kejadian) {
                saatDipilih.accept(KartuRuangKerja.this.ruangKerja);
            }
        });
    }

    RuangKerja getRuangKerja() {
        return ruangKerja;
    }

    void setTerpilih(boolean nilai) {
        this.terpilih = nilai;
        setLatar(nilai ? Gaya.AKSEN : Gaya.PANEL);
        labelKode.setForeground(nilai ? Gaya.TINTA : Gaya.TINTA_MUDA);
        labelJumlah.setForeground(nilai ? Gaya.TINTA : Gaya.TINTA_MUDA);
    }

    boolean isTerpilih() {
        return terpilih;
    }

    private static String potong(String teks, int batas) {
        if (teks == null) {
            return "";
        }
        return teks.length() <= batas ? teks : teks.substring(0, batas - 1).trim() + "...";
    }
}