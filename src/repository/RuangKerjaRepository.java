package repository;

import exception.RuangKerjaTidakDitemukanException;
import model.Pengguna;
import model.RuangKerja;

import java.util.List;

/**
 * kontrak untuk menyimpan ruang kerja. service memakai interface ini, jadi
 * penyimpanan memori bisa diganti dengan penyimpanan berkas tanpa mengubah service.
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
