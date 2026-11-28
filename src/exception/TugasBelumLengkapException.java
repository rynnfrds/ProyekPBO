package exception;

/** Dilempar saat tugas ditandai selesai padahal subtask atau bagian anggota belum beres. */
public final class TugasBelumLengkapException extends TodoException {

    private static final long serialVersionUID = 1L;

    public TugasBelumLengkapException(String pesan) {
        super(pesan);
    }
}
