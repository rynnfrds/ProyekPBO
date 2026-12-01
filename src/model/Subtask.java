package model;

import exception.InputTidakValidException;

import java.time.LocalDate;

/**
 * Langkah kecil di dalam satu tugas. Dibuat hanya oleh {@link Tugas} karena
 * keberadaannya tidak bermakna tanpa tugas induk (composition).
 */
public final class Subtask {

    private final String judul;
    private final LocalDate deadline;
    private boolean selesai;

    Subtask(String judul, LocalDate deadline) {
        if (judul == null || judul.isBlank()) {
            throw new InputTidakValidException("Judul subtask wajib diisi.");
        }
        if (deadline == null) {
            throw new InputTidakValidException("Deadline subtask wajib diisi.");
        }
        this.judul = judul.trim();
        this.deadline = deadline;
        this.selesai = false;
    }

    public String getJudul() {
        return judul;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    // Package-private: status subtask hanya boleh diubah lewat Tugas supaya riwayatnya tercatat.
    void tandaiSelesai() {
        selesai = true;
    }

    void batalkanSelesai() {
        selesai = false;
    }

    public boolean isSelesai() {
        return selesai;
    }

    @Override
    public String toString() {
        String status = selesai ? "selesai" : "belum selesai";
        return judul + " (" + Konstanta.FORMAT_TANGGAL.format(deadline) + ", " + status + ")";
    }
}
