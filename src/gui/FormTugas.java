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

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.ArrayList;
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
    private final JPanel barisInterval;
    private final JPanel barisAnggota;
    private final JLabel labelPetunjuk = new JLabel();
    private final JLabel labelGalat = new JLabel();
    private final Kotak bannerGalat = Gaya.buatBannerGalat(labelGalat);

    private boolean berhasil;

    public FormTugas(JFrame induk, TugasService service, String kodeRuangKerja, List<Pengguna> kontak) {
        this(induk, service, kodeRuangKerja, kontak, null);
    }

    FormTugas(Window induk, TugasService service, String kodeRuangKerja,
              List<Pengguna> kontak, Tugas tugasAwal) {
        super(induk, tugasAwal == null ? "Tugas baru" : "Ubah tugas", Dialog.ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.kodeRuangKerja = kodeRuangKerja;
        this.tugasAwal = tugasAwal;
        this.kontak = new ArrayList<>();
        if (tugasAwal instanceof TugasKelompok kelompok) {
            this.kontak.addAll(kelompok.getAnggota());
        }
        for (Pengguna pengguna : kontak) {
            if (!this.kontak.contains(pengguna)) {
                this.kontak.add(pengguna);
            }
        }
        this.daftarAnggota = new DaftarAnggota(this.kontak);
        this.barisAnggota = Gaya.baris("Anggota", daftarAnggota);

        JLabel satuanHari = Gaya.labelKecil("hari");
        isiInterval.getAccessibleContext().setAccessibleName("Interval, dalam hari");
        isiEstimasi.getAccessibleContext().setAccessibleName("Estimasi, dalam jam");
        this.barisInterval = Gaya.baris("Interval",
                Gaya.deret(6, tombolKurangInterval, isiInterval, tombolTambahInterval, satuanHari));

        setContentPane(bangunTampilan());
        pasangAksi();
        muatIsianAwal();
        Gaya.pasangTutupEscape(this);
        perbaruiJenis();
        pack();
        setSize(Math.max(600, getWidth()), Math.min(getHeight(), 680));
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

        if (tugasAwal == null) {
            isi.add(Gaya.baris("Jenis", wadahJenis));
        } else {
            JLabel jenis = new JLabel(tugasAwal.getJenis());
            jenis.setFont(Gaya.teksTebal());
            isi.add(Gaya.baris("Jenis", jenis));
        }
        isi.add(sela(12));
        isi.add(Gaya.baris("Judul", isiJudul));
        isi.add(sela(12));
        isi.add(Gaya.baris("Deadline", pilihDeadline));
        isi.add(sela(12));
        isi.add(Gaya.baris("Bobot", panelBobot));
        isi.add(sela(12));
        isi.add(Gaya.baris("Estimasi", panelEstimasi));
        isi.add(sela(12));
        isi.add(barisInterval);
        isi.add(barisAnggota);
        isi.add(sela(4));
        isi.add(Gaya.baris("", wadahSubtask));

        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.add(isi, BorderLayout.NORTH);

        JScrollPane gulungan = Gulir.bungkus(bungkus);
        gulungan.setBorder(null);
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(false);

        akar.add(kepala, BorderLayout.NORTH);
        akar.add(gulungan, BorderLayout.CENTER);
        akar.add(bangunKaki(), BorderLayout.SOUTH);
        return akar;
    }

    private JPanel sela(int tinggi) {
        JPanel sela = new JPanel();
        sela.setOpaque(false);
        sela.setPreferredSize(new Dimension(10, tinggi));
        sela.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
        return sela;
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
            daftarAnggota.tambah(pengguna, this::sembunyikanGalat);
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

    private void perbaruiJenis() {
        int jenis = pilihJenis.getTerpilih();
        barisInterval.setVisible(jenis == 1);
        barisAnggota.setVisible(jenis == 2);
        centangSubtask.setVisible(tugasAwal == null && jenis == 0);
        if (tugasAwal != null) {
            labelPetunjuk.setText(tugasAwal.isSelesai() && jenis == 2
                    ? "Buka kembali tugas untuk mengubah anggota" : tugasAwal.getId());
            return;
        }
        labelPetunjuk.setText(switch (jenis) {
            case 1 -> "Tugas berulang dibuat lagi otomatis setelah diselesaikan";
            case 2 -> "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota";
            default -> "Tugas biasa bisa diberi subtask sebagai daftar periksa";
        });
        sembunyikanGalat();
        revalidate();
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
        } else if (pilihJenis.getTerpilih() == 2 && !daftarAnggota.kotak.isEmpty()) {
            daftarAnggota.kotak.get(0).requestFocusInWindow();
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
                    && kelompok.getAnggota().equals(terpilih);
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
        bannerGalat.setVisible(true);
    }

    private void sembunyikanGalat() {
        bannerGalat.setVisible(false);
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    /** Daftar pilih anggota dengan penghitung langsung jumlah anggota terpilih. */
    private static final class DaftarAnggota extends JPanel {

        private static final long serialVersionUID = 1L;

        private final transient List<Centang> kotak = new ArrayList<>();
        private final transient List<Pengguna> daftarPengguna;
        private final JPanel isi = new JPanel();
        private final JLabel labelHitung = new JLabel();

        DaftarAnggota(List<Pengguna> daftarPengguna) {
            super(new BorderLayout(0, 4));
            this.daftarPengguna = new ArrayList<>(daftarPengguna);
            setOpaque(false);
            isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
            isi.setBackground(Gaya.PANEL);
            isi.setBorder(Gaya.jarak(6, 10, 6, 10));
            JScrollPane gulungan = Gulir.bungkus(isi);
            gulungan.setPreferredSize(new Dimension(320, 104));
            gulungan.setBorder(null);
            Kotak bingkai = new Kotak(new BorderLayout(), Gaya.PANEL, Gaya.RADIUS_KONTROL, 1, Gaya.GARIS_KUAT);
            bingkai.add(gulungan, BorderLayout.CENTER);

            labelHitung.setFont(Gaya.labelKecil());
            labelHitung.setForeground(Gaya.TINTA_MUDA);
            add(bingkai, BorderLayout.CENTER);
            add(labelHitung, BorderLayout.SOUTH);
        }

        void tambah(Pengguna pengguna, Runnable saatUbah) {
            Centang satu = new Centang(pengguna.getNama() + " (" + pengguna.getId() + ")");
            satu.saatUbah(nilai -> {
                perbaruiHitung();
                if (saatUbah != null) {
                    saatUbah.run();
                }
            });
            kotak.add(satu);
            isi.add(satu);
        }

        void pilihAwal(int jumlah) {
            for (int i = 0; i < Math.min(jumlah, kotak.size()); i++) {
                kotak.get(i).setTerpilih(true);
            }
            perbaruiHitung();
        }

        void pilihAnggota(List<Pengguna> anggota, boolean bisaUbah) {
            for (int i = 0; i < kotak.size(); i++) {
                kotak.get(i).setTerpilih(anggota.contains(daftarPengguna.get(i)));
                kotak.get(i).setEnabled(bisaUbah);
            }
            perbaruiHitung();
        }

        private void perbaruiHitung() {
            int jumlah = terpilih().size();
            labelHitung.setText(jumlah + " anggota dipilih (minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + ")");
            labelHitung.setForeground(jumlah < Konstanta.MIN_ANGGOTA_KELOMPOK
                    ? Gaya.MERAH_TEKS : Gaya.TINTA_MUDA);
        }

        List<Pengguna> terpilih() {
            List<Pengguna> hasil = new ArrayList<>();
            for (int i = 0; i < kotak.size(); i++) {
                if (kotak.get(i).isTerpilih()) {
                    hasil.add(daftarPengguna.get(i));
                }
            }
            return hasil;
        }
    }
}
