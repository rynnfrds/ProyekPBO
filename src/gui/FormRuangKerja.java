package gui;

import exception.InputTidakValidException;
import model.Konstanta;
import model.MataKuliah;
import model.Proyek;
import model.RuangKerja;
import service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;

/**
 * Form pembuatan ruang kerja dengan kontrol anti-salah input: pemilih SKS
 * bersegmen 1-6, pemilih tanggal kalender lengkap, serta pesan kesalahan sebaris.
 */
public final class FormRuangKerja extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final int SKS_AWAL = 3;

    private final transient TugasService service;

    private final PilihanBlok pilihJenis = new PilihanBlok();
    private final PilihanBlok pilihSks = new PilihanBlok();
    private final JTextField isiKode = Gaya.isian(280, "Contoh: PBO atau PROJ1");
    private final JTextField isiNama = Gaya.isian(280, "Contoh: Pemrograman Berorientasi Objek");
    private final JTextField isiDosen = Gaya.isian(280, "Nama dosen pengampu");
    private final JTextField isiDeskripsi = Gaya.isian(280, "Ringkasan tujuan proyek");
    private final PilihTanggal pilihTarget = new PilihTanggal(
            LocalDate.now().plusDays(Konstanta.ISIAN_AWAL_TARGET_PROYEK_HARI));

    private final JPanel barisSks;
    private final JPanel barisDosen = Gaya.baris("Dosen", isiDosen);
    private final JPanel barisDeskripsi = Gaya.baris("Deskripsi", isiDeskripsi);
    private final JPanel barisTarget = Gaya.baris("Target selesai", pilihTarget);
    private final JLabel labelPetunjuk = new JLabel();
    private final JLabel labelGalat = new JLabel();
    private final Kotak bannerGalat = Gaya.buatBannerGalat(labelGalat);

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

        for (int sks = Konstanta.SKS_MIN; sks <= Konstanta.SKS_MAKS; sks++) {
            pilihSks.tambah(String.valueOf(sks), null);
        }
        pilihSks.pilih(SKS_AWAL - Konstanta.SKS_MIN);
        JPanel wadahSks = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wadahSks.setOpaque(false);
        wadahSks.add(pilihSks);
        this.barisSks = Gaya.baris("SKS", wadahSks);

        setContentPane(bangunTampilan());
        pasangAksi();
        Gaya.pasangTutupEscape(this);
        pilihJenis.pilih(1);
        pack();
        setSize(Math.max(560, getWidth()), getHeight());
        setLocationRelativeTo(induk);
        Gaya.muatkanKeLayar(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent kejadian) {
                isiKode.requestFocusInWindow();
            }
        });
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout(0, 18));
        akar.setBackground(Gaya.KERTAS);
        akar.setBorder(Gaya.jarak(24, 24, 20, 24));

        JPanel kepala = new JPanel(new BorderLayout(0, 4));
        kepala.setOpaque(false);
        JLabel judul = new JLabel("Ruang kerja baru");
        judul.setFont(Gaya.judulSedang());
        judul.setForeground(Gaya.TINTA);
        labelPetunjuk.setFont(Gaya.labelKecil());
        labelPetunjuk.setForeground(Gaya.TINTA_MUDA);
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(labelPetunjuk, BorderLayout.SOUTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        pilihJenis.tambah("Proyek", null);
        pilihJenis.tambah("Mata kuliah", null);

        JPanel wadahJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wadahJenis.setOpaque(false);
        wadahJenis.add(pilihJenis);

        isiKode.setFont(Gaya.mono());

        bungkusSks = baris(barisSks);
        bungkusDosen = baris(barisDosen);
        bungkusDeskripsi = baris(barisDeskripsi);
        bungkusTarget = baris(barisTarget);

        isi.add(baris(Gaya.baris("Jenis", wadahJenis)));
        isi.add(baris(Gaya.baris("Kode", isiKode)));
        isi.add(baris(Gaya.baris("Nama", isiNama)));
        isi.add(bungkusSks);
        isi.add(bungkusDosen);
        isi.add(bungkusDeskripsi);
        isi.add(bungkusTarget);

        akar.add(kepala, BorderLayout.NORTH);
        akar.add(isi, BorderLayout.CENTER);
        akar.add(bangunKaki(), BorderLayout.SOUTH);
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
        pilihSks.saatUbah(indeks -> {
            perbaruiPetunjuk();
            sembunyikanGalat();
        });
        pilihTarget.saatUbah(tgl -> sembunyikanGalat());
        isiKode.setToolTipText("Kode unik, contoh PBO atau PROJ1");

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
        isiKode.getDocument().addDocumentListener(penghapusGalat);
        isiNama.getDocument().addDocumentListener(penghapusGalat);
        isiDosen.getDocument().addDocumentListener(penghapusGalat);
        isiDeskripsi.getDocument().addDocumentListener(penghapusGalat);
    }

    private void perbaruiJenis() {
        boolean proyek = pilihJenis.getTerpilih() == 0;
        bungkusSks.setVisible(!proyek);
        bungkusDosen.setVisible(!proyek);
        bungkusDeskripsi.setVisible(proyek);
        bungkusTarget.setVisible(proyek);
        sembunyikanGalat();
        perbaruiPetunjuk();
        revalidate();
    }

    private void perbaruiPetunjuk() {
        if (pilihJenis.getTerpilih() == 0) {
            labelPetunjuk.setText("Proyek dibatasi " + Konstanta.BATAS_TUGAS_PROYEK + " tugas aktif");
            return;
        }
        int sks = sksTerpilih();
        labelPetunjuk.setText("Mata kuliah " + sks + " SKS dibatasi "
                + (sks * Konstanta.TUGAS_PER_SKS) + " tugas aktif");
    }

    private int sksTerpilih() {
        return Konstanta.SKS_MIN + Math.max(0, pilihSks.getTerpilih());
    }

    private void simpan(ActionEvent kejadian) {
        try {
            RuangKerja ruangKerja;
            if (pilihJenis.getTerpilih() == 0) {
                ruangKerja = new Proyek(isiKode.getText(), isiNama.getText(),
                        isiDeskripsi.getText(), pilihTarget.getTanggal());
            } else {
                ruangKerja = new MataKuliah(isiKode.getText(), isiNama.getText(),
                        sksTerpilih(), isiDosen.getText());
            }
            service.buatRuangKerja(ruangKerja);
            kodeBaru = ruangKerja.getKode();
            berhasil = true;
            dispose();
        } catch (InputTidakValidException kesalahan) {
            tampilkanGalat(kesalahan.getMessage());
            fokusKolomKosong();
        }
    }

    private void fokusKolomKosong() {
        if (isiKode.getText().isBlank()) {
            isiKode.requestFocusInWindow();
        } else if (isiNama.getText().isBlank()) {
            isiNama.requestFocusInWindow();
        } else if (pilihJenis.getTerpilih() == 0 && isiDeskripsi.getText().isBlank()) {
            isiDeskripsi.requestFocusInWindow();
        } else if (pilihJenis.getTerpilih() == 1 && isiDosen.getText().isBlank()) {
            isiDosen.requestFocusInWindow();
        }
    }

    private void tampilkanGalat(String pesan) {
        labelGalat.setText(pesan);
        if (!bannerGalat.isVisible()) {
            bannerGalat.setVisible(true);
            pack();
            setSize(Math.max(560, getWidth()), getHeight());
            Gaya.muatkanKeLayar(this);
        }
    }

    private void sembunyikanGalat() {
        if (bannerGalat.isVisible()) {
            bannerGalat.setVisible(false);
            pack();
            setSize(Math.max(560, getWidth()), getHeight());
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    public String getKodeBaru() {
        return kodeBaru;
    }
}
