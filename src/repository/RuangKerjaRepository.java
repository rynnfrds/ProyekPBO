package repository;

import exception.RuangKerjaTidakDitemukanException;
import model.Pengguna;
import model.RuangKerja;

import java.util.List;

/**
 * Kontrak penyimpanan ruang kerja. Service hanya bergantung pada interface ini,
 * sehingga penyimpanan memori bisa diganti penyimpanan file tanpa mengubah service.
 */
public interface RuangKerjaRepository {

    void simpan(RuangKerja ruangKerja);

    RuangKerja cari(String kode) throws RuangKerjaTidakDitemukanException;

    List<RuangKerja> semua();

    boolean hapus(String kode);

    List<Pengguna> semuaKontak();

    void simpanKontak(Pengguna pengguna);

    void pasangKontak(List<Pengguna> kontakBaru);
}
