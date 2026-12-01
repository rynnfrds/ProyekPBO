package aksi;

import exception.TodoException;

import java.util.ArrayDeque;
import java.util.Deque;

/** Menyimpan aksi untuk undo dan redo, dengan pola tumpukan. */
public final class RiwayatAksi {

    private final Deque<Aksi> undoStack = new ArrayDeque<>();
    private final Deque<Aksi> redoStack = new ArrayDeque<>();

    public void eksekusi(Aksi aksi) throws TodoException {
        aksi.jalankan();
        undoStack.push(aksi);
        redoStack.clear();
    }

    public String undo() throws TodoException {
        if (undoStack.isEmpty()) {
            return null;
        }
        Aksi aksi = undoStack.pop();
        try {
            aksi.batalkan();
        } catch (TodoException | RuntimeException gagal) {
            // Aksi dikembalikan ke tumpukan supaya tidak hilang saat pembatalannya gagal.
            undoStack.push(aksi);
            throw gagal;
        }
        redoStack.push(aksi);
        return aksi.getDeskripsi();
    }

    public String redo() throws TodoException {
        if (redoStack.isEmpty()) {
            return null;
        }
        Aksi aksi = redoStack.pop();
        try {
            aksi.jalankan();
        } catch (TodoException | RuntimeException gagal) {
            redoStack.push(aksi);
            throw gagal;
        }
        undoStack.push(aksi);
        return aksi.getDeskripsi();
    }

    public boolean bisaUndo() {
        return !undoStack.isEmpty();
    }

    public boolean bisaRedo() {
        return !redoStack.isEmpty();
    }

    public int jumlahUndo() {
        return undoStack.size();
    }

    public int jumlahRedo() {
        return redoStack.size();
    }
}
