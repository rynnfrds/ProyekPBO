package uji;

import aksi.RiwayatAksi;
import exception.BatasTugasTerlampauiException;
import exception.BerkasRusakException;
import exception.DeadlineTidakValidException;
import exception.InputTidakValidException;
import exception.TodoException;
import exception.TugasBelumLengkapException;
import model.Konstanta;
import model.MataKuliah;
import model.Pengguna;
import model.Proyek;
import model.RiwayatStatus;
import model.RuangKerja;
import model.StatusTugas;
import model.Subtask;
import model.Tugas;
import model.TugasBiasa;
import model.TugasBerulang;
import model.TugasKelompok;
import repository.FileRuangKerjaRepository;
import repository.MemoriRuangKerjaRepository;
import repository.RuangKerjaRepository;
import service.AnalisisBeban;
import service.TugasService;
import strategi.UrutDeadline;
import strategi.UrutSkorPrioritas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Harness uji manual untuk skenario T-01 sampai T-15 pada PRD, ditambah T-16
 * (pengingat deadline hari ini), T-17 (undo hapus ruang kerja), T-18 (undo
 * batalkan selesai), T-19 (undo ditolak karena kode sudah dipakai), T-20 (tugas
 * selesai terkunci), T-21 (simpan lalu muat berkas), T-22 (berkas rusak),
 * T-23 (kasus tepi berkas: karakter khusus, BOM, anggota tak dikenal), dan
 * T-24 sampai T-27 (kapasitas tugas selesai, selesai ganda, ID pengguna seragam, anggota kelompok dinamis).
 * Dijalankan tanpa GUI: java -cp out uji.UjiSkenario
 */
public final class UjiSkenario {

    private static int lulus;
    private static int gagal;
    private static final List<String> catatanGagal = new ArrayList<>();

    private UjiSkenario() {
        throw new IllegalStateException("Class uji tidak untuk diinstansiasi.");
    }

    public static void main(String[] argumen) {
        ujiT01BatasTugas();
        ujiT02FormatTanggal();
        ujiT03ValidasiDasar();
        ujiT04DeadlineSubtask();
        ujiT05TugasBelumLengkap();
        ujiT06KelompokBelumLengkap();
        ujiT07TugasBerulang();
        ujiT08UndoPeriodeBerikutnya();
        ujiT09HapusUndoRedo();
        ujiT10RedoKosongSetelahAksiBaru();
        ujiT11GantiStrategi();
        ujiT12PeringatanBeban();
        ujiT13TugasTerlambat();
        ujiT14KodeDuplikat();
        ujiT15DataContoh();
        ujiT16PengingatHariIni();
        ujiT17UndoHapusRuangKerja();
        ujiT18UndoBatalkanSelesai();
        ujiT19UndoKodeSudahDipakai();
        ujiT20SubtaskTerkunciSaatSelesai();
        ujiT21SimpanLaluMuat();
        ujiT22BerkasRusak();
        ujiT23KasusTepiBerkas();
        ujiT24KapasitasDenganTugasSelesai();
        ujiT25SelesaiGandaDanKunciAnggota();
        ujiT26IdPenggunaSeragam();
        ujiT27AnggotaKelompokDinamis();

        System.out.println();
        System.out.println("Ringkasan: " + lulus + " lulus, " + gagal + " gagal.");
        if (gagal > 0) {
            for (String pesan : catatanGagal) {
                System.out.println("  - " + pesan);
            }
            System.exit(1);
        }
    }

    private static void ujiT01BatasTugas() {
        TugasService service = serviceBaru();
        MataKuliah mataKuliah = new MataKuliah("PBO", "PBO", 3, "Dosen");
        service.buatRuangKerja(mataKuliah);
        boolean ditolak = false;
        String pesan = "";
        for (int i = 1; i <= 6; i++) {
            try {
                service.tambahTugas("PBO", new TugasBiasa("TGS-" + i, "Tugas " + i,
                        LocalDate.now().plusDays(i + 1), 2, 1));
            } catch (TodoException kesalahan) {
                pesan = kesalahan.getMessage();
            }
        }
        try {
            service.tambahTugas("PBO", new TugasBiasa("TGS-7", "Tugas ke-7",
                    LocalDate.now().plusDays(9), 2, 1));
        } catch (BatasTugasTerlampauiException kesalahan) {
            ditolak = true;
            pesan = kesalahan.getMessage();
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-01", "Mata kuliah 3 SKS menolak tugas ke-7", ditolak
                && mataKuliah.getDaftarTugas().size() == 6, pesan);
    }

    private static void ujiT02FormatTanggal() {
        boolean ditolakSlash = false;
        String pesan = "";
        try {
            LocalDate.parse("31/12/2026", Konstanta.FORMAT_TANGGAL);
        } catch (DateTimeParseException kesalahan) {
            ditolakSlash = true;
            pesan = "Input " + kesalahan.getParsedString() + " tidak sesuai pola "
                    + Konstanta.POLA_TANGGAL;
        }
        boolean ditolakSalah = false;
        try {
            LocalDate.parse("31-02-2026", Konstanta.FORMAT_TANGGAL);
        } catch (DateTimeParseException kesalahan) {
            ditolakSalah = true;
        }
        lapor("T-02", "Tanggal 31/12/2026 dan 31-02-2026 ditolak", ditolakSlash && ditolakSalah, pesan);
    }

    private static void ujiT03ValidasiDasar() {
        boolean bobotDitolak = false;
        try {
            new TugasBiasa("TGS-1", "Judul", LocalDate.now().plusDays(1), 0, 1);
        } catch (InputTidakValidException kesalahan) {
            bobotDitolak = kesalahan.getMessage().contains("Bobot");
        }
        boolean judulDitolak = false;
        try {
            new TugasBiasa("TGS-2", "   ", LocalDate.now().plusDays(1), 3, 1);
        } catch (InputTidakValidException kesalahan) {
            judulDitolak = kesalahan.getMessage().contains("Judul");
        }
        boolean estimasiDitolak = false;
        try {
            new TugasBiasa("TGS-3", "Judul", LocalDate.now().plusDays(1), 3, 0);
        } catch (InputTidakValidException kesalahan) {
            estimasiDitolak = kesalahan.getMessage().contains("Estimasi");
        }
        int estimasiAnehDitolak = 0;
        double[] estimasiAneh = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (double nilai : estimasiAneh) {
            try {
                new TugasBiasa("TGS-4", "Judul", LocalDate.now().plusDays(1), 3, nilai);
            } catch (InputTidakValidException kesalahan) {
                estimasiAnehDitolak++;
            }
        }
        boolean anehDitolak = estimasiAnehDitolak == estimasiAneh.length;
        lapor("T-03", "Bobot 0, judul kosong, estimasi 0, NaN, dan Infinity ditolak",
                bobotDitolak && judulDitolak && estimasiDitolak && anehDitolak, "bobot=" + bobotDitolak
                        + ", judul=" + judulDitolak + ", estimasi=" + estimasiDitolak
                        + ", NaN/Infinity=" + anehDitolak);
    }

    private static void ujiT04DeadlineSubtask() {
        Tugas tugas = new TugasBiasa("TGS-1", "Laporan", LocalDate.now().plusDays(3), 3, 2);
        boolean ditolak = false;
        String pesan = "";
        try {
            tugas.tambahSubtask("Terlalu jauh", LocalDate.now().plusDays(5));
        } catch (DeadlineTidakValidException kesalahan) {
            ditolak = true;
            pesan = kesalahan.getMessage();
        }
        boolean diterima = true;
        try {
            tugas.tambahSubtask("Masih aman", LocalDate.now().plusDays(2));
        } catch (DeadlineTidakValidException kesalahan) {
            diterima = false;
            pesan = kesalahan.getMessage();
        }
        lapor("T-04", "Subtask lewat deadline induk ditolak", ditolak && diterima, pesan);
    }

    private static void ujiT05TugasBelumLengkap() {
        Tugas tugas = new TugasBiasa("TGS-1", "Laporan", LocalDate.now().plusDays(3), 3, 2);
        try {
            tugas.tambahSubtask("Belum dikerjakan", LocalDate.now().plusDays(2));
        } catch (DeadlineTidakValidException diabaikan) {
            // tidak akan terjadi pada data uji ini
        }
        boolean ditolak = false;
        String pesan = "";
        try {
            tugas.tandaiSelesai();
        } catch (TugasBelumLengkapException kesalahan) {
            ditolak = true;
            pesan = kesalahan.getMessage();
        }
        lapor("T-05", "Tandai selesai saat subtask belum selesai ditolak",
                ditolak && tugas.getStatus() != StatusTugas.SELESAI, pesan);
    }

    private static void ujiT06KelompokBelumLengkap() {
        Pengguna a = new Pengguna("P-01", "Anggota A");
        Pengguna b = new Pengguna("P-02", "Anggota B");
        TugasKelompok kelompok = new TugasKelompok("TGS-1", "Proyek kelompok",
                LocalDate.now().plusDays(10), 4, 8);
        kelompok.tambahAnggota(a);
        kelompok.tambahAnggota(b);
        kelompok.tandaiBagianSelesai(a.getId());
        boolean ditolak = false;
        String pesan = "";
        try {
            kelompok.tandaiSelesai();
        } catch (TugasBelumLengkapException kesalahan) {
            ditolak = true;
            pesan = kesalahan.getMessage();
        }
        boolean berhasilSetelahLengkap = true;
        try {
            kelompok.tandaiBagianSelesai(b.getId());
            kelompok.tandaiSelesai();
        } catch (TugasBelumLengkapException kesalahan) {
            berhasilSetelahLengkap = false;
            pesan = kesalahan.getMessage();
        }
        lapor("T-06", "Tugas kelompok ditolak saat bagian anggota belum selesai",
                ditolak && berhasilSetelahLengkap, pesan);
    }

    private static void ujiT07TugasBerulang() {
        TugasService service = serviceBaru();
        MataKuliah mataKuliah = new MataKuliah("PBO", "PBO", 3, "Dosen");
        service.buatRuangKerja(mataKuliah);
        LocalDate deadline = LocalDate.now().plusDays(2);
        Tugas berulang = new TugasBerulang("TGS-001", "Laporan mingguan", deadline, 3, 2, 7);
        String pesan = "";
        try {
            service.tambahTugas("PBO", berulang);
            service.selesaikanTugas("PBO", "TGS-001");
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        List<Tugas> daftar = mataKuliah.getDaftarTugas();
        boolean adaPeriodeBaru = daftar.size() == 2 && daftar.get(1).getDeadline().equals(deadline.plusDays(7));
        lapor("T-07", "Tugas berulang membuat periode baru +7 hari",
                adaPeriodeBaru && daftar.get(0).getStatus() == StatusTugas.SELESAI, pesan);
    }

    private static void ujiT08UndoPeriodeBerikutnya() {
        TugasService service = serviceBaru();
        MataKuliah mataKuliah = new MataKuliah("PBO", "PBO", 3, "Dosen");
        service.buatRuangKerja(mataKuliah);
        String pesan = "";
        try {
            service.tambahTugas("PBO", new TugasBerulang("TGS-001", "Laporan mingguan",
                    LocalDate.now().plusDays(2), 3, 2, 7));
            service.selesaikanTugas("PBO", "TGS-001");
            service.undo();
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        List<Tugas> daftar = mataKuliah.getDaftarTugas();
        boolean kembali = daftar.size() == 1
                && daftar.get(0).getStatus() != StatusTugas.SELESAI;
        lapor("T-08", "Undo selesai tugas berulang menghapus periode baru", kembali, pesan);
    }

    private static void ujiT09HapusUndoRedo() {
        TugasService service = serviceBaru();
        MataKuliah mataKuliah = new MataKuliah("PBO", "PBO", 3, "Dosen");
        service.buatRuangKerja(mataKuliah);
        String pesan = "";
        try {
            service.tambahTugas("PBO", new TugasBiasa("TGS-001", "Tugas dihapus",
                    LocalDate.now().plusDays(3), 3, 1));
            service.hapusTugas("PBO", "TGS-001");
            boolean kosongSetelahHapus = mataKuliah.getDaftarTugas().isEmpty();
            service.undo();
            boolean kembaliSetelahUndo = mataKuliah.getDaftarTugas().size() == 1;
            service.redo();
            boolean hilangLagiSetelahRedo = mataKuliah.getDaftarTugas().isEmpty();
            lapor("T-09", "Hapus lalu undo lalu redo berjalan",
                    kosongSetelahHapus && kembaliSetelahUndo && hilangLagiSetelahRedo, pesan);
        } catch (TodoException kesalahan) {
            lapor("T-09", "Hapus lalu undo lalu redo berjalan", false, kesalahan.getMessage());
        }
    }

    private static void ujiT10RedoKosongSetelahAksiBaru() {
        TugasService service = serviceBaru();
        MataKuliah mataKuliah = new MataKuliah("PBO", "PBO", 3, "Dosen");
        service.buatRuangKerja(mataKuliah);
        String pesan = "";
        boolean urutanBenar = false;
        try {
            service.tambahTugas("PBO", new TugasBiasa("TGS-001", "Pertama",
                    LocalDate.now().plusDays(2), 2, 1));
            service.undo();
            boolean bisaRedoSebelum = service.bisaRedo();
            service.tambahTugas("PBO", new TugasBiasa("TGS-002", "Kedua",
                    LocalDate.now().plusDays(3), 3, 1));
            boolean redoKosong = !service.bisaRedo();
            urutanBenar = bisaRedoSebelum && redoKosong;
            pesan = "bisaRedo sebelum=" + bisaRedoSebelum + ", sesudah=" + !redoKosong;
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-10", "Aksi baru mengosongkan tumpukan redo", urutanBenar, pesan);
    }

    private static void ujiT11GantiStrategi() {
        TugasService service = serviceBaru();
        Proyek proyek = new Proyek("PROJ1", "Kepanitiaan", "Divisi acara", LocalDate.now().plusDays(30));
        service.buatRuangKerja(proyek);
        String pesan = "";
        try {
            service.tambahTugas("PROJ1", new TugasBiasa("TGS-001", "Deadline paling dekat",
                    LocalDate.now().plusDays(1), 1, 1));
            service.tambahTugas("PROJ1", new TugasBiasa("TGS-002", "Bobot paling besar",
                    LocalDate.now().plusDays(4), 5, 1));
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        List<Tugas> menurutDeadline = new UrutDeadline().urutkan(proyek.getDaftarTugas());
        List<Tugas> menurutSkor = new UrutSkorPrioritas().urutkan(proyek.getDaftarTugas());
        boolean berbeda = !menurutDeadline.get(0).getId().equals(menurutSkor.get(0).getId());
        lapor("T-11", "Ganti strategi mengubah urutan", berbeda
                && "TGS-001".equals(menurutDeadline.get(0).getId())
                && "TGS-002".equals(menurutSkor.get(0).getId()),
                "deadline=" + menurutDeadline.get(0).getId() + ", skor=" + menurutSkor.get(0).getId());
    }

    private static void ujiT12PeringatanBeban() {
        TugasService service = serviceBaru();
        Proyek proyek = new Proyek("PROJ1", "Kepanitiaan", "Divisi acara", LocalDate.now().plusDays(30));
        service.buatRuangKerja(proyek);
        LocalDate padat = LocalDate.now().plusDays(3);
        String pesan = "";
        try {
            for (int i = 1; i <= 4; i++) {
                service.tambahTugas("PROJ1", new TugasBiasa("TGS-00" + i, "Tugas " + i, padat, 2, 1));
            }
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        List<String> peringatan = service.cekBeban();
        boolean disebut = !peringatan.isEmpty()
                && peringatan.get(0).contains(Konstanta.FORMAT_TANGGAL.format(padat));
        lapor("T-12", "Empat deadline di tanggal sama memunculkan peringatan", disebut,
                peringatan.isEmpty() ? pesan : peringatan.get(0));
    }

    private static void ujiT13TugasTerlambat() {
        TugasService service = serviceBaru();
        Proyek proyek = new Proyek("PROJ1", "Kepanitiaan", "Divisi acara", LocalDate.now().plusDays(30));
        service.buatRuangKerja(proyek);
        String pesan = "";
        try {
            service.tambahTugas("PROJ1", new TugasBiasa("TGS-001", "Sudah lewat",
                    LocalDate.now().minusDays(1), 1, 1));
            service.tambahTugas("PROJ1", new TugasBiasa("TGS-002", "Masih lama",
                    LocalDate.now().plusDays(20), 5, 1));
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        Tugas terlambat = proyek.cariTugas("TGS-001");
        List<Tugas> urut = new UrutSkorPrioritas().urutkan(proyek.getDaftarTugas());
        boolean benar = terlambat.isTerlambat() && "TGS-001".equals(urut.get(0).getId())
                && terlambat.perluDiingatkan();
        lapor("T-13", "Tugas terlambat ditandai dan ada di urutan teratas", benar, pesan);
    }

    private static void ujiT14KodeDuplikat() {
        TugasService service = serviceBaru();
        service.buatRuangKerja(new MataKuliah("PBO", "PBO", 3, "Dosen"));
        boolean ditolak = false;
        String pesan = "";
        try {
            service.buatRuangKerja(new MataKuliah("PBO", "PBO lagi", 2, "Dosen lain"));
        } catch (InputTidakValidException kesalahan) {
            ditolak = true;
            pesan = kesalahan.getMessage();
        }
        boolean bedaHurufDitolak = false;
        try {
            service.buatRuangKerja(new Proyek("pbo", "Proyek kecil", "Coba", LocalDate.now().plusDays(5)));
        } catch (InputTidakValidException kesalahan) {
            bedaHurufDitolak = true;
        }
        lapor("T-14", "Kode ruang kerja duplikat ditolak", ditolak && bedaHurufDitolak, pesan);
    }

    private static void ujiT15DataContoh() {
        RuangKerjaRepository repo = new MemoriRuangKerjaRepository();
        List<Pengguna> kontak = service.DataContoh.buatKontak();
        String pesan = "";
        try {
            service.DataContoh.isi(repo, kontak);
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        List<RuangKerja> semua = repo.semua();
        int totalTugas = 0;
        boolean adaProgres = false;
        for (RuangKerja ruangKerja : semua) {
            totalTugas += ruangKerja.getDaftarTugas().size();
            if (ruangKerja.hitungProgres() >= 0) {
                adaProgres = true;
            }
        }
        boolean lengkap = semua.size() == 3 && totalTugas >= 10 && adaProgres;
        if (lengkap) {
            pesan = semua.size() + " ruang kerja, " + totalTugas + " tugas contoh";
        }
        lapor("T-15", "Data contoh tampil dan progres bisa dihitung", lengkap, pesan);
    }

    private static void ujiT16PengingatHariIni() {
        TugasService service = serviceBaru();
        Proyek proyek = new Proyek("PROJ1", "Kepanitiaan", "Divisi acara", LocalDate.now().plusDays(30));
        service.buatRuangKerja(proyek);
        String pesan = "";
        try {
            service.tambahTugas("PROJ1", new TugasBiasa("TGS-001", "Kumpul hari ini", LocalDate.now(), 3, 1));
            service.tambahTugas("PROJ1", new TugasBiasa("TGS-002", "Kumpul besok",
                    LocalDate.now().plusDays(1), 3, 1));
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        Tugas hariIni = proyek.cariTugas("TGS-001");
        Tugas besok = proyek.cariTugas("TGS-002");
        boolean benar = hariIni != null && besok != null
                && !hariIni.isTerlambat()
                && hariIni.perluDiingatkan() && hariIni.pesanPengingat().contains("hari ini")
                && besok.perluDiingatkan() && besok.pesanPengingat().contains("besok")
                && service.daftarPengingat().size() == 2;
        if (benar) {
            pesan = hariIni.pesanPengingat();
        }
        lapor("T-16", "Tugas dengan deadline hari ini ikut diingatkan", benar, pesan);
    }

    private static void ujiT17UndoHapusRuangKerja() {
        TugasService service = serviceBaru();
        MataKuliah mataKuliah = new MataKuliah("PBO", "PBO", 3, "Dosen");
        service.buatRuangKerja(mataKuliah);
        String pesan = "";
        boolean benar = false;
        try {
            service.tambahTugas("PBO", new TugasBiasa("TGS-001", "Laporan", LocalDate.now().plusDays(3), 3, 1));
            service.hapusRuangKerja("PBO");
            boolean terhapus = service.semuaRuangKerja().isEmpty();
            String undo = service.undo();
            // Objek yang kembali harus sama persis, lengkap dengan tugasnya.
            boolean kembali = service.cariRuangKerja("PBO") == mataKuliah
                    && mataKuliah.cariTugas("TGS-001") != null;
            service.redo();
            boolean terhapusLagi = service.semuaRuangKerja().isEmpty();
            benar = terhapus && kembali && terhapusLagi;
            pesan = undo;
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-17", "Hapus ruang kerja lalu undo dan redo", benar, pesan);
    }

    private static void ujiT18UndoBatalkanSelesai() {
        TugasService service = serviceBaru();
        service.buatRuangKerja(new MataKuliah("PBO", "PBO", 3, "Dosen"));
        String pesan = "";
        boolean benar = false;
        try {
            service.tambahTugas("PBO", new TugasBiasa("TGS-001", "Laporan", LocalDate.now().plusDays(3), 3, 1));
            service.selesaikanTugas("PBO", "TGS-001");
            Tugas tugas = service.ambilTugas("PBO", "TGS-001");
            service.batalkanSelesai("PBO", "TGS-001");
            boolean dibatalkan = tugas.getStatus() == StatusTugas.BELUM_DIKERJAKAN;
            String undo = service.undo();
            boolean selesaiLagi = tugas.getStatus() == StatusTugas.SELESAI;
            service.redo();
            boolean dibatalkanLagi = tugas.getStatus() == StatusTugas.BELUM_DIKERJAKAN;
            benar = dibatalkan && selesaiLagi && dibatalkanLagi;
            pesan = undo;
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-18", "Batalkan selesai lalu undo dan redo", benar, pesan);
    }

    private static void ujiT19UndoKodeSudahDipakai() {
        RuangKerjaRepository repo = new MemoriRuangKerjaRepository();
        TugasService service = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());
        Proyek lama = new Proyek("PROJ1", "Kepanitiaan", "Divisi acara", LocalDate.now().plusDays(30));
        service.buatRuangKerja(lama);
        String pesan = "";
        boolean benar = false;
        try {
            service.hapusRuangKerja("PROJ1");
            Proyek baru = new Proyek("PROJ1", "Proyek baru", "Kode sama", LocalDate.now().plusDays(10));
            service.buatRuangKerja(baru);
            boolean ditolak = false;
            try {
                service.undo();
            } catch (TodoException kesalahan) {
                ditolak = kesalahan.getMessage().contains("sudah dipakai");
                pesan = kesalahan.getMessage();
            }
            boolean baruTetapAda = service.cariRuangKerja("PROJ1") == baru;
            boolean masihBisaUndo = service.bisaUndo();
            // Kode dibebaskan langsung lewat repository supaya tidak menambah aksi baru di tumpukan.
            repo.hapus("PROJ1");
            service.undo();
            boolean lamaKembali = service.cariRuangKerja("PROJ1") == lama;
            benar = ditolak && baruTetapAda && masihBisaUndo && lamaKembali;
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-19", "Undo hapus ruang kerja ditolak saat kodenya sudah dipakai", benar, pesan);
    }

    private static void ujiT20SubtaskTerkunciSaatSelesai() {
        Tugas tugas = new TugasBiasa("TGS-001", "Laporan", LocalDate.now().plusDays(3), 3, 1);
        String pesan = "";
        boolean benar = false;
        try {
            tugas.tambahSubtask("Tulis bab 1", LocalDate.now().plusDays(2));
            tugas.ubahStatusSubtask(0, true);
            tugas.tandaiSelesai();
            boolean tambahDitolak = false;
            try {
                tugas.tambahSubtask("Subtask susulan", LocalDate.now().plusDays(2));
            } catch (InputTidakValidException kesalahan) {
                tambahDitolak = true;
                pesan = kesalahan.getMessage();
            }
            boolean batalCentangDitolak = false;
            try {
                tugas.ubahStatusSubtask(0, false);
            } catch (InputTidakValidException kesalahan) {
                batalCentangDitolak = true;
            }
            boolean tetapKonsisten = tugas.isSelesai() && tugas.getDaftarSubtask().size() == 1
                    && tugas.getDaftarSubtask().get(0).isSelesai();
            tugas.batalkanSelesai();
            tugas.tambahSubtask("Subtask susulan", LocalDate.now().plusDays(2));
            boolean bisaSetelahDibatalkan = tugas.getDaftarSubtask().size() == 2;
            // BR-08: bagian anggota tugas kelompok yang sudah selesai juga terkunci.
            TugasKelompok kelompok = new TugasKelompok("TGS-002", "Makalah", LocalDate.now().plusDays(3), 3, 2);
            kelompok.tambahAnggota(new Pengguna("P-01", "Saya"));
            kelompok.tambahAnggota(new Pengguna("P-02", "Anggota A"));
            kelompok.tandaiBagianSelesai("P-01");
            kelompok.tandaiBagianSelesai("P-02");
            kelompok.tandaiSelesai();
            boolean bagianDitolak = false;
            try {
                kelompok.batalkanBagianSelesai("P-02");
            } catch (InputTidakValidException kesalahan) {
                bagianDitolak = kesalahan.getMessage().contains("bagian anggota");
            }
            boolean anggotaDitolak = false;
            try {
                kelompok.tambahAnggota(new Pengguna("P-03", "Anggota B"));
            } catch (InputTidakValidException kesalahan) {
                anggotaDitolak = kesalahan.getMessage().contains("anggota");
            }
            boolean kelompokKonsisten = kelompok.isSelesai() && kelompok.isBagianSelesai("P-02")
                    && kelompok.getAnggota().size() == 2;
            benar = tambahDitolak && batalCentangDitolak && tetapKonsisten && bisaSetelahDibatalkan
                    && bagianDitolak && anggotaDitolak && kelompokKonsisten;
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-20", "Subtask, bagian anggota, dan anggota tugas selesai tidak bisa diubah", benar, pesan);
    }

    private static void ujiT21SimpanLaluMuat() {
        Path berkas = null;
        String pesan = "";
        boolean benar = false;
        try {
            berkas = Files.createTempFile("duelivra-uji", ".txt");
            Files.delete(berkas);
            FileRuangKerjaRepository repo = new FileRuangKerjaRepository(berkas);
            List<Pengguna> kontak = service.DataContoh.buatKontak();
            repo.pasangKontak(kontak);
            service.DataContoh.isi(repo, kontak);
            TugasService layanan = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());
            // Variasi data: tugas selesai bersubtask, tugas kelompok selesai, dan judul berisi karakter pemisah.
            layanan.ubahStatusSubtask("PBO", "TGS-001", 1, true);
            layanan.selesaikanTugas("PBO", "TGS-001");
            layanan.tandaiBagianSelesai("PBO", "TGS-003", "P-02");
            layanan.tandaiBagianSelesai("PBO", "TGS-003", "P-03");
            layanan.selesaikanTugas("PBO", "TGS-003");
            layanan.tambahTugas("PROJ1", new TugasBiasa(layanan.buatIdTugas(), "Bab 1 | Bab 2 \\ revisi\nbaris dua",
                    LocalDate.now().plusDays(6), 2, 1.5));
            String sebelum = ringkasData(repo.semua(), repo.getKontak());
            String idBerikutnya = layanan.buatIdTugas();

            repo.simpanSemua();
            FileRuangKerjaRepository dimuat = new FileRuangKerjaRepository(berkas);
            String sesudah = ringkasData(dimuat.semua(), dimuat.getKontak());
            TugasService layananBaru = new TugasService(dimuat, new RiwayatAksi(), new AnalisisBeban());
            String idBaru = layananBaru.buatIdTugas();
            boolean idAman = idBaru.equals(idBerikutnya);
            for (Tugas tugas : layananBaru.semuaTugas()) {
                idAman = idAman && !tugas.getId().equals(idBaru);
            }
            benar = dimuat.isDimuatDariBerkas() && sebelum.equals(sesudah) && idAman;
            pesan = dimuat.semua().size() + " ruang kerja, " + layananBaru.semuaTugas().size()
                    + " tugas, ID berikutnya " + idBaru;
        } catch (TodoException | IOException kesalahan) {
            pesan = kesalahan.getMessage();
        } finally {
            hapusBerkasUji(berkas);
        }
        lapor("T-21", "Simpan lalu muat ulang menghasilkan data yang sama", benar, pesan);
    }

    private static void ujiT22BerkasRusak() {
        Path berkas = null;
        Path cadangan = null;
        String pesan = "";
        boolean benar = false;
        try {
            berkas = Files.createTempFile("duelivra-uji", ".txt");
            Files.writeString(berkas, "ini bukan berkas duelivra\n", StandardCharsets.UTF_8);
            boolean sampahDitolak = false;
            try {
                new FileRuangKerjaRepository(berkas);
            } catch (BerkasRusakException kesalahan) {
                sampahDitolak = true;
            }
            cadangan = FileRuangKerjaRepository.cadangkanBerkasRusak(berkas);
            boolean dicadangkan = Files.exists(cadangan) && !Files.exists(berkas);

            Files.writeString(berkas, "DUELIVRA|1\nRUANG|PROYEK|PROJ1|Kepanitiaan|Divisi|2026-12-31\n"
                    + "TUGAS|BIASA|TGS-001|Laporan\n", StandardCharsets.UTF_8);
            boolean terpotongDitolak = false;
            try {
                new FileRuangKerjaRepository(berkas);
            } catch (BerkasRusakException kesalahan) {
                terpotongDitolak = kesalahan.getMessage().startsWith("Baris 3");
                pesan = kesalahan.getMessage();
            }

            // Isi yang melanggar BR-07 ikut ditolak karena status dipulihkan lewat aturan bisnis.
            Files.writeString(berkas, "DUELIVRA|1\nRUANG|PROYEK|PROJ1|Kepanitiaan|Divisi|2026-12-31\n"
                    + "TUGAS|BIASA|TGS-001|Laporan|2026-12-20|3|1.0|SELESAI|\n"
                    + "SUBTASK|Bab 1|2026-12-19|0\n", StandardCharsets.UTF_8);
            boolean pelanggaranDitolak = false;
            try {
                new FileRuangKerjaRepository(berkas);
            } catch (BerkasRusakException kesalahan) {
                pelanggaranDitolak = true;
            }
            benar = sampahDitolak && dicadangkan && terpotongDitolak && pelanggaranDitolak;
        } catch (IOException kesalahan) {
            pesan = kesalahan.getMessage();
        } finally {
            hapusBerkasUji(berkas);
            hapusBerkasUji(cadangan);
        }
        lapor("T-22", "Berkas rusak ditolak dengan pesan dan dicadangkan", benar, pesan);
    }

    private static void ujiT23KasusTepiBerkas() {
        Path berkas = null;
        String pesan = "";
        boolean benar = false;
        try {
            berkas = Files.createTempFile("duelivra-uji", ".txt");
            LocalDate target = LocalDate.now().plusDays(30);

            // (a) Pemisah, backslash, enter, dan emoji (pasangan surrogate) harus kembali persis sama.
            String judulKhusus = "A | B \\ C\nbaris dua \uD83C\uDF93";
            FileRuangKerjaRepository repo = FileRuangKerjaRepository.mulaiKosong(berkas);
            Proyek proyek = new Proyek("PROJ1", "Kepanitiaan", "Divisi", target);
            proyek.tambahTugas(new TugasBiasa("TGS-001", judulKhusus, LocalDate.now().plusDays(6), 2, 1.5));
            repo.simpan(proyek);
            repo.simpanSemua();
            FileRuangKerjaRepository dimuat = new FileRuangKerjaRepository(berkas);
            boolean judulSama = judulKhusus.equals(dimuat.cari("PROJ1").getDaftarTugas().get(0).getJudul());

            // (b) Berkas yang diawali BOM, seperti hasil simpan ulang Notepad, tetap terbaca.
            Files.writeString(berkas, "\uFEFFDUELIVRA|1\nRUANG|PROYEK|PROJ1|Kepanitiaan|Divisi|" + target + "\n",
                    StandardCharsets.UTF_8);
            boolean bomTerbaca = new FileRuangKerjaRepository(berkas).semua().size() == 1;

            // (c) Anggota harus merujuk kontak yang ada di berkas.
            Files.writeString(berkas, "DUELIVRA|1\nKONTAK|P-01|Ani\n"
                    + "RUANG|PROYEK|PROJ1|Kepanitiaan|Divisi|" + target + "\n"
                    + "TUGAS|KELOMPOK|TGS-001|Laporan|" + LocalDate.now().plusDays(6) + "|3|1.0|BELUM_DIKERJAKAN|\n"
                    + "ANGGOTA|P-99|0\n", StandardCharsets.UTF_8);
            boolean anggotaDitolak = false;
            try {
                new FileRuangKerjaRepository(berkas);
            } catch (BerkasRusakException kesalahan) {
                anggotaDitolak = kesalahan.getMessage().startsWith("Baris 5");
                pesan = kesalahan.getMessage();
            }
            benar = judulSama && bomTerbaca && anggotaDitolak;
            if (!benar) {
                pesan = "judul sama " + judulSama + ", BOM terbaca " + bomTerbaca + ", anggota ditolak " + anggotaDitolak
                        + (pesan.isEmpty() ? "" : " (" + pesan + ")");
            }
        } catch (TodoException | IOException kesalahan) {
            pesan = kesalahan.getMessage();
        } finally {
            hapusBerkasUji(berkas);
        }
        lapor("T-23", "Karakter khusus, BOM, dan anggota tak dikenal di berkas", benar, pesan);
    }

    private static void ujiT24KapasitasDenganTugasSelesai() {
        Path berkas = null;
        String pesan = "";
        boolean benar = false;
        try {
            berkas = Files.createTempFile("duelivra-t24", ".txt");
            Files.delete(berkas);
            FileRuangKerjaRepository repo = new FileRuangKerjaRepository(berkas);
            MataKuliah mk = new MataKuliah("MK1", "Matkul 1 SKS", 1, "Dosen");
            repo.simpan(mk);
            TugasService layanan = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());

            LocalDate lusa = LocalDate.now().plusDays(2);
            layanan.tambahTugas("MK1", new TugasBiasa("TGS-001", "Tugas 1", lusa, 3, 1));
            layanan.tambahTugas("MK1", new TugasBiasa("TGS-002", "Tugas 2", lusa.plusDays(1), 3, 1));
            layanan.selesaikanTugas("MK1", "TGS-001");
            layanan.tambahTugas("MK1", new TugasBiasa("TGS-003", "Tugas 3", lusa.plusDays(2), 3, 1));

            boolean batalkanDitolak = false;
            try {
                layanan.batalkanSelesai("MK1", "TGS-001");
            } catch (BatasTugasTerlampauiException kesalahan) {
                batalkanDitolak = true;
            }
            boolean aktifTetapDua = mk.hitungTugasAktif() == 2 && mk.cariTugas("TGS-001").isSelesai();

            // Hapus tugas selesai saat kuota aktif penuh (2/2), lalu undo harus tetap berhasil.
            layanan.hapusTugas("MK1", "TGS-001");
            layanan.undo();
            boolean undoHapusSelesai = mk.cariTugas("TGS-001") != null && mk.cariTugas("TGS-001").isSelesai();

            // Urutan [aktif, aktif, selesai] disimpan lalu dimuat ulang harus tetap valid.
            repo.simpanSemua();
            FileRuangKerjaRepository dimuat = new FileRuangKerjaRepository(berkas);
            RuangKerja mkDimuat = dimuat.cari("MK1");
            boolean muatUlangValid = mkDimuat.getDaftarTugas().size() == 3 && mkDimuat.hitungTugasAktif() == 2;

            benar = batalkanDitolak && aktifTetapDua && undoHapusSelesai && muatUlangValid;
            pesan = "batalkanDitolak=" + batalkanDitolak + ", undoHapus=" + undoHapusSelesai
                    + ", muatUlang=" + muatUlangValid;
        } catch (TodoException | IOException kesalahan) {
            pesan = kesalahan.getMessage();
        } finally {
            hapusBerkasUji(berkas);
        }
        lapor("T-24", "Kapasitas ruang kerja menjaga batalkanSelesai, undo hapus, dan muat ulang", benar, pesan);
    }

    private static void ujiT25SelesaiGandaDanKunciAnggota() {
        TugasService layanan = serviceBaru();
        MataKuliah mk = new MataKuliah("PBO", "PBO", 3, "Dosen");
        layanan.buatRuangKerja(mk);
        boolean selesaiGandaDitolak = false;
        boolean bagianTerkunci = false;
        String pesan = "";
        try {
            layanan.tambahTugas("PBO", new TugasBerulang("TGS-001", "Rutin", LocalDate.now().plusDays(3), 3, 1, 7));
            layanan.selesaikanTugas("PBO", "TGS-001");
            try {
                layanan.selesaikanTugas("PBO", "TGS-001");
            } catch (InputTidakValidException kesalahan) {
                selesaiGandaDitolak = true;
            }

            TugasKelompok kelompok = new TugasKelompok("TGS-010", "Kelompok", LocalDate.now().plusDays(5), 3, 2);
            kelompok.tambahAnggota(new Pengguna("P-01", "Ani"));
            kelompok.tambahAnggota(new Pengguna("P-02", "Budi"));
            layanan.tambahTugas("PBO", kelompok);
            layanan.tandaiBagianSelesai("PBO", "TGS-010", "P-01");
            layanan.tandaiBagianSelesai("PBO", "TGS-010", "P-02");
            layanan.selesaikanTugas("PBO", "TGS-010");
            try {
                layanan.tandaiBagianSelesai("PBO", "TGS-010", "P-01");
            } catch (InputTidakValidException kesalahan) {
                bagianTerkunci = true;
            }
            boolean jumlahTugasAman = mk.getDaftarTugas().size() == 3;
            pesan = "selesaiGanda=" + selesaiGandaDitolak + ", bagianTerkunci=" + bagianTerkunci;
            lapor("T-25", "Tugas selesai menolak selesai ulang dan tandai bagian anggota",
                    selesaiGandaDitolak && bagianTerkunci && jumlahTugasAman, pesan);
            return;
        } catch (TodoException kesalahan) {
            pesan = kesalahan.getMessage();
        }
        lapor("T-25", "Tugas selesai menolak selesai ulang dan tandai bagian anggota", false, pesan);
    }

    private static void ujiT26IdPenggunaSeragam() {
        Path berkas = null;
        String pesan = "";
        boolean benar = false;
        try {
            Pengguna ani = new Pengguna(" p-01 ", "Ani");
            boolean idSeragam = "P-01".equals(ani.getId()) && ani.equals(new Pengguna("P-01", "Lain"));

            berkas = Files.createTempFile("duelivra-t26", ".txt");
            LocalDate target = LocalDate.now().plusDays(10);
            Files.writeString(berkas, "DUELIVRA|1\nKONTAK|P-01|Ani\nKONTAK|p-02|Budi\n"
                    + "RUANG|PROYEK|PROJ1|Proyek|Desc|" + target + "\n"
                    + "TUGAS|KELOMPOK|TGS-001|Kelompok|" + LocalDate.now().plusDays(4) + "|3|1.0|BELUM_DIKERJAKAN|\n"
                    + "ANGGOTA|p-01|0\nANGGOTA| P-02 |1\n", StandardCharsets.UTF_8);
            FileRuangKerjaRepository dimuat = new FileRuangKerjaRepository(berkas);
            TugasKelompok kelompok = (TugasKelompok) dimuat.cari("PROJ1").cariTugas("TGS-001");
            boolean anggotaMuat = kelompok.getAnggota().size() == 2
                    && !kelompok.isBagianSelesai("p-01")
                    && kelompok.isBagianSelesai("P-02");

            benar = idSeragam && anggotaMuat;
            pesan = "idSeragam=" + idSeragam + ", anggotaMuat=" + anggotaMuat;
        } catch (TodoException | IOException kesalahan) {
            pesan = kesalahan.getMessage();
        } finally {
            hapusBerkasUji(berkas);
        }
        lapor("T-26", "ID pengguna diseragamkan uppercase saat dibuat dan dimuat", benar, pesan);
    }

    private static void ujiT27AnggotaKelompokDinamis() {
        Path berkas = null;
        String pesan = "";
        boolean benar = false;
        try {
            berkas = Files.createTempFile("duelivra-t27", ".txt");
            Files.delete(berkas);
            FileRuangKerjaRepository repo = new FileRuangKerjaRepository(berkas);
            List<Pengguna> kontakAwal = service.DataContoh.buatKontak();
            repo.pasangKontak(kontakAwal);
            service.DataContoh.isi(repo, kontakAwal);
            TugasService layanan = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());

            Pengguna citra = layanan.tambahKontak("Citra");
            boolean idCitraBenar = "P-04".equals(citra.getId()) && "Citra".equals(citra.getNama());
            boolean kontakKosongDitolak = false;
            try {
                layanan.tambahKontak("   ");
            } catch (InputTidakValidException kesalahan) {
                kontakKosongDitolak = true;
            }
            boolean kontakGandaDitolak = false;
            try {
                layanan.tambahKontak("citra");
            } catch (InputTidakValidException kesalahan) {
                kontakGandaDitolak = true;
            }

            TugasKelompok kelompok = (TugasKelompok) layanan.ambilTugas("PBO", "TGS-003");
            Pengguna dina = layanan.tambahAnggotaTugas("PBO", "TGS-003", "Dina");
            boolean tambahBaruOk = "P-05".equals(dina.getId())
                    && kelompok.getAnggota().size() == 4
                    && layanan.semuaKontak().size() == 5;
            layanan.undo();
            boolean undoTambahOk = kelompok.getAnggota().size() == 3 && !kelompok.getAnggota().contains(dina);
            layanan.redo();
            boolean redoTambahOk = kelompok.getAnggota().size() == 4 && kelompok.getAnggota().contains(dina);

            boolean duplikatDiTugasDitolak = false;
            try {
                layanan.tambahAnggotaTugas("PBO", "TGS-003", "dina");
            } catch (InputTidakValidException kesalahan) {
                duplikatDiTugasDitolak = true;
            }
            Pengguna citraMasuk = layanan.tambahAnggotaTugas("PBO", "TGS-003", "citra");
            boolean pakaiKontakAda = "P-04".equals(citraMasuk.getId())
                    && layanan.semuaKontak().size() == 5
                    && kelompok.getAnggota().size() == 5;

            layanan.tandaiBagianSelesai("PBO", "TGS-003", dina.getId());
            layanan.hapusAnggotaTugas("PBO", "TGS-003", dina.getId());
            boolean keluarOk = kelompok.getAnggota().size() == 4 && !kelompok.isBagianSelesai(dina.getId());
            layanan.undo();
            boolean undoKeluarOk = kelompok.getAnggota().size() == 5 && kelompok.isBagianSelesai(dina.getId());

            TugasKelompok minimal = new TugasKelompok("TGS-099", "Kelompok dua", LocalDate.now().plusDays(5), 2, 1);
            minimal.tambahAnggota(layanan.semuaKontak().get(0));
            minimal.tambahAnggota(layanan.semuaKontak().get(1));
            layanan.tambahTugas("PBO", minimal);
            boolean batasMinimalDitolak = false;
            try {
                layanan.hapusAnggotaTugas("PBO", "TGS-099", "P-02");
            } catch (InputTidakValidException kesalahan) {
                batasMinimalDitolak = true;
            }

            layanan.tandaiBagianSelesai("PBO", "TGS-003", "P-02");
            layanan.ubahNamaKontak("P-02", "fabian");
            boolean ubahKapitalSendiriOk = "fabian".equals(kelompok.cariAnggota("P-02").getNama())
                    && kelompok.isBagianSelesai("P-02");
            layanan.ubahNamaKontak("P-02", "Fabian");
            boolean ubahNamaDiterapkan = "Fabian".equals(kelompok.cariAnggota("P-02").getNama())
                    && kelompok.isBagianSelesai("P-01") && kelompok.isBagianSelesai("P-02");

            boolean gantiNamaBentrokDitolak = false;
            try {
                layanan.ubahNamaKontak("P-02", "Saya");
            } catch (InputTidakValidException kesalahan) {
                gantiNamaBentrokDitolak = true;
            }

            repo.simpanSemua();
            FileRuangKerjaRepository dimuat = new FileRuangKerjaRepository(berkas);
            TugasKelompok kelompokDimuat = (TugasKelompok) dimuat.cari("PBO").cariTugas("TGS-003");
            boolean berkasSesuai = dimuat.getKontak().size() == 5
                    && kelompokDimuat.getAnggota().size() == 5
                    && "Fabian".equals(kelompokDimuat.cariAnggota("P-02").getNama())
                    && "Citra".equals(kelompokDimuat.cariAnggota("P-04").getNama())
                    && "Dina".equals(kelompokDimuat.cariAnggota("P-05").getNama())
                    && kelompokDimuat.isBagianSelesai("P-02")
                    && kelompokDimuat.isBagianSelesai("P-05");

            benar = idCitraBenar && kontakKosongDitolak && kontakGandaDitolak
                    && tambahBaruOk && undoTambahOk && redoTambahOk && duplikatDiTugasDitolak && pakaiKontakAda
                    && keluarOk && undoKeluarOk && batasMinimalDitolak
                    && ubahKapitalSendiriOk && ubahNamaDiterapkan && gantiNamaBentrokDitolak && berkasSesuai;
            pesan = "kontak=" + dimuat.getKontak().size() + ", anggota=" + kelompokDimuat.getAnggota().size()
                    + ", berkas=" + berkasSesuai;
        } catch (TodoException | IOException kesalahan) {
            pesan = kesalahan.getMessage();
        } finally {
            hapusBerkasUji(berkas);
        }
        lapor("T-27", "Tambah anggota baru, ganti nama anggota, keluarkan, undo/redo, dan simpan berkas",
                benar, pesan);
    }

    /** Ringkasan seluruh data dalam satu teks supaya hasil simpan dan muat bisa dibandingkan utuh. */
    private static String ringkasData(List<RuangKerja> daftarRuangKerja, List<Pengguna> kontak) {
        StringBuilder hasil = new StringBuilder();
        for (Pengguna pengguna : kontak) {
            hasil.append("K ").append(pengguna.getId()).append(' ').append(pengguna.getNama()).append('\n');
        }
        for (RuangKerja ruangKerja : daftarRuangKerja) {
            hasil.append("R ").append(ruangKerja.getKodeJenis()).append(' ').append(ruangKerja.getKode())
                    .append(' ').append(ruangKerja.tampilkanInfo()).append('\n');
            for (Tugas tugas : ruangKerja.getDaftarTugas()) {
                hasil.append("T ").append(tugas.getId()).append(' ').append(tugas.getKodeJenis()).append(' ')
                        .append(tugas.getJenis()).append(' ').append(tugas.getJudul()).append(' ')
                        .append(tugas.getDeadline()).append(' ').append(tugas.getBobot()).append(' ')
                        .append(tugas.getEstimasiJam()).append(' ').append(tugas.getStatus()).append('\n');
                for (Subtask subtask : tugas.getDaftarSubtask()) {
                    hasil.append("S ").append(subtask).append('\n');
                }
                if (tugas instanceof TugasKelompok) {
                    TugasKelompok kelompok = (TugasKelompok) tugas;
                    for (Pengguna anggota : kelompok.getAnggota()) {
                        hasil.append("A ").append(anggota.getId()).append(' ')
                                .append(kelompok.isBagianSelesai(anggota.getId())).append('\n');
                    }
                }
                for (RiwayatStatus riwayat : tugas.getRiwayat()) {
                    hasil.append("H ").append(riwayat.getWaktu()).append(' ').append(riwayat.getKeterangan()).append('\n');
                }
            }
        }
        return hasil.toString();
    }

    private static void hapusBerkasUji(Path berkas) {
        if (berkas == null) {
            return;
        }
        try {
            Files.deleteIfExists(berkas);
        } catch (IOException diabaikan) {
            // Berkas sementara yang tertinggal tidak memengaruhi hasil uji.
        }
    }

    private static TugasService serviceBaru() {
        return new TugasService(new MemoriRuangKerjaRepository(), new RiwayatAksi(), new AnalisisBeban());
    }

    private static void lapor(String kode, String judul, boolean lulusUji, String detail) {
        if (lulusUji) {
            lulus++;
            System.out.println("[LULUS] " + kode + " " + judul + (detail.isEmpty() ? "" : " | " + detail));
        } else {
            gagal++;
            catatanGagal.add(kode + " " + judul + " | " + detail);
            System.out.println("[GAGAL] " + kode + " " + judul + " | " + detail);
        }
    }
}
