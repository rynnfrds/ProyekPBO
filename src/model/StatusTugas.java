package model;

/** tiga status yang bisa dimiliki tugas. */
public enum StatusTugas {

    BELUM_DIKERJAKAN("Belum dikerjakan"),
    SEDANG_DIKERJAKAN("Sedang dikerjakan"),
    SELESAI("Selesai");

    private final String label;

    StatusTugas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
