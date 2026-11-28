package gui;

import exception.InputTidakValidException;
import model.Konstanta;
import model.MataKuliah;
import model.Proyek;
import model.RuangKerja;
import service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.io.Serial;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Form buat ruang kerja baru. Handler hanya membaca isian, memanggil service,
 * lalu menampilkan pesan; pengecekan aturan tetap di class domain.
 */
public final class FormRuangKerja extends JDialog {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient TugasService service;

    private final JTextField isiKode = Gaya.isian(220);
    private final JTextField isiNama = Gaya.isian(220);
    private final JTextField isiDosen = Gaya.isian(220);
    private final JTextField isiDeskripsi = Gaya.isian(220);
    private final JTextField isiTarget = Gaya.isian(220);
    private final JTextField isiSks = Gaya.isian(220);
    private final JRadioButton pilihProyek = new JRadioButton("Proyek", true);
    private final JRadioButton pilihMataKuliah = new JRadioButton("Mata kuliah");
    private final JLabel labelInfo = new JLabel(" ");
    private final JLabel labelDosen = Gaya.label("Dosen");
    private final JLabel labelDeskripsi = Gaya.label("Deskripsi");
    private final JLabel labelTarget = Gaya.label("Target selesai");
    private final JLabel labelSks = Gaya.label("SKS");

    private JPanel barisSks;
    private JPanel barisDosen;
    private JPanel barisDeskripsi;
    private JPanel barisTarget;

    private String kodeBaru;
    private boolean berhasil;

    public FormRuangKerja(JFrame induk, TugasService service) {
        super(induk, "Ruang kerja baru", true);
        this.service = service;
        setContentPane(bangunTampilan());
        pasangAksi();
        perbaruiJenis();
        pack();
        setSize(Math.max(540, getWidth()), getHeight());
        setLocationRelativeTo(induk);
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.PUTIH);
        akar.add(bangunKepala(), BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setBackground(Gaya.PUTIH);
        isi.setBorder(Gaya.jarak(16, 20, 8, 20));

        ButtonGroup grup = new ButtonGroup();
        grup.add(pilihProyek);
        grup.add(pilihMataKuliah);
        pilihProyek.setOpaque(false);
        pilihMataKuliah.setOpaque(false);
        pilihProyek.setFocusPainted(false);
        pilihMataKuliah.setFocusPainted(false);
        JPanel jenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        jenis.setOpaque(false);
        jenis.add(pilihProyek);
        jenis.add(pilihMataKuliah);

        isi.add(Gaya.baris("Jenis", jenis));
        isi.add(jarak());
        isi.add(Gaya.baris("Kode", isiKode));
        isi.add(jarak());
        isi.add(Gaya.baris("Nama", isiNama));
        isi.add(jarak());
        barisSks = susunBaris(labelSks, isiSks);
        isi.add(barisSks);
        isi.add(jarak());
        barisDosen = susunBaris(labelDosen, isiDosen);
        isi.add(barisDosen);
        isi.add(jarak());
        barisDeskripsi = susunBaris(labelDeskripsi, isiDeskripsi);
        isi.add(barisDeskripsi);
        isi.add(jarak());
        barisTarget = susunBaris(labelTarget, isiTarget);
        isi.add(barisTarget);

        labelInfo.setFont(Gaya.teks());
        labelInfo.setForeground(Gaya.TINTA_MUDA);
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        info.setBorder(Gaya.jarak(10, 0, 0, 0));
        info.add(labelInfo, BorderLayout.WEST);
        isi.add(info);

        akar.add(isi, BorderLayout.CENTER);
        akar.add(bangunTombol(), BorderLayout.SOUTH);
        return akar;
    }

    private JPanel susunBaris(JLabel label, JTextField isian) {
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        label.setPreferredSize(new Dimension(140, 26));
        baris.add(label, BorderLayout.WEST);
        baris.add(isian, BorderLayout.CENTER);
        return baris;
    }

    private JPanel jarak() {
        JPanel jarak = new JPanel();
        jarak.setOpaque(false);
        jarak.setPreferredSize(new Dimension(10, 8));
        return jarak;
    }

    private JPanel bangunKepala() {
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setBackground(Gaya.KERTAS);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS),
                Gaya.jarak(14, 20, 14, 20)));
        JLabel judul = new JLabel("Ruang kerja baru");
        judul.setFont(Gaya.huruf(java.awt.Font.BOLD, 18));
        judul.setForeground(Gaya.TINTA);
        kepala.add(judul, BorderLayout.WEST);
        return kepala;
    }

    private JPanel bangunTombol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        panel.setBackground(Gaya.PUTIH);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.GARIS));
        JButton batal = Gaya.tombol("Batal");
        JButton simpan = Gaya.tombolUtama("Simpan");
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(this::simpan);
        panel.add(batal);
        panel.add(simpan);
        return panel;
    }

    private void pasangAksi() {
        pilihProyek.addActionListener(e -> perbaruiJenis());
        pilihMataKuliah.addActionListener(e -> perbaruiJenis());
        isiKode.setToolTipText("Kode unik, contoh PBO atau PROJ1");
        isiTarget.setToolTipText("Format " + Konstanta.POLA_TANGGAL);
        isiTarget.setText(Konstanta.FORMAT_TANGGAL.format(LocalDate.now().plusDays(30)));
        labelInfo.setText("Tanggal memakai format " + Konstanta.POLA_TANGGAL + ".");
    }

    private void perbaruiJenis() {
        boolean proyek = pilihProyek.isSelected();
        barisSks.setVisible(!proyek);
        barisDosen.setVisible(!proyek);
        barisDeskripsi.setVisible(proyek);
        barisTarget.setVisible(proyek);
        revalidate();
        repaint();
    }

    private void simpan(ActionEvent kejadian) {
        try {
            RuangKerja ruangKerja;
            if (pilihProyek.isSelected()) {
                ruangKerja = new Proyek(isiKode.getText(), isiNama.getText(), isiDeskripsi.getText(),
                        bacaTanggal(isiTarget.getText()));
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

    private LocalDate bacaTanggal(String teks) {
        return LocalDate.parse(teks.trim(), Konstanta.FORMAT_TANGGAL);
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
