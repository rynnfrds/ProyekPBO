package strategi;

import model.Tugas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Deadline terdekat lebih dulu. */
public final class UrutDeadline implements StrategiPrioritas {

    private static final Comparator<Tugas> PEMBANDING =
            Comparator.comparing(Tugas::getDeadline).thenComparing(Tugas::getJudul);

    @Override
    public String getNama() {
        return "Deadline terdekat";
    }

    @Override
    public List<Tugas> urutkan(List<Tugas> daftar) {
        List<Tugas> salinan = new ArrayList<>(daftar);
        salinan.sort(PEMBANDING);
        return salinan;
    }
}
