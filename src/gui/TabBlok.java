package gui;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Tab bergaya blok: deretan tombol tebal di atas, isi bergaris di bawahnya. */
public final class TabBlok extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel isi = new JPanel(new BorderLayout());
    private final JPanel kepala = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final transient List<TombolKotak> tombol = new ArrayList<>();
    private final transient List<JComponent> halaman = new ArrayList<>();
    private int terpilih = -1;

    public TabBlok() {
        super(new BorderLayout(0, 12));
        setOpaque(false);
        kepala.setOpaque(false);
        isi.setOpaque(false);
        isi.setBorder(Gaya.jarak(14, 14, 14, 14));

        Kotak bingkai = new Kotak(new BorderLayout(), Gaya.PANEL, Gaya.BAYANG);
        bingkai.add(isi, BorderLayout.CENTER);

        add(kepala, BorderLayout.NORTH);
        add(bingkai, BorderLayout.CENTER);
    }

    public void tambahTab(String judul, Ikon ikon, JComponent komponen) {
        final int indeks = tombol.size();
        TombolKotak tombolTab = new TombolKotak(judul, ikon, Gaya.PANEL);
        tombolTab.addActionListener(e -> pilih(indeks));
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
            tombol.get(i).setLatar(i == indeks ? Gaya.AKSEN : Gaya.PANEL);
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
        kepala.revalidate();
        kepala.repaint();
    }

    public int indeksTerpilih() {
        return terpilih;
    }

    public int jumlahTab() {
        return tombol.size();
    }
}