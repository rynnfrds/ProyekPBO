package repository;

import exception.BerkasRusakException;
import exception.GagalMenyimpanException;
import exception.InputTidakValidException;
import exception.RuangKerjaTidakDitemukanException;
import model.Pengguna;
import model.RuangKerja;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * penyimpanan ruang kerja yang tetap ada setelah aplikasi ditutup. data dikelola
 * penyimpanan memori di dalam class ini. class ini hanya menangani baca dan tulis
 * berkas.
 */
public final class FileRuangKerjaRepository implements RuangKerjaRepository, Penyimpan {

    private static final DateTimeFormatter CAP_WAKTU_CADANGAN = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final Path berkas;
    private final RuangKerjaRepository memori = new MemoriRuangKerjaRepository();
    private final boolean dimuatDariBerkas;

    /** membaca isi berkas kalau berkasnya ada; kalau belum, repository mulai kosong. */
    public FileRuangKerjaRepository(Path berkas) throws BerkasRusakException {
        this(berkas, true);
    }

    private FileRuangKerjaRepository(Path berkas, boolean muat) throws BerkasRusakException {
        if (berkas == null) {
            throw new InputTidakValidException("Lokasi berkas simpanan wajib diisi.");
        }
        this.berkas = berkas;
        this.dimuatDariBerkas = muat && Files.exists(berkas);
        if (dimuatDariBerkas) {
            muat();
        }
    }

    /** mulai kosong tanpa membaca berkas; dipakai kalau berkas rusak dan gagal dicadangkan. */
    public static FileRuangKerjaRepository mulaiKosong(Path berkas) {
        try {
            return new FileRuangKerjaRepository(berkas, false);
        } catch (BerkasRusakException tidakMungkin) {
            throw new IllegalStateException(tidakMungkin);
        }
    }

    private void muat() throws BerkasRusakException {
        List<RuangKerja> daftar = new ArrayList<>();
        List<Pengguna> kontakDimuat = new ArrayList<>();
        try (BufferedReader pembaca = Files.newBufferedReader(berkas, StandardCharsets.UTF_8)) {
            FormatBerkas.baca(pembaca, kontakDimuat, daftar);
        } catch (IOException gagalBaca) {
            throw new BerkasRusakException("Berkas " + berkas + " tidak bisa dibaca: " + gagalBaca.getMessage());
        }
        memori.pasangKontak(kontakDimuat);
        for (RuangKerja ruangKerja : daftar) {
            memori.simpan(ruangKerja);
        }
    }

    /**
     * data ditulis ke berkas sementara dulu, lalu dipindahkan. dengan cara ini,
     * berkas lama tetap utuh kalau penulisan terhenti di tengah jalan.
     */
    @Override
    public void simpanSemua() throws GagalMenyimpanException {
        Path sementara = berkas.resolveSibling(berkas.getFileName() + ".tmp");
        try {
            Path folder = berkas.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            try (BufferedWriter penulis = Files.newBufferedWriter(sementara, StandardCharsets.UTF_8)) {
                FormatBerkas.tulis(penulis, memori.semuaKontak(), memori.semua());
            }
            Files.move(sementara, berkas, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException gagalTulis) {
            try {
                Files.deleteIfExists(sementara);
            } catch (IOException diabaikan) {
                // pembersihan berkas sementara gagal, tapi kesalahan simpan utama tetap dilaporkan.
            }
            // nama class penyebab ikut ditampilkan karena beberapa pesan IOException hanya berisi path.
            throw new GagalMenyimpanException("Data gagal disimpan ke " + berkas + ". Penyebab: "
                    + gagalTulis.getClass().getSimpleName() + " (" + gagalTulis.getMessage() + ").");
        }
    }

    /** mengganti nama berkas rusak menjadi cadangan supaya isinya tidak tertimpa saat penyimpanan berikutnya. */
    public static Path cadangkanBerkasRusak(Path berkas) throws IOException {
        String nama = berkas.getFileName().toString();
        int titik = nama.lastIndexOf('.');
        String dasar = titik > 0 ? nama.substring(0, titik) : nama;
        String cap = LocalDateTime.now().format(CAP_WAKTU_CADANGAN);
        Path cadangan = berkas.resolveSibling(dasar + ".rusak-" + cap + ".txt");
        int urutan = 2;
        while (Files.exists(cadangan)) {
            cadangan = berkas.resolveSibling(dasar + ".rusak-" + cap + "-" + urutan + ".txt");
            urutan++;
        }
        return Files.move(berkas, cadangan);
    }

    public boolean isDimuatDariBerkas() {
        return dimuatDariBerkas;
    }

    public Path getBerkas() {
        return berkas;
    }

    public List<Pengguna> getKontak() {
        return Collections.unmodifiableList(memori.semuaKontak());
    }

    @Override
    public List<Pengguna> semuaKontak() {
        return memori.semuaKontak();
    }

    @Override
    public void simpanKontak(Pengguna pengguna) {
        memori.simpanKontak(pengguna);
    }

    @Override
    public void pasangKontak(List<Pengguna> kontakBaru) {
        memori.pasangKontak(kontakBaru);
    }

    @Override
    public void simpan(RuangKerja ruangKerja) {
        memori.simpan(ruangKerja);
    }

    @Override
    public RuangKerja cari(String kode) throws RuangKerjaTidakDitemukanException {
        return memori.cari(kode);
    }

    @Override
    public List<RuangKerja> semua() {
        return memori.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return memori.hapus(kode);
    }
}
