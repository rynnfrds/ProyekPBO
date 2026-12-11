package gui;

import exception.InputTidakValidException;
import exception.TodoException;
import model.Konstanta;
import model.Pengguna;
import model.Tugas;
import model.TugasBerulang;
import model.TugasBiasa;
import model.TugasKelompok;
import service.TugasService;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Form tambah tugas dengan pemilih kalender lengkap, pemilih bobot 1-5 beserta
 * artinya, tombol langkah estimasi/interval, dan pesan kesalahan sebaris.
 */
public final class FormTugas extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final String[] ARTI_BOBOT = {
            "Sangat ringan", "Ringan", "Sedang", "Penting", "Sangat penting"
    };

    private final transient TugasService service;
    private final transient List<Pengguna> kontak;
    private final String kodeRuangKerja;
    private final transient Tugas tugasAwal;

    private final PilihanBlok pilihJenis = new PilihanBlok();
    private final JTextField isiJudul = Gaya.isian(300, "Contoh: Laporan praktikum 13");
    private final PilihTanggal pilihDeadline = new PilihTanggal(
            LocalDate.now().plusDays(Konstanta.ISIAN_AWAL_DEADLINE_HARI));
    private final PilihanBlok pilihBobot = new PilihanBlok();
    private final JLabel labelArtiBobot = new JLabel();

    private final JButton tombolKurangEstimasi = Gaya.tombolLangkah("-");
    private final JTextField isiEstimasi = Gaya.isian(76, "jam");
    private final JButton tombolTambahEstimasi = Gaya.tombolLangkah("+");

    private final JButton tombolKurangInterval = Gaya.tombolLangkah("-");
    private final JTextField isiInterval = Gaya.isian(76, "hari");
    private final JButton tombolTambahInterval = Gaya.tombolLangkah("+");

    private final DaftarAnggota daftarAnggota;
    private final Centang centangSubtask = new Centang("Tambahkan dua subtask contoh");
    private final JPanel bungkusInterval;
    private final JPanel bungkusAnggota;
    private JPanel bungkusSubtask;
    private final JLabel labelPetunjuk = new JLabel();
    private final JLabel labelGalat = new JLabel();
    private final Kotak bannerGalat = Gaya.buatBannerGalat(labelGalat);

    private boolean berhasil;
    private boolean kontakBerubah;

    public FormTugas(JFrame induk, TugasService service, String kodeRuangKerja, List<Pengguna> kontak) {
        this(induk, service, kodeRuangKerja, kontak, null);
    }

    FormTugas(Window induk, TugasService service, String kodeRuangKerja,
              List<Pengguna> kontak, Tugas tugasAwal) {
        super(induk, tugasAwal == null ? "Tugas baru" : "Ubah tugas", Dialog.ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.kodeRuangKerja = kodeRuangKerja;
        this.tugasAwal = tugasAwal;
        service.daftarkanKontak(kontak);
        this.kontak = new ArrayList<>(service.semuaKontak());
        if (tugasAwal instanceof TugasKelompok kelompok) {
            for (Pengguna pengguna : kelompok.getAnggota()) {
                if (!this.kontak.contains(pengguna)) {
                    this.kontak.add(pengguna);
                }
            }
        }
        this.daftarAnggota = new DaftarAnggota();
        this.bungkusAnggota = baris(Gaya.baris("Anggota", daftarAnggota));

        JLabel satuanHari = Gaya.labelKecil("hari");
        isiInterval.getAccessibleContext().setAccessibleName("Interval, dalam hari");
        isiEstimasi.getAccessibleContext().setAccessibleName("Estimasi, dalam jam");
        this.bungkusInterval = baris(Gaya.baris("Interval",
                Gaya.deret(6, tombolKurangInterval, isiInterval, tombolTambahInterval, satuanHari)));

        setContentPane(bangunTampilan());
        pasangAksi();
        muatIsianAwal();
        Gaya.pasangTutupEscape(this);
        perbaruiJenis();
        sesuaikanUkuran();
        setLocationRelativeTo(induk);
        Gaya.muatkanKeLayar(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent kejadian) {
                isiJudul.requestFocusInWindow();
            }
        });
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout(0, 18));
        akar.setBackground(Gaya.KERTAS);
        akar.setBorder(Gaya.jarak(24, 24, 20, 24));

        JPanel kepala = new JPanel(new BorderLayout(0, 4));
        kepala.setOpaque(false);
        JLabel judul = new JLabel((tugasAwal == null ? "Tugas baru di " : "Ubah tugas di ") + kodeRuangKerja);
        judul.setFont(Gaya.judulSedang());
        judul.setForeground(Gaya.TINTA);
        labelPetunjuk.setFont(Gaya.labelKecil());
        labelPetunjuk.setForeground(Gaya.TINTA_MUDA);
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(labelPetunjuk, BorderLayout.SOUTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        pilihJenis.tambah("Biasa", null);
        pilihJenis.tambah("Berulang", null);
        pilihJenis.tambah("Kelompok", null);

        for (int b = Konstanta.BOBOT_MIN; b <= Konstanta.BOBOT_MAKS; b++) {
            pilihBobot.tambah(String.valueOf(b), null);
        }
        pilihBobot.pilih(Konstanta.ISIAN_AWAL_BOBOT - Konstanta.BOBOT_MIN);

        isiEstimasi.setFont(Gaya.mono());
        isiInterval.setFont(Gaya.mono());

        JPanel wadahJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wadahJenis.setOpaque(false);
        wadahJenis.add(pilihJenis);

        labelArtiBobot.setFont(Gaya.labelKecil());
        labelArtiBobot.setForeground(Gaya.TINTA_SEKUNDER);
        JPanel panelBobot = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelBobot.setOpaque(false);
        panelBobot.add(Gaya.deret(10, pilihBobot, labelArtiBobot));

        JLabel satuanJam = Gaya.labelKecil("jam");
        JPanel panelEstimasi = Gaya.deret(6, tombolKurangEstimasi, isiEstimasi, tombolTambahEstimasi, satuanJam);

        JPanel wadahSubtask = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wadahSubtask.setOpaque(false);
        wadahSubtask.add(centangSubtask);

        JPanel barisJenis = tugasAwal == null
                ? Gaya.baris("Jenis", wadahJenis)
                : Gaya.baris("Jenis", membuatLabelJenis());
        bungkusSubtask = Gaya.baris("", wadahSubtask);
        bungkusSubtask.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(baris(barisJenis));
        isi.add(baris(Gaya.baris("Judul", isiJudul)));
        isi.add(baris(Gaya.baris("Deadline", pilihDeadline)));
        isi.add(baris(Gaya.baris("Bobot", panelBobot)));
        isi.add(baris(Gaya.baris("Estimasi", panelEstimasi)));
        isi.add(bungkusInterval);
        isi.add(bungkusAnggota);
        isi.add(bungkusSubtask);

        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.add(isi, BorderLayout.NORTH);

        JScrollPane gulungan = Gulir.bungkus(bungkus);
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(false);
        gulungan.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        akar.add(kepala, BorderLayout.NORTH);
        akar.add(gulungan, BorderLayout.CENTER);
        akar.add(bangunKaki(), BorderLayout.SOUTH);
        return akar;
    }

    private JLabel membuatLabelJenis() {
        JLabel jenis = new JLabel(tugasAwal.getJenis());
        jenis.setFont(Gaya.teksTebal());
        return jenis;
    }

    /**
     * Membungkus satu baris isian beserta jarak bawahnya agar menyembunyikan
     * baris juga menghilangkan jaraknya, bukan menyisakan lubang.
     */
    private JPanel baris(JPanel isian) {
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.add(isian, BorderLayout.CENTER);
        JPanel sela = new JPanel();
        sela.setOpaque(false);
        sela.setPreferredSize(new Dimension(10, 12));
        bungkus.add(sela, BorderLayout.SOUTH);
        bungkus.setAlignmentX(LEFT_ALIGNMENT);
        return bungkus;
    }

    private JPanel bangunKaki() {
        JPanel kaki = new JPanel(new BorderLayout(0, 10));
        kaki.setOpaque(false);

        JPanel barisTombol = new JPanel(new BorderLayout());
        barisTombol.setOpaque(false);
        barisTombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.GARIS),
                Gaya.jarak(16, 0, 0, 0)));
        JButton batal = Gaya.tombol("Batal");
        JButton simpan = Gaya.tombolUtama("Simpan");
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(this::simpan);
        getRootPane().setDefaultButton(simpan);
        barisTombol.add(Gaya.deret(8, batal, simpan), BorderLayout.EAST);

        kaki.add(bannerGalat, BorderLayout.NORTH);
        kaki.add(barisTombol, BorderLayout.CENTER);
        return kaki;
    }

    private void pasangAksi() {
        pilihJenis.saatUbah(indeks -> perbaruiJenis());
        pilihBobot.saatUbah(indeks -> {
            perbaruiArtiBobot();
            sembunyikanGalat();
        });
        pilihDeadline.saatUbah(tgl -> sembunyikanGalat());

        isiEstimasi.setText(String.valueOf(Konstanta.ISIAN_AWAL_ESTIMASI_JAM));
        isiInterval.setText(String.valueOf(Konstanta.ISIAN_AWAL_INTERVAL_HARI));

        tombolKurangEstimasi.addActionListener(e -> ubahEstimasi(-0.5));
        tombolTambahEstimasi.addActionListener(e -> ubahEstimasi(0.5));
        tombolKurangInterval.addActionListener(e -> ubahInterval(-1));
        tombolTambahInterval.addActionListener(e -> ubahInterval(1));

        for (Pengguna pengguna : kontak) {
            daftarAnggota.tambah(pengguna, this::sembunyikanGalat, false);
        }
        if (tugasAwal == null) {
            daftarAnggota.pilihAwal(Konstanta.MIN_ANGGOTA_KELOMPOK);
        }
        perbaruiArtiBobot();

        DocumentListener penghapusGalat = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                sembunyikanGalat();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                sembunyikanGalat();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                sembunyikanGalat();
            }
        };
        isiJudul.getDocument().addDocumentListener(penghapusGalat);
        isiEstimasi.getDocument().addDocumentListener(penghapusGalat);
        isiInterval.getDocument().addDocumentListener(penghapusGalat);
    }

    private void muatIsianAwal() {
        if (tugasAwal == null) {
            return;
        }
        isiJudul.setText(tugasAwal.getJudul());
        pilihDeadline.setTanggal(tugasAwal.getDeadline());
        pilihBobot.pilih(tugasAwal.getBobot() - Konstanta.BOBOT_MIN);
        isiEstimasi.setText(Double.toString(tugasAwal.getEstimasiJam()));
        if (tugasAwal instanceof TugasBerulang berulang) {
            pilihJenis.pilih(1);
            isiInterval.setText(Integer.toString(berulang.getIntervalHari()));
        } else if (tugasAwal instanceof TugasKelompok kelompok) {
            pilihJenis.pilih(2);
            daftarAnggota.pilihAnggota(kelompok.getAnggota(), !kelompok.isSelesai());
        }
    }

    private void perbaruiArtiBobot() {
        int indeks = Math.max(0, Math.min(ARTI_BOBOT.length - 1, pilihBobot.getTerpilih()));
        labelArtiBobot.setText(ARTI_BOBOT[indeks]);
    }

    private void ubahEstimasi(double delta) {
        double sekarang;
        try {
            sekarang = Double.parseDouble(isiEstimasi.getText().trim().replace(",", "."));
        } catch (NumberFormatException kesalahan) {
            sekarang = 1.0;
        }
        if (!Double.isFinite(sekarang)) {
            sekarang = 1.0;
        }
        double baru = Math.max(0.5, sekarang + delta);
        if (baru == Math.rint(baru)) {
            isiEstimasi.setText(String.valueOf((long) baru));
        } else {
            isiEstimasi.setText(String.format(Locale.ROOT, "%.1f", baru));
        }
        sembunyikanGalat();
    }

    private void ubahInterval(int delta) {
        int sekarang;
        try {
            sekarang = Integer.parseInt(isiInterval.getText().trim());
        } catch (NumberFormatException kesalahan) {
            sekarang = Konstanta.INTERVAL_MIN;
        }
        long baru = Math.min(Integer.MAX_VALUE, Math.max(Konstanta.INTERVAL_MIN, (long) sekarang + delta));
        isiInterval.setText(String.valueOf(baru));
        sembunyikanGalat();
    }

    private void sesuaikanUkuran() {
        pack();
        Rectangle area = Gaya.areaLayar();
        int lebar = Math.max(600, Math.min(getWidth(), area.width - 24));
        int tinggi = Math.min(getHeight(), area.height - 24);
        setSize(lebar, tinggi);
        Gaya.muatkanKeLayar(this);
    }

    private void perbaruiJenis() {
        int jenis = pilihJenis.getTerpilih();
        bungkusInterval.setVisible(jenis == 1);
        bungkusAnggota.setVisible(jenis == 2);
        bungkusSubtask.setVisible(tugasAwal == null && jenis == 0);
        if (jenis != 2) {
            daftarAnggota.batalGantiNama();
        }
        if (tugasAwal != null) {
            labelPetunjuk.setText(tugasAwal.isSelesai() && jenis == 2
                    ? "Buka kembali tugas untuk mengubah anggota" : tugasAwal.getId());
        } else {
            labelPetunjuk.setText(switch (jenis) {
                case 1 -> "Tugas berulang dibuat lagi otomatis setelah diselesaikan";
                case 2 -> "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota";
                default -> "Tugas biasa bisa diberi subtask sebagai daftar periksa";
            });
        }
        sembunyikanGalat();
        revalidate();
        if (isDisplayable()) {
            sesuaikanUkuran();
        }
    }

    private void simpan(ActionEvent kejadian) {
        try {
            Tugas rancangan = buatTugas();
            if (tugasAwal == null) {
                service.tambahTugas(kodeRuangKerja, rancangan);
            } else {
                service.ubahTugas(kodeRuangKerja, rancangan);
            }
            berhasil = true;
            dispose();
        } catch (InputTidakValidException kesalahan) {
            tampilkanGalat(kesalahan.getMessage());
            fokusKolomBermasalah();
        } catch (TodoException kesalahan) {
            tampilkanGalat(kesalahan.getMessage());
        }
    }

    private void fokusKolomBermasalah() {
        if (isiJudul.getText().isBlank()) {
            isiJudul.requestFocusInWindow();
            return;
        }
        try {
            double jam = bacaPecahan(isiEstimasi.getText(), "Estimasi jam");
            if (!Double.isFinite(jam) || jam <= 0) {
                isiEstimasi.requestFocusInWindow();
                return;
            }
        } catch (InputTidakValidException kesalahan) {
            isiEstimasi.requestFocusInWindow();
            return;
        }
        if (pilihJenis.getTerpilih() == 1) {
            isiInterval.requestFocusInWindow();
        } else if (pilihJenis.getTerpilih() == 2) {
            daftarAnggota.fokusPertama();
        }
    }

    private Tugas buatTugas() throws TodoException {
        String judul = isiJudul.getText();
        LocalDate deadline = pilihDeadline.getTanggal();
        int bobot = Konstanta.BOBOT_MIN + Math.max(0, pilihBobot.getTerpilih());
        double estimasi = bacaPecahan(isiEstimasi.getText(), "Estimasi jam");
        String id = tugasAwal == null ? service.buatIdTugas() : tugasAwal.getId();
        int jenis = pilihJenis.getTerpilih();

        if (jenis == 1) {
            int interval = bacaAngka(isiInterval.getText(), "Interval");
            return new TugasBerulang(id, judul, deadline, bobot, estimasi, interval);
        }
        if (jenis == 2) {
            List<Pengguna> terpilih = daftarAnggota.terpilih();
            boolean anggotaTetap = tugasAwal instanceof TugasKelompok kelompok
                    && new LinkedHashSet<>(kelompok.getAnggota()).equals(new LinkedHashSet<>(terpilih));
            if (!anggotaTetap && terpilih.size() < Konstanta.MIN_ANGGOTA_KELOMPOK) {
                throw new InputTidakValidException(
                        "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota.");
            }
            TugasKelompok kelompok = new TugasKelompok(id, judul, deadline, bobot, estimasi);
            for (Pengguna pengguna : terpilih) {
                kelompok.tambahAnggota(pengguna);
            }
            return kelompok;
        }
        Tugas biasa = new TugasBiasa(id, judul, deadline, bobot, estimasi);
        if (tugasAwal == null && centangSubtask.isTerpilih()) {
            biasa.tambahSubtaskBawaan();
        }
        return biasa;
    }

    private int bacaAngka(String teks, String nama) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException kesalahan) {
            throw new InputTidakValidException(nama + " harus berupa angka.");
        }
    }

    private double bacaPecahan(String teks, String nama) {
        try {
            return Double.parseDouble(teks.trim().replace(",", "."));
        } catch (NumberFormatException kesalahan) {
            throw new InputTidakValidException(nama + " harus berupa angka, contoh 2 atau 1,5.");
        }
    }

    private void tampilkanGalat(String pesan) {
        labelGalat.setText(pesan);
        if (!bannerGalat.isVisible()) {
            bannerGalat.setVisible(true);
            if (isDisplayable()) {
                sesuaikanUkuran();
            }
        }
    }

    private void sembunyikanGalat() {
        if (bannerGalat.isVisible()) {
            bannerGalat.setVisible(false);
            if (isDisplayable()) {
                sesuaikanUkuran();
            }
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    public boolean isKontakBerubah() {
        return kontakBerubah;
    }

    /** Daftar pilih anggota lengkap dengan tambah anggota baru dan ganti nama sebaris. */
    private final class DaftarAnggota extends JPanel {

        private static final long serialVersionUID = 1L;

        private final transient List<BarisAnggota> baris = new ArrayList<>();
        private final JPanel isi = new JPanel();
        private final JScrollPane gulungan = Gulir.bungkus(isi);
        private final JTextField isiNamaAnggota = Gaya.isian(190, "Nama anggota baru…");
        private final JButton tombolAksiAnggota = Gaya.tombol("Tambah");
        private final JButton tombolBatalAnggota = Gaya.tombol("Batal");
        private final JLabel labelHitung = new JLabel();
        private transient Pengguna penggunaDiedit;

        DaftarAnggota() {
            super(new BorderLayout(0, 6));
            setOpaque(false);

            isiNamaAnggota.getAccessibleContext().setAccessibleName("Nama anggota baru");
            tombolBatalAnggota.setVisible(false);
            isiNamaAnggota.addActionListener(e -> aksiAnggota());
            tombolAksiAnggota.addActionListener(e -> aksiAnggota());
            tombolBatalAnggota.addActionListener(e -> batalGantiNama());
            isiNamaAnggota.getInputMap(JComponent.WHEN_FOCUSED)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batalAnggota");
            isiNamaAnggota.getActionMap().put("batalAnggota", new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    if (penggunaDiedit != null) {
                        batalGantiNama();
                    } else {
                        dispose();
                    }
                }
            });

            JPanel barTambah = new JPanel(new BorderLayout(6, 0));
            barTambah.setOpaque(false);
            barTambah.add(isiNamaAnggota, BorderLayout.CENTER);
            barTambah.add(Gaya.deret(6, tombolAksiAnggota, tombolBatalAnggota), BorderLayout.EAST);

            isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
            isi.setBackground(Gaya.PANEL);
            isi.setBorder(Gaya.jarak(6, 10, 6, 10));
            gulungan.setPreferredSize(new Dimension(340, 114));
            gulungan.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            Kotak bingkai = new Kotak(new BorderLayout(), Gaya.PANEL, Gaya.RADIUS_KONTROL, 1, Gaya.GARIS_KUAT);
            bingkai.add(gulungan, BorderLayout.CENTER);

            labelHitung.setFont(Gaya.labelKecil());
            labelHitung.setForeground(Gaya.TINTA_MUDA);
            add(barTambah, BorderLayout.NORTH);
            add(bingkai, BorderLayout.CENTER);
            add(labelHitung, BorderLayout.SOUTH);
        }

        void tambah(Pengguna pengguna, Runnable saatUbah, boolean terpilihAwal) {
            Centang satu = new Centang(teksAnggota(pengguna));
            satu.setTerpilih(terpilihAwal);
            satu.saatUbah(nilai -> {
                perbaruiHitung();
                if (saatUbah != null) {
                    saatUbah.run();
                }
            });
            JButton tombolGanti = buatTombolGanti(pengguna);
            JPanel wadah = new JPanel(new BorderLayout(8, 0)) {
                private static final long serialVersionUID = 1L;

                @Override
                public Dimension getMaximumSize() {
                    return new Dimension(Integer.MAX_VALUE, Math.max(28, getPreferredSize().height));
                }
            };
            wadah.setOpaque(false);
            wadah.setAlignmentX(LEFT_ALIGNMENT);
            wadah.add(satu, BorderLayout.CENTER);
            wadah.add(tombolGanti, BorderLayout.EAST);
            baris.add(new BarisAnggota(pengguna, satu, tombolGanti));
            isi.add(wadah);
            isi.revalidate();
            isi.repaint();
            perbaruiHitung();
        }

        private JButton buatTombolGanti(Pengguna pengguna) {
            JButton tombol = new JButton("Ganti nama");
            tombol.setFont(Gaya.labelKecil());
            tombol.setForeground(Gaya.TINTA_SEKUNDER);
            tombol.setContentAreaFilled(false);
            tombol.setBorderPainted(false);
            tombol.setFocusPainted(true);
            tombol.setBorder(Gaya.jarak(2, 6, 2, 6));
            tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tombol.getAccessibleContext().setAccessibleName("Ganti nama " + pengguna.getNama());
            tombol.setToolTipText("Ganti nama " + pengguna.getNama());
            tombol.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (tombol.isEnabled()) {
                        tombol.setForeground(Gaya.AKSEN);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    tombol.setForeground(tombol.isEnabled() ? Gaya.TINTA_SEKUNDER : Gaya.TINTA_MUDA);
                }
            });
            tombol.addActionListener(e -> mulaiGantiNama(pengguna));
            return tombol;
        }

        private void mulaiGantiNama(Pengguna pengguna) {
            if (!isiNamaAnggota.isEnabled()) {
                return;
            }
            penggunaDiedit = pengguna;
            isiNamaAnggota.setText(pengguna.getNama());
            tombolAksiAnggota.setText("Simpan nama");
            tombolBatalAnggota.setVisible(true);
            sembunyikanGalat();
            revalidate();
            isiNamaAnggota.requestFocusInWindow();
            isiNamaAnggota.selectAll();
        }

        void batalGantiNama() {
            penggunaDiedit = null;
            isiNamaAnggota.setText("");
            tombolAksiAnggota.setText("Tambah");
            tombolBatalAnggota.setVisible(false);
            revalidate();
        }

        private void aksiAnggota() {
            if (!isiNamaAnggota.isEnabled()) {
                return;
            }
            String teks = isiNamaAnggota.getText();
            try {
                if (penggunaDiedit != null) {
                    Pengguna hasil = service.ubahNamaKontak(penggunaDiedit.getId(), teks);
                    perbaruiTeksAnggota(hasil);
                    batalGantiNama();
                } else {
                    Pengguna baru = service.tambahKontak(teks);
                    tambah(baru, FormTugas.this::sembunyikanGalat, true);
                    isiNamaAnggota.setText("");
                    SwingUtilities.invokeLater(() -> {
                        JScrollBar vertikal = gulungan.getVerticalScrollBar();
                        vertikal.setValue(vertikal.getMaximum());
                    });
                }
                kontakBerubah = true;
                sembunyikanGalat();
            } catch (InputTidakValidException kesalahan) {
                tampilkanGalat(kesalahan.getMessage());
                isiNamaAnggota.requestFocusInWindow();
                isiNamaAnggota.selectAll();
            }
        }

        private void perbaruiTeksAnggota(Pengguna pengguna) {
            for (BarisAnggota item : baris) {
                if (item.pengguna.equals(pengguna)) {
                    item.centang.setText(teksAnggota(pengguna));
                    item.tombolGanti.getAccessibleContext().setAccessibleName("Ganti nama " + pengguna.getNama());
                    item.tombolGanti.setToolTipText("Ganti nama " + pengguna.getNama());
                }
            }
            isi.revalidate();
            isi.repaint();
        }

        private String teksAnggota(Pengguna pengguna) {
            return pengguna.getNama() + " (" + pengguna.getId() + ")";
        }

        void pilihAwal(int jumlah) {
            for (int i = 0; i < Math.min(jumlah, baris.size()); i++) {
                baris.get(i).centang.setTerpilih(true);
            }
            perbaruiHitung();
        }

        void pilihAnggota(List<Pengguna> anggota, boolean bisaUbah) {
            for (BarisAnggota item : baris) {
                item.centang.setTerpilih(anggota.contains(item.pengguna));
                item.centang.setEnabled(bisaUbah);
                item.tombolGanti.setEnabled(bisaUbah);
                item.tombolGanti.setForeground(bisaUbah ? Gaya.TINTA_SEKUNDER : Gaya.TINTA_MUDA);
            }
            isiNamaAnggota.setEnabled(bisaUbah);
            tombolAksiAnggota.setEnabled(bisaUbah);
            if (!bisaUbah) {
                batalGantiNama();
            }
            perbaruiHitung();
        }

        void fokusPertama() {
            if (!baris.isEmpty()) {
                baris.get(0).centang.requestFocusInWindow();
            }
        }

        private void perbaruiHitung() {
            int jumlah = terpilih().size();
            labelHitung.setText(jumlah + " anggota dipilih (minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + ")");
            labelHitung.setForeground(jumlah < Konstanta.MIN_ANGGOTA_KELOMPOK
                    ? Gaya.MERAH_TEKS : Gaya.TINTA_MUDA);
        }

        List<Pengguna> terpilih() {
            List<Pengguna> hasil = new ArrayList<>();
            for (BarisAnggota item : baris) {
                if (item.centang.isTerpilih()) {
                    hasil.add(item.pengguna);
                }
            }
            return hasil;
        }

        private record BarisAnggota(Pengguna pengguna, Centang centang, JButton tombolGanti) {}
    }
}
