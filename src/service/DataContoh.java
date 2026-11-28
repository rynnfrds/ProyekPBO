package service;

import exception.TodoException;
import model.Konstanta;
import model.MataKuliah;
import model.Pengguna;
import model.Proyek;
import model.RuangKerja;
import model.Tugas;
import model.TugasBiasa;
import model.TugasBerulang;
import model.TugasKelompok;
import repository.RuangKerjaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Data contoh yang dimuat saat aplikasi dibuka supaya demo langsung terisi.
 * Sengaja tidak lewat RiwayatAksi agar tumpukan undo mulai dari kosong.
 */
public final class DataContoh {

    private DataContoh() {
        throw new IllegalStateException("Class data contoh tidak untuk diinstansiasi.");
    }

    public static List<Pengguna> buatKontak() {
        return new ArrayList<>(Arrays.asList(
                new Pengguna("P-01", "Saya"),
                new Pengguna("P-02", "Anggota A"),
                new Pengguna("P-03", "Anggota B")));
    }

    public static void isi(RuangKerjaRepository repo, List<Pengguna> kontak) throws TodoException {
        LocalDate hariIni = LocalDate.now();

        MataKuliah pbo = new MataKuliah("PBO", "Pemrograman Berorientasi Objek", 3, "Dr. Noor Falih");
        MataKuliah basdat = new MataKuliah("BASDAT", "Basis Data", 2, "Dr. Desta Sandya Prasvita");
        Proyek compfest = new Proyek("PROJ1", "Kepanitiaan CompFest",
                "Divisi acara, menyiapkan rundown dan sponsor", hariIni.plusDays(30));

        repo.simpan(pbo);
        repo.simpan(basdat);
        repo.simpan(compfest);

        Tugas laporan = new TugasBiasa("TGS-001", "Laporan praktikum 12", hariIni.plusDays(2), 4, 3);
        laporan.tambahSubtask("Tulis bagian analisis", hariIni.plusDays(1));
        laporan.tambahSubtask("Rapikan screenshot", hariIni.plusDays(2));
        // Satu bagian sudah dicentang supaya progres subtask langsung terlihat.
        laporan.ubahStatusSubtask(0, true);
        pbo.tambahTugas(laporan);

        Tugas rutin = new TugasBerulang("TGS-002", "Laporan praktikum mingguan", hariIni.plusDays(5), 3, 2, 7);
        pbo.tambahTugas(rutin);

        TugasKelompok proyekAkhir = new TugasKelompok("TGS-003", "Proyek akhir UAS PBO", hariIni.plusDays(20), 5, 12);
        proyekAkhir.tambahAnggota(kontak.get(0));
        proyekAkhir.tambahAnggota(kontak.get(1));
        proyekAkhir.tambahAnggota(kontak.get(2));
        proyekAkhir.tandaiBagianSelesai(kontak.get(0).getId());
        pbo.tambahTugas(proyekAkhir);

        Tugas kuis = new TugasBiasa("TGS-004", "Kuis 2 (deadline lewat)", hariIni.minusDays(1), 3, 1);
        pbo.tambahTugas(kuis);

        // Satu tugas diselesaikan lebih dulu supaya progres ruang kerja tidak nol saat demo.
        Tugas diskusi = new TugasBiasa("TGS-011", "Diskusi kelompok pekan lalu", hariIni.minusDays(4), 2, 1);
        diskusi.tandaiSelesai();
        pbo.tambahTugas(diskusi);

        Tugas erd = new TugasBiasa("TGS-005", "ERD perpustakaan", hariIni.plusDays(3), 3, 2);
        erd.mulaiKerjakan();
        basdat.tambahTugas(erd);

        Tugas latihanSql = new TugasBiasa("TGS-006", "Latihan soal SQL", hariIni.plusDays(3), 2, 1);
        latihanSql.tandaiSelesai();
        basdat.tambahTugas(latihanSql);

        Tugas proposal = new TugasBiasa("TGS-007", "Susun proposal sponsor", hariIni.plusDays(3), 4, 4);
        proposal.tambahSubtask("Daftar sponsor", hariIni.plusDays(2));
        compfest.tambahTugas(proposal);
        compfest.tambahTugas(new TugasBiasa("TGS-008", "Rapat divisi acara", hariIni.plusDays(3), 2, 2));
        compfest.tambahTugas(new TugasBiasa("TGS-009", "Desain poster acara", hariIni.plusDays(4), 3, 3));
        compfest.tambahTugas(new TugasBiasa("TGS-010", "Konfirmasi venue", hariIni.plusDays(1), 3, 1));
    }

    /** Ringkasan singkat untuk ditampilkan di awal, boleh dibuang kalau tidak perlu. */
    public static String ringkas(List<RuangKerja> daftar) {
        int totalTugas = 0;
        for (RuangKerja ruangKerja : daftar) {
            totalTugas += ruangKerja.getDaftarTugas().size();
        }
        return daftar.size() + " ruang kerja, " + totalTugas + " tugas, batas "
                + Konstanta.BATAS_DEADLINE_PER_HARI + " deadline per hari.";
    }
}
