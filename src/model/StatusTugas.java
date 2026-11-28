package model;

/** Tiga status yang mungkin dimiliki sebuah tugas. */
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
