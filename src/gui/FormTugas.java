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

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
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
import java.io.Serial;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Form tambah tugas. Satu form menampung tiga jenis tugas; setelah objek tugas
 * terbentuk, penyimpanan dan pengecekan batas ditangani service.
 */
public final class FormTugas extends JDialog {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient TugasService service;
    private final transient List<Pengguna> kontak;
    private final String kodeRuangKerja;

    private final JComboBox<String> pilihanJenis = new JComboBox<>(new String[]{"Biasa", "Berulang", "Kelompok"});
    private final JTextField isiJudul = Gaya.isian(240);
    private final JTextField isiDeadline = Gaya.isian(240);
    private final JTextField isiBobot = Gaya.isian(240);
    private final JTextField isiEstimasi = Gaya.isian(240);
    private final JTextField isiInterval = Gaya.isian(240);
    private final DefaultListModel<Pengguna> modelAnggota = new DefaultListModel<>();
    private final JList<Pengguna> daftarAnggota = new JList<>(modelAnggota);
    private final JCheckBox centangSubtask = new JCheckBox("Sertakan subtask contoh");

    private JPanel barisInterval;
    private JPanel barisAnggota;

    private boolean berhasil;

    public FormTugas(JFrame induk, TugasService service, String kodeRuangKerja, List<Pengguna> kontak) {
        super(induk, "Tugas baru", true);
        this.service = service;
        this.kodeRuangKerja = kodeRuangKerja;
        this.kontak = new ArrayList<>(kontak);
        setContentPane(bangunTampilan());
        pasangAksi();
        perbaruiJenis();
        pack();
        setSize(Math.max(580, getWidth()), Math.min(getHeight(), 620));
        setLocationRelativeTo(induk);
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.PUTIH);

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setBackground(Gaya.KERTAS);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS),
                Gaya.jarak(14, 20, 14, 20)));
        javax.swing.JLabel judul = new javax.swing.JLabel("Tugas baru di " + kodeRuangKerja);
        judul.setFont(Gaya.huruf(java.awt.Font.BOLD, 18));
        judul.setForeground(Gaya.TINTA);
        kepala.add(judul, BorderLayout.WEST);
        akar.add(kepala, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setBackground(Gaya.PUTIH);
        isi.setBorder(Gaya.jarak(16, 20, 8, 20));

        isi.add(Gaya.baris("Jenis tugas", pilihanJenis));
        isi.add(jarak());
        isi.add(Gaya.baris("Judul", isiJudul));
        isi.add(jarak());
        isi.add(Gaya.baris("Deadline", isiDeadline));
        isi.add(jarak());
        isi.add(Gaya.baris("Bobot (1-5)", isiBobot));
        isi.add(jarak());
        isi.add(Gaya.baris("Estimasi jam", isiEstimasi));
        isi.add(jarak());
        barisInterval = susunBaris("Interval (hari)", isiInterval);
        isi.add(barisInterval);
        isi.add(jarak());
        barisAnggota = susunBaris("Anggota", bangunDaftarAnggota());
        isi.add(barisAnggota);
        isi.add(jarak());
        isi.add(Gaya.baris("Subtask", centangSubtask));

        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setBackground(Gaya.PUTIH);
        bungkus.add(isi, BorderLayout.NORTH);

        JScrollPane gulungan = new JScrollPane(bungkus);
        gulungan.setBorder(null);
        gulungan.getVerticalScrollBar().setUnitIncrement(16);
        akar.add(gulungan, BorderLayout.CENTER);
        akar.add(bangunTombol(), BorderLayout.SOUTH);
        return akar;
    }

    private JScrollPane bangunDaftarAnggota() {
        daftarAnggota.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        daftarAnggota.setFont(Gaya.teks());
        daftarAnggota.setVisibleRowCount(4);
        JScrollPane gulungan = Gaya.gulungan(daftarAnggota);
        gulungan.setPreferredSize(new Dimension(240, 90));
        return gulungan;
    }

    private JPanel susunBaris(String teks, java.awt.Component komponen) {
        javax.swing.JLabel label = Gaya.label(teks);
        label.setPreferredSize(new Dimension(140, 26));
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.add(label, BorderLayout.WEST);
        baris.add(komponen, BorderLayout.CENTER);
        return baris;
    }

    private JPanel jarak() {
        JPanel jarak = new JPanel();
        jarak.setOpaque(false);
        jarak.setPreferredSize(new Dimension(10, 8));
        return jarak;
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
        pilihanJenis.addActionListener(e -> perbaruiJenis());
        isiDeadline.setToolTipText("Format " + Konstanta.POLA_TANGGAL);
        isiDeadline.setText(Konstanta.FORMAT_TANGGAL.format(LocalDate.now().plusDays(7)));
        isiBobot.setText("3");
        isiEstimasi.setText("2");
        isiInterval.setText("7");
        for (Pengguna pengguna : kontak) {
            modelAnggota.addElement(pengguna);
        }
        daftarAnggota.setSelectedIndices(new int[]{0, 1});
    }

    private void perbaruiJenis() {
        String jenis = (String) pilihanJenis.getSelectedItem();
        boolean berulang = "Berulang".equals(jenis);
        boolean kelompok = "Kelompok".equals(jenis);
        barisInterval.setVisible(berulang);
        barisAnggota.setVisible(kelompok);
        centangSubtask.setVisible(!kelompok);
        barisInterval.getParent().revalidate();
        barisInterval.getParent().repaint();
    }

    private void simpan(ActionEvent kejadian) {
        try {
            Tugas tugas = buatTugas();
            service.tambahTugas(kodeRuangKerja, tugas);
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
        String jenis = (String) pilihanJenis.getSelectedItem();

        if ("Berulang".equals(jenis)) {
            int interval = bacaAngka(isiInterval.getText(), "Interval");
            return new TugasBerulang(id, judul, deadline, bobot, estimasi, interval);
        }
        if ("Kelompok".equals(jenis)) {
            List<Pengguna> terpilih = daftarAnggota.getSelectedValuesList();
            if (terpilih.isEmpty()) {
                throw new InputTidakValidException("Pilih dulu anggota untuk tugas kelompok.");
            }
            TugasKelompok kelompok = new TugasKelompok(id, judul, deadline, bobot, estimasi);
            for (Pengguna pengguna : terpilih) {
                kelompok.tambahAnggota(pengguna);
            }
            return kelompok;
        }
        Tugas biasa = new TugasBiasa(id, judul, deadline, bobot, estimasi);
        if (centangSubtask.isSelected()) {
            biasa.tambahSubtask("Persiapan", deadline.minusDays(1));
            biasa.tambahSubtask("Penyelesaian", deadline);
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
}
