package model;

import exception.InputTidakValidException;

import java.time.LocalDate;

/**
 * langkah kecil di dalam tugas. dibuat hanya oleh {@link Tugas} karena hanya
 * ada sebagai bagian dari tugas induk.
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

    // status subtask hanya bisa diubah lewat Tugas supaya riwayatnya tercatat.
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
