package gui;

import exception.InputTidakValidException;
import model.Konstanta;
import model.MataKuliah;
import model.Proyek;
import model.RuangKerja;
import service.TugasService;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Form pembuatan ruang kerja. Dua bentuk ruang kerja dipilih lewat tombol blok,
 * lalu isian yang tidak relevan disembunyikan supaya form tetap pendek.
 */
public final class FormRuangKerja extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient TugasService service;

    private final PilihanBlok pilihJenis = new PilihanBlok();
    private final JTextField isiKode = Gaya.isian(260);
    private final JTextField isiNama = Gaya.isian(260);
    private final JTextField isiSks = Gaya.isian(260);
    private final JTextField isiDosen = Gaya.isian(260);
    private final JTextField isiDeskripsi = Gaya.isian(260);
    private final JTextField isiTarget = Gaya.isian(260);
    private final JPanel barisSks = Gaya.baris(
            "SKS (" + Konstanta.SKS_MIN + "-" + Konstanta.SKS_MAKS + ")", isiSks);
    private final JPanel barisDosen = Gaya.baris("Dosen", isiDosen);
    private final JPanel barisDeskripsi = Gaya.baris("Deskripsi", isiDeskripsi);
    private final JPanel barisTarget = Gaya.baris("Target selesai", isiTarget);
    private final JLabel labelPetunjuk = new JLabel();

    // Pembungkus baris yang bisa disembunyikan beserta jaraknya.
    private JPanel bungkusSks;
    private JPanel bungkusDosen;
    private JPanel bungkusDeskripsi;
    private JPanel bungkusTarget;

    private boolean berhasil;
    private String kodeBaru;

    public FormRuangKerja(JFrame induk, TugasService service) {
        super(induk, "Ruang kerja baru", true);
        this.service = service;
        setContentPane(bangunTampilan());
        pasangAksi();
        perbaruiJenis();
        pack();
        setSize(Math.max(600, getWidth()), getHeight());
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
        JLabel judul = new JLabel("Ruang kerja baru");
        judul.setFont(Gaya.judulSedang());
        judul.setForeground(Gaya.TINTA);
        labelPetunjuk.setFont(Gaya.monoKecil());
        labelPetunjuk.setForeground(Gaya.TINTA_MUDA);
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(labelPetunjuk, BorderLayout.SOUTH);

        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        pilihJenis.tambah("Proyek", Ikon.TARGET);
        pilihJenis.tambah("Mata kuliah", Ikon.LAPISAN);

        bungkusSks = baris(barisSks);
        bungkusDosen = baris(barisDosen);
        bungkusDeskripsi = baris(barisDeskripsi);
        bungkusTarget = baris(barisTarget);

        isi.add(baris(Gaya.baris("Jenis", pilihJenis)));
        isi.add(baris(Gaya.baris("Kode", isiKode)));
        isi.add(baris(Gaya.baris("Nama", isiNama)));
        isi.add(bungkusSks);
        isi.add(bungkusDosen);
        isi.add(bungkusDeskripsi);
        isi.add(bungkusTarget);

        kotak.add(kepala, BorderLayout.NORTH);
        kotak.add(isi, BorderLayout.CENTER);
        kotak.add(bangunTombol(), BorderLayout.SOUTH);
        akar.add(kotak, BorderLayout.CENTER);
        return akar;
    }

    /**
     * Membungkus satu baris isian beserta jarak bawahnya supaya menyembunyikan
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
        isiKode.setToolTipText("Kode unik, contoh PBO atau PROJ1");
        isiTarget.setToolTipText("Format " + Konstanta.POLA_TANGGAL);
        isiTarget.setText(Konstanta.FORMAT_TANGGAL.format(LocalDate.now().plusDays(Konstanta.ISIAN_AWAL_TARGET_PROYEK_HARI)));
    }

    private void perbaruiJenis() {
        boolean proyek = pilihJenis.getTerpilih() == 0;
        bungkusSks.setVisible(!proyek);
        bungkusDosen.setVisible(!proyek);
        bungkusDeskripsi.setVisible(proyek);
        bungkusTarget.setVisible(proyek);
        labelPetunjuk.setText(proyek
                ? "Proyek dibatasi " + Konstanta.BATAS_TUGAS_PROYEK + " tugas aktif."
                : "Mata kuliah dibatasi SKS x " + Konstanta.TUGAS_PER_SKS + " tugas aktif.");
        pack();
        setSize(Math.max(600, getWidth()), getHeight());
        Gaya.muatkanKeLayar(this);
    }

    private void simpan(ActionEvent kejadian) {
        try {
            RuangKerja ruangKerja;
            if (pilihJenis.getTerpilih() == 0) {
                ruangKerja = new Proyek(isiKode.getText(), isiNama.getText(), isiDeskripsi.getText(),
                        LocalDate.parse(isiTarget.getText().trim(), Konstanta.FORMAT_TANGGAL));
            } else {
                ruangKerja = new MataKuliah(isiKode.getText(), isiNama.getText(),
                        bacaAngka(isiSks.getText(), "SKS"), isiDosen.getText());
            }
            service.buatRuangKerja(ruangKerja);
            kodeBaru = ruangKerja.getKode();
            berhasil = true;
            dispose();
        } catch (DateTimeParseException kesalahan) {
            peringatan("Tanggal \"" + kesalahan.getParsedString() + "\" tidak dikenali. Pakai format "
                    + Konstanta.POLA_TANGGAL + ", contoh 31-12-2026.");
        } catch (InputTidakValidException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    private int bacaAngka(String teks, String nama) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException kesalahan) {
            throw new InputTidakValidException(nama + " harus berupa angka.");
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Data belum benar", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    public String getKodeBaru() {
        return kodeBaru;
    }
}