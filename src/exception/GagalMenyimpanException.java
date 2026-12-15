package exception;

/** dilempar saat data gagal disimpan ke berkas, misalnya karena folder tidak bisa ditulisi. */
public final class GagalMenyimpanException extends TodoException {

    private static final long serialVersionUID = 1L;

    public GagalMenyimpanException(String pesan) {
        super(pesan);
    }
}
