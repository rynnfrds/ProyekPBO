package exception;

/** kesalahan input pengguna, bertipe unchecked karena artinya isian form salah. */
public final class InputTidakValidException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InputTidakValidException(String pesan) {
        super(pesan);
    }
}
