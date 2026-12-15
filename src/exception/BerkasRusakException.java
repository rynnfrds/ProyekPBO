package exception;

/** dilempar saat berkas simpanan tidak bisa dibaca atau format isinya salah. */
public final class BerkasRusakException extends TodoException {

    private static final long serialVersionUID = 1L;

    public BerkasRusakException(String pesan) {
        super(pesan);
    }
}
