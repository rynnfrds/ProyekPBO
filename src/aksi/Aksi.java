package aksi;

import exception.TodoException;

/**
 * satu perubahan yang bisa membatalkan dirinya sendiri.
 * semua aksi dibuat di luar, lalu dijalankan lewat {@link RiwayatAksi}.
 */
public interface Aksi {

    void jalankan() throws TodoException;

    void batalkan() throws TodoException;

    String getDeskripsi();
}
