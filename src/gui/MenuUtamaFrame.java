package gui;

import exception.TodoException;
import model.Konstanta;
import model.Pengguna;
import model.RuangKerja;
import model.StatusTugas;
import model.Tugas;
import service.TugasService;
import strategi.StrategiPrioritas;
import strategi.UrutBobot;
import strategi.UrutDeadline;
import strategi.UrutSkorPrioritas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Layar utama: daftar ruang kerja di kiri, daftar tugas di kanan, plus bar
 * peringatan dan tombol undo/redo. Semua aksi diteruskan ke TugasService.
 */
public final class MenuUtamaFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient TugasService service;
    private final transient List<Pengguna> kontak;

    private final DefaultListModel<RuangKerja> modelRuangKerja = new DefaultListModel<>();
    private final JList<RuangKerja> daftarRuangKerja = new JList<>(modelRuangKerja);
    private final TabelTugasModel modelTugas = new TabelTugasModel();
    private final JTable tabelTugas = new JTable(modelTugas);
    private final JComboBox<StrategiPrioritas> pilihanStrategi;
    private final JLabel labelRingkas = new JLabel();
    private final JLabel labelPeringatan = new JLabel();
    private final JLabel labelStatus = new JLabel("Siap.");
    private final JLabel labelProgresRuangKerja = new JLabel("Pilih ruang kerja untuk melihat tugasnya.");

    private final JButton tombolTambahTugas = Gaya.tombol("Tambah Tugas");
    private final JButton tombolHapusTugas = Gaya.tombol("Hapus Tugas");
    private final JButton tombolDetail = Gaya.tombol("Detail");
    private final JButton tombolUndo = Gaya.tombol("Undo");
    private final JButton tombolRedo = Gaya.tombol("Redo");
    private final JButton tombolHapusRuangKerja = Gaya.tombol("Hapus");

    public MenuUtamaFrame(TugasService service, List<Pengguna> kontak) {
        super("Duelivra - To-Do List Kuliah dan Proyek");
        this.service = service;
        this.kontak = new ArrayList<>(kontak);
        this.pilihanStrategi = new JComboBox<>(new StrategiPrioritas[]{
                new UrutSkorPrioritas(), new UrutDeadline(), new UrutBobot()});

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setContentPane(bangunTampilan());
        pasangAksi();
        pack();
        setSize(1120, 700);
        setLocationRelativeTo(null);
        segarkan();
        validate();
        repaint();
    }

    private JPanel bangunTampilan() {
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Gaya.KERTAS);
        akar.add(bangunKepala(), BorderLayout.NORTH);
        akar.add(bangunIsi(), BorderLayout.CENTER);
        akar.add(bangunBilahStatus(), BorderLayout.SOUTH);
        return akar;
    }

    private JPanel bangunKepala() {
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setBackground(Gaya.PUTIH);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Gaya.GARIS),
                Gaya.jarak(16, 22, 14, 22)));

        JLabel judul = new JLabel("Duelivra");
        judul.setFont(Gaya.judulBesar());
        judul.setForeground(Gaya.TINTA);

        JLabel tagline = new JLabel("Due + Deliver. Semua tugas kuliah dan proyek, satu tempat.");
        tagline.setFont(Gaya.subJudul());
        tagline.setForeground(Gaya.TINTA_MUDA);

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);
        teks.add(judul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(tagline);

        labelRingkas.setFont(Gaya.teksTebal());
        labelRingkas.setForeground(Gaya.TINTA_MUDA);
        labelRingkas.setHorizontalAlignment(SwingConstants.RIGHT);

        kepala.add(teks, BorderLayout.WEST);
        kepala.add(labelRingkas, BorderLayout.EAST);

        JPanel gabung = new JPanel(new BorderLayout());
        gabung.setBackground(Gaya.PUTIH);
        gabung.add(kepala, BorderLayout.NORTH);
        gabung.add(bangunBarPeringatan(), BorderLayout.SOUTH);
        return gabung;
    }

    private JPanel bangunBarPeringatan() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Gaya.MERAH_MUDA);
        bar.setBorder(Gaya.jarak(8, 22, 8, 22));

        labelPeringatan.setFont(Gaya.teks());
        labelPeringatan.setForeground(Gaya.MERAH);
        bar.add(labelPeringatan, BorderLayout.WEST);
        return bar;
    }

    private JPanel bangunIsi() {
        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setBackground(Gaya.KERTAS);
        isi.setBorder(Gaya.jarak(14, 18, 14, 18));
        isi.add(bangunPanelRuangKerja(), BorderLayout.WEST);
        isi.add(bangunPanelTugas(), BorderLayout.CENTER);
        return isi;
    }

    private JPanel bangunPanelRuangKerja() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Gaya.PUTIH);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Gaya.GARIS, 1),
                Gaya.jarak(14, 14, 14, 14)));
        panel.setPreferredSize(new Dimension(300, 400));

        JLabel judul = Gaya.labelKecil("Ruang kerja");
        panel.add(judul, BorderLayout.NORTH);

        daftarRuangKerja.setFont(Gaya.teks());
        daftarRuangKerja.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        daftarRuangKerja.setCellRenderer(new RendererRuangKerja());
        daftarRuangKerja.setFixedCellHeight(52);

        JScrollPane gulungan = Gaya.gulungan(daftarRuangKerja);
        gulungan.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(gulungan, BorderLayout.CENTER);

        JButton tambah = Gaya.tombol("Tambah");
        tombolHapusRuangKerja.setEnabled(false);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tombol.setOpaque(false);
        tombol.add(tambah);
        tombol.add(tombolHapusRuangKerja);
        panel.add(tombol, BorderLayout.SOUTH);

        tambah.addActionListener(e -> bukaFormRuangKerja());
        tombolHapusRuangKerja.addActionListener(e -> hapusRuangKerjaTerpilih());
        return panel;
    }

    private JPanel bangunPanelTugas() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Gaya.PUTIH);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Gaya.GARIS, 1),
                Gaya.jarak(14, 16, 14, 16)));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel judul = Gaya.labelKecil("Daftar tugas");
        labelProgresRuangKerja.setFont(Gaya.subJudul());
        labelProgresRuangKerja.setForeground(Gaya.TINTA_MUDA);

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);
        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(labelProgresRuangKerja);

        pilihanStrategi.setFont(Gaya.teks());
        pilihanStrategi.setRenderer(new RendererStrategi());
        pilihanStrategi.setPreferredSize(new Dimension(180, 30));

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(Gaya.label("Urutkan:"));
        kanan.add(pilihanStrategi);

        atas.add(kiri, BorderLayout.CENTER);
        atas.add(kanan, BorderLayout.EAST);
        panel.add(atas, BorderLayout.NORTH);

        int[] lebarKolom = {230, 130, 95, 55, 120, 90};
        tabelTugas.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        for (int i = 0; i < lebarKolom.length; i++) {
            tabelTugas.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
        tabelTugas.setFont(Gaya.teks());
        tabelTugas.setRowHeight(28);
        tabelTugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelTugas.setGridColor(Gaya.GARIS);
        tabelTugas.setShowVerticalLines(false);
        tabelTugas.getTableHeader().setReorderingAllowed(false);
        tabelTugas.setFillsViewportHeight(true);
        tabelTugas.setDefaultRenderer(Object.class, new RendererTugas());
        panel.add(Gaya.gulungan(tabelTugas), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        JPanel kiriBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiriBawah.setOpaque(false);
        kiriBawah.add(tombolTambahTugas);
        kiriBawah.add(tombolHapusTugas);
        kiriBawah.add(tombolDetail);

        JPanel kananBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kananBawah.setOpaque(false);
        kananBawah.add(tombolUndo);
        kananBawah.add(tombolRedo);

        bawah.add(kiriBawah, BorderLayout.WEST);
        bawah.add(kananBawah, BorderLayout.EAST);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel bangunBilahStatus() {
        JPanel bilah = new JPanel(new BorderLayout());
        bilah.setBackground(Gaya.PUTIH);
        bilah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Gaya.GARIS),
                Gaya.jarak(7, 18, 7, 18)));
        labelStatus.setFont(Gaya.teks());
        labelStatus.setForeground(Gaya.TINTA_MUDA);
        bilah.add(labelStatus, BorderLayout.WEST);
        return bilah;
    }

    private void pasangAksi() {
        daftarRuangKerja.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                segarkanTabel();
                perbaruiTombol();
            }
        });
        pilihanStrategi.addActionListener(e -> segarkanTabel());
        tombolTambahTugas.addActionListener(e -> bukaFormTugas());
        tombolHapusTugas.addActionListener(e -> hapusTugasTerpilih());
        tombolDetail.addActionListener(e -> bukaDetailTerpilih());
        tombolUndo.addActionListener(e -> lakukanUndo());
        tombolRedo.addActionListener(e -> lakukanRedo());
        tabelTugas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent kejadian) {
                if (kejadian.getClickCount() == 2) {
                    bukaDetailTerpilih();
                }
            }
        });
    }

    public void segarkan() {
        String kodeTerpilih = kodeTerpilih();
        modelRuangKerja.clear();
        for (RuangKerja ruangKerja : service.semuaRuangKerja()) {
            modelRuangKerja.addElement(ruangKerja);
        }
        pulihkanPilihan(kodeTerpilih);
        segarkanTabel();
        segarkanPeringatan();
        perbaruiTombol();
        labelRingkas.setText(service.hitungTugasAktifTotal() + " tugas aktif");
    }

    private void pulihkanPilihan(String kodeTerpilih) {
        if (kodeTerpilih == null) {
            if (!modelRuangKerja.isEmpty()) {
                daftarRuangKerja.setSelectedIndex(0);
            }
            return;
        }
        for (int i = 0; i < modelRuangKerja.size(); i++) {
            if (modelRuangKerja.get(i).getKode().equals(kodeTerpilih)) {
                daftarRuangKerja.setSelectedIndex(i);
                return;
            }
        }
        if (!modelRuangKerja.isEmpty()) {
            daftarRuangKerja.setSelectedIndex(0);
        }
    }

    private void segarkanTabel() {
        RuangKerja ruangKerja = ruangKerjaTerpilih();
        if (ruangKerja == null) {
            modelTugas.pasangData(new ArrayList<>());
            labelProgresRuangKerja.setText("Belum ada ruang kerja. Tambahkan dulu lewat tombol Tambah.");
            return;
        }
        StrategiPrioritas strategi = (StrategiPrioritas) pilihanStrategi.getSelectedItem();
        List<Tugas> daftar = strategi.urutkan(ruangKerja.getDaftarTugas());
        modelTugas.pasangData(daftar);
        String info = ruangKerja.tampilkanInfo() + " - progres "
                + Gaya.formatPersen(ruangKerja.hitungProgres()) + " ("
                + ruangKerja.hitungTugasAktif() + "/" + ruangKerja.getBatasTugasAktif() + " aktif)";
        labelProgresRuangKerja.setText(potong(info, 58));
        labelProgresRuangKerja.setToolTipText(info);
    }

    private void segarkanPeringatan() {
        List<String> pesan = new ArrayList<>();
        pesan.addAll(service.cekBeban());
        pesan.addAll(service.daftarPengingat());
        if (pesan.isEmpty()) {
            labelPeringatan.setText("Tidak ada deadline menumpuk dan tidak ada tugas yang mendesak.");
            labelPeringatan.setForeground(Gaya.HIJAU);
            return;
        }
        StringBuilder teks = new StringBuilder("<html>");
        int tampil = Math.min(pesan.size(), 3);
        for (int i = 0; i < tampil; i++) {
            if (i > 0) {
                teks.append("<br>");
            }
            teks.append("&bull; ").append(amanHtml(pesan.get(i)));
        }
        int sisa = pesan.size() - tampil;
        if (sisa > 0) {
            teks.append("<br>&bull; dan ").append(sisa).append(" peringatan lain.");
        }
        teks.append("</html>");
        labelPeringatan.setText(teks.toString());
        labelPeringatan.setForeground(Gaya.MERAH);
    }

    private static String amanHtml(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Memotong teks panjang supaya tidak menabrak batas kolom. */
    private static String potong(String teks, int batas) {
        if (teks.length() <= batas) {
            return teks;
        }
        return teks.substring(0, batas - 1).trim() + "...";
    }

    private void perbaruiTombol() {
        boolean adaRuangKerja = ruangKerjaTerpilih() != null;
        boolean adaTugas = tugasTerpilih() != null;
        tombolTambahTugas.setEnabled(adaRuangKerja);
        tombolHapusTugas.setEnabled(adaTugas);
        tombolDetail.setEnabled(adaTugas);
        tombolHapusRuangKerja.setEnabled(adaRuangKerja);
        tombolUndo.setEnabled(service.bisaUndo());
        tombolRedo.setEnabled(service.bisaRedo());
    }

    private void bukaFormRuangKerja() {
        FormRuangKerja form = new FormRuangKerja(this, service);
        form.setVisible(true);
        if (form.isBerhasil()) {
            segarkan();
            tukarStatus("Ruang kerja " + form.getKodeBaru() + " ditambahkan.");
        }
    }

    private void bukaFormTugas() {
        RuangKerja ruangKerja = ruangKerjaTerpilih();
        if (ruangKerja == null) {
            return;
        }
        FormTugas form = new FormTugas(this, service, ruangKerja.getKode(), kontak);
        form.setVisible(true);
        if (form.isBerhasil()) {
            segarkan();
            tukarStatus("Tugas baru ditambahkan ke " + ruangKerja.getNama() + ".");
        }
    }

    private void bukaDetailTerpilih() {
        RuangKerja ruangKerja = ruangKerjaTerpilih();
        Tugas tugas = tugasTerpilih();
        if (ruangKerja == null || tugas == null) {
            return;
        }
        FormDetailTugas detail = new FormDetailTugas(this, service, ruangKerja.getKode(), tugas.getId());
        detail.setVisible(true);
        segarkan();
    }

    private void hapusTugasTerpilih() {
        RuangKerja ruangKerja = ruangKerjaTerpilih();
        Tugas tugas = tugasTerpilih();
        if (ruangKerja == null || tugas == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus tugas \"" + tugas.getJudul() + "\"? Tindakan ini bisa dibatalkan lewat Undo.",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.hapusTugas(ruangKerja.getKode(), tugas.getId());
            segarkan();
            tukarStatus("Tugas \"" + tugas.getJudul() + "\" dihapus. Tekan Undo untuk mengembalikan.");
        } catch (TodoException kesalahan) {
            tampilkanKesalahan(kesalahan);
        }
    }

    private void hapusRuangKerjaTerpilih() {
        RuangKerja ruangKerja = ruangKerjaTerpilih();
        if (ruangKerja == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus ruang kerja \"" + ruangKerja.getNama() + "\" beserta seluruh tugasnya?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.hapusRuangKerja(ruangKerja.getKode());
            segarkan();
            tukarStatus("Ruang kerja " + ruangKerja.getNama() + " dihapus.");
        } catch (TodoException kesalahan) {
            tampilkanKesalahan(kesalahan);
        }
    }

    private void lakukanUndo() {
        try {
            String deskripsi = service.undo();
            segarkan();
            tukarStatus(deskripsi == null ? "Tidak ada aksi untuk dibatalkan." : "Undo: " + deskripsi + ".");
        } catch (TodoException kesalahan) {
            tampilkanKesalahan(kesalahan);
        }
    }

    private void lakukanRedo() {
        try {
            String deskripsi = service.redo();
            segarkan();
            tukarStatus(deskripsi == null ? "Tidak ada aksi untuk diulang." : "Redo: " + deskripsi + ".");
        } catch (TodoException kesalahan) {
            tampilkanKesalahan(kesalahan);
        }
    }

    private void tampilkanKesalahan(TodoException kesalahan) {
        JOptionPane.showMessageDialog(this, kesalahan.getMessage(), "Tidak bisa diproses",
                JOptionPane.WARNING_MESSAGE);
    }

    private void tukarStatus(String pesan) {
        labelStatus.setText(pesan);
    }

    private RuangKerja ruangKerjaTerpilih() {
        return daftarRuangKerja.getSelectedValue();
    }

    private Tugas tugasTerpilih() {
        int baris = tabelTugas.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        int barisModel = tabelTugas.convertRowIndexToModel(baris);
        return modelTugas.getTugas(barisModel);
    }

    private String kodeTerpilih() {
        RuangKerja ruangKerja = ruangKerjaTerpilih();
        return ruangKerja == null ? null : ruangKerja.getKode();
    }

    /** Satu baris ruang kerja: nama tebal, info kecil, dan progres. */
    private static final class RendererRuangKerja extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> daftar, Object nilai, int indeks,
                                                      boolean terpilih, boolean fokus) {
            super.getListCellRendererComponent(daftar, nilai, indeks, terpilih, fokus);
            RuangKerja ruangKerja = (RuangKerja) nilai;
            String warna = terpilih ? "#FFFFFF" : "#111111";
            String warnaKecil = terpilih ? "#E8E8E8" : "#5B5B5B";
            setText("<html><div style='width:184px'><b style='color:" + warna + "'>"
                    + amanHtml(potong(ruangKerja.getNama(), 24)) + "</b><br>"
                    + "<span style='color:" + warnaKecil + ";font-size:10px'>"
                    + amanHtml(ruangKerja.getKode()) + " &middot; "
                    + Gaya.formatPersen(ruangKerja.hitungProgres()) + " &middot; "
                    + ruangKerja.getDaftarTugas().size() + " tugas</span></div></html>");
            setBackground(terpilih ? Gaya.TINTA : Gaya.PUTIH);
            setForeground(terpilih ? Gaya.PUTIH : Gaya.TINTA);
            setOpaque(true);
            setBorder(Gaya.jarak(6, 8, 6, 8));
            return this;
        }
    }

    /** Menampilkan nama strategi pada combo box. */
    private static final class RendererStrategi extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> daftar, Object nilai, int indeks,
                                                      boolean terpilih, boolean fokus) {
            super.getListCellRendererComponent(daftar, nilai, indeks, terpilih, fokus);
            if (nilai instanceof StrategiPrioritas) {
                setText(((StrategiPrioritas) nilai).getNama());
            }
            return this;
        }
    }

    /** Memberi warna pada baris tugas yang terlambat dan kolom pengingat. */
    private final class RendererTugas extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                       boolean fokus, int baris, int kolom) {
            Component komponen = super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
            int barisModel = tabel.convertRowIndexToModel(baris);
            Tugas tugas = modelTugas.getTugas(barisModel);
            boolean terlambat = tugas != null && tugas.isTerlambat();
            boolean selesai = tugas != null && tugas.getStatus() == StatusTugas.SELESAI;

            if (!terpilih) {
                if (terlambat) {
                    komponen.setBackground(Gaya.MERAH_MUDA);
                    komponen.setForeground(Gaya.MERAH);
                } else if (selesai) {
                    komponen.setBackground(Gaya.PUTIH);
                    komponen.setForeground(Gaya.TINTA_MUDA);
                } else {
                    komponen.setBackground(Gaya.PUTIH);
                    komponen.setForeground(Gaya.TINTA);
                }
            }
            if (kolom == 5 && !terpilih) {
                setFont(Gaya.teksTebal());
                setForeground(terlambat ? Gaya.MERAH : Gaya.TINTA_MUDA);
            } else {
                setFont(Gaya.teks());
            }
            setBorder(Gaya.jarak(0, 8, 0, 8));
            return komponen;
        }
    }

    /** Dipakai layar lain untuk menampilkan batas tanggal yang dipakai form. */
    public String petunjukFormatTanggal() {
        return "Format tanggal " + Konstanta.POLA_TANGGAL;
    }
}
