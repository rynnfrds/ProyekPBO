package gui;

import exception.InputTidakValidException;
import exception.TodoException;
import model.Konstanta;
import model.Pengguna;
import model.RuangKerja;
import model.StatusTugas;
import model.Subtask;
import model.Tugas;
import model.TugasKelompok;
import service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Lembar detail satu tugas: ringkasan angka, daftar subtask, riwayat status,
 * dan bagian anggota untuk tugas kelompok. Semua perubahan dikirim ke service
 * lewat satu pintu {@link AksiLayanan}, lalu tampilan dimuat ulang.
 */
public final class FormDetailTugas extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Satu perintah yang mengubah data lalu memuat ulang tampilan. */
    private interface AksiLayanan {
        void jalankan() throws TodoException;
    }

    private final transient TugasService service;
    private final String kodeRuangKerja;
    private final String idTugas;

    private final JLabel labelJudul = new JLabel();
    private final JLabel labelJenis = new JLabel();
    private final JLabel labelDeadline = new JLabel();
    private final JLabel labelBobot = new JLabel();
    private final JLabel labelEstimasi = new JLabel();
    private final JLabel labelStatus = new JLabel();
    private final JLabel labelSkor = new JLabel();
    private final JLabel labelSisa = new JLabel();
    private final JLabel labelPengingat = new JLabel();
    private final JLabel labelSubtaskKosong = new JLabel("Belum ada subtask.");

    private final TabelSubtaskModel modelSubtask = new TabelSubtaskModel();
    private final TabelAnggotaModel modelAnggota = new TabelAnggotaModel();
    private final TabelRiwayatModel modelRiwayat = new TabelRiwayatModel();
    private final JTable tabelSubtask = new JTable(modelSubtask);
    private final JTable tabelAnggota = new JTable(modelAnggota);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JTextField isiSubtask = Gaya.isian(220);
    private final JTextField isiDeadlineSubtask = Gaya.isian(140);

    private final TabBlok tab = new TabBlok();
    private final javax.swing.JButton tombolTambahSubtask = Gaya.tombol("Tambah", Ikon.TAMBAH);
    private final javax.swing.JButton tombolMulai = Gaya.tombol("Mulai", Ikon.JAM);
    private final javax.swing.JButton tombolSelesai = Gaya.tombolUtama("Tandai selesai", Ikon.CENTANG);
    private final javax.swing.JButton tombolBatal = Gaya.tombol("Batalkan", Ikon.UNDO);
    private final JPanel panelSubtask = new JPanel(new BorderLayout(0, 10));
    private final JPanel panelAnggota = new JPanel(new BorderLayout(0, 10));
    private final JPanel panelRiwayat = new JPanel(new BorderLayout());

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
        setSize(Math.max(760, getWidth()), Math.min(getHeight() + 20, 680));
        setLocationRelativeTo(induk);
        Gaya.muatkanKeLayar(this);
    }

    // ---------------------------------------------------------------- tampilan

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.KERTAS);
        akar.setBorder(Gaya.jarak(16, 16, 16, 16));

        Kotak kotak = new Kotak(new BorderLayout(0, 14), Gaya.PANEL, Gaya.BAYANG);
        kotak.setBorder(Gaya.jarak(18, 20, 18, 20));

        kotak.add(bangunKepala(), BorderLayout.NORTH);
        kotak.add(bangunBadan(), BorderLayout.CENTER);
        kotak.add(bangunKaki(), BorderLayout.SOUTH);
        akar.add(kotak, BorderLayout.CENTER);
        return akar;
    }

    private JPanel bangunKepala() {
        JPanel kepala = new JPanel(new BorderLayout(0, 10));
        kepala.setOpaque(false);

        JPanel teks = new JPanel(new BorderLayout(0, 2));
        teks.setOpaque(false);
        labelJudul.setFont(Gaya.judulSedang());
        labelJudul.setForeground(Gaya.TINTA);
        labelJenis.setFont(Gaya.monoKecil());
        labelJenis.setForeground(Gaya.TINTA_MUDA);
        teks.add(labelJudul, BorderLayout.NORTH);
        teks.add(labelJenis, BorderLayout.SOUTH);

        labelPengingat.setFont(Gaya.teksTebal());
        labelPengingat.setForeground(Gaya.MERAH_TEKS);

        JPanel info = new JPanel(new GridLayout(2, 4, 10, 10));
        info.setOpaque(false);
        info.add(selInfo("DEADLINE", labelDeadline));
        info.add(selInfo("BOBOT", labelBobot));
        info.add(selInfo("ESTIMASI", labelEstimasi));
        info.add(selInfo("STATUS", labelStatus));
        info.add(selInfo("SKOR", labelSkor));
        info.add(selInfo("SISA HARI", labelSisa));
        info.add(selInfo("RUANG", monoKecil(kodeRuangKerja)));
        info.add(selInfo("ID", monoKecil(idTugas)));

        kepala.add(teks, BorderLayout.NORTH);
        kepala.add(info, BorderLayout.CENTER);
        kepala.add(labelPengingat, BorderLayout.SOUTH);
        return kepala;
    }

    private JLabel monoKecil(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Gaya.monoTebal());
        label.setForeground(Gaya.TINTA);
        return label;
    }

    /** Satu petak info: judul kecil di atas, nilai tebal di bawahnya. */
    private JPanel selInfo(String judul, JLabel nilai) {
        JPanel sel = new JPanel(new BorderLayout(0, 2));
        sel.setOpaque(false);
        sel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, Gaya.TINTA),
                Gaya.jarak(2, 10, 2, 8)));
        JLabel atas = new JLabel(judul);
        atas.setFont(Gaya.labelKecil());
        atas.setForeground(Gaya.TINTA_MUDA);
        nilai.setFont(Gaya.teksBesar());
        nilai.setForeground(Gaya.TINTA);
        sel.add(atas, BorderLayout.NORTH);
        sel.add(nilai, BorderLayout.CENTER);
        return sel;
    }

    private JPanel bangunBadan() {
        panelSubtask.setOpaque(false);
        panelRiwayat.setOpaque(false);
        panelAnggota.setOpaque(false);

        tabelSubtask.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        TabelGaya.pasang(tabelSubtask);
        panelSubtask.add(barisTambahSubtask(), BorderLayout.NORTH);
        panelSubtask.add(bungkusTabel(tabelSubtask, labelSubtaskKosong), BorderLayout.CENTER);

        TabelGaya.pasang(tabelRiwayat);
        panelRiwayat.add(bungkusTabel(tabelRiwayat, null), BorderLayout.CENTER);

        TabelGaya.pasang(tabelAnggota);
        panelAnggota.add(bungkusTabel(tabelAnggota, null), BorderLayout.CENTER);

        tab.tambahTab("Subtask", Ikon.LAPISAN, panelSubtask);
        tab.tambahTab("Riwayat", Ikon.JAM, panelRiwayat);
        tab.tambahTab("Anggota", Ikon.ORANG, panelAnggota);
        return tab;
    }

    private JPanel bungkusTabel(JTable tabel, JLabel kosong) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        tabel.setFillsViewportHeight(true);
        panel.add(Gulir.bungkus(tabel), BorderLayout.CENTER);
        if (kosong != null) {
            kosong.setFont(Gaya.teks());
            kosong.setForeground(Gaya.TINTA_MUDA);
            kosong.setBorder(Gaya.jarak(8, 4, 0, 0));
            panel.add(kosong, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JPanel barisTambahSubtask() {
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        JLabel label = new JLabel("SUBTASK BARU");
        label.setFont(Gaya.labelKecil());
        label.setForeground(Gaya.TINTA_MUDA);
        kiri.add(label);
        isiSubtask.setToolTipText("Judul subtask, contoh Rapikan screenshot");
        isiDeadlineSubtask.setToolTipText("Deadline subtask, format " + Konstanta.POLA_TANGGAL);
        kiri.add(isiSubtask);
        kiri.add(isiDeadlineSubtask);
        tombolTambahSubtask.addActionListener(e -> tambahSubtask());
        kiri.add(tombolTambahSubtask);
        baris.add(kiri, BorderLayout.WEST);
        return baris;
    }

    private JPanel bangunKaki() {
        JPanel kaki = new JPanel(new BorderLayout(10, 0));
        kaki.setOpaque(false);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(tombolMulai);
        kiri.add(tombolSelesai);
        kiri.add(tombolBatal);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        javax.swing.JButton tutup = Gaya.tombol("Tutup", Ikon.SILANG);
        tutup.addActionListener(e -> dispose());
        kanan.add(tutup);
        kaki.add(kiri, BorderLayout.WEST);
        kaki.add(kanan, BorderLayout.EAST);
        return kaki;
    }

    // ------------------------------------------------------------------- aksi

    private void pasangAksi() {
        modelSubtask.setPendengar((nomor, selesai) ->
                jalankanAksi(() -> service.ubahStatusSubtask(kodeRuangKerja, idTugas, nomor, selesai),
                        selesai ? "Subtask ditandai selesai." : "Centang subtask dibatalkan."));
        modelAnggota.setPendengar((idPengguna, selesai) -> jalankanAksi(() -> {
            if (selesai) {
                service.tandaiBagianSelesai(kodeRuangKerja, idTugas, idPengguna);
            } else {
                service.batalkanBagianSelesai(kodeRuangKerja, idTugas, idPengguna);
            }
        }, selesai ? "Bagian anggota ditandai selesai." : "Bagian anggota dibatalkan."));

        tombolMulai.addActionListener(e ->
                jalankanAksi(() -> service.mulaiKerjakan(kodeRuangKerja, idTugas), "Tugas mulai dikerjakan."));
        tombolSelesai.addActionListener(e ->
                jalankanAksi(() -> service.selesaikanTugas(kodeRuangKerja, idTugas), "Tugas ditandai selesai."));
        tombolBatal.addActionListener(e ->
                jalankanAksi(() -> service.batalkanSelesai(kodeRuangKerja, idTugas), "Status selesai dibatalkan."));
    }

    private void tambahSubtask() {
        String judul = isiSubtask.getText();
        String teksDeadline = isiDeadlineSubtask.getText().trim();
        if (teksDeadline.isEmpty()) {
            jalankanAksi(() -> {
                service.tambahSubtask(kodeRuangKerja, idTugas, judul);
                isiSubtask.setText("");
                isiDeadlineSubtask.setText("");
            }, "Subtask ditambahkan.");
            return;
        }
        LocalDate deadline;
        try {
            deadline = LocalDate.parse(teksDeadline, Konstanta.FORMAT_TANGGAL);
        } catch (DateTimeParseException kesalahan) {
            tegur("Deadline subtask harus berformat " + Konstanta.POLA_TANGGAL + ".");
            return;
        }
        jalankanAksi(() -> {
            service.tambahSubtask(kodeRuangKerja, idTugas, judul, deadline);
            isiSubtask.setText("");
            isiDeadlineSubtask.setText("");
        }, "Subtask ditambahkan.");
    }

    private void jalankanAksi(AksiLayanan aksi, String pesan) {
        try {
            aksi.jalankan();
            muatUlang();
            katakan(pesan);
        } catch (TodoException | InputTidakValidException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void tegur(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Belum bisa", JOptionPane.WARNING_MESSAGE);
    }

    private void katakan(String pesan) {
        labelPengingat.setText(pesan);
        labelPengingat.setForeground(Gaya.HIJAU);
    }

    // ---------------------------------------------------------------- muat ulang

    private Tugas currentTugas() {
        try {
            return service.ambilTugas(kodeRuangKerja, idTugas);
        } catch (TodoException kesalahan) {
            return null;
        }
    }

    private void muatUlang() {
        Tugas tugas = currentTugas();
        if (tugas == null) {
            labelJudul.setText("Tugas tidak ditemukan");
            return;
        }
        labelJudul.setText(tugas.getJudul());
        labelJenis.setText(tugas.getId() + "  /  " + tugas.getJenis() + "  /  " + kodeRuangKerja);
        labelDeadline.setText(Konstanta.FORMAT_TANGGAL.format(tugas.getDeadline()));
        labelBobot.setText(tugas.getBobot() + " / " + Konstanta.BOBOT_MAKS);
        labelEstimasi.setText(Gaya.formatJam(tugas.getEstimasiJam()));
        labelStatus.setText(tugas.getStatus().getLabel());
        labelSkor.setText(String.format(java.util.Locale.ROOT, "%.2f", tugas.hitungPrioritas()));
        long sisa = tugas.getSisaHari();
        labelSisa.setText(sisa < 0 ? "lewat " + (-sisa) + " hari" : sisa + " hari");

        if (tugas.isSelesai()) {
            labelPengingat.setText("Tugas ini sudah selesai.");
            labelPengingat.setForeground(Gaya.HIJAU);
        } else if (tugas.perluDiingatkan()) {
            labelPengingat.setText(tugas.pesanPengingat());
            labelPengingat.setForeground(Gaya.MERAH_TEKS);
        } else {
            labelPengingat.setText("Belum ada pengingat untuk tugas ini.");
            labelPengingat.setForeground(Gaya.TINTA_MUDA);
        }

        modelSubtask.pasangData(tugas.getDaftarSubtask());
        labelSubtaskKosong.setVisible(tugas.getDaftarSubtask().isEmpty());
        modelRiwayat.pasangData(tugas.getRiwayat());
        if (tugas instanceof TugasKelompok kelompok) {
            modelAnggota.pasangData(kelompok);
        } else {
            modelAnggota.pasangData(null);
        }
        panelAnggota.setVisible(tugas instanceof TugasKelompok);
        tab.tampilkanTab(2, tugas instanceof TugasKelompok);
        if (tabAwal) {
            tabAwal = false;
            tab.pilih(tugas instanceof TugasKelompok ? 2 : 0);
        }

        boolean bisaUbah = !tugas.isSelesai();
        isiSubtask.setEnabled(bisaUbah);
        isiDeadlineSubtask.setEnabled(bisaUbah);
        tombolTambahSubtask.setEnabled(bisaUbah);
        tombolTambahSubtask.repaint();

        tombolMulai.setEnabled(tugas.getStatus() == StatusTugas.BELUM_DIKERJAKAN);
        tombolSelesai.setEnabled(bisaUbah);
        tombolBatal.setEnabled(tugas.getStatus() == StatusTugas.SELESAI);
        tombolMulai.repaint();
        tombolSelesai.repaint();
        tombolBatal.repaint();
    }
}