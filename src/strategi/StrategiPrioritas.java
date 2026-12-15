package strategi;

import model.Tugas;

import java.util.List;

/** cara mengurutkan daftar tugas di layar. */
public interface StrategiPrioritas {

    String getNama();

    List<Tugas> urutkan(List<Tugas> daftar);
}
