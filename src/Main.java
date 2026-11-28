import gui.Gaya;
import gui.MenuUtamaFrame;
import model.Pengguna;
import repository.MemoriRuangKerjaRepository;
import repository.RuangKerjaRepository;
import service.AnalisisBeban;
import service.DataContoh;
import service.TugasService;
import aksi.RiwayatAksi;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.List;

/** Titik masuk aplikasi Duelivra. */
public final class Main {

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

            RuangKerjaRepository repo = new MemoriRuangKerjaRepository();
            List<Pengguna> kontak = DataContoh.buatKontak();
            try {
                DataContoh.isi(repo, kontak);
            } catch (exception.TodoException kesalahan) {
                System.err.println("Data contoh gagal dimuat: " + kesalahan.getMessage());
            }

            TugasService service = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());
            MenuUtamaFrame jendela = new MenuUtamaFrame(service, kontak);
            jendela.setVisible(true);
        });
    }
}
