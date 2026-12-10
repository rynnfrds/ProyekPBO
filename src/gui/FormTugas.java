package gui;

import exception.InputTidakValidException;
import exception.TodoException;
import model.Konstanta;
import model.Pengguna;
import model.Tugas;
import model.TugasBiasa;
import model.TugasBerulang;
import model.TugasKelompok;
import service.TugasService;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Form tambah tugas. Satu form menampung tiga jenis tugas; field yang tidak
 * dipakai disembunyikan agar pengguna tidak salah isi.
 */
public final class FormTugas extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient TugasService service;
    private final transient List<Pengguna> kontak;
    private final String kodeRuangKerja;

    private final PilihanBlok pilihJenis = new PilihanBlok();
    private final JTextField isiJudul = Gaya.isian(300);
    private final JTextField isiDeadline = Gaya.isian(300);
    private final JTextField isiBobot = Gaya.isian(110);
    private final JTextField isiEstimasi = Gaya.isian(110);
    private final JTextField isiInterval = Gaya.isian(110);
    private final DaftarAnggota daftarAnggota;
    private final Centang centangSubtask = new Centang("Tambahkan dua subtask contoh");
    private final JPanel barisInterval = Gaya.baris("Interval (hari)", isiInterval);
    private final JPanel barisAnggota;
    private final JLabel labelPetunjuk = new JLabel();

    private boolean berhasil;

    public FormTugas(JFrame induk, TugasService service, String kodeRuangKerja, List<Pengguna> kontak) {
        super(induk, "Tugas baru", true);
        this.service = service;
        this.kodeRuangKerja = kodeRuangKerja;
        this.kontak = new ArrayList<>(kontak);
        this.daftarAnggota = new DaftarAnggota(this.kontak);
        this.barisAnggota = Gaya.baris("Anggota", daftarAnggota);
        setContentPane(bangunTampilan());
        pasangAksi();
        perbaruiJenis();
        pack();
        setSize(Math.max(640, getWidth()), Math.min(getHeight(), 660));
        setLocationRelativeTo(induk);
        Gaya.muatkanKeLayar(this);
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.KERTAS);
        akar.setBorder(Gaya.jarak(18, 18, 18, 18));

        Kotak kotak = new Kotak(new BorderLayout(0, 16), Gaya.PANEL, Gaya.BAYANG);
        kotak.setBorder(Gaya.jarak(20, 22, 20, 22));

        JPanel kepala = new JPanel(new BorderLayout(0, 4));
        kepala.setOpaque(false);
        JLabel judul = new JLabel("Tugas baru di " + kodeRuangKerja);
        judul.setFont(Gaya.judulSedang());
        judul.setForeground(Gaya.TINTA);
        labelPetunjuk.setFont(Gaya.monoKecil());
        labelPetunjuk.setForeground(Gaya.TINTA_MUDA);
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(labelPetunjuk, BorderLayout.SOUTH);

        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        pilihJenis.tambah("Biasa", Ikon.TITIK);
        pilihJenis.tambah("Berulang", Ikon.UNDO);
        pilihJenis.tambah("Kelompok", Ikon.ORANG);

        JPanel bobotEstimasi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bobotEstimasi.setOpaque(false);
        bobotEstimasi.add(isiBobot);
        JLabel garis = new JLabel("/");
        garis.setFont(Gaya.teksTebal());
        garis.setForeground(Gaya.TINTA_MUDA);
        bobotEstimasi.add(garis);
        bobotEstimasi.add(isiEstimasi);
        JLabel satuan = new JLabel("bobot " + Konstanta.BOBOT_MIN + "-" + Konstanta.BOBOT_MAKS + "   jam");
        satuan.setFont(Gaya.monoKecil());
        satuan.setForeground(Gaya.TINTA_MUDA);
        bobotEstimasi.add(satuan);

        isi.add(Gaya.baris("Jenis", pilihJenis));
        isi.add(sela(10));
        isi.add(Gaya.baris("Judul", isiJudul));
        isi.add(sela(10));
        isi.add(Gaya.baris("Deadline", isiDeadline));
        isi.add(sela(10));
        isi.add(Gaya.baris("Bobot / estimasi", bobotEstimasi));
        isi.add(sela(10));
        isi.add(barisInterval);
        isi.add(sela(10));
        isi.add(barisAnggota);
        isi.add(sela(12));
        isi.add(centangSubtask);

        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.add(isi, BorderLayout.NORTH);

        JScrollPane gulungan = Gulir.bungkus(bungkus);
        gulungan.setBorder(null);
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(false);

        kotak.add(kepala, BorderLayout.NORTH);
        kotak.add(gulungan, BorderLayout.CENTER);
        kotak.add(bangunTombol(), BorderLayout.SOUTH);
        akar.add(kotak, BorderLayout.CENTER);
        return akar;
    }

    private JPanel sela(int tinggi) {
        JPanel sela = new JPanel();
        sela.setOpaque(false);
        sela.setPreferredSize(new Dimension(10, tinggi));
        sela.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
        return sela;
    }

    private JPanel bangunTombol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        javax.swing.JButton batal = Gaya.tombol("Batal", Ikon.SILANG);
        javax.swing.JButton simpan = Gaya.tombolUtama("Simpan", Ikon.CENTANG);
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(this::simpan);
        panel.add(batal);
        panel.add(simpan);
        return panel;
    }

    private void pasangAksi() {
        pilihJenis.saatUbah(indeks -> perbaruiJenis());
        isiDeadline.setToolTipText("Format " + Konstanta.POLA_TANGGAL);
        isiDeadline.setText(Konstanta.FORMAT_TANGGAL.format(
                LocalDate.now().plusDays(Konstanta.ISIAN_AWAL_DEADLINE_HARI)));
        isiBobot.setText(String.valueOf(Konstanta.ISIAN_AWAL_BOBOT));
        isiEstimasi.setText(String.valueOf(Konstanta.ISIAN_AWAL_ESTIMASI_JAM));
        isiInterval.setText(String.valueOf(Konstanta.ISIAN_AWAL_INTERVAL_HARI));
        for (Pengguna pengguna : kontak) {
            daftarAnggota.tambah(pengguna);
        }
        daftarAnggota.pilihAwal(Konstanta.MIN_ANGGOTA_KELOMPOK);
    }

    private void perbaruiJenis() {
        int jenis = pilihJenis.getTerpilih();
        barisInterval.setVisible(jenis == 1);
        barisAnggota.setVisible(jenis == 2);
        centangSubtask.setVisible(jenis == 0);
        labelPetunjuk.setText(switch (jenis) {
            case 1 -> "Tugas berulang dibuat lagi otomatis setelah diselesaikan.";
            case 2 -> "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota.";
            default -> "Tugas biasa bisa diberi subtask sebagai daftar periksa.";
        });
        pack();
        setSize(Math.max(640, getWidth()), Math.min(getHeight(), 660));
        // Jenis Kelompok menambah daftar anggota, jadi dialog bisa memanjang melewati taskbar.
        Gaya.muatkanKeLayar(this);
    }

    private void simpan(ActionEvent kejadian) {
        try {
            service.tambahTugas(kodeRuangKerja, buatTugas());
            berhasil = true;
            dispose();
        } catch (DateTimeParseException kesalahan) {
            peringatan("Deadline \"" + kesalahan.getParsedString() + "\" tidak dikenali. Pakai format "
                    + Konstanta.POLA_TANGGAL + ".");
        } catch (InputTidakValidException kesalahan) {
            peringatan(kesalahan.getMessage());
        } catch (TodoException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    private Tugas buatTugas() throws TodoException {
        String judul = isiJudul.getText();
        LocalDate deadline = LocalDate.parse(isiDeadline.getText().trim(), Konstanta.FORMAT_TANGGAL);
        int bobot = bacaAngka(isiBobot.getText(), "Bobot");
        double estimasi = bacaPecahan(isiEstimasi.getText(), "Estimasi jam");
        String id = service.buatIdTugas();
        int jenis = pilihJenis.getTerpilih();

        if (jenis == 1) {
            int interval = bacaAngka(isiInterval.getText(), "Interval");
            return new TugasBerulang(id, judul, deadline, bobot, estimasi, interval);
        }
        if (jenis == 2) {
            List<Pengguna> terpilih = daftarAnggota.terpilih();
            if (terpilih.size() < Konstanta.MIN_ANGGOTA_KELOMPOK) {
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
        if (centangSubtask.isTerpilih()) {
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

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Data belum benar", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    /** Daftar pilih anggota bergaya blok, mendukung pilih banyak. */
    private static final class DaftarAnggota extends JPanel {

        private static final long serialVersionUID = 1L;

        private final transient List<Centang> kotak = new ArrayList<>();
        private final transient List<Pengguna> daftarPengguna;
        private final JPanel isi = new JPanel();

        DaftarAnggota(List<Pengguna> daftarPengguna) {
            super(new BorderLayout());
            this.daftarPengguna = new ArrayList<>(daftarPengguna);
            setOpaque(false);
            isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
            isi.setOpaque(false);
            JScrollPane gulungan = Gulir.bungkus(isi);
            gulungan.setPreferredSize(new Dimension(320, 104));
            gulungan.setBorder(javax.swing.BorderFactory.createLineBorder(Gaya.TINTA, 2));
            add(gulungan, BorderLayout.CENTER);
        }

        void tambah(Pengguna pengguna) {
            Centang satu = new Centang(pengguna.getNama() + "  (" + pengguna.getId() + ")");
            kotak.add(satu);
            isi.add(satu);
        }

        void pilihAwal(int jumlah) {
            for (int i = 0; i < Math.min(jumlah, kotak.size()); i++) {
                kotak.get(i).setTerpilih(true);
            }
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