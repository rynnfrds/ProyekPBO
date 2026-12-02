import exception.BerkasRusakException;
import exception.TodoException;
import gui.Gaya;
import gui.MenuUtamaFrame;
import model.Pengguna;
import repository.FileRuangKerjaRepository;
import service.AnalisisBeban;
import service.DataContoh;
import service.TugasService;
import aksi.RiwayatAksi;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Titik masuk aplikasi Duelivra. Satu-satunya tempat yang tahu data disimpan
 * di berkas; service, aksi, dan GUI hanya mengenal interface repository.
 */
public final class Main {

    /** Lokasi berkas bisa diganti dengan -Dduelivra.data=path, misalnya untuk demo atau uji. */
    private static final String PROPERTI_LOKASI = "duelivra.data";
    private static final String FOLDER_DATA = "Duelivra";
    private static final String NAMA_BERKAS = "duelivra-data.txt";

    private Main() {
        throw new IllegalStateException("Class main tidak untuk diinstansiasi.");
    }

    public static void main(String[] argumen) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception diabaikan) {
                // Tampilan default tetap dipakai kalau Nimbus tidak tersedia.
            }
            Gaya.pasangTampilan();

            Path lokasi = lokasiBerkas();
            String pesanAwal = null;
            FileRuangKerjaRepository repo;
            try {
                repo = new FileRuangKerjaRepository(lokasi);
            } catch (BerkasRusakException rusak) {
                pesanAwal = cadangkan(lokasi, rusak);
                repo = FileRuangKerjaRepository.mulaiKosong(lokasi);
            }

            if (!repo.isDimuatDariBerkas()) {
                List<Pengguna> kontakContoh = DataContoh.buatKontak();
                repo.pasangKontak(kontakContoh);
                try {
                    DataContoh.isi(repo, kontakContoh);
                } catch (TodoException kesalahan) {
                    System.err.println("Data contoh gagal dimuat: " + kesalahan.getMessage());
                }
            }

            TugasService service = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());
            MenuUtamaFrame jendela = new MenuUtamaFrame(service, repo.getKontak(), repo);
            jendela.setVisible(true);
            if (pesanAwal != null) {
                JOptionPane.showMessageDialog(jendela, pesanAwal, "Berkas simpanan rusak", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    /** Folder pengguna selalu bisa ditulisi dan tidak bergantung pada folder tempat aplikasi dijalankan. */
    private static Path lokasiBerkas() {
        String pilihan = System.getProperty(PROPERTI_LOKASI);
        if (pilihan != null && !pilihan.isBlank()) {
            return Path.of(pilihan);
        }
        return Path.of(System.getProperty("user.home"), FOLDER_DATA, NAMA_BERKAS);
    }

    private static String cadangkan(Path lokasi, BerkasRusakException rusak) {
        String pesan = "Berkas simpanan tidak bisa dibaca.\n" + rusak.getMessage() + "\n\n";
        try {
            Path cadangan = FileRuangKerjaRepository.cadangkanBerkasRusak(lokasi);
            return pesan + "Berkas lama disimpan sebagai " + cadangan.getFileName()
                    + ". Aplikasi dimulai dengan data contoh.";
        } catch (IOException gagal) {
            return pesan + "Berkas lama juga gagal dicadangkan (" + gagal.getMessage()
                    + "). Aplikasi dimulai dengan data contoh, dan berkas lama akan tertimpa saat disimpan.";
        }
    }
}
