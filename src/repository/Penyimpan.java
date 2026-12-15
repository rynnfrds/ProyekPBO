package repository;

import exception.GagalMenyimpanException;

/**
 * kontrak untuk menyimpan semua data secara permanen. jendela utama cukup
 * mengenal interface ini, jadi tidak bergantung langsung pada class penyimpanan berkas.
 */
public interface Penyimpan {

    void simpanSemua() throws GagalMenyimpanException;
}
