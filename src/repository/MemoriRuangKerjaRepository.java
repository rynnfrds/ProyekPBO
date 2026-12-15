package repository;

import exception.InputTidakValidException;
import exception.RuangKerjaTidakDitemukanException;
import model.Pengguna;
import model.RuangKerja;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** penyimpanan sementara di memori, cukup untuk satu sesi penggunaan. */
public final class MemoriRuangKerjaRepository implements RuangKerjaRepository {

    private final Map<String, RuangKerja> data = new LinkedHashMap<>();
    private final List<Pengguna> kontak = new ArrayList<>();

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

    @Override
    public List<Pengguna> semuaKontak() {
        return new ArrayList<>(kontak);
    }

    @Override
    public void simpanKontak(Pengguna pengguna) {
        if (pengguna == null) {
            throw new InputTidakValidException("Kontak tidak boleh kosong.");
        }
        if (kontak.contains(pengguna)) {
            throw new InputTidakValidException("ID anggota " + pengguna.getId() + " sudah dipakai.");
        }
        kontak.add(pengguna);
    }

    @Override
    public void pasangKontak(List<Pengguna> kontakBaru) {
        if (kontakBaru == null) {
            throw new InputTidakValidException("Daftar kontak tidak boleh kosong.");
        }
        kontak.clear();
        for (Pengguna pengguna : kontakBaru) {
            if (pengguna != null && !kontak.contains(pengguna)) {
                kontak.add(pengguna);
            }
        }
    }
}
