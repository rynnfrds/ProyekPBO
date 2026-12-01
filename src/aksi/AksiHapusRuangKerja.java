package aksi;

import exception.TodoException;
import model.RuangKerja;
import repository.RuangKerjaRepository;

/**
 * Menghapus ruang kerja dari repository. Objek yang dihapus disimpan supaya
 * pembatalan mengembalikan ruang kerja yang sama beserta seluruh tugasnya.
 */
public final class AksiHapusRuangKerja implements Aksi {

    private final RuangKerjaRepository repo;
    private final String kode;
    private RuangKerja ruangKerjaTerhapus;

    public AksiHapusRuangKerja(RuangKerjaRepository repo, String kode) {
        this.repo = repo;
        this.kode = kode;
    }

    @Override
    public void jalankan() throws TodoException {
        RuangKerja ruangKerja = repo.cari(kode);
        repo.hapus(ruangKerja.getKode());
        ruangKerjaTerhapus = ruangKerja;
    }

    @Override
    public void batalkan() {
        if (ruangKerjaTerhapus != null) {
            repo.simpan(ruangKerjaTerhapus);
        }
    }

    @Override
    public String getDeskripsi() {
        String nama = ruangKerjaTerhapus == null ? kode : ruangKerjaTerhapus.getNama();
        return "Hapus ruang kerja \"" + nama + "\"";
    }
}
