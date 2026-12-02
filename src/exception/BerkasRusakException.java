package exception;

/** Dilempar saat berkas simpanan tidak bisa dibaca atau isinya tidak sesuai format. */
public final class BerkasRusakException extends TodoException {

    private static final long serialVersionUID = 1L;

    public BerkasRusakException(String pesan) {
        super(pesan);
    }
}
