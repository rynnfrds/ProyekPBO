package gui;

import exception.GagalMenyimpanException;
import exception.InputTidakValidException;
import exception.TodoException;
import model.Pengguna;
import model.RuangKerja;
import model.Tugas;
import repository.Penyimpan;
import service.TugasService;
import strategi.StrategiPrioritas;
import strategi.UrutBobot;
import strategi.UrutDeadline;
import strategi.UrutSkorPrioritas;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Layar utama Duelivra. Rel kiri memuat daftar ruang kerja sebagai kartu,
 * bagian kanan menampilkan satu ruang kerja yang sedang dibuka lengkap dengan
 * pengurut, tabel tugas, dan bilah peringatan beban.
 */
public final class MenuUtamaFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String KARTU_KOSONG = "kosong";
    private static final String KARTU_ISI = "isi";

    private static final int LEBAR_AWAL = 1240;
    private static final int TINGGI_AWAL = 800;
    // Minimum harus muat di area logis 1280x720 dikurangi taskbar (layar 1080p berskala 150%).
    private static final int LEBAR_MINIMUM = 1140;
    private static final int TINGGI_MINIMUM = 640;

    private final transient TugasService service;
    private final transient List<Pengguna> kontak;
    private final transient List<StrategiPrioritas> daftarStrategi =
            List.of(new UrutSkorPrioritas(), new UrutDeadline(), new UrutBobot());
    private final transient List<KartuRuangKerja> kartu = new ArrayList<>();

    private final JPanel wadahKartu = new JPanel();
    private final JPanel panelKanan = new JPanel(new CardLayout());
    private final PilihanBlok pilihanUrutan = new PilihanBlok();
    private final TabelTugasModel modelTabel = new TabelTugasModel();
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel labelJudul = new JLabel();
    private final JLabel labelMeta = new JLabel();
    private final JLabel labelPersen = new JLabel();
    private final JLabel labelAktif = new JLabel();
    private final JLabel labelStatus = new JLabel();
    private final JLabel labelKosong = new JLabel();
    private final JLabel labelPeringatan = new JLabel();
    private final Bilah bilah = new Bilah(Gaya.TINTA, 16);
    private final JPanel barPeringatan = new JPanel(new BorderLayout(10, 0));
    private final JButton tombolUndo = Gaya.tombol("Undo", Ikon.UNDO);
    private final JButton tombolRedo = Gaya.tombol("Redo", Ikon.REDO);
    private final JButton tombolDetail = Gaya.tombol("Detail", Ikon.PANAH_KANAN);
    private final JButton tombolHapusTugas = Gaya.tombol("Hapus", Ikon.HAPUS);
    private final JButton tombolTugas = Gaya.tombolUtama("Tugas baru", Ikon.TAMBAH);
    private final JButton tombolHapusRuang = Gaya.tombol("Hapus", Ikon.HAPUS);

    private final transient Penyimpan penyimpan;

    private String kodeAktif;

    /** Tanpa penyimpanan permanen, misalnya saat uji atau pengambilan gambar. */
    public MenuUtamaFrame(TugasService service, List<Pengguna> kontak) {
        this(service, kontak, null);
    }

    /** Penyimpan berupa interface, jadi jendela ini tidak tahu data disimpan ke mana (Dependency Inversion). */
    public MenuUtamaFrame(TugasService service, List<Pengguna> kontak, Penyimpan penyimpan) {
        super("Duelivra - Tugas kuliah dan proyek");
        this.service = service;
        this.kontak = new ArrayList<>(kontak);
        this.penyimpan = penyimpan;
        setDefaultCloseOperation(penyimpan == null
                ? WindowConstants.EXIT_ON_CLOSE : WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(LEBAR_MINIMUM, TINGGI_MINIMUM));
        Rectangle area = Gaya.areaLayar();
        setSize(Math.min(LEBAR_AWAL, area.width), Math.min(TINGGI_AWAL, area.height));
        setContentPane(bangunTampilan());
        pasangAksi();
        if (penyimpan != null) {
            pasangPenyimpanan();
        }
        segarkanSemua();
        setLocation(area.x + (area.width - getWidth()) / 2, area.y + (area.height - getHeight()) / 2);
    }

    // ---------------------------------------------------------------- tampilan

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.KERTAS);
        akar.setBorder(Gaya.jarak(16, 16, 16, 16));
        akar.add(bangunRel(), BorderLayout.WEST);
        akar.add(bangunPanelKanan(), BorderLayout.CENTER);
        return akar;
    }

    private JPanel bangunRel() {
        JPanel rel = new JPanel(new BorderLayout(0, 14));
        rel.setOpaque(false);
        rel.setPreferredSize(new Dimension(320, 100));
        rel.setBorder(Gaya.jarak(0, 0, 0, 18));

        Kotak merek = new Kotak(new BorderLayout(0, 2), Gaya.TINTA, Gaya.BAYANG);
        merek.setBorder(Gaya.jarak(16, 18, 14, 18));
        JLabel nama = new JLabel("DUELIVRA");
        nama.setFont(Gaya.judulBesar());
        nama.setForeground(Gaya.AKSEN);
        JLabel semboyan = new JLabel("due + deliver");
        semboyan.setFont(Gaya.monoKecil());
        semboyan.setForeground(Gaya.PANEL);
        merek.add(nama, BorderLayout.NORTH);
        merek.add(semboyan, BorderLayout.SOUTH);

        JPanel kepalaDaftar = new JPanel(new BorderLayout());
        kepalaDaftar.setOpaque(false);
        JLabel judulDaftar = new JLabel("RUANG KERJA");
        judulDaftar.setFont(Gaya.labelKecil());
        judulDaftar.setForeground(Gaya.TINTA_MUDA);
        kepalaDaftar.add(judulDaftar, BorderLayout.WEST);

        wadahKartu.setLayout(new BoxLayout(wadahKartu, BoxLayout.Y_AXIS));
        wadahKartu.setOpaque(false);
        wadahKartu.setBorder(Gaya.jarak(0, 0, 0, 8));

        JScrollPane gulungan = Gulir.bungkus(wadahKartu);
        gulungan.setBorder(null);
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(false);
        gulungan.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel daftar = new JPanel(new BorderLayout(0, 10));
        daftar.setOpaque(false);
        daftar.add(kepalaDaftar, BorderLayout.NORTH);
        daftar.add(gulungan, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new BorderLayout(8, 0));
        aksi.setOpaque(false);
        JButton tambah = Gaya.tombolUtama("Ruang kerja", Ikon.TAMBAH);
        tambah.addActionListener(e -> bukaFormRuangKerja());
        aksi.add(tambah, BorderLayout.CENTER);
        aksi.add(tombolHapusRuang, BorderLayout.EAST);

        rel.add(merek, BorderLayout.NORTH);
        rel.add(daftar, BorderLayout.CENTER);
        rel.add(aksi, BorderLayout.SOUTH);
        return rel;
    }

    private JPanel bangunPanelKanan() {
        panelKanan.setOpaque(false);

        JPanel isi = new JPanel(new BorderLayout(0, 0));
        isi.setOpaque(false);
        isi.add(bangunKepala(), BorderLayout.NORTH);
        isi.add(bangunBadan(), BorderLayout.CENTER);
        isi.add(bangunBilahStatus(), BorderLayout.SOUTH);

        JPanel kosong = new JPanel(new BorderLayout());
        kosong.setOpaque(false);
        labelKosong.setFont(Gaya.judulSedang());
        labelKosong.setForeground(Gaya.TINTA_MUDA);
        labelKosong.setHorizontalAlignment(JLabel.CENTER);
        kosong.add(labelKosong, BorderLayout.CENTER);

        panelKanan.add(kosong, KARTU_KOSONG);
        panelKanan.add(isi, KARTU_ISI);
        return panelKanan;
    }

    private JPanel bangunKepala() {
        JPanel kepala = new JPanel(new BorderLayout(24, 0));
        kepala.setOpaque(false);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, Gaya.TEBAL, 0, Gaya.TINTA),
                Gaya.jarak(6, 26, 16, 26)));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        labelJudul.setFont(Gaya.judulBesar());
        labelJudul.setForeground(Gaya.TINTA);
        labelJudul.setAlignmentX(LEFT_ALIGNMENT);
        labelMeta.setFont(Gaya.monoKecil());
        labelMeta.setForeground(Gaya.TINTA_MUDA);
        labelMeta.setAlignmentX(LEFT_ALIGNMENT);
        labelMeta.setBorder(Gaya.jarak(4, 0, 10, 0));

        JPanel barisProgres = new JPanel(new BorderLayout(12, 0));
        barisProgres.setOpaque(false);
        barisProgres.setAlignmentX(LEFT_ALIGNMENT);
        barisProgres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        labelPersen.setFont(Gaya.monoTebal());
        labelPersen.setForeground(Gaya.TINTA);
        barisProgres.add(bilah, BorderLayout.CENTER);
        barisProgres.add(labelPersen, BorderLayout.EAST);

        kiri.add(labelJudul);
        kiri.add(labelMeta);
        kiri.add(barisProgres);

        Kotak plakat = new Kotak(new BorderLayout(0, 0), Gaya.PANEL, Gaya.BAYANG);
        plakat.setBorder(Gaya.jarak(10, 18, 10, 18));
        labelAktif.setFont(Gaya.judulSedang());
        labelAktif.setForeground(Gaya.TINTA);
        JLabel satuan = new JLabel("TUGAS AKTIF");
        satuan.setFont(Gaya.labelKecil());
        satuan.setForeground(Gaya.TINTA_MUDA);
        plakat.add(labelAktif, BorderLayout.NORTH);
        plakat.add(satuan, BorderLayout.SOUTH);

        kepala.add(kiri, BorderLayout.CENTER);
        kepala.add(plakat, BorderLayout.EAST);
        return kepala;
    }

    private JPanel bangunBadan() {
        JPanel badan = new JPanel(new BorderLayout(0, 12));
        badan.setOpaque(false);
        badan.setBorder(Gaya.jarak(14, 26, 0, 26));

        bangunPeringatan();
        badan.add(barPeringatan, BorderLayout.NORTH);
        badan.add(bangunTabel(), BorderLayout.CENTER);
        return badan;
    }

    private void bangunPeringatan() {
        barPeringatan.setOpaque(false);
        Kotak kotak = new Kotak(new BorderLayout(12, 0), Gaya.MERAH, 4, 3, Gaya.TINTA);
        kotak.setBorder(Gaya.jarak(8, 14, 8, 14));
        JLabel tanda = new JLabel("!");
        tanda.setFont(Gaya.judulSedang());
        tanda.setForeground(Gaya.TINTA);
        labelPeringatan.setFont(Gaya.teksTebal());
        labelPeringatan.setForeground(Gaya.TINTA);
        kotak.add(tanda, BorderLayout.WEST);
        kotak.add(labelPeringatan, BorderLayout.CENTER);
        barPeringatan.add(kotak, BorderLayout.CENTER);
    }

    private JPanel bangunTabel() {
        JPanel wadah = new JPanel(new BorderLayout(0, 10));
        wadah.setOpaque(false);

        JPanel alat = new JPanel(new BorderLayout(12, 0));
        alat.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        JLabel labelUrut = new JLabel("URUTKAN");
        labelUrut.setFont(Gaya.labelKecil());
        labelUrut.setForeground(Gaya.TINTA_MUDA);
        labelUrut.setBorder(Gaya.jarak(10, 0, 0, 2));
        kiri.add(labelUrut);
        pilihanUrutan.tambah("Skor", Ikon.TARGET);
        pilihanUrutan.tambah("Deadline", Ikon.JAM);
        pilihanUrutan.tambah("Bobot", Ikon.LAPISAN);
        pilihanUrutan.saatUbah(indeks -> segarkanTabel());
        kiri.add(pilihanUrutan);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        kanan.add(tombolUndo);
        kanan.add(tombolRedo);
        kanan.add(tombolDetail);
        kanan.add(tombolHapusTugas);
        kanan.add(tombolTugas);

        // Dua baris: penyaringan di atas, aksi di bawah supaya tidak berdesakan.
        JPanel dua = new JPanel();
        dua.setLayout(new javax.swing.BoxLayout(dua, javax.swing.BoxLayout.Y_AXIS));
        dua.setOpaque(false);
        JPanel barisAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barisAtas.setOpaque(false);
        barisAtas.add(kiri);
        JPanel barisBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barisBawah.setOpaque(false);
        barisBawah.add(kanan);
        dua.add(barisAtas);
        dua.add(javax.swing.Box.createVerticalStrut(8));
        dua.add(barisBawah);
        alat.add(dua, BorderLayout.CENTER);

        TabelGaya.pasang(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setDefaultRenderer(Object.class, new RendererTugas(modelTabel));
        TableColumnModel kolom = tabel.getColumnModel();
        int[] lebar = {230, 165, 100, 60, 140, 95};
        int[] minimum = {190, 160, 95, 58, 135, 90};
        for (int i = 0; i < lebar.length && i < kolom.getColumnCount(); i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setMinWidth(minimum[i]);
        }

        JScrollPane gulungan = Gulir.bungkus(tabel);
        gulungan.setBorder(null);
        Kotak bingkai = new Kotak(new BorderLayout(), Gaya.PANEL, Gaya.BAYANG);
        bingkai.add(gulungan, BorderLayout.CENTER);

        wadah.add(alat, BorderLayout.NORTH);
        wadah.add(bingkai, BorderLayout.CENTER);
        return wadah;
    }

    private JPanel bangunBilahStatus() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(Gaya.jarak(10, 26, 0, 26));
        labelStatus.setFont(Gaya.monoKecil());
        labelStatus.setForeground(Gaya.TINTA_MUDA);
        bawah.add(labelStatus, BorderLayout.WEST);
        if (penyimpan != null) {
            JLabel petunjuk = new JLabel("Ctrl+S untuk menyimpan");
            petunjuk.setFont(Gaya.monoKecil());
            petunjuk.setForeground(Gaya.TINTA_MUDA);
            bawah.add(petunjuk, BorderLayout.EAST);
        }
        return bawah;
    }

    // ------------------------------------------------------------------- aksi

    private void pasangAksi() {
        tombolUndo.addActionListener(e -> lakukan("undo"));
        tombolRedo.addActionListener(e -> lakukan("redo"));
        tombolDetail.addActionListener(e -> bukaDetail());
        tombolHapusTugas.addActionListener(e -> hapusTugas());
        tombolTugas.addActionListener(e -> bukaFormTugas());
        tombolHapusRuang.addActionListener(e -> hapusRuangKerja());
        // Tombol Detail dan Hapus bergantung pada baris terpilih, jadi status tombol diperbarui tiap pilihan berubah.
        tabel.getSelectionModel().addListSelectionListener(kejadian -> {
            if (!kejadian.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent kejadian) {
                if (kejadian.getClickCount() == 2) {
                    bukaDetail();
                }
            }
        });
    }

    private void bukaFormRuangKerja() {
        FormRuangKerja form = new FormRuangKerja(this, service);
        form.setVisible(true);
        if (form.isBerhasil()) {
            kodeAktif = form.getKodeBaru();
            segarkanSemua();
            katakan("Ruang kerja " + kodeAktif + " dibuat.");
        }
    }

    private void bukaFormTugas() {
        String kode = kodeTerpilih();
        if (kode == null) {
            return;
        }
        FormTugas form = new FormTugas(this, service, kode, kontak);
        form.setVisible(true);
        if (form.isBerhasil()) {
            segarkanSemua();
            katakan("Tugas baru ditambahkan ke " + kode + ".");
        }
    }

    private void bukaDetail() {
        Tugas tugas = tugasTerpilih();
        if (tugas == null) {
            return;
        }
        FormDetailTugas detail = new FormDetailTugas(this, service, kodeTerpilih(), tugas.getId());
        detail.setVisible(true);
        segarkanSemua();
    }

    private void hapusTugas() {
        Tugas tugas = tugasTerpilih();
        String kode = kodeTerpilih();
        if (tugas == null || kode == null) {
            return;
        }
        if (!tanya("Hapus tugas \"" + tugas.getJudul() + "\"?")) {
            return;
        }
        try {
            service.hapusTugas(kode, tugas.getId());
            segarkanSemua();
            katakan("Tugas dihapus. Undo bila salah pilih.");
        } catch (TodoException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void hapusRuangKerja() {
        String kode = kodeTerpilih();
        if (kode == null || !tanya("Hapus ruang kerja " + kode + " beserta seluruh tugasnya?")) {
            return;
        }
        try {
            service.hapusRuangKerja(kode);
            kodeAktif = null;
            segarkanSemua();
            katakan("Ruang kerja " + kode + " dihapus.");
        } catch (TodoException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void pasangPenyimpanan() {
        // WHEN_IN_FOCUSED_WINDOW: Ctrl+S tetap bekerja walau fokus sedang di tabel atau tombol.
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "simpan");
        getRootPane().getActionMap().put("simpan", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent kejadian) {
                simpanData();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent kejadian) {
                tutupDenganSimpan();
            }
        });
    }

    private void simpanData() {
        try {
            penyimpan.simpanSemua();
            katakan("Data tersimpan.");
        } catch (GagalMenyimpanException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void tutupDenganSimpan() {
        try {
            penyimpan.simpanSemua();
        } catch (GagalMenyimpanException kesalahan) {
            if (!tanya(kesalahan.getMessage() + "\nTutup tanpa menyimpan?")) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    private void lakukan(String perintah) {
        try {
            String pesan = "undo".equals(perintah) ? service.undo() : service.redo();
            segarkanSemua();
            katakan(pesan);
        } catch (TodoException | InputTidakValidException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private boolean tanya(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void tegur(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Tidak bisa dilanjutkan", JOptionPane.WARNING_MESSAGE);
    }

    private void katakan(String pesan) {
        labelStatus.setText(pesan);
    }

    // ---------------------------------------------------------------- segarkan

    /** Memilih strategi urutan ke-n; dipakai saat demo dan pengambilan gambar. */
    public void urutkanDengan(int indeks) {
        pilihanUrutan.pilih(indeks);
        segarkanTabel();
    }

    /** Memilih satu baris tugas; dipakai saat demo dan pengambilan gambar. */
    public void pilihBaris(int baris) {
        if (baris >= 0 && baris < tabel.getRowCount()) {
            tabel.setRowSelectionInterval(baris, baris);
            perbaruiTombol();
            tabel.repaint();
        }
    }

    /** Memuat ulang seluruh tampilan dari service. */
    public void segarkan() {
        segarkanSemua();
    }

    /** Indeks baris tugas terpilih, -1 bila tidak ada. Dipakai saat pengambilan gambar. */
    public int barisTerpilih() {
        return tabel.getSelectedRow();
    }

    private void segarkanSemua() {
        segarkanKartu();
        segarkanKepala();
        segarkanTabel();
        segarkanPeringatan();
        perbaruiTombol();
    }

    private void segarkanKartu() {
        kartu.clear();
        wadahKartu.removeAll();
        List<RuangKerja> daftar = service.semuaRuangKerja();
        if (daftar.isEmpty()) {
            kodeAktif = null;
        } else if (kodeAktif == null || cariKode(daftar, kodeAktif) == null) {
            kodeAktif = daftar.get(0).getKode();
        }
        for (RuangKerja ruangKerja : daftar) {
            KartuRuangKerja satu = new KartuRuangKerja(ruangKerja, this::pilihRuang);
            satu.setTerpilih(ruangKerja.getKode().equals(kodeAktif));
            satu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
            satu.setAlignmentX(LEFT_ALIGNMENT);
            kartu.add(satu);
            wadahKartu.add(satu);
            wadahKartu.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        wadahKartu.revalidate();
        wadahKartu.repaint();
    }

    private RuangKerja cariKode(List<RuangKerja> daftar, String kode) {
        for (RuangKerja ruangKerja : daftar) {
            if (ruangKerja.getKode().equals(kode)) {
                return ruangKerja;
            }
        }
        return null;
    }

    private void pilihRuang(RuangKerja ruangKerja) {
        kodeAktif = ruangKerja.getKode();
        for (KartuRuangKerja satu : kartu) {
            satu.setTerpilih(satu.getRuangKerja().getKode().equals(kodeAktif));
        }
        segarkanKepala();
        segarkanTabel();
        perbaruiTombol();
    }

    private void segarkanKepala() {
        CardLayout kartuLayout = (CardLayout) panelKanan.getLayout();
        RuangKerja ruangKerja = ruangAktif();
        if (ruangKerja == null) {
            labelKosong.setText("Belum ada ruang kerja. Mulai dari tombol di kiri.");
            kartuLayout.show(panelKanan, KARTU_KOSONG);
            return;
        }
        kartuLayout.show(panelKanan, KARTU_ISI);
        labelJudul.setText(ruangKerja.getNama());
        labelMeta.setText(ruangKerja.getKode() + "  /  " + ruangKerja.tampilkanInfo());
        labelPersen.setText(Gaya.formatPersen(ruangKerja.hitungProgres()));
        bilah.pasangNilai(ruangKerja.hitungProgres() / 100.0);
        labelAktif.setText(String.valueOf(ruangKerja.hitungTugasAktif()));
    }

    private void segarkanTabel() {
        RuangKerja ruangKerja = ruangAktif();
        if (ruangKerja == null) {
            modelTabel.pasangData(List.of());
            return;
        }
        StrategiPrioritas strategi = daftarStrategi.get(Math.max(0, pilihanUrutan.getTerpilih()));
        try {
            modelTabel.pasangData(service.daftarTugas(ruangKerja.getKode(), strategi));
        } catch (TodoException kesalahan) {
            modelTabel.pasangData(List.of());
            tegur(kesalahan.getMessage());
        }
    }

    private void segarkanPeringatan() {
        List<String> pesan = new ArrayList<>();
        pesan.addAll(service.cekBeban());
        pesan.addAll(service.daftarPengingat());
        if (pesan.isEmpty()) {
            barPeringatan.setVisible(false);
            return;
        }
        StringBuilder teks = new StringBuilder(pesan.get(0));
        if (pesan.size() > 1) {
            teks.append("   (+").append(pesan.size() - 1).append(" peringatan lain)");
        }
        labelPeringatan.setText(teks.toString());
        barPeringatan.setVisible(true);
    }

    private void perbaruiTombol() {
        boolean adaRuang = ruangAktif() != null;
        boolean adaTugas = tugasTerpilih() != null;
        tombolTugas.setEnabled(adaRuang);
        tombolDetail.setEnabled(adaTugas);
        tombolHapusTugas.setEnabled(adaTugas);
        tombolHapusRuang.setEnabled(adaRuang);
        tombolUndo.setEnabled(service.bisaUndo());
        tombolRedo.setEnabled(service.bisaRedo());
        if (adaRuang) {
            RuangKerja ruangKerja = ruangAktif();
            katakan(ruangKerja.getKode() + " - " + ruangKerja.getDaftarTugas().size()
                    + " tugas, " + ruangKerja.hitungTugasSelesai() + " selesai.");
        }
        tombolUndo.repaint();
        tombolRedo.repaint();
    }

    private RuangKerja ruangAktif() {
        if (kodeAktif == null) {
            return null;
        }
        return cariKode(service.semuaRuangKerja(), kodeAktif);
    }

    private String kodeTerpilih() {
        return ruangAktif() == null ? null : kodeAktif;
    }

    private Tugas tugasTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        return modelTabel.getTugas(tabel.convertRowIndexToModel(baris));
    }
}