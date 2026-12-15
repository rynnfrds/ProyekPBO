package aksi;

import exception.TodoException;
import model.RuangKerja;
import repository.RuangKerjaRepository;

/**
 * menghapus ruang kerja dari repository. objeknya disimpan supaya saat undo,
 * ruang kerja yang sama beserta semua tugasnya bisa dikembalikan.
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
    public void batalkan() throws TodoException {
        if (ruangKerjaTerhapus == null) {
            return;
        }
        // kode bisa saja sudah dipakai ruang kerja baru setelah dihapus, jadi cek dulu sebelum repository memberi error input.
        String kodeTerhapus = ruangKerjaTerhapus.getKode();
        for (RuangKerja ruangKerja : repo.semua()) {
            if (ruangKerja.getKode().equals(kodeTerhapus)) {
                throw new TodoException("Kode " + kodeTerhapus
                        + " sudah dipakai ruang kerja lain, undo tidak bisa dilakukan.");
            }
        }
        repo.simpan(ruangKerjaTerhapus);
    }

    @Override
    public String getDeskripsi() {
        String nama = ruangKerjaTerhapus == null ? kode : ruangKerjaTerhapus.getNama();
        return "Hapus ruang kerja \"" + nama + "\"";
    }
}
