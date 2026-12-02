package repository;

import exception.GagalMenyimpanException;

/**
 * Kontrak menyimpan seluruh data secara permanen. Jendela utama hanya mengenal
 * interface ini, bukan class penyimpanan berkasnya (Dependency Inversion).
 */
public interface Penyimpan {

    void simpanSemua() throws GagalMenyimpanException;
}
