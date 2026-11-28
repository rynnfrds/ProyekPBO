package repository;

import exception.InputTidakValidException;
import exception.RuangKerjaTidakDitemukanException;
import model.RuangKerja;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Penyimpanan sementara di memori, cukup untuk satu sesi penggunaan. */
public final class MemoriRuangKerjaRepository implements RuangKerjaRepository {

    private final Map<String, RuangKerja> data = new LinkedHashMap<>();

    @Override
    public void simpan(RuangKerja ruangKerja) {
        if (ruangKerja == null) {
            throw new InputTidakValidException("Ruang kerja yang disimpan tidak boleh kosong.");
        }
        if (data.containsKey(ruangKerja.getKode())) {
            throw new InputTidakValidException(
                    "Kode ruang kerja " + ruangKerja.getKode() + " sudah dipakai, pakai kode lain.");
        }
        data.put(ruangKerja.getKode(), ruangKerja);
    }

    @Override
    public RuangKerja cari(String kode) throws RuangKerjaTidakDitemukanException {
        if (kode == null) {
            throw new RuangKerjaTidakDitemukanException("Kode ruang kerja tidak boleh kosong.");
        }
        RuangKerja ruangKerja = data.get(kode.trim().toUpperCase());
        if (ruangKerja == null) {
            throw new RuangKerjaTidakDitemukanException(
                    "Ruang kerja dengan kode " + kode + " tidak ditemukan.");
        }
        return ruangKerja;
    }

    @Override
    public List<RuangKerja> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean hapus(String kode) {
        if (kode == null) {
            return false;
        }
        return data.remove(kode.trim().toUpperCase()) != null;
    }
}
