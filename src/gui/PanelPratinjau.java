package gui;

import model.Konstanta;
import model.Pengguna;
import model.RiwayatStatus;
import model.RuangKerja;
import model.StatusTugas;
import model.Subtask;
import model.Tugas;
import model.TugasBerulang;
import model.TugasKelompok;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Locale;

/**
 * Lembar inspeksi cepat untuk tugas yang sedang dipilih pada tabel utama, atau
 * ringkasan beban ruang kerja dan status filter ketika belum ada baris dipilih.
 */
final class PanelPratinjau extends Kotak {

    private static final long serialVersionUID = 1L;
    private static final String KARTU_TUGAS = "tugas";
    private static final String KARTU_RINGKASAN = "ringkasan";

    private static final Icon CENTANG_MINI_YA = new IkonMini(true);
    private static final Icon CENTANG_MINI_BELUM = new IkonMini(false);

    private final JLabel labelJudul = new JLabel();
    private final JLabel labelSub = new JLabel();
    private final JLabel labelSkor = new JLabel();
    private final JLabel labelJudulDeadline = new JLabel("Deadline");
    private final JLabel labelDeadline = new JLabel();
    private final JLabel labelBobot = new JLabel();
    private final JLabel labelEstimasi = new JLabel();
    private final JLabel labelJudulKonteks = new JLabel();
    private final JPanel wadahKonteks = new JPanel();
    private final JPanel badanTugas = new JPanel(new BorderLayout(20, 0));
    private final JPanel kepalaTugas = new JPanel(new BorderLayout(16, 0));
    private boolean ringkas;

    private final JButton tombolMulai = Gaya.tombol("Mulai");
    private final JButton tombolSelesai = Gaya.tombol("Tandai selesai");
    private final JButton tombolBatal = Gaya.tombol("Buka kembali");

    private final JLabel labelJudulRingkas = new JLabel();
    private final JLabel labelPetunjukRingkas = new JLabel();
    private final JLabel labelTerlambatRingkas = new JLabel();
    private final JLabel labelJamRingkas = new JLabel();
    private final JPanel panelMetrikRingkas;

    PanelPratinjau(Runnable onMulai, Runnable onSelesai, Runnable onBatalSelesai) {
        super(new CardLayout(), Gaya.PANEL, Gaya.RADIUS_PANEL, Gaya.TEBAL, Gaya.GARIS_KUAT);
        setBorder(Gaya.jarak(14, 18, 14, 18));
        setPreferredSize(new Dimension(200, 174));

        tombolMulai.addActionListener(e -> onMulai.run());
        tombolSelesai.addActionListener(e -> onSelesai.run());
        tombolBatal.addActionListener(e -> onBatalSelesai.run());

        panelMetrikRingkas = Gaya.deret(28,
                selRingkas("Terlambat", labelTerlambatRingkas),
                selRingkas("Beban aktif", labelJamRingkas));

        add(bangunKartuTugas(), KARTU_TUGAS);
        add(bangunKartuRingkasan(), KARTU_RINGKASAN);
    }

    private JPanel bangunKartuTugas() {
        JPanel kartu = new JPanel(new BorderLayout());
        kartu.setOpaque(false);

        JPanel kepala = kepalaTugas;
        kepala.setOpaque(false);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS),
                Gaya.jarak(0, 0, 10, 0)));

        JPanel kiri = new JPanel(new BorderLayout(0, 2));
        kiri.setOpaque(false);
        labelJudul.setFont(Gaya.judulKecil());
        labelJudul.setForeground(Gaya.TINTA);
        labelSub.setFont(Gaya.monoKecil());
        labelSub.setForeground(Gaya.TINTA_MUDA);
        kiri.add(labelJudul, BorderLayout.NORTH);
        kiri.add(labelSub, BorderLayout.SOUTH);

        JPanel kanan = Gaya.deret(8, tombolMulai, tombolSelesai, tombolBatal);
        kepala.add(kiri, BorderLayout.CENTER);
        kepala.add(kanan, BorderLayout.EAST);

        JPanel badan = badanTugas;
        badan.setOpaque(false);
        badan.setBorder(Gaya.jarak(10, 0, 0, 0));

        JPanel gridMetrik = new JPanel(new GridLayout(2, 2, 20, 8));
        gridMetrik.setOpaque(false);
        gridMetrik.setPreferredSize(new Dimension(365, 80));
        gridMetrik.add(selMetrik("Skor prioritas", labelSkor, true));
        gridMetrik.add(selMetrikDinamis(labelJudulDeadline, labelDeadline, false));
        gridMetrik.add(selMetrik("Bobot", labelBobot, true));
        gridMetrik.add(selMetrik("Estimasi", labelEstimasi, true));

        JPanel konteks = new JPanel(new BorderLayout(0, 6));
        konteks.setOpaque(false);
        konteks.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Gaya.GARIS),
                Gaya.jarak(0, 18, 0, 0)));
        labelJudulKonteks.setFont(Gaya.labelKecil());
        labelJudulKonteks.setForeground(Gaya.TINTA_MUDA);

        wadahKonteks.setLayout(new BoxLayout(wadahKonteks, BoxLayout.Y_AXIS));
        wadahKonteks.setOpaque(false);

        konteks.add(labelJudulKonteks, BorderLayout.NORTH);
        konteks.add(wadahKonteks, BorderLayout.CENTER);

        badan.add(gridMetrik, BorderLayout.WEST);
        badan.add(konteks, BorderLayout.CENTER);

        kartu.add(kepala, BorderLayout.NORTH);
        kartu.add(badan, BorderLayout.CENTER);
        return kartu;
    }

    void setRingkas(boolean nilai) {
        if (ringkas == nilai) {
            return;
        }
        ringkas = nilai;
        badanTugas.setVisible(!nilai);
        kepalaTugas.setBorder(nilai ? null : BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS),
                Gaya.jarak(0, 0, 10, 0)));
        setPreferredSize(new Dimension(200, nilai ? 85 : 174));
    }

    private JPanel bangunKartuRingkasan() {
        JPanel kartu = new JPanel(new BorderLayout(24, 0));
        kartu.setOpaque(false);

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);
        labelJudulRingkas.setFont(Gaya.judulKecil());
        labelJudulRingkas.setForeground(Gaya.TINTA);
        labelJudulRingkas.setAlignmentX(LEFT_ALIGNMENT);
        labelPetunjukRingkas.setFont(Gaya.teks());
        labelPetunjukRingkas.setForeground(Gaya.TINTA_SEKUNDER);
        labelPetunjukRingkas.setAlignmentX(LEFT_ALIGNMENT);
        kiri.add(Box.createVerticalGlue());
        kiri.add(labelJudulRingkas);
        kiri.add(Box.createVerticalStrut(4));
        kiri.add(labelPetunjukRingkas);
        kiri.add(Box.createVerticalGlue());

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(panelMetrikRingkas, BorderLayout.CENTER);

        kartu.add(kiri, BorderLayout.CENTER);
        kartu.add(kanan, BorderLayout.EAST);
        return kartu;
    }

    private JPanel selMetrik(String judul, JLabel nilai, boolean mono) {
        JLabel atas = new JLabel(judul);
        atas.setFont(Gaya.labelKecil());
        atas.setForeground(Gaya.TINTA_MUDA);
        return selMetrikDinamis(atas, nilai, mono);
    }

    private JPanel selMetrikDinamis(JLabel atas, JLabel nilai, boolean mono) {
        JPanel sel = new JPanel(new BorderLayout(0, 2));
        sel.setOpaque(false);
        atas.setFont(Gaya.labelKecil());
        atas.setForeground(Gaya.TINTA_MUDA);
        nilai.setFont(mono ? Gaya.monoTebal() : Gaya.teksTebal());
        nilai.setForeground(Gaya.TINTA);
        sel.add(atas, BorderLayout.NORTH);
        sel.add(nilai, BorderLayout.CENTER);
        return sel;
    }

    private JPanel selRingkas(String judul, JLabel nilai) {
        JPanel sel = new JPanel();
        sel.setLayout(new BoxLayout(sel, BoxLayout.Y_AXIS));
        sel.setOpaque(false);
        JLabel atas = new JLabel(judul);
        atas.setFont(Gaya.labelKecil());
        atas.setForeground(Gaya.TINTA_MUDA);
        atas.setAlignmentX(LEFT_ALIGNMENT);
        nilai.setFont(Gaya.monoTebal().deriveFont(15f));
        nilai.setForeground(Gaya.TINTA);
        nilai.setAlignmentX(LEFT_ALIGNMENT);
        sel.add(Box.createVerticalGlue());
        sel.add(atas);
        sel.add(Box.createVerticalStrut(4));
        sel.add(nilai);
        sel.add(Box.createVerticalGlue());
        return sel;
    }

    /** Memperbarui isi kartu pratinjau sesuai tugas atau ruang kerja aktif. */
    void tampilkan(Tugas tugas, RuangKerja ruangKerja) {
        tampilkan(tugas, ruangKerja, "", ruangKerja == null ? 0 : ruangKerja.getDaftarTugas().size());
    }

    /** Versi lengkap dengan info pencarian aktif agar keadaan kosong lebih informatif. */
    void tampilkan(Tugas tugas, RuangKerja ruangKerja, String kataCari, int jumlahTampil) {
        CardLayout layout = (CardLayout) getLayout();
        if (tugas == null) {
            perbaruiRingkasan(ruangKerja, kataCari, jumlahTampil);
            layout.show(this, KARTU_RINGKASAN);
            return;
        }
        layout.show(this, KARTU_TUGAS);
        labelJudul.setText(tugas.getJudul());
        labelSub.setText(tugas.getId() + " · " + tugas.getJenis() + " · " + tugas.getStatus().getLabel());

        labelSkor.setText(tugas.isSelesai() ? "-" : String.format(Locale.ROOT, "%.2f", tugas.hitungPrioritas()));
        labelBobot.setText(tugas.getBobot() + " / " + Konstanta.BOBOT_MAKS);
        labelEstimasi.setText(Gaya.formatJam(tugas.getEstimasiJam()));

        labelDeadline.setText(Gaya.formatTanggalLengkap(tugas.getDeadline()));
        long sisa = tugas.getSisaHari();
        if (tugas.isSelesai()) {
            labelJudulDeadline.setText("Deadline · selesai");
            labelJudulDeadline.setForeground(Gaya.HIJAU);
            labelDeadline.setForeground(Gaya.TINTA);
        } else if (tugas.isTerlambat()) {
            labelJudulDeadline.setText("Deadline · lewat " + (-sisa) + " hari");
            labelJudulDeadline.setForeground(Gaya.MERAH_TEKS);
            labelDeadline.setForeground(Gaya.MERAH_TEKS);
        } else if (sisa == 0) {
            labelJudulDeadline.setText("Deadline · hari ini");
            labelJudulDeadline.setForeground(Gaya.KUNING_TEKS);
            labelDeadline.setForeground(Gaya.TINTA);
        } else if (sisa == 1) {
            labelJudulDeadline.setText("Deadline · besok (1 hari lagi)");
            labelJudulDeadline.setForeground(Gaya.KUNING_TEKS);
            labelDeadline.setForeground(Gaya.TINTA);
        } else {
            labelJudulDeadline.setText("Deadline · " + sisa + " hari lagi");
            labelJudulDeadline.setForeground(Gaya.TINTA_MUDA);
            labelDeadline.setForeground(Gaya.TINTA);
        }

        tombolMulai.setEnabled(tugas.getStatus() == StatusTugas.BELUM_DIKERJAKAN);
        String alasan = Gaya.alasanBelumBisaSelesai(tugas);
        tombolSelesai.setEnabled(!tugas.isSelesai() && alasan == null);
        tombolSelesai.setToolTipText(tugas.isSelesai() ? null : alasan);
        tombolBatal.setEnabled(tugas.getStatus() == StatusTugas.SELESAI);

        isiKonteks(tugas);
        revalidate();
        repaint();
    }

    private void perbaruiRingkasan(RuangKerja ruangKerja, String kataCari, int jumlahTampil) {
        if (ruangKerja == null) {
            labelJudulRingkas.setText("Belum ada ruang kerja");
            labelPetunjukRingkas.setText("Tambahkan ruang kerja baru di panel kiri untuk mulai mencatat tugas");
            panelMetrikRingkas.setVisible(false);
            return;
        }
        panelMetrikRingkas.setVisible(true);
        String kueri = kataCari == null ? "" : kataCari.trim();
        if (!kueri.isEmpty() && jumlahTampil == 0) {
            labelJudulRingkas.setText("Tidak ada tugas cocok");
            labelPetunjukRingkas.setText(
                    "Tidak ditemukan tugas dengan kata kunci \"" + kueri + "\" di " + ruangKerja.getKode());
        } else if (ruangKerja.getDaftarTugas().isEmpty()) {
            labelJudulRingkas.setText("Belum ada tugas di " + ruangKerja.getKode());
            labelPetunjukRingkas.setText(
                    "Klik + Tugas baru atau tekan Ctrl+N untuk menambahkan tugas pertama");
        } else {
            labelJudulRingkas.setText("Ringkasan " + ruangKerja.getKode());
            labelPetunjukRingkas.setText(
                    "Pilih satu baris tugas untuk pratinjau cepat, atau klik dua kali untuk detail lengkap");
        }

        int terlambat = 0;
        double totalJamAktif = 0;
        for (Tugas item : ruangKerja.getDaftarTugas()) {
            if (item.isTerlambat()) {
                terlambat++;
            }
            if (!item.isSelesai()) {
                totalJamAktif += item.getEstimasiJam();
            }
        }
        labelTerlambatRingkas.setText(terlambat + " tugas");
        labelTerlambatRingkas.setForeground(terlambat > 0 ? Gaya.MERAH_TEKS : Gaya.TINTA);
        labelJamRingkas.setText(Gaya.formatJam(totalJamAktif));
    }

    private void isiKonteks(Tugas tugas) {
        wadahKonteks.removeAll();
        if (tugas instanceof TugasKelompok kelompok) {
            List<Pengguna> anggota = kelompok.getAnggota();
            labelJudulKonteks.setText(
                    "Anggota (" + kelompok.hitungBagianSelesai() + "/" + anggota.size() + " selesai)");
            int batas = anggota.size() > 3 ? 2 : anggota.size();
            for (int i = 0; i < batas; i++) {
                Pengguna orang = anggota.get(i);
                boolean selesai = kelompok.isBagianSelesai(orang.getId());
                wadahKonteks.add(barisCentang(selesai, orang.getNama(), selesai ? "selesai" : "belum"));
                wadahKonteks.add(Box.createVerticalStrut(3));
            }
            if (anggota.size() > 3) {
                wadahKonteks.add(barisCatatan("+" + (anggota.size() - 2) + " anggota lainnya"));
            }
            return;
        }

        List<Subtask> daftarSub = tugas.getDaftarSubtask();
        if (!daftarSub.isEmpty()) {
            int selesai = 0;
            for (Subtask sub : daftarSub) {
                if (sub.isSelesai()) {
                    selesai++;
                }
            }
            labelJudulKonteks.setText("Subtask (" + selesai + "/" + daftarSub.size() + " selesai)");
            int batas = daftarSub.size() > 3 ? 2 : daftarSub.size();
            for (int i = 0; i < batas; i++) {
                Subtask sub = daftarSub.get(i);
                wadahKonteks.add(barisCentang(sub.isSelesai(), sub.getJudul(),
                        Gaya.formatTanggalLengkap(sub.getDeadline())));
                wadahKonteks.add(Box.createVerticalStrut(3));
            }
            if (daftarSub.size() > 3) {
                wadahKonteks.add(barisCatatan("+" + (daftarSub.size() - 2) + " subtask lainnya"));
            }
            return;
        }

        if (tugas instanceof TugasBerulang berulang) {
            labelJudulKonteks.setText("Jadwal berulang");
            wadahKonteks.add(barisCatatan(
                    "Dibuat ulang otomatis setiap " + berulang.getIntervalHari() + " hari setelah selesai"));
            wadahKonteks.add(Box.createVerticalStrut(4));
            List<RiwayatStatus> riwayat = tugas.getRiwayat();
            if (!riwayat.isEmpty()) {
                RiwayatStatus terakhir = riwayat.get(riwayat.size() - 1);
                wadahKonteks.add(barisRiwayat(Gaya.formatWaktu(terakhir.getWaktu()), terakhir.getKeterangan()));
            }
            return;
        }

        labelJudulKonteks.setText("Riwayat terakhir");
        List<RiwayatStatus> riwayat = tugas.getRiwayat();
        int mulai = Math.max(0, riwayat.size() - 3);
        for (int i = riwayat.size() - 1; i >= mulai; i--) {
            RiwayatStatus entri = riwayat.get(i);
            wadahKonteks.add(barisRiwayat(Gaya.formatWaktu(entri.getWaktu()), entri.getKeterangan()));
            wadahKonteks.add(Box.createVerticalStrut(3));
        }
    }

    private JPanel barisCentang(boolean selesai, String teks, String kanan) {
        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel kiri = new JLabel(teks);
        kiri.setFont(Gaya.teks());
        kiri.setForeground(selesai ? Gaya.TINTA_MUDA : Gaya.TINTA);
        kiri.setIcon(selesai ? CENTANG_MINI_YA : CENTANG_MINI_BELUM);
        kiri.setIconTextGap(8);

        JLabel meta = new JLabel(kanan);
        kiri.setToolTipText(teks);
        meta.setFont(Gaya.monoKecil());
        meta.setForeground(selesai ? Gaya.HIJAU : Gaya.TINTA_MUDA);

        baris.add(kiri, BorderLayout.CENTER);
        baris.add(meta, BorderLayout.EAST);
        return baris;
    }

    private JPanel barisRiwayat(String waktu, String keterangan) {
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel jam = new JLabel(waktu);
        jam.setFont(Gaya.monoKecil());
        jam.setForeground(Gaya.TINTA_MUDA);

        JLabel isi = new JLabel(keterangan);
        isi.setToolTipText(keterangan);
        isi.setFont(Gaya.teks());
        isi.setForeground(Gaya.TINTA_SEKUNDER);

        baris.add(jam, BorderLayout.WEST);
        baris.add(isi, BorderLayout.CENTER);
        return baris;
    }

    private JLabel barisCatatan(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Gaya.teks());
        label.setForeground(Gaya.TINTA_SEKUNDER);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Kotak centang kecil 11px yang digambar presisi agar sejajar dengan teks daftar. */
    private static final class IkonMini implements Icon {

        private static final int SISI = 11;
        private final boolean terpilih;

        IkonMini(boolean terpilih) {
            this.terpilih = terpilih;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (terpilih) {
                p.setColor(Gaya.TINTA);
                p.fill(new RoundRectangle2D.Float(x, y, SISI, SISI, 3f, 3f));
                p.setColor(Gaya.PANEL);
                p.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                p.drawLine(x + 2, y + 6, x + 4, y + 8);
                p.drawLine(x + 4, y + 8, x + 9, y + 3);
            } else {
                p.setColor(Gaya.GARIS_KUAT);
                p.setStroke(new BasicStroke(1.1f));
                p.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, SISI - 1f, SISI - 1f, 3f, 3f));
            }
            p.dispose();
        }

        @Override
        public int getIconWidth() {
            return SISI;
        }

        @Override
        public int getIconHeight() {
            return SISI;
        }
    }
}
