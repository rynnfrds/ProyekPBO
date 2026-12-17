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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableColumnModel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.util.Map;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.TableRowSorter;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * layar utama duelivra dengan pencarian cepat (Ctrl+F), semua banner peringatan
 * bisa dibuka, pintasan keyboard, dan pratinjau langsung untuk tugas yang dipilih.
 */
public final class MenuUtamaFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String KARTU_KOSONG = "kosong";
    private static final String KARTU_ISI = "isi";

    private static final int LEBAR_REL = 276;
    private static final int LEBAR_AWAL = 1240;
    private static final int TINGGI_AWAL = 800;
    private static final int LEBAR_MINIMUM = 1140;
    private static final int TINGGI_MINIMUM = 640;

    /** satu aksi layanan untuk tugas yang dipilih. */
    private interface AksiTugas {
        void jalankan(String kodeRuang, String idTugas) throws TodoException;
    }

    private final transient TugasService service;
    private final transient List<StrategiPrioritas> daftarStrategi =
            List.of(new UrutSkorPrioritas(), new UrutDeadline(), new UrutBobot());
    private final transient List<KartuRuangKerja> kartu = new ArrayList<>();
    private record Peringatan(String idTugas, String teks) {}
    private final transient List<Peringatan> daftarPeringatan = new ArrayList<>();

    private final JPanel wadahKartu = new JPanel();
    private final JPanel panelKanan = new JPanel(new CardLayout());
    private final PilihanBlok pilihanUrutan = new PilihanBlok();
    private final TabelTugasModel modelTabel = new TabelTugasModel();
    private final JTable tabel = new JTable(modelTabel);
    private final transient TableRowSorter<TabelTugasModel> pengurut = new TableRowSorter<>(modelTabel) {
        @Override
        public void toggleSortOrder(int kolom) {
            SortOrder arah = kolom == TabelTugasModel.KOLOM_SKOR ? SortOrder.DESCENDING : SortOrder.ASCENDING;
            for (SortKey kunci : getSortKeys()) {
                if (kunci.getColumn() == kolom) {
                    arah = kunci.getSortOrder() == SortOrder.ASCENDING ? SortOrder.DESCENDING : SortOrder.ASCENDING;
                }
            }
            setSortKeys(List.of(new RowSorter.SortKey(TabelTugasModel.KOLOM_SELESAI, SortOrder.ASCENDING),
                    new RowSorter.SortKey(kolom, arah)));
        }
    };
    private final JLabel labelJudul = new JLabel();
    private final JLabel labelMeta = new JLabel();
    private final JLabel labelPersen = new JLabel();
    private final JLabel labelRingkasanTugas = new JLabel();
    private final JLabel labelStatus = new JLabel();
    private final JLabel labelUmpanBalik = new JLabel();
    private final JButton tombolUrungkan = Gaya.tombol("Urungkan");
    private final Kotak panelUmpanBalik = new Kotak(new BorderLayout(10, 0),
            Gaya.HIJAU_LEMBUT, Gaya.RADIUS_KONTROL, Gaya.TEBAL, Gaya.HIJAU_GARIS);
    private final JPanel wadahUmpanBalik = new JPanel(new BorderLayout());
    private final JLabel labelSimpan = new JLabel();
    private final JLabel labelKosong = new JLabel();
    private final Bilah bilah = new Bilah(Gaya.GARIS_TINTA, 3);

    private final JPanel barPeringatan = new JPanel(new BorderLayout());
    private final JPanel wadahPeringatan = new JPanel();
    private final JScrollPane gulirPeringatan = Gulir.bungkus(wadahPeringatan);
    private final JButton tombolSemuaPeringatan = Gaya.tombol("Lihat semua");
    private final JPanel kontrolPeringatan = new JPanel(new BorderLayout());

    private final JTextField isiCari = Gaya.isian(130, "Cari tugas…");
    private final JButton tombolHapusCari = Gaya.tombolLangkah("×");
    private final JButton tombolUndo = Gaya.tombol("Undo");
    private final JButton tombolRedo = Gaya.tombol("Redo");
    private final JButton tombolUbah = Gaya.tombol("Ubah");
    private final JButton tombolDetail = Gaya.tombol("Detail");
    private final JButton tombolHapusTugas = Gaya.tombolBahaya("Hapus tugas");
    private final JButton tombolTugas = Gaya.tombolUtama("Tugas baru", Ikon.TAMBAH);
    private final JButton tombolHapusRuang = Gaya.tombolBahayaGelap("Hapus ruang", null);
    private final PanelPratinjau pratinjau;

    private final transient Penyimpan penyimpan;

    private String kodeAktif;
    private boolean peringatanTerbuka;

    /** tanpa penyimpanan permanen, misalnya untuk pengujian atau ambil gambar. */
    public MenuUtamaFrame(TugasService service, List<Pengguna> kontak) {
        this(service, kontak, null);
    }

    /** penyimpan berupa interface, jadi jendela ini tidak perlu tahu data disimpan di mana (dependency inversion). */
    public MenuUtamaFrame(TugasService service, List<Pengguna> kontak, Penyimpan penyimpan) {
        super("Duelivra - Tugas kuliah dan proyek");
        this.service = service;
        service.daftarkanKontak(kontak);
        this.penyimpan = penyimpan;
        this.pratinjau = new PanelPratinjau(
                () -> lakukanAksiTugas(service::mulaiKerjakan, "Tugas mulai dikerjakan", false),
                () -> lakukanAksiTugas(service::selesaikanTugas, "Tugas ditandai selesai", true),
                () -> lakukanAksiTugas(service::batalkanSelesai, "Tugas dibuka kembali", true));
        setDefaultCloseOperation(penyimpan == null
                ? WindowConstants.EXIT_ON_CLOSE : WindowConstants.DO_NOTHING_ON_CLOSE);
        BilahJudul.pasang(this, bangunTampilan());
        setMinimumSize(new Dimension(LEBAR_MINIMUM, TINGGI_MINIMUM));
        Rectangle area = Gaya.areaLayar();
        setSize(Math.min(LEBAR_AWAL, area.width), Math.min(TINGGI_AWAL, area.height));
        pasangAksi();
        pasangPintasan();
        if (penyimpan != null) {
            pasangPenyimpanan();
        }
        segarkanSemua();
        setLocation(area.x + (area.width - getWidth()) / 2, area.y + (area.height - getHeight()) / 2);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent kejadian) {
                tabel.requestFocusInWindow();
            }
        });
    }

    // bagian tampilan

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.KERTAS);
        akar.add(bangunRel(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.setBorder(Gaya.jarak(22, 28, 16, 28));
        kanan.add(bangunPanelKanan(), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(bangunUmpanBalik(), BorderLayout.NORTH);
        bawah.add(bangunBilahStatus(), BorderLayout.SOUTH);
        kanan.add(bawah, BorderLayout.SOUTH);
        akar.add(kanan, BorderLayout.CENTER);
        return akar;
    }

    private JPanel bangunRel() {
        JPanel rel = new JPanel(new BorderLayout(0, 12));
        rel.setBackground(Gaya.REL);
        rel.setPreferredSize(new Dimension(LEBAR_REL, 100));
        rel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Gaya.REL_GARIS),
                Gaya.jarak(20, 16, 16, 16)));

        JPanel stempel = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(8, 20);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Gaya.AKSEN);
                g.fillRect(0, (getHeight() - 8) / 2, 8, 8);
            }
        };
        stempel.setOpaque(false);

        JLabel nama = new JLabel("Duelivra");
        nama.setFont(Gaya.judulMerek());
        nama.setForeground(Gaya.REL_TEKS);

        JPanel barisMerek = Gaya.deret(9, stempel, nama);
        barisMerek.setAlignmentX(LEFT_ALIGNMENT);

        JLabel semboyan = new JLabel("Agenda tugas dan proyek");
        semboyan.setFont(Gaya.labelKecil());
        semboyan.setForeground(Gaya.REL_MUDA);
        semboyan.setBorder(Gaya.jarak(3, 0, 0, 0));
        semboyan.setAlignmentX(LEFT_ALIGNMENT);

        JPanel merek = new JPanel();
        merek.setLayout(new BoxLayout(merek, BoxLayout.Y_AXIS));
        merek.setOpaque(false);
        merek.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.REL_GARIS),
                Gaya.jarak(0, 0, 14, 0)));
        merek.add(barisMerek);
        merek.add(semboyan);

        JPanel kepalaDaftar = new JPanel(new BorderLayout());
        kepalaDaftar.setOpaque(false);
        kepalaDaftar.setBorder(Gaya.jarak(6, 0, 4, 0));
        JLabel judulDaftar = new JLabel("Ruang kerja");
        judulDaftar.setFont(Gaya.labelKecil());
        judulDaftar.setForeground(Gaya.REL_MUDA);
        kepalaDaftar.add(judulDaftar, BorderLayout.WEST);

        wadahKartu.setLayout(new BoxLayout(wadahKartu, BoxLayout.Y_AXIS));
        wadahKartu.setOpaque(false);

        JScrollPane gulungan = Gulir.bungkus(wadahKartu);
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(true);
        gulungan.getViewport().setBackground(Gaya.REL);
        gulungan.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel daftar = new JPanel(new BorderLayout(0, 4));
        daftar.setOpaque(false);
        daftar.add(kepalaDaftar, BorderLayout.NORTH);
        daftar.add(gulungan, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new BorderLayout(8, 0));
        aksi.setOpaque(false);
        aksi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.REL_GARIS),
                Gaya.jarak(12, 0, 0, 0)));
        JButton tambah = Gaya.tombolGelap("Ruang kerja", Ikon.TAMBAH);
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
        JPanel kepala = new JPanel(new BorderLayout(0, 12));
        kepala.setOpaque(false);

        JPanel atas = new JPanel(new BorderLayout(24, 0));
        atas.setOpaque(false);

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        labelJudul.setFont(Gaya.judulBesar());
        labelJudul.setForeground(Gaya.TINTA);
        labelJudul.setAlignmentX(LEFT_ALIGNMENT);

        labelMeta.setFont(Gaya.teks());
        labelMeta.setForeground(Gaya.TINTA_SEKUNDER);
        labelMeta.setBorder(Gaya.jarak(3, 0, 0, 0));
        labelMeta.setAlignmentX(LEFT_ALIGNMENT);

        kiri.add(labelJudul);
        kiri.add(labelMeta);

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setOpaque(false);

        labelRingkasanTugas.setFont(Gaya.mono());
        labelRingkasanTugas.setForeground(Gaya.TINTA);
        labelRingkasanTugas.setAlignmentX(RIGHT_ALIGNMENT);

        labelPersen.setFont(Gaya.monoKecil());
        labelPersen.setForeground(Gaya.TINTA_SEKUNDER);
        labelPersen.setBorder(Gaya.jarak(2, 0, 0, 0));
        labelPersen.setAlignmentX(RIGHT_ALIGNMENT);

        kanan.add(labelRingkasanTugas);
        kanan.add(labelPersen);

        atas.add(kiri, BorderLayout.CENTER);
        atas.add(kanan, BorderLayout.EAST);

        kepala.add(atas, BorderLayout.CENTER);
        kepala.add(bilah, BorderLayout.SOUTH);
        return kepala;
    }

    private JPanel bangunBadan() {
        JPanel badan = new JPanel(new BorderLayout(0, 12));
        badan.setOpaque(false);
        badan.setBorder(Gaya.jarak(14, 0, 0, 0));

        bangunPeringatan();
        badan.add(barPeringatan, BorderLayout.NORTH);
        badan.add(bangunTabel(), BorderLayout.CENTER);
        return badan;
    }

    private void bangunPeringatan() {
        barPeringatan.setOpaque(false);
        Kotak kotak = new Kotak(new BorderLayout(10, 0), Gaya.MERAH_LEMBUT, Gaya.RADIUS_KONTROL, 1, Gaya.MERAH_GARIS);
        kotak.setBorder(Gaya.jarak(4, 14, 4, 14));

        JPanel tanda = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(8, 22);
            }

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Gaya.MERAH);
                int tinggiBaris = wadahPeringatan.getComponentCount() == 0
                        ? getHeight() : wadahPeringatan.getComponent(0).getPreferredSize().height;
                g.fillRect(1, (tinggiBaris - 6) / 2, 6, 6);
            }
        };
        tanda.setOpaque(false);

        wadahPeringatan.setLayout(new BoxLayout(wadahPeringatan, BoxLayout.Y_AXIS));
        wadahPeringatan.setOpaque(false);

        tombolSemuaPeringatan.addActionListener(e -> {
            peringatanTerbuka = !peringatanTerbuka;
            renderPeringatan();
            tombolSemuaPeringatan.requestFocusInWindow();
        });

        gulirPeringatan.setViewportBorder(null);
        gulirPeringatan.setOpaque(false);
        gulirPeringatan.getViewport().setOpaque(false);
        gulirPeringatan.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kotak.add(gulirPeringatan, BorderLayout.CENTER);

        kotak.add(tanda, BorderLayout.WEST);
        kontrolPeringatan.setOpaque(false);
        kontrolPeringatan.add(tombolSemuaPeringatan, BorderLayout.NORTH);
        kotak.add(kontrolPeringatan, BorderLayout.EAST);
        barPeringatan.add(kotak, BorderLayout.CENTER);
    }

    private JPanel bangunTabel() {
        JPanel wadah = new JPanel(new BorderLayout(0, 12));
        wadah.setOpaque(false);

        JPanel alat = new JPanel(new BorderLayout(10, 0));
        alat.setOpaque(false);

        JLabel labelUrut = new JLabel("Urutkan");
        labelUrut.setFont(Gaya.labelKecil());
        labelUrut.setLabelFor(pilihanUrutan);
        pilihanUrutan.setToolTipText("Skor menggabungkan bobot, sisa hari, dan jenis tugas");
        labelUrut.setForeground(Gaya.TINTA_SEKUNDER);
        pilihanUrutan.tambah("Skor", null);
        pilihanUrutan.tambah("Deadline", null);
        pilihanUrutan.tambah("Bobot", null);
        pilihanUrutan.saatUbah(indeks -> {
            pengurut.setSortKeys(List.of());
            segarkanTabel(true);
            perbaruiTombol();
        });

        JPanel kiri = Gaya.deret(10, labelUrut, pilihanUrutan);

        isiCari.getAccessibleContext().setAccessibleName("Cari tugas");
        tombolHapusCari.getAccessibleContext().setAccessibleName("Kosongkan pencarian");
        isiCari.setToolTipText("Cari judul, ID, jenis, atau status tugas (Ctrl+F)");
        tombolHapusCari.setToolTipText("Kosongkan pencarian");
        tombolHapusCari.setVisible(false);

        JPanel panelCari = new JPanel(new BorderLayout(4, 0));
        panelCari.setOpaque(false);
        panelCari.setBorder(Gaya.jarak(0, 4, 0, 4));
        panelCari.add(isiCari, BorderLayout.CENTER);
        panelCari.add(tombolHapusCari, BorderLayout.EAST);

        JPanel kanan = Gaya.deret(8, tombolUndo, tombolRedo, Gaya.sekatVertikal(), tombolTugas);
        JPanel aksiBaris = Gaya.deret(8, tombolDetail, tombolUbah, tombolHapusTugas);

        alat.add(kiri, BorderLayout.WEST);
        alat.add(panelCari, BorderLayout.CENTER);
        alat.add(kanan, BorderLayout.EAST);

        TabelGaya.pasang(tabel);
        TabelGaya.rataTengahKepala(tabel, 3);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        RendererTugas renderer = new RendererTugas(modelTabel);
        tabel.setRowSorter(pengurut);
        tabel.removeColumn(tabel.getColumnModel().getColumn(TabelTugasModel.KOLOM_SELESAI));
        pengurut.addRowSorterListener(e -> {
            if (!pengurut.getSortKeys().isEmpty()) {
                pilihanUrutan.kosongkanPilihan();
            }
            tabel.getTableHeader().repaint();
        });
        TabelGaya.rataTengahKepala(tabel, TabelTugasModel.KOLOM_SKOR);
        TableColumnModel kolom = tabel.getColumnModel();
        int[] lebar = {235, 140, 185, 56, 140, 88, 64};
        int[] minimum = {140, 115, 165, 52, 128, 84, 56};
        for (int i = 0; i < lebar.length && i < kolom.getColumnCount(); i++) {
            kolom.getColumn(i).setCellRenderer(renderer);
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setMinWidth(minimum[i]);
        }

        JScrollPane gulungan = Gulir.bungkus(tabel);
        tabel.setFillsViewportHeight(false);
        tabel.getTableHeader().setToolTipText("Klik judul kolom untuk mengurutkan. Skor dihitung dari bobot, sisa hari, dan jenis tugas");
        gulungan.setOpaque(false);
        gulungan.getViewport().setOpaque(false);
        gulungan.getViewport().setBackground(Gaya.KERTAS);
        gulungan.setColumnHeaderView(tabel.getTableHeader());
        gulungan.getColumnHeader().setOpaque(false);

        JPanel dockBawah = new JPanel(new BorderLayout(0, 8));
        dockBawah.setOpaque(false);
        dockBawah.add(aksiBaris, BorderLayout.NORTH);
        dockBawah.add(pratinjau, BorderLayout.CENTER);

        wadah.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                pratinjau.setRingkas(getHeight() < 730);
            }
        });
        wadah.add(alat, BorderLayout.NORTH);
        wadah.add(gulungan, BorderLayout.CENTER);
        wadah.add(dockBawah, BorderLayout.SOUTH);
        return wadah;
    }

    private JPanel bangunUmpanBalik() {
        panelUmpanBalik.setBorder(Gaya.jarak(6, 12, 6, 10));
        labelUmpanBalik.setFont(Gaya.teks());
        panelUmpanBalik.add(labelUmpanBalik, BorderLayout.CENTER);
        panelUmpanBalik.add(tombolUrungkan, BorderLayout.EAST);
        tombolUrungkan.addActionListener(e -> lakukan("undo"));
        wadahUmpanBalik.setOpaque(false);
        wadahUmpanBalik.setBorder(Gaya.jarak(10, 0, 0, 0));
        wadahUmpanBalik.add(panelUmpanBalik, BorderLayout.CENTER);
        wadahUmpanBalik.setVisible(false);
        return wadahUmpanBalik;
    }

    private JPanel bangunBilahStatus() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(Gaya.jarak(10, 0, 0, 0));
        labelStatus.setFont(Gaya.labelKecil());
        labelStatus.setForeground(Gaya.TINTA_MUDA);
        bawah.add(labelStatus, BorderLayout.WEST);

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.X_AXIS));
        kanan.setOpaque(false);
        tambahPintasanBawah(kanan, "Ctrl+F", "Cari", false);
        tambahPintasanBawah(kanan, "Ctrl+N", "Baru", true);
        tambahPintasanBawah(kanan, "Ctrl+Z", "Undo", true);
        if (penyimpan != null) {
            labelSimpan.setFont(Gaya.labelKecil());
            labelSimpan.setForeground(Gaya.TINTA_SEKUNDER);
            labelSimpan.setText("Simpan saat menutup");
            kanan.add(Box.createHorizontalStrut(12));
            kanan.add(Gaya.sekatVertikal());
            kanan.add(Box.createHorizontalStrut(12));
            kanan.add(labelSimpan);
            tambahPintasanBawah(kanan, "Ctrl+S", "Simpan", true);
        }
        bawah.add(kanan, BorderLayout.EAST);
        return bawah;
    }

    private void tambahPintasanBawah(JPanel wadah, String tombol, String keterangan, boolean beriJarak) {
        if (beriJarak) {
            wadah.add(Box.createHorizontalStrut(12));
        }
        JLabel teks = new JLabel(keterangan);
        teks.setFont(Gaya.labelKecil());
        teks.setForeground(Gaya.TINTA_MUDA);
        wadah.add(Gaya.kunci(tombol));
        wadah.add(Box.createHorizontalStrut(5));
        wadah.add(teks);
    }

    // bagian aksi

    private void pasangAksi() {
        tombolUndo.addActionListener(e -> lakukan("undo"));
        tombolRedo.addActionListener(e -> lakukan("redo"));
        tombolDetail.addActionListener(e -> bukaDetail());
        tombolUbah.addActionListener(e -> bukaFormUbah());
        tombolHapusTugas.addActionListener(e -> hapusTugas());
        tombolTugas.addActionListener(e -> bukaFormTugas());
        tombolHapusRuang.addActionListener(e -> hapusRuangKerja());

        tombolHapusCari.addActionListener(e -> {
            isiCari.setText("");
            tabel.requestFocusInWindow();
        });
        isiCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiCari();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiCari();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiCari();
            }
        });
        isiCari.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "bersihkanCari");
        isiCari.getActionMap().put("bersihkanCari", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isiCari.getText().isEmpty()) {
                    isiCari.setText("");
                }
                tabel.requestFocusInWindow();
            }
        });

        // tombol detail, hapus, dan panel pratinjau mengikuti baris yang dipilih di tabel.
        tabel.getSelectionModel().addListSelectionListener(kejadian -> {
            if (!kejadian.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });
        JPopupMenu menuBaris = new JPopupMenu();
        menuBaris.setBackground(Gaya.PANEL);
        menuBaris.setBorder(BorderFactory.createLineBorder(Gaya.GARIS_KUAT, 1));
        JMenuItem ubahBaris = new JMenuItem("Ubah tugas");
        ubahBaris.setFont(Gaya.teks());
        ubahBaris.setForeground(Gaya.TINTA);
        ubahBaris.setBackground(Gaya.PANEL);
        ubahBaris.setBorder(Gaya.jarak(6, 12, 6, 16));
        ubahBaris.addActionListener(e -> bukaFormUbah());
        menuBaris.add(ubahBaris);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                tampilkanMenuBaris(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                tampilkanMenuBaris(e);
            }

            private void tampilkanMenuBaris(MouseEvent e) {
                int baris = tabel.rowAtPoint(e.getPoint());
                if (e.isPopupTrigger() && baris >= 0) {
                    pilihBaris(baris);
                    menuBaris.show(tabel, e.getX(), e.getY());
                }
            }

            @Override
            public void mouseClicked(MouseEvent kejadian) {
                if (kejadian.getClickCount() == 2 && javax.swing.SwingUtilities.isLeftMouseButton(kejadian)
                        && tabel.rowAtPoint(kejadian.getPoint()) >= 0) {
                    bukaDetail();
                }
            }
        });

        tabel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "bukaDetail");
        tabel.getActionMap().put("bukaDetail", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent kejadian) {
                bukaDetail();
            }
        });
        tabel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "ubahTugas");
        tabel.getActionMap().put("ubahTugas", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                bukaFormUbah();
            }
        });
        tabel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusTugas");
        tabel.getActionMap().put("hapusTugas", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent kejadian) {
                hapusTugas();
            }
        });
    }

    private void perbaruiCari() {
        tombolHapusCari.setVisible(!isiCari.getText().isEmpty());
        segarkanTabel(false);
        perbaruiTombol();
    }

    private void pasangPintasan() {
        JComponent akar = getRootPane();
        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "fokusCari");
        akar.getActionMap().put("fokusCari", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                isiCari.requestFocusInWindow();
                isiCari.selectAll();
            }
        });

        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "tugasBaru");
        akar.getActionMap().put("tugasBaru", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (ruangAktif() != null) {
                    bukaFormTugas();
                }
            }
        });

        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undoCepat");
        akar.getActionMap().put("undoCepat", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (service.bisaUndo()) {
                    lakukan("undo");
                }
            }
        });

        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "redoCepat");
        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Z,
                        InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "redoCepat");
        akar.getActionMap().put("redoCepat", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (service.bisaRedo()) {
                    lakukan("redo");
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
            katakan("Ruang kerja " + kodeAktif + " dibuat");
        }
    }

    private void bukaFormTugas() {
        RuangKerja ruang = ruangAktif();
        if (ruang == null) {
            return;
        }
        String kode = ruang.getKode();
        FormTugas form = new FormTugas(this, service, kode, service.semuaKontak());
        form.setVisible(true);
        if (form.isBerhasil()) {
            segarkanSemua();
            katakan("Tugas baru ditambahkan ke " + kode, true);
        } else if (form.isKontakBerubah()) {
            segarkanSemua();
            katakan("Daftar anggota diperbarui");
        }
    }

    private void bukaFormUbah() {
        Tugas tugas = tugasTerpilih();
        if (tugas == null) {
            return;
        }
        String idTerpilih = tugas.getId();
        FormTugas form = new FormTugas(this, service, kodeTerpilih(), service.semuaKontak(), tugas);
        form.setVisible(true);
        if (form.isBerhasil()) {
            isiCari.setText("");
            segarkanSemua();
            pilihTugasDenganId(idTerpilih);
            katakan("Perubahan tugas disimpan di sesi ini", true);
        } else if (form.isKontakBerubah()) {
            segarkanSemua();
            pilihTugasDenganId(idTerpilih);
            katakan("Daftar anggota diperbarui");
        }
    }

    private void bukaDetail() {
        Tugas tugas = tugasTerpilih();
        if (tugas == null) {
            return;
        }
        String idTerpilih = tugas.getId();
        FormDetailTugas detail = new FormDetailTugas(this, service, kodeTerpilih(), idTerpilih, service.semuaKontak());
        detail.setVisible(true);
        segarkanSemua();
        pilihTugasDenganId(idTerpilih);
        if (detail.isBerubah()) {
            katakan("Detail tugas diperbarui", detail.bisaUrungkanPerubahan());
        }
    }

    private void lakukanAksiTugas(AksiTugas aksi, String pesan, boolean bisaUrungkan) {
        Tugas tugas = tugasTerpilih();
        String kode = kodeTerpilih();
        if (tugas == null || kode == null) {
            return;
        }
        String idTerpilih = tugas.getId();
        try {
            aksi.jalankan(kode, idTerpilih);
            segarkanSemua();
            pilihTugasDenganId(idTerpilih);
            katakan(pesan, bisaUrungkan);
        } catch (TodoException | InputTidakValidException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void hapusTugas() {
        Tugas tugas = tugasTerpilih();
        String kode = kodeTerpilih();
        if (tugas == null || kode == null) {
            return;
        }
        try {
            service.hapusTugas(kode, tugas.getId());
            segarkanSemua();
            katakan("Tugas dihapus", true);
        } catch (TodoException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void hapusRuangKerja() {
        String kode = kodeTerpilih();
        if (kode == null || !Gaya.konfirmasi(this, "Hapus ruang kerja",
                "Hapus ruang kerja " + kode + " beserta seluruh tugasnya?", "Hapus ruang")) {
            return;
        }
        try {
            service.hapusRuangKerja(kode);
            kodeAktif = null;
            segarkanSemua();
            katakan("Ruang kerja " + kode + " dihapus", true);
        } catch (TodoException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void pasangPenyimpanan() {
        // WHEN_IN_FOCUSED_WINDOW: Ctrl+S tetap berfungsi meski fokus ada di tabel atau tombol.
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
            labelSimpan.setText("Data tersimpan");
            tampilkanUmpanBalik("Data tersimpan", false, false);
        } catch (GagalMenyimpanException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void tutupDenganSimpan() {
        try {
            penyimpan.simpanSemua();
        } catch (GagalMenyimpanException kesalahan) {
            if (!Gaya.konfirmasi(this, "Gagal menyimpan",
                    kesalahan.getMessage() + "\n\nTutup aplikasi tanpa menyimpan?", "Tutup tanpa simpan")) {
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
            if (pesan != null) {
                boolean undo = "undo".equals(perintah);
                katakan((undo ? "Dibatalkan: " : "Diulangi: ") + pesan, !undo);
            }
        } catch (TodoException | InputTidakValidException kesalahan) {
            tegur(kesalahan.getMessage());
        }
    }

    private void tegur(String pesan) {
        tampilkanUmpanBalik(pesan, true, false);
    }

    private void katakan(String pesan) {
        katakan(pesan, false);
    }

    private void katakan(String pesan, boolean bisaUrungkan) {
        labelSimpan.setText("Perubahan belum disimpan");
        tampilkanUmpanBalik(pesan, false, bisaUrungkan);
    }

    private void tampilkanUmpanBalik(String pesan, boolean galat, boolean bisaUrungkan) {
        labelUmpanBalik.setText(pesan);
        labelUmpanBalik.setToolTipText(pesan);
        labelUmpanBalik.setForeground(galat ? Gaya.MERAH_TEKS : Gaya.HIJAU);
        panelUmpanBalik.setBingkai(galat ? Gaya.MERAH_LEMBUT : Gaya.HIJAU_LEMBUT, Gaya.TEBAL,
                galat ? Gaya.MERAH_GARIS : Gaya.HIJAU_GARIS);
        tombolUrungkan.setVisible(bisaUrungkan && service.bisaUndo());
        wadahUmpanBalik.setVisible(true);
    }

    // bagian segarkan

    /** memilih strategi urutan ke-n; dipakai untuk demo dan ambil gambar. */
    public void urutkanDengan(int indeks) {
        pengurut.setSortKeys(List.of());
        pilihanUrutan.pilih(indeks);
        segarkanTabel(true);
        perbaruiTombol();
    }

    /** memilih satu baris tugas; dipakai untuk demo dan ambil gambar. */
    public void pilihBaris(int baris) {
        if (baris >= 0 && baris < tabel.getRowCount()) {
            tabel.setRowSelectionInterval(baris, baris);
            perbaruiTombol();
            tabel.repaint();
        }
    }

    /** memuat ulang seluruh tampilan dari service. */
    public void segarkan() {
        segarkanSemua();
    }

    /** indeks baris tugas yang dipilih, -1 jika tidak ada. dipakai untuk ambil gambar. */
    public int barisTerpilih() {
        return tabel.getSelectedRow();
    }

    private void pilihTugasDenganId(String idTugas) {
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            Tugas item = modelTabel.getTugas(i);
            if (item != null && item.getId().equals(idTugas)) {
                int barisTampil = tabel.convertRowIndexToView(i);
                if (barisTampil >= 0) {
                    pilihBaris(barisTampil);
                }
                return;
            }
        }
    }

    private void segarkanSemua() {
        segarkanKartu();
        segarkanKepala();
        segarkanTabel(false);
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
            satu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            satu.setAlignmentX(LEFT_ALIGNMENT);
            kartu.add(satu);
            wadahKartu.add(satu);
            wadahKartu.add(Box.createRigidArea(new Dimension(0, 6)));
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
        if (ruangKerja.getKode().equals(kodeAktif)) {
            return;
        }
        kodeAktif = ruangKerja.getKode();
        peringatanTerbuka = false;
        isiCari.setText("");
        for (KartuRuangKerja satu : kartu) {
            satu.setTerpilih(satu.getRuangKerja().getKode().equals(kodeAktif));
        }
        segarkanKepala();
        segarkanTabel(false);
        segarkanPeringatan();
        perbaruiTombol();
    }

    private void segarkanKepala() {
        CardLayout kartuLayout = (CardLayout) panelKanan.getLayout();
        RuangKerja ruangKerja = ruangAktif();
        if (ruangKerja == null) {
            labelKosong.setText("Tambahkan ruang kerja untuk mulai mencatat tugas");
            kartuLayout.show(panelKanan, KARTU_KOSONG);
            return;
        }
        kartuLayout.show(panelKanan, KARTU_ISI);
        labelJudul.setText(ruangKerja.getNama());
        labelMeta.setText(ringkasInfo(ruangKerja));
        labelPersen.setText(Gaya.formatPersen(ruangKerja.hitungProgres()) + " selesai");
        bilah.pasangNilai(ruangKerja.hitungProgres() / 100.0);
        int jumlahTugas = ruangKerja.getDaftarTugas().size();
        if (jumlahTugas == 0) {
            labelRingkasanTugas.setText("Belum Ada Tugas");
            labelPersen.setVisible(false);
        } else {
            labelRingkasanTugas.setText(ruangKerja.hitungTugasSelesai() + "/" + jumlahTugas + " tugas selesai");
            labelPersen.setVisible(true);
        }
    }

    /** menghapus nama ruang kerja yang berulang di baris info agar judul lebih ringkas. */
    private String ringkasInfo(RuangKerja ruangKerja) {
        String info = ruangKerja.tampilkanInfo().replace(" | ", " · ");
        String awalMatkul = "Mata kuliah " + ruangKerja.getNama() + " · ";
        String awalProyek = "Proyek " + ruangKerja.getNama() + " · ";
        if (info.startsWith(awalMatkul)) {
            info = "Mata kuliah · " + info.substring(awalMatkul.length());
        } else if (info.startsWith(awalProyek)) {
            info = "Proyek · " + info.substring(awalProyek.length());
        }
        return ruangKerja.getKode() + " · " + info;
    }

    private void segarkanTabel(boolean pertahankanPilihan) {
        RuangKerja ruangKerja = ruangAktif();
        if (ruangKerja == null) {
            modelTabel.pasangData(List.of());
            return;
        }
        Tugas sebelum = pertahankanPilihan ? tugasTerpilih() : null;
        StrategiPrioritas strategi = daftarStrategi.get(Math.max(0, pilihanUrutan.getTerpilih()));
        try {
            List<Tugas> sumber = service.daftarTugas(ruangKerja.getKode(), strategi);
            List<Tugas> hasil = new ArrayList<>(saringTugas(sumber, isiCari.getText()));
            hasil.sort(java.util.Comparator.comparing(Tugas::isSelesai));
            modelTabel.pasangData(hasil);
            if (sebelum != null) {
                pilihTugasDenganId(sebelum.getId());
            }
        } catch (TodoException kesalahan) {
            modelTabel.pasangData(List.of());
            tegur(kesalahan.getMessage());
        }
    }

    private List<Tugas> saringTugas(List<Tugas> sumber, String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            return sumber;
        }
        String cari = kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas item : sumber) {
            if (item.getJudul().toLowerCase(Locale.ROOT).contains(cari)
                    || item.getId().toLowerCase(Locale.ROOT).contains(cari)
                    || item.getJenis().toLowerCase(Locale.ROOT).contains(cari)
                    || item.getStatus().getLabel().toLowerCase(Locale.ROOT).contains(cari)) {
                hasil.add(item);
            }
        }
        return hasil;
    }

    private void segarkanPeringatan() {
        daftarPeringatan.clear();
        RuangKerja ruang = ruangAktif();
        if (ruang != null) {
            List<Tugas> tugasRuang = ruang.getDaftarTugas();
            Map<LocalDate, Integer> hitungan = service.getAnalisis().hitungPerTanggal(tugasRuang);
            for (Tugas tugas : daftarStrategi.get(0).urutkan(tugasRuang)) {
                if (tugas.isSelesai()) {
                    continue;
                }
                LocalDate deadline = tugas.getDeadline();
                int jumlah = hitungan.getOrDefault(deadline, 0);
                String alasan = tugas.isTerlambat() ? "Terlambat"
                        : tugas.getSisaHari() == 0 ? "Hari ini" : "Besok";
                if (jumlah > service.getAnalisis().getBatasPerHari()) {
                    String beban = jumlah + " deadline di ruang ini";
                    alasan = tugas.perluDiingatkan() ? alasan + " · " + beban : beban;
                } else if (!tugas.perluDiingatkan()) {
                    continue;
                }
                daftarPeringatan.add(new Peringatan(tugas.getId(), alasan + " · "
                        + Gaya.formatTanggalLengkap(deadline) + " · " + tugas.getJudul()));
            }
        }
        renderPeringatan();
    }

    private void renderPeringatan() {
        wadahPeringatan.removeAll();
        boolean bisaDibuka = daftarPeringatan.size() > 1;
        if (!bisaDibuka) {
            peringatanTerbuka = false;
        }
        if (daftarPeringatan.isEmpty()) {
            barPeringatan.setVisible(false);
            return;
        }
        int batas = peringatanTerbuka ? daftarPeringatan.size() : 1;
        int tinggiKontrol = tombolSemuaPeringatan.getPreferredSize().height;
        for (Peringatan peringatan : daftarPeringatan.subList(0, batas)) {
            JButton baris = new JButton(peringatan.teks());
            baris.setFont(Gaya.teksTebal());
            baris.setHorizontalAlignment(SwingConstants.LEFT);
            baris.setForeground(Gaya.MERAH_TEKS);
            baris.setBorderPainted(false);
            baris.setFocusPainted(false);
            baris.setContentAreaFilled(false);
            baris.setOpaque(false);
            int tinggiTeks = baris.getFontMetrics(baris.getFont()).getHeight();
            int ruangVertikal = Math.max(0, tinggiKontrol - tinggiTeks);
            baris.setBorder(Gaya.jarak(ruangVertikal / 2, 0, ruangVertikal - ruangVertikal / 2, 4));
            baris.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            baris.setToolTipText(peringatan.teks());
            baris.setAlignmentX(LEFT_ALIGNMENT);
            baris.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    baris.setForeground(Gaya.MERAH);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    baris.setForeground(Gaya.MERAH_TEKS);
                }
            });
            baris.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    baris.setForeground(Gaya.AKSEN_TEKAN);
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    baris.setForeground(Gaya.MERAH_TEKS);
                }
            });
            baris.addActionListener(e -> {
                isiCari.setText("");
                pilihTugasDenganId(peringatan.idTugas());
                int pilihan = tabel.getSelectedRow();
                if (pilihan >= 0) {
                    tabel.scrollRectToVisible(tabel.getCellRect(pilihan, 0, true));
                    tabel.requestFocusInWindow();
                }
            });
            wadahPeringatan.add(baris);
        }
        int tinggiBaris = Math.max(22, wadahPeringatan.getComponent(0).getPreferredSize().height);
        gulirPeringatan.setPreferredSize(new Dimension(0, Math.min(3, batas) * tinggiBaris));
        gulirPeringatan.setVerticalScrollBarPolicy(peringatanTerbuka
                ? JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED : JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        if (!peringatanTerbuka) {
            gulirPeringatan.getVerticalScrollBar().setValue(0);
        }
        kontrolPeringatan.setVisible(bisaDibuka);
        tombolSemuaPeringatan.setText(peringatanTerbuka ? "Ringkas" : "Lihat semua (" + daftarPeringatan.size() + ")");
        barPeringatan.setVisible(true);
        barPeringatan.revalidate();
        barPeringatan.repaint();
    }

    private void perbaruiTombol() {
        RuangKerja ruangKerja = ruangAktif();
        Tugas terpilih = tugasTerpilih();
        boolean adaRuang = ruangKerja != null;
        boolean adaTugas = terpilih != null;
        tombolTugas.setEnabled(adaRuang);
        tombolTugas.setText("Tugas baru");
        String infoTugas = adaRuang
                ? "Tambah tugas ke " + ruangKerja.getNama()
                : "Pilih ruang kerja untuk menambah tugas";
        tombolTugas.setToolTipText(infoTugas + " · Ctrl+N");
        tombolTugas.getAccessibleContext().setAccessibleDescription(infoTugas);
        tombolDetail.setEnabled(adaTugas);
        tombolUbah.setEnabled(adaTugas);
        tombolHapusTugas.setEnabled(adaTugas);
        tombolHapusRuang.setEnabled(adaRuang);
        tombolUndo.setEnabled(service.bisaUndo());
        tombolRedo.setEnabled(service.bisaRedo());
        pratinjau.tampilkan(terpilih, ruangKerja, isiCari.getText(), modelTabel.getRowCount());
        labelStatus.setText(!adaRuang ? "Belum ada ruang kerja"
                : !isiCari.getText().isBlank() ? modelTabel.getRowCount() + " hasil pencarian"
                : ruangKerja.getDaftarTugas().size() + " tugas");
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
