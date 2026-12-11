package model;

import exception.InputTidakValidException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Pemilik akun sekaligus anggota tugas kelompok pada aplikasi ini. */
public final class Pengguna {

    private final String id;
    private String nama;
    private final List<RuangKerja> daftarRuangKerja = new ArrayList<>();

    public Pengguna(String id, String nama) {
        if (id == null || id.isBlank()) {
            throw new InputTidakValidException("ID pengguna wajib diisi.");
        }
        this.id = id.trim().toUpperCase();
        setNama(nama);
    }

    public void setNama(String namaBaru) {
        if (namaBaru == null || namaBaru.isBlank()) {
            throw new InputTidakValidException("Nama pengguna wajib diisi.");
        }
        this.nama = namaBaru.trim();
    }

    public void tambahRuangKerja(RuangKerja ruangKerja) {
        if (ruangKerja == null) {
            throw new InputTidakValidException("Ruang kerja yang ditambahkan tidak boleh kosong.");
        }
        if (!daftarRuangKerja.contains(ruangKerja)) {
            daftarRuangKerja.add(ruangKerja);
        }
    }

    public void hapusRuangKerja(RuangKerja ruangKerja) {
        daftarRuangKerja.remove(ruangKerja);
    }

    public List<RuangKerja> getDaftarRuangKerja() {
        return Collections.unmodifiableList(new ArrayList<>(daftarRuangKerja));
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public boolean equals(Object lain) {
        if (this == lain) {
            return true;
        }
        if (!(lain instanceof Pengguna)) {
            return false;
        }
        Pengguna penggunaLain = (Pengguna) lain;
        return Objects.equals(id, penggunaLain.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
