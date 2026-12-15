package exception;

/** dilempar saat deadline subtask lewat dari deadline tugas induknya. */
public final class DeadlineTidakValidException extends TodoException {

    private static final long serialVersionUID = 1L;

    public DeadlineTidakValidException(String pesan) {
        super(pesan);
    }
}
