package exception;

/** Dilempar saat jumlah tugas aktif pada sebuah ruang kerja sudah mencapai batasnya. */
public final class BatasTugasTerlampauiException extends TodoException {

    private static final long serialVersionUID = 1L;

    public BatasTugasTerlampauiException(String pesan) {
        super(pesan);
    }
}
