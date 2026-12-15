package strategi;

import model.Tugas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** urutkan dari skor prioritas tertinggi; tugas terlambat selalu di urutan pertama. */
public final class UrutSkorPrioritas implements StrategiPrioritas {

    private static final Comparator<Tugas> PEMBANDING =
            Comparator.comparing(Tugas::isSelesai)
                    .thenComparing(Comparator.comparing(Tugas::isTerlambat).reversed())
                    .thenComparing(Comparator.comparingDouble((Tugas tugas) -> tugas.isSelesai()
                            ? 0 : tugas.hitungPrioritas()).reversed())
                    .thenComparing(Tugas::getDeadline)
                    .thenComparing(Tugas::getJudul);

    @Override
    public String getNama() {
        return "Skor prioritas";
    }

    @Override
    public List<Tugas> urutkan(List<Tugas> daftar) {
        List<Tugas> salinan = new ArrayList<>(daftar);
        salinan.sort(PEMBANDING);
        return salinan;
    }
}
