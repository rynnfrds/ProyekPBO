package exception;

/** Dilempar saat kode ruang kerja yang diminta tidak ada di repository. */
public final class RuangKerjaTidakDitemukanException extends TodoException {

    private static final long serialVersionUID = 1L;

    public RuangKerjaTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
