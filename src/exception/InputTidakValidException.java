package exception;

/** Kesalahan input pengguna, bertipe unchecked karena berarti isian form yang salah. */
public final class InputTidakValidException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InputTidakValidException(String pesan) {
        super(pesan);
    }
}
