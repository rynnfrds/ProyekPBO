package model;

/**
 * Kontrak untuk objek yang bisa memberi tahu pengguna bahwa ada yang mendesak.
 * Dipakai untuk bar peringatan di menu utama.
 */
public interface Pengingat {

    boolean perluDiingatkan();

    String pesanPengingat();
}
