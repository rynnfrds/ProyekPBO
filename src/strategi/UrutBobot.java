package strategi;

import model.Tugas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** urutkan dari bobot terbesar, lalu deadline terdekat. */
public final class UrutBobot implements StrategiPrioritas {

    private static final Comparator<Tugas> PEMBANDING =
            Comparator.comparingInt(Tugas::getBobot).reversed()
                    .thenComparing(Tugas::getDeadline)
                    .thenComparing(Tugas::getJudul);

    @Override
    public String getNama() {
        return "Bobot tertinggi";
    }

    @Override
    public List<Tugas> urutkan(List<Tugas> daftar) {
        List<Tugas> salinan = new ArrayList<>(daftar);
        salinan.sort(PEMBANDING);
        return salinan;
    }
}
