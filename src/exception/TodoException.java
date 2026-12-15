package exception;

/**
 * induk untuk semua kesalahan aturan bisnis aplikasi.
 * bertipe checked supaya pemanggil harus menanganinya di bagian tampilan.
 */
public class TodoException extends Exception {

    private static final long serialVersionUID = 1L;

    public TodoException(String pesan) {
        super(pesan);
    }
}
