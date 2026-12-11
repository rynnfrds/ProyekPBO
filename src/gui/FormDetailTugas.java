package gui;

import exception.InputTidakValidException;
import exception.TodoException;
import model.Konstanta;
import model.Pengguna;
import model.StatusTugas;
import model.Subtask;
import model.Tugas;
import model.TugasKelompok;
import service.TugasService;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Lembar detail satu tugas: strip ringkasan lengkap bernuansa kertas, judul
 * tab berhitung langsung, serta pemilih kalender untuk deadline subtask yang
 * otomatis membatasi tanggal tidak melebihi tugas induk.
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
    private final transient StatusTitik titikStatus = new StatusTitik();
    private final JLabel labelStatus = new JLabel();
    private final JLabel labelDeadline = new JLabel();
    private final JLabel labelSisa = new JLabel();
    private final JLabel labelSkor = new JLabel();
    private final JLabel labelBobot = new JLabel();
    private final JLabel labelEstimasi = new JLabel();
    private final JLabel labelRuangId = new JLabel();
    private final JLabel labelPengingat = new JLabel();
    private final JLabel labelUmpanBalik = new JLabel();
    private final JLabel labelRiwayatKosong = new JLabel("Belum ada riwayat");
    private final JLabel labelAnggotaKosong = new JLabel("Belum ada anggota");
    private final JLabel labelSubtaskKosong = new JLabel("Belum ada subtask");

    private final TabelSubtaskModel modelSubtask = new TabelSubtaskModel();
    private final TabelAnggotaModel modelAnggota = new TabelAnggotaModel();
    private final TabelRiwayatModel modelRiwayat = new TabelRiwayatModel();
    private final JTable tabelSubtask = new JTable(modelSubtask);
    private final JTable tabelAnggota = new JTable(modelAnggota);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JTextField isiSubtask = Gaya.isian(210, "Judul subtask…");
    private final PilihTanggal pilihDeadlineSubtask = new PilihTanggal(
            null, true, "Deadline (ikut induk)", 300);

    private final JTextField isiNamaAnggota = Gaya.isian(220, "Nama anggota baru…");
    private final TabBlok tab = new TabBlok();
    private final JButton tombolUbahDetail = Gaya.tombol("Ubah tugas");
    private final JButton tombolTambahAnggota = Gaya.tombol("Tambah");
    private final JButton tombolBatalAnggota = Gaya.tombol("Batal");
    private final JButton tombolGantiNamaAnggota = Gaya.tombol("Ganti nama");
    private final JButton tombolKeluarkanAnggota = Gaya.tombolBahaya("Keluarkan");
    private final JButton tombolUbahAnggota = Gaya.tombol("Pilih dari daftar");
    private final JButton tombolUbahSubtask = Gaya.tombol("Ubah subtask");
    private final JButton tombolHapusSubtask = Gaya.tombolBahaya("Hapus subtask");
    private final JButton tombolBatalSubtask = Gaya.tombol("Batal");
    private final JButton tombolUrungkan = Gaya.tombol("Urungkan");
    private final JButton tombolTambahSubtask = Gaya.tombol("Tambah");
    private final JButton tombolMulai = Gaya.tombol("Mulai");
    private final JButton tombolSelesai = Gaya.tombolUtama("Tandai selesai");
    private final JButton tombolBatal = Gaya.tombol("Buka kembali");
    private final JPanel panelSubtask = new JPanel(new BorderLayout(0, 12));
    private final JPanel panelAnggota = new JPanel(new BorderLayout(0, 12));
    private final JPanel panelRiwayat = new JPanel(new BorderLayout());

    private boolean tabAwal = true;
    private boolean berubah;
    private boolean bisaUrungkanPerubahan;
    private int subtaskDiedit = -1;
    private String idAnggotaDiedit;

    public FormDetailTugas(JFrame induk, TugasService service, String kodeRuangKerja, String idTugas) {
        this(induk, service, kodeRuangKerja, idTugas, List.of());
    }

    FormDetailTugas(JFrame induk, TugasService service, String kodeRuangKerja, String idTugas,
                    List<Pengguna> kontak) {
        super(induk, "Detail tugas", true);
        this.service = service;
        service.daftarkanKontak(kontak);
        this.kodeRuangKerja = kodeRuangKerja;
        this.idTugas = idTugas;
        setContentPane(bangunTampilan());
        pasangAksi();
        Gaya.pasangTutupEscape(this);
        muatUlang();
        pack();
        setSize(Math.max(800, getWidth()), Math.min(Math.max(getHeight() + 24, 620), 680));
        setLocationRelativeTo(induk);
        Gaya.muatkanKeLayar(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent kejadian) {
                if (panelAnggota.isVisible()) {
                    tabelAnggota.requestFocusInWindow();
                } else {
                    tabelSubtask.requestFocusInWindow();
                }
            }
        });
    }

    // ---------------------------------------------------------------- tampilan

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout(0, 16));
        akar.setBackground(Gaya.KERTAS);
        akar.setBorder(Gaya.jarak(20, 24, 20, 24));

        akar.add(bangunKepala(), BorderLayout.NORTH);
        akar.add(bangunBadan(), BorderLayout.CENTER);
        akar.add(bangunKaki(), BorderLayout.SOUTH);
        return akar;
    }

    private JPanel bangunKepala() {
        JPanel kepala = new JPanel(new BorderLayout(0, 12));
        kepala.setOpaque(false);

        JPanel atas = new JPanel(new BorderLayout(16, 0));
        atas.setOpaque(false);

        JPanel teks = new JPanel(new BorderLayout(0, 3));
        teks.setOpaque(false);
        labelJudul.setFont(Gaya.judulSedang());
        labelJudul.setForeground(Gaya.TINTA);
        labelJenis.setFont(Gaya.monoKecil());
        labelJenis.setForeground(Gaya.TINTA_MUDA);
        teks.add(labelJudul, BorderLayout.NORTH);
        teks.add(labelJenis, BorderLayout.SOUTH);

        labelStatus.setFont(Gaya.teksTebal());
        labelStatus.setForeground(Gaya.TINTA_SEKUNDER);
        labelStatus.setIcon(titikStatus);
        labelStatus.setIconTextGap(7);
        labelStatus.setVerticalAlignment(SwingConstants.TOP);

        atas.add(teks, BorderLayout.CENTER);
        atas.add(labelStatus, BorderLayout.EAST);

        Kotak stripInfo = new Kotak(new GridLayout(2, 3, 20, 12), Gaya.PANEL, Gaya.RADIUS_PANEL, 1, Gaya.GARIS_KUAT);
        stripInfo.setBorder(Gaya.jarak(14, 18, 14, 18));
        stripInfo.add(selInfo("Deadline", labelDeadline, false));
        stripInfo.add(selInfo("Sisa hari", labelSisa, true));
        stripInfo.add(selInfo("Skor prioritas", labelSkor, true));
        stripInfo.add(selInfo("Bobot", labelBobot, true));
        stripInfo.add(selInfo("Estimasi", labelEstimasi, true));
        stripInfo.add(selInfo("Ruang / ID", labelRuangId, true));

        labelPengingat.setFont(Gaya.teksMedium());
        labelPengingat.setForeground(Gaya.MERAH_TEKS);

        kepala.add(atas, BorderLayout.NORTH);
        kepala.add(stripInfo, BorderLayout.CENTER);
        kepala.add(labelPengingat, BorderLayout.SOUTH);
        return kepala;
    }

    /** Satu petak info: label tenang di atas, nilai tegas di bawahnya. */
    private JPanel selInfo(String judul, JLabel nilai, boolean mono) {
        JPanel sel = new JPanel(new BorderLayout(0, 2));
        sel.setOpaque(false);
        JLabel atas = new JLabel(judul);
        atas.setFont(Gaya.labelKecil());
        atas.setForeground(Gaya.TINTA_MUDA);
        nilai.setFont(mono ? Gaya.monoTebal() : Gaya.teksTebal());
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
        TabelGaya.pasangCentang(tabelSubtask, 2);
        tabelSubtask.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabelSubtask.getColumnModel().getColumn(1).setMaxWidth(242);
        panelSubtask.add(barisTambahSubtask(), BorderLayout.NORTH);
        panelSubtask.add(bungkusTabel(tabelSubtask, labelSubtaskKosong), BorderLayout.CENTER);
        panelSubtask.add(Gaya.deret(8, tombolUbahSubtask, tombolHapusSubtask), BorderLayout.SOUTH);

        TabelGaya.pasang(tabelRiwayat);
        TabelGaya.pasangMono(tabelRiwayat, 0);
        tabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(235);
        tabelRiwayat.getColumnModel().getColumn(0).setMaxWidth(270);
        panelRiwayat.add(bungkusTabel(tabelRiwayat, labelRiwayatKosong), BorderLayout.CENTER);

        TabelGaya.pasang(tabelAnggota);
        TabelGaya.pasangCentang(tabelAnggota, 1);
        panelAnggota.add(barisTambahAnggota(), BorderLayout.NORTH);
        panelAnggota.add(bungkusTabel(tabelAnggota, labelAnggotaKosong), BorderLayout.CENTER);
        panelAnggota.add(Gaya.deret(8, tombolGantiNamaAnggota, tombolKeluarkanAnggota, tombolUbahAnggota),
                BorderLayout.SOUTH);

        tab.tambahTab("Subtask", null, panelSubtask);
        tab.tambahTab("Riwayat", null, panelRiwayat);
        tab.tambahTab("Anggota", null, panelAnggota);
        return tab;
    }

    private JPanel bungkusTabel(JTable tabel, JLabel kosong) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        tabel.setFillsViewportHeight(true);
        JScrollPane gulungan = Gulir.bungkus(tabel);
        Kotak bingkai = new Kotak(new BorderLayout(), Gaya.PANEL, Gaya.RADIUS_KONTROL, 1, Gaya.GARIS);
        bingkai.add(gulungan, BorderLayout.CENTER);
        panel.add(bingkai, BorderLayout.CENTER);
        if (kosong != null) {
            kosong.setFont(Gaya.labelKecil());
            kosong.setForeground(Gaya.TINTA_MUDA);
            kosong.setBorder(Gaya.jarak(2, 2, 0, 0));
            panel.add(kosong, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JPanel barisTambahAnggota() {
        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(false);
        isiNamaAnggota.getAccessibleContext().setAccessibleName("Nama anggota baru");
        tombolBatalAnggota.setVisible(false);
        tombolTambahAnggota.addActionListener(e -> simpanAnggota());
        isiNamaAnggota.addActionListener(e -> simpanAnggota());
        tombolBatalAnggota.addActionListener(e -> kosongkanIsianAnggota());
        isiNamaAnggota.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batalUbahAnggota");
        isiNamaAnggota.getActionMap().put("batalUbahAnggota", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (idAnggotaDiedit != null) {
                    kosongkanIsianAnggota();
                } else {
                    dispose();
                }
            }
        });

        baris.add(isiNamaAnggota, BorderLayout.CENTER);
        baris.add(Gaya.deret(8, tombolTambahAnggota, tombolBatalAnggota), BorderLayout.EAST);
        return baris;
    }

    private JPanel barisTambahSubtask() {
        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(false);
        isiSubtask.getAccessibleContext().setAccessibleName("Judul subtask");
        pilihDeadlineSubtask.tombolIsian().getAccessibleContext().setAccessibleName("Deadline subtask");
        tombolBatalSubtask.setVisible(false);
        pilihDeadlineSubtask.setToolTipText("Pilih tanggal deadline subtask atau biarkan ikut tugas induk");
        tombolTambahSubtask.addActionListener(e -> tambahSubtask());
        isiSubtask.addActionListener(e -> tambahSubtask());
        tombolBatalSubtask.addActionListener(e -> kosongkanIsianSubtask());

        baris.add(isiSubtask, BorderLayout.CENTER);
        baris.add(Gaya.deret(8, pilihDeadlineSubtask, tombolTambahSubtask, tombolBatalSubtask), BorderLayout.EAST);
        return baris;
    }

    private JPanel bangunKaki() {
        JPanel kaki = new JPanel(new BorderLayout(10, 0));
        kaki.setOpaque(false);
        kaki.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.GARIS),
                Gaya.jarak(14, 0, 0, 0)));
        JButton tutup = Gaya.tombol("Tutup");
        tutup.addActionListener(e -> dispose());
        JPanel aksi = new JPanel(new BorderLayout(10, 0));
        aksi.setOpaque(false);
        aksi.add(Gaya.deret(8, tombolMulai, tombolSelesai, tombolBatal, tombolUbahDetail), BorderLayout.WEST);
        aksi.add(tutup, BorderLayout.EAST);
        JPanel umpanBalik = new JPanel(new BorderLayout(8, 0));
        umpanBalik.setOpaque(false);
        labelUmpanBalik.setFont(Gaya.teksTebal());
        umpanBalik.add(labelUmpanBalik, BorderLayout.CENTER);
        umpanBalik.add(tombolUrungkan, BorderLayout.EAST);
        tombolUrungkan.setVisible(false);
        kaki.add(umpanBalik, BorderLayout.NORTH);
        kaki.add(aksi, BorderLayout.CENTER);
        return kaki;
    }

    // ------------------------------------------------------------------- aksi

    private void pasangAksi() {
        tombolUbahDetail.addActionListener(e -> bukaFormUbah());
        tombolUbahAnggota.addActionListener(e -> bukaFormUbah());
        tombolGantiNamaAnggota.addActionListener(e -> mulaiGantiNamaAnggota());
        tombolKeluarkanAnggota.addActionListener(e -> keluarkanAnggota());
        tombolUbahSubtask.addActionListener(e -> mulaiUbahSubtask());
        tombolHapusSubtask.addActionListener(e -> hapusSubtask());
        tombolUrungkan.addActionListener(e -> urungkan());
        tabelSubtask.getSelectionModel().addListSelectionListener(e -> perbaruiAksiSubtask());
        tabelAnggota.getSelectionModel().addListSelectionListener(e -> perbaruiAksiAnggota());
        pasangPintasanTabel(tabelSubtask, KeyEvent.VK_F2, "ubahSubtask", this::mulaiUbahSubtask);
        pasangPintasanTabel(tabelSubtask, KeyEvent.VK_DELETE, "hapusSubtask", this::hapusSubtask);
        pasangPintasanTabel(tabelAnggota, KeyEvent.VK_F2, "gantiNamaAnggota", this::mulaiGantiNamaAnggota);
        pasangPintasanTabel(tabelAnggota, KeyEvent.VK_DELETE, "keluarkanAnggota", this::keluarkanAnggota);

        modelSubtask.setPendengar((nomor, selesai) ->
                jalankanAksi(() -> service.ubahStatusSubtask(kodeRuangKerja, idTugas, nomor, selesai),
                        selesai ? "Subtask ditandai selesai" : "Centang subtask dibatalkan"));
        modelAnggota.setPendengar((idPengguna, selesai) -> jalankanAksi(() -> {
            if (selesai) {
                service.tandaiBagianSelesai(kodeRuangKerja, idTugas, idPengguna);
            } else {
                service.batalkanBagianSelesai(kodeRuangKerja, idTugas, idPengguna);
            }
        }, selesai ? "Bagian anggota ditandai selesai" : "Bagian anggota dibatalkan"));

        tombolMulai.addActionListener(e ->
                jalankanAksi(() -> service.mulaiKerjakan(kodeRuangKerja, idTugas), "Tugas mulai dikerjakan"));
        tombolSelesai.addActionListener(e ->
                jalankanAksi(() -> service.selesaikanTugas(kodeRuangKerja, idTugas), "Tugas ditandai selesai", true));
        tombolBatal.addActionListener(e ->
                jalankanAksi(() -> service.batalkanSelesai(kodeRuangKerja, idTugas), "Tugas dibuka kembali", true));
    }

    private void pasangPintasanTabel(JTable tabel, int kode, String nama, Runnable aksi) {
        tabel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(kode, 0), nama);
        tabel.getActionMap().put(nama, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    private void bukaFormUbah() {
        Tugas tugas = currentTugas();
        if (tugas != null) {
            FormTugas form = new FormTugas(this, service, kodeRuangKerja, service.semuaKontak(), tugas);
            form.setVisible(true);
            if (form.isBerhasil()) {
                muatUlang();
                berubah = true;
                katakan("Detail tugas diperbarui", true);
            } else if (form.isKontakBerubah()) {
                muatUlang();
                berubah = true;
                katakan("Daftar anggota diperbarui", false);
            }
        }
    }

    private void perbaruiAksiAnggota() {
        boolean bisaUbah = isiNamaAnggota.isEnabled() && idAnggotaDiedit == null;
        boolean adaBaris = tabelAnggota.getSelectedRow() >= 0;
        boolean lebihDariMinimum = modelAnggota.getRowCount() > Konstanta.MIN_ANGGOTA_KELOMPOK;
        tombolGantiNamaAnggota.setEnabled(bisaUbah && adaBaris);
        tombolKeluarkanAnggota.setEnabled(bisaUbah && adaBaris && lebihDariMinimum);
        tombolKeluarkanAnggota.setToolTipText(bisaUbah && adaBaris && !lebihDariMinimum
                ? "Tugas kelompok butuh minimal " + Konstanta.MIN_ANGGOTA_KELOMPOK + " anggota" : null);
        tombolUbahAnggota.setEnabled(bisaUbah);
    }

    private void mulaiGantiNamaAnggota() {
        if (!tombolGantiNamaAnggota.isEnabled()) {
            return;
        }
        int baris = tabelAnggota.convertRowIndexToModel(tabelAnggota.getSelectedRow());
        Pengguna anggota = modelAnggota.getAnggota(baris);
        if (anggota == null) {
            return;
        }
        idAnggotaDiedit = anggota.getId();
        isiNamaAnggota.setText(anggota.getNama());
        tombolTambahAnggota.setText("Simpan nama");
        tombolBatalAnggota.setVisible(true);
        perbaruiAksiAnggota();
        isiNamaAnggota.requestFocusInWindow();
        isiNamaAnggota.selectAll();
    }

    private void kosongkanIsianAnggota() {
        idAnggotaDiedit = null;
        isiNamaAnggota.setText("");
        tombolTambahAnggota.setText("Tambah");
        tombolBatalAnggota.setVisible(false);
        perbaruiAksiAnggota();
    }

    private void simpanAnggota() {
        String nama = isiNamaAnggota.getText();
        if (nama.isBlank()) {
            tegur("Isi nama anggota terlebih dahulu");
            isiNamaAnggota.requestFocusInWindow();
            return;
        }
        boolean modeUbah = idAnggotaDiedit != null;
        String targetId = idAnggotaDiedit;
        jalankanAksi(() -> {
            if (modeUbah) {
                service.ubahNamaKontak(targetId, nama);
            } else {
                service.tambahAnggotaTugas(kodeRuangKerja, idTugas, nama);
            }
            kosongkanIsianAnggota();
        }, modeUbah ? "Nama anggota diperbarui" : "Anggota ditambahkan", !modeUbah);
    }

    private void keluarkanAnggota() {
        if (!tombolKeluarkanAnggota.isEnabled()) {
            return;
        }
        int baris = tabelAnggota.convertRowIndexToModel(tabelAnggota.getSelectedRow());
        Pengguna anggota = modelAnggota.getAnggota(baris);
        if (anggota == null) {
            return;
        }
        jalankanAksi(() -> service.hapusAnggotaTugas(kodeRuangKerja, idTugas, anggota.getId()),
                "Anggota dikeluarkan dari tugas", true);
    }

    private void perbaruiAksiSubtask() {
        boolean bisaUbah = isiSubtask.isEnabled() && subtaskDiedit < 0
                && tabelSubtask.getSelectedRow() >= 0;
        tombolUbahSubtask.setEnabled(bisaUbah);
        tombolHapusSubtask.setEnabled(bisaUbah);
    }

    private void mulaiUbahSubtask() {
        if (!tombolUbahSubtask.isEnabled()) {
            return;
        }
        subtaskDiedit = tabelSubtask.convertRowIndexToModel(tabelSubtask.getSelectedRow());
        Subtask subtask = modelSubtask.getSubtask(subtaskDiedit);
        isiSubtask.setText(subtask.getJudul());
        pilihDeadlineSubtask.setTanggal(subtask.getDeadline());
        tombolTambahSubtask.setText("Simpan subtask");
        tombolBatalSubtask.setVisible(true);
        perbaruiAksiSubtask();
        isiSubtask.requestFocusInWindow();
        isiSubtask.selectAll();
    }

    private void hapusSubtask() {
        if (!tombolHapusSubtask.isEnabled()) {
            return;
        }
        int nomor = tabelSubtask.convertRowIndexToModel(tabelSubtask.getSelectedRow());
        jalankanAksi(() -> service.hapusSubtask(kodeRuangKerja, idTugas, nomor), "Subtask dihapus", true);
    }

    private void kosongkanIsianSubtask() {
        subtaskDiedit = -1;
        isiSubtask.setText("");
        pilihDeadlineSubtask.setTanggal(null);
        tombolTambahSubtask.setText("Tambah");
        tombolBatalSubtask.setVisible(false);
        perbaruiAksiSubtask();
    }

    private void tambahSubtask() {
        String judul = isiSubtask.getText();
        LocalDate deadline = pilihDeadlineSubtask.getTanggal();
        if (judul.isBlank()) {
            tegur("Isi judul subtask terlebih dahulu");
            isiSubtask.requestFocusInWindow();
            return;
        }
        boolean modeUbah = subtaskDiedit >= 0;
        jalankanAksi(() -> {
            if (modeUbah) {
                LocalDate tanggal = deadline == null ? currentTugas().getDeadline() : deadline;
                service.ubahSubtask(kodeRuangKerja, idTugas, subtaskDiedit, judul, tanggal);
            } else if (deadline == null) {
                service.tambahSubtask(kodeRuangKerja, idTugas, judul);
            } else {
                service.tambahSubtask(kodeRuangKerja, idTugas, judul, deadline);
            }
            kosongkanIsianSubtask();
        }, modeUbah ? "Subtask diperbarui" : "Subtask ditambahkan", true);
    }

    private void jalankanAksi(AksiLayanan aksi, String pesan) {
        jalankanAksi(aksi, pesan, false);
    }

    private void jalankanAksi(AksiLayanan aksi, String pesan, boolean bisaUrungkan) {
        try {
            aksi.jalankan();
            berubah = true;
            muatUlang();
            katakan(pesan, bisaUrungkan);
        } catch (TodoException | InputTidakValidException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void urungkan() {
        try {
            String pesan = service.undo();
            if (pesan != null) {
                kosongkanIsianSubtask();
                kosongkanIsianAnggota();
                muatUlang();
                katakan("Dibatalkan: " + pesan, false);
            }
        } catch (TodoException | InputTidakValidException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void tegur(String pesan) {
        labelUmpanBalik.setText(pesan);
        labelUmpanBalik.setForeground(Gaya.MERAH_TEKS);
    }

    private void katakan(String pesan, boolean bisaUrungkan) {
        bisaUrungkanPerubahan = bisaUrungkan;
        labelUmpanBalik.setText(pesan);
        labelUmpanBalik.setForeground(Gaya.HIJAU);
        tombolUrungkan.setVisible(bisaUrungkan);
    }

    boolean isBerubah() {
        return berubah;
    }

    boolean bisaUrungkanPerubahan() {
        return bisaUrungkanPerubahan;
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
        labelJenis.setText(tugas.getId() + " · " + tugas.getJenis() + " · " + kodeRuangKerja);
        titikStatus.setWarna(switch (tugas.getStatus()) {
            case SEDANG_DIKERJAKAN -> Gaya.PROSES;
            case SELESAI -> Gaya.HIJAU;
            default -> new Color(0xA89F92);
        });
        labelStatus.setText(tugas.getStatus().getLabel());
        labelStatus.repaint();

        labelDeadline.setText(Gaya.formatTanggalLengkap(tugas.getDeadline()));
        long sisa = tugas.getSisaHari();
        labelSisa.setText(sisa < 0 ? "lewat " + (-sisa) + " hari" : sisa + " hari");
        labelSisa.setForeground(tugas.isTerlambat() ? Gaya.MERAH_TEKS : Gaya.TINTA);
        labelSkor.setText(tugas.isSelesai() ? "-" : String.format(Locale.ROOT, "%.2f", tugas.hitungPrioritas()));
        labelBobot.setText(tugas.getBobot() + " / " + Konstanta.BOBOT_MAKS);
        labelEstimasi.setText(Gaya.formatJam(tugas.getEstimasiJam()));
        labelRuangId.setText(kodeRuangKerja + " / " + idTugas);

        if (tugas.isSelesai()) {
            labelPengingat.setText("Tugas ini sudah selesai");
            labelPengingat.setForeground(Gaya.HIJAU);
        } else if (tugas.perluDiingatkan()) {
            labelPengingat.setText(tugas.isTerlambat() ? "Deadline terlewati"
                    : tugas.getSisaHari() == 0 ? "Deadline hari ini" : "Deadline besok");
            labelPengingat.setForeground(Gaya.MERAH_TEKS);
        } else {
            labelPengingat.setText("");
            labelPengingat.setForeground(Gaya.TINTA_MUDA);
        }

        List<Subtask> daftarSub = tugas.getDaftarSubtask();
        int subSelesai = 0;
        for (Subtask sub : daftarSub) {
            if (sub.isSelesai()) {
                subSelesai++;
            }
        }
        modelSubtask.pasangData(daftarSub);
        labelSubtaskKosong.setVisible(daftarSub.isEmpty());
        modelRiwayat.pasangData(tugas.getRiwayat());
        labelRiwayatKosong.setVisible(tugas.getRiwayat().isEmpty());
        tab.setJudul(0, "Subtask (" + subSelesai + "/" + daftarSub.size() + ")");
        tab.setJudul(1, "Riwayat (" + tugas.getRiwayat().size() + ")");

        if (tugas instanceof TugasKelompok kelompok) {
            modelAnggota.pasangData(kelompok);
            labelAnggotaKosong.setVisible(kelompok.getAnggota().isEmpty());
            tab.setJudul(2, "Anggota (" + kelompok.hitungBagianSelesai()
                    + "/" + kelompok.getAnggota().size() + ")");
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
        modelSubtask.setBisaDiubah(bisaUbah);
        isiNamaAnggota.setEnabled(bisaUbah);
        tombolTambahAnggota.setEnabled(bisaUbah);
        tombolTambahAnggota.repaint();
        if (!bisaUbah && subtaskDiedit >= 0) {
            kosongkanIsianSubtask();
        }
        if (!bisaUbah && idAnggotaDiedit != null) {
            kosongkanIsianAnggota();
        }
        perbaruiAksiSubtask();
        perbaruiAksiAnggota();
        pilihDeadlineSubtask.setBatasMaks(tugas.getDeadline());
        pilihDeadlineSubtask.setEnabled(bisaUbah);
        tombolTambahSubtask.setEnabled(bisaUbah);
        tombolTambahSubtask.repaint();

        tombolMulai.setEnabled(tugas.getStatus() == StatusTugas.BELUM_DIKERJAKAN);
        String alasan = Gaya.alasanBelumBisaSelesai(tugas);
        tombolSelesai.setEnabled(bisaUbah && alasan == null);
        tombolSelesai.setToolTipText(bisaUbah ? alasan : null);
        if (bisaUbah && alasan != null) {
            String pengingat = labelPengingat.getText();
            labelPengingat.setText(pengingat.isEmpty() ? alasan : pengingat + " · " + alasan);
        }
        labelPengingat.setVisible(!labelPengingat.getText().isEmpty());
        tombolBatal.setEnabled(tugas.getStatus() == StatusTugas.SELESAI);
        tombolMulai.repaint();
        tombolSelesai.repaint();
        tombolBatal.repaint();
    }

    /** Titik status kecil 7px di sebelah label status pada tajuk dialog. */
    private static final class StatusTitik implements Icon {

        private Color warna = new Color(0xA89F92);

        void setWarna(Color warnaBaru) {
            this.warna = warnaBaru;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(warna);
            p.fillOval(x, y + 4, 7, 7);
            p.dispose();
        }

        @Override
        public int getIconWidth() {
            return 7;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }
}
