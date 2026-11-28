package exception;

/**
 * Induk seluruh kesalahan aturan bisnis aplikasi.
 * Bertipe checked supaya pemanggil wajib menanganinya di lapisan tampilan.
 */
public class TodoException extends Exception {

    private static final long serialVersionUID = 1L;

    public TodoException(String pesan) {
        super(pesan);
    }
}
