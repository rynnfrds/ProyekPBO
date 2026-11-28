package aksi;

import exception.TodoException;

/**
 * Satu perubahan yang tahu cara membatalkan dirinya sendiri.
 * Semua aksi dibuat di luar lalu dijalankan lewat {@link RiwayatAksi}.
 */
public interface Aksi {

    void jalankan() throws TodoException;

    void batalkan() throws TodoException;

    String getDeskripsi();
}
