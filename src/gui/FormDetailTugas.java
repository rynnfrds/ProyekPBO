package gui;

import exception.InputTidakValidException;
import exception.TodoException;
import model.Konstanta;
import model.RiwayatStatus;
import model.StatusTugas;
import model.Subtask;
import model.Tugas;
import model.TugasKelompok;
import service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.Serial;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Layar detail satu tugas: informasi, subtask, anggota kelompok, dan riwayat
 * status. Semua tombol hanya memanggil service, tidak mengubah data langsung.
 */
public final class FormDetailTugas extends JDialog {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient TugasService service;
    private final String kodeRuangKerja;
    private final String idTugas;

    private final JLabel labelJudul = new JLabel();
    private final JLabel labelJenis = new JLabel();
    private final JLabel nilaiDeadline = new JLabel();
    private final JLabel nilaiBobot = new JLabel();
    private final JLabel nilaiEstimasi = new JLabel();
    private final JLabel nilaiStatus = new JLabel();
    private final JLabel nilaiPrioritas = new JLabel();
    private final JLabel nilaiSisaHari = new JLabel();
    private final JLabel labelPengingat = new JLabel();

    private final TabelSubtaskModel modelSubtask = new TabelSubtaskModel();
    private final JTable tabelSubtask = new JTable(modelSubtask);
    private final TabelAnggotaModel modelAnggota = new TabelAnggotaModel();
    private final JTable tabelAnggota = new JTable(modelAnggota);
    private final TabelRiwayatModel modelRiwayat = new TabelRiwayatModel();
    private final JTable tabelRiwayat = new JTable(modelRiwayat);

    private final JTextField isiSubtaskBaru = Gaya.isian(200);
    private final JTextField isiDeadlineSubtask = Gaya.isian(140);

    private final JButton tombolMulai = Gaya.tombol("Mulai kerjakan");
    private final JButton tombolSelesai = Gaya.tombolUtama("Tandai selesai");
    private final JButton tombolBatalSelesai = Gaya.tombol("Batalkan selesai");

    private final JTabbedPane tab = new JTabbedPane();
    private boolean tabAwal = true;

    public FormDetailTugas(JFrame induk, TugasService service, String kodeRuangKerja, String idTugas) {
        super(induk, "Detail tugas", true);
        this.service = service;
        this.kodeRuangKerja = kodeRuangKerja;
        this.idTugas = idTugas;
        setContentPane(bangunTampilan());
        pasangAksi();
        muatUlang();
        pack();
        setSize(760, 600);
        setLocationRelativeTo(induk);
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.PUTIH);
        akar.add(bangunKepala(), BorderLayout.NORTH);
        akar.add(bangunIsi(), BorderLayout.CENTER);
        akar.add(bangunTombol(), BorderLayout.SOUTH);
        return akar;
    }

    private JPanel bangunKepala() {
        JPanel kepala = new JPanel(new BorderLayout(0, 4));
        kepala.setBackground(Gaya.KERTAS);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS),
                Gaya.jarak(14, 20, 12, 20)));

        labelJudul.setFont(Gaya.huruf(Font.BOLD, 18));
        labelJudul.setForeground(Gaya.TINTA);
        labelJenis.setFont(Gaya.teks());
        labelJenis.setForeground(Gaya.TINTA_MUDA);

        JPanel kiri = new JPanel(new BorderLayout(0, 2));
        kiri.setOpaque(false);
        kiri.add(labelJudul, BorderLayout.NORTH);
        kiri.add(labelJenis, BorderLayout.SOUTH);

        kepala.add(kiri, BorderLayout.WEST);
        return kepala;
    }

    private JPanel bangunIsi() {
        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBackground(Gaya.PUTIH);
        isi.setBorder(Gaya.jarak(14, 18, 6, 18));
        isi.add(bangunInfo(), BorderLayout.NORTH);
        isi.add(bangunTab(), BorderLayout.CENTER);
        return isi;
    }

    private JPanel bangunInfo() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 14, 6));
        panel.setBackground(Gaya.PUTIH);
        panel.add(selInfo("Deadline", nilaiDeadline));
        panel.add(selInfo("Bobot", nilaiBobot));
        panel.add(selInfo("Estimasi", nilaiEstimasi));
        panel.add(selInfo("Status", nilaiStatus));
        panel.add(selInfo("Skor prioritas", nilaiPrioritas));
        panel.add(selInfo("Sisa hari", nilaiSisaHari));

        labelPengingat.setFont(Gaya.teksTebal());
        labelPengingat.setForeground(Gaya.MERAH);
        labelPengingat.setBorder(Gaya.jarak(8, 0, 0, 0));

        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setBackground(Gaya.PUTIH);
        bungkus.add(panel, BorderLayout.CENTER);
        bungkus.add(labelPengingat, BorderLayout.SOUTH);
        return bungkus;
    }

    private JPanel selInfo(String judul, JLabel nilai) {
        JPanel sel = new JPanel(new BorderLayout(0, 2));
        sel.setBackground(Gaya.PUTIH);
        JLabel label = Gaya.labelKecil(judul);
        nilai.setFont(Gaya.teksTebal());
        nilai.setForeground(Gaya.TINTA);
        sel.add(label, BorderLayout.NORTH);
        sel.add(nilai, BorderLayout.CENTER);
        return sel;
    }

    private JTabbedPane bangunTab() {
        tabelSubtask.setRowHeight(26);
        tabelSubtask.setFont(Gaya.teks());
        tabelSubtask.getTableHeader().setReorderingAllowed(false);
        tabelSubtask.getColumnModel().getColumn(0).setPreferredWidth(320);
        tabelSubtask.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabelSubtask.getColumnModel().getColumn(2).setPreferredWidth(70);
        modelSubtask.setPendengar(this::ubahSubtask);

        JPanel panelSubtask = new JPanel(new BorderLayout(0, 8));
        panelSubtask.setBackground(Gaya.PUTIH);
        panelSubtask.setBorder(Gaya.jarak(8, 4, 4, 4));
        panelSubtask.add(Gaya.gulungan(tabelSubtask), BorderLayout.CENTER);
        panelSubtask.add(bangunTambahSubtask(), BorderLayout.SOUTH);
        tab.addTab("Subtask", panelSubtask);

        tabelRiwayat.setRowHeight(24);
        tabelRiwayat.setFont(Gaya.teks());
        tabelRiwayat.setShowVerticalLines(false);
        tabelRiwayat.getTableHeader().setReorderingAllowed(false);
        tabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(420);
        JPanel panelRiwayat = new JPanel(new BorderLayout());
        panelRiwayat.setBackground(Gaya.PUTIH);
        panelRiwayat.setBorder(Gaya.jarak(8, 4, 4, 4));
        panelRiwayat.add(Gaya.gulungan(tabelRiwayat), BorderLayout.CENTER);
        tab.addTab("Riwayat status", panelRiwayat);

        return tab;
    }

    private JPanel bangunTambahSubtask() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setBackground(Gaya.PUTIH);
        panel.add(Gaya.label("Subtask baru"));
        isiSubtaskBaru.setPreferredSize(new Dimension(220, 26));
        panel.add(isiSubtaskBaru);
        isiDeadlineSubtask.setPreferredSize(new Dimension(130, 26));
        isiDeadlineSubtask.setToolTipText("Format " + Konstanta.POLA_TANGGAL);
        panel.add(isiDeadlineSubtask);
        JButton tambah = Gaya.tombol("Tambah");
        tambah.addActionListener(e -> tambahSubtask());
        panel.add(tambah);
        return panel;
    }

    /** Tab anggota hanya dibuat kalau tugasnya memang tugas kelompok. */
    private void pasangTabAnggota(Tugas tugas) {
        if (!(tugas instanceof TugasKelompok)) {
            return;
        }
        tabelAnggota.setRowHeight(26);
        tabelAnggota.setFont(Gaya.teks());
        tabelAnggota.getTableHeader().setReorderingAllowed(false);
        tabelAnggota.getColumnModel().getColumn(0).setPreferredWidth(300);
        tabelAnggota.getColumnModel().getColumn(1).setPreferredWidth(160);
        modelAnggota.setPendengar(this::ubahBagianAnggota);
        modelAnggota.pasangData((TugasKelompok) tugas);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Gaya.PUTIH);
        panel.setBorder(Gaya.jarak(8, 4, 4, 4));
        panel.add(Gaya.gulungan(tabelAnggota), BorderLayout.CENTER);
        tab.addTab("Anggota", panel);
    }

    private JPanel bangunTombol() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Gaya.PUTIH);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.GARIS),
                Gaya.jarak(10, 18, 10, 18)));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiri.setOpaque(false);
        kiri.add(tombolMulai);
        kiri.add(tombolSelesai);
        kiri.add(tombolBatalSelesai);

        JButton tutup = Gaya.tombol("Tutup");
        tutup.addActionListener(e -> dispose());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(tutup);

        panel.add(kiri, BorderLayout.WEST);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    private void pasangAksi() {
        tombolMulai.addActionListener(e -> jalankanAksi(() -> service.mulaiKerjakan(kodeRuangKerja, idTugas),
                "Tugas mulai dikerjakan."));
        tombolSelesai.addActionListener(e -> jalankanAksi(() -> service.selesaikanTugas(kodeRuangKerja, idTugas),
                "Tugas ditandai selesai."));
        tombolBatalSelesai.addActionListener(e -> jalankanAksi(() -> service.batalkanSelesai(kodeRuangKerja, idTugas),
                "Status tugas dikembalikan."));
    }

    private interface AksiLayanan {
        void jalankan() throws TodoException;
    }

    private void jalankanAksi(AksiLayanan aksi, String pesanSukses) {
        try {
            aksi.jalankan();
            muatUlang();
            labelPengingat.setForeground(Gaya.HIJAU);
            labelPengingat.setText(pesanSukses);
        } catch (InputTidakValidException kesalahan) {
            peringatan(kesalahan.getMessage());
        } catch (TodoException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    private void tambahSubtask() {
        try {
            LocalDate deadline = LocalDate.parse(isiDeadlineSubtask.getText().trim(), Konstanta.FORMAT_TANGGAL);
            service.tambahSubtask(kodeRuangKerja, idTugas, isiSubtaskBaru.getText(), deadline);
            isiSubtaskBaru.setText("");
            muatUlang();
        } catch (DateTimeParseException kesalahan) {
            peringatan("Deadline subtask \"" + kesalahan.getParsedString() + "\" tidak dikenali. Pakai format "
                    + Konstanta.POLA_TANGGAL + ".");
        } catch (InputTidakValidException kesalahan) {
            peringatan(kesalahan.getMessage());
        } catch (TodoException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    private void ubahSubtask(int nomor, boolean selesai) {
        try {
            service.ubahStatusSubtask(kodeRuangKerja, idTugas, nomor, selesai);
            muatUlang();
        } catch (InputTidakValidException kesalahan) {
            peringatan(kesalahan.getMessage());
        } catch (TodoException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    private void ubahBagianAnggota(String idPengguna, boolean selesai) {
        try {
            if (selesai) {
                service.tandaiBagianSelesai(kodeRuangKerja, idTugas, idPengguna);
            } else {
                service.batalkanBagianSelesai(kodeRuangKerja, idTugas, idPengguna);
            }
            muatUlang();
        } catch (InputTidakValidException kesalahan) {
            peringatan(kesalahan.getMessage());
        } catch (TodoException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    private void peringatan(String pesan) {
        labelPengingat.setForeground(Gaya.MERAH);
        labelPengingat.setText(pesan);
        JOptionPane.showMessageDialog(this, pesan, "Tidak bisa diproses", JOptionPane.WARNING_MESSAGE);
    }

    private void muatUlang() {
        try {
            Tugas tugas = service.ambilTugas(kodeRuangKerja, idTugas);
            labelJudul.setText(tugas.getJudul());
            labelJenis.setText(tugas.getId() + " - " + tugas.getJenis() + " - " + kodeRuangKerja);
            nilaiDeadline.setText(Konstanta.FORMAT_TANGGAL.format(tugas.getDeadline()));
            nilaiBobot.setText(tugas.getBobot() + " / " + Konstanta.BOBOT_MAKS);
            nilaiEstimasi.setText(tugas.getEstimasiJam() + " jam");
            nilaiStatus.setText(tugas.getStatus().getLabel());
            nilaiPrioritas.setText(String.format("%.2f", tugas.hitungPrioritas()));
            long sisa = tugas.getSisaHari();
            nilaiSisaHari.setText(sisa < 0 ? "lewat " + (-sisa) + " hari" : sisa + " hari");

            if (tugas.perluDiingatkan()) {
                labelPengingat.setForeground(Gaya.MERAH);
                labelPengingat.setText(tugas.pesanPengingat());
            } else {
                labelPengingat.setForeground(Gaya.TINTA_MUDA);
                labelPengingat.setText(tugas.getStatus() == StatusTugas.SELESAI
                        ? "Tugas sudah selesai." : "Belum ada pengingat untuk tugas ini.");
            }

            modelSubtask.pasangData(tugas.getDaftarSubtask());
            modelRiwayat.pasangData(tugas.getRiwayat());
            if (tugas instanceof TugasKelompok) {
                modelAnggota.pasangData((TugasKelompok) tugas);
                if (tab.getTabCount() < 3) {
                    pasangTabAnggota(tugas);
                }
                // Tab anggota dibuka sekali saat dialog pertama tampil; sesudah itu
                // pilihan tab dibiarkan mengikuti pengguna agar muatUlang tidak melompat.
                if (tabAwal) {
                    tabAwal = false;
                    tab.setSelectedIndex(tab.getTabCount() - 1);
                }
            }

            tombolMulai.setEnabled(tugas.getStatus() == StatusTugas.BELUM_DIKERJAKAN);
            tombolSelesai.setEnabled(tugas.getStatus() != StatusTugas.SELESAI);
            tombolBatalSelesai.setEnabled(tugas.getStatus() == StatusTugas.SELESAI);

            if (tugas.getDaftarSubtask().isEmpty()) {
                isiDeadlineSubtask.setText(Konstanta.FORMAT_TANGGAL.format(tugas.getDeadline()));
            }
        } catch (TodoException kesalahan) {
            peringatan(kesalahan.getMessage());
        }
    }

    /** Menampilkan ringkasan singkat, dipakai juga saat uji layar. */
    @Override
    public String toString() {
        return "Detail " + idTugas + " di " + kodeRuangKerja;
    }
}
