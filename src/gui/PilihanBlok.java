package gui;

import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Sekelompok tombol blok yang bertingkah seperti pilihan tunggal. Yang terpilih
 * diberi warna aksen, jadi pengguna langsung tahu mode mana yang sedang aktif.
 */
public final class PilihanBlok extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient List<TombolKotak> tombol = new ArrayList<>();
    private transient Consumer<Integer> saatUbah;
    private int terpilih = -1;

    public PilihanBlok() {
        super(new FlowLayout(FlowLayout.LEFT, 10, 0));
        setOpaque(false);
    }

    public void tambah(String teks, Ikon ikon) {
        final int indeks = tombol.size();
        TombolKotak tombolBaru = new TombolKotak(teks, ikon, Gaya.PANEL);
        tombolBaru.addActionListener(e -> pilih(indeks, true));
        tombol.add(tombolBaru);
        add(tombolBaru);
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
            tombol.get(i).setLatar(i == indeks ? Gaya.AKSEN : Gaya.PANEL);
        }
        if (beriTahu && saatUbah != null) {
            saatUbah.accept(indeks);
        }
    }

    public int getTerpilih() {
        return terpilih;
    }
}