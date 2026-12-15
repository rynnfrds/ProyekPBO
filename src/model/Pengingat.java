package model;

/**
 * kontrak untuk objek yang bisa memberi tahu pengguna kalau ada hal mendesak.
 * dipakai untuk bar peringatan di menu utama.
 */
public interface Pengingat {

    boolean perluDiingatkan();

    String pesanPengingat();
}
