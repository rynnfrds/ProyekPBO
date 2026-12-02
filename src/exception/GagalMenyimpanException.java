package exception;

/** Dilempar saat data gagal ditulis ke berkas simpanan, misalnya karena folder tidak bisa ditulisi. */
public final class GagalMenyimpanException extends TodoException {

    private static final long serialVersionUID = 1L;

    public GagalMenyimpanException(String pesan) {
        super(pesan);
    }
}
