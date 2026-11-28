package uji;

import aksi.RiwayatAksi;
import gui.FormDetailTugas;
import gui.FormRuangKerja;
import gui.FormTugas;
import gui.Gaya;
import gui.MenuUtamaFrame;
import model.Pengguna;
import repository.MemoriRuangKerjaRepository;
import service.AnalisisBeban;
import service.DataContoh;
import service.TugasService;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * Membuka setiap layar lalu menyimpannya sebagai PNG untuk lampiran laporan.
 * Dialog ditampilkan dari thread utama (bukan EDT) supaya modal tidak macet,
 * sedangkan pembuatan komponen tetap di EDT.
 * Dijalankan dengan java -cp out uji.TangkapLayar
 */
public final class TangkapLayar {

    private static final File FOLDER = new File("dokumentasi/gambar");

    private TangkapLayar() {
        throw new IllegalStateException("Class tangkap layar tidak untuk diinstansiasi.");
    }

    public static void main(String[] argumen) throws Exception {
        if (!FOLDER.exists() && !FOLDER.mkdirs()) {
            System.out.println("Folder " + FOLDER.getAbsolutePath() + " gagal dibuat.");
            return;
        }
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        Gaya.pasangTampilan();

        MemoriRuangKerjaRepository repo = new MemoriRuangKerjaRepository();
        List<Pengguna> kontak = DataContoh.buatKontak();
        DataContoh.isi(repo, kontak);
        TugasService service = new TugasService(repo, new RiwayatAksi(), new AnalisisBeban());
        final MenuUtamaFrame[] jendela = new MenuUtamaFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            jendela[0] = new MenuUtamaFrame(service, kontak);
            jendela[0].setVisible(true);
        });
        tunggu(1200);
        simpan(jendela[0], "01-menu-utama.png");

        final FormDetailTugas[] detail = new FormDetailTugas[1];
        SwingUtilities.invokeAndWait(() -> {
            detail[0] = new FormDetailTugas(jendela[0], service, "PBO", "TGS-003");
            tampilkanModeless(detail[0]);
        });
        tunggu(900);
        simpan(detail[0], "02-detail-tugas.png");
        SwingUtilities.invokeAndWait(() -> detail[0].dispose());

        final FormRuangKerja[] formRuang = new FormRuangKerja[1];
        SwingUtilities.invokeAndWait(() -> {
            formRuang[0] = new FormRuangKerja(jendela[0], service);
            tampilkanModeless(formRuang[0]);
        });
        tunggu(900);
        simpan(formRuang[0], "03-form-ruang-kerja.png");
        SwingUtilities.invokeAndWait(() -> formRuang[0].dispose());

        final FormTugas[] formTugas = new FormTugas[1];
        SwingUtilities.invokeAndWait(() -> {
            formTugas[0] = new FormTugas(jendela[0], service, "PBO", kontak);
            tampilkanModeless(formTugas[0]);
        });
        tunggu(900);
        simpan(formTugas[0], "04-form-tugas.png");
        SwingUtilities.invokeAndWait(() -> formTugas[0].dispose());

        SwingUtilities.invokeAndWait(() -> jendela[0].segarkan());
        tunggu(500);
        simpan(jendela[0], "05-menu-utama-setelah-segarkan.png");
        SwingUtilities.invokeAndWait(() -> jendela[0].dispose());
        System.out.println("Selesai. Gambar tersimpan di " + FOLDER.getAbsolutePath());
        System.exit(0);
    }

    /** Dialog dibuat modeless supaya pemanggilan setVisible tidak memblokir. */
    private static void tampilkanModeless(javax.swing.JDialog dialog) {
        dialog.setModalityType(java.awt.Dialog.ModalityType.MODELESS);
        dialog.setVisible(true);
        dialog.toFront();
    }

    /**
     * Menggambar isi jendela langsung dari komponen Swing, bukan menyalin layar,
     * supaya hasilnya tidak terpengaruh jendela lain yang menutupi.
     */
    private static void simpan(Window jendela, String nama) {
        try {
            BufferedImage gambar = new BufferedImage(Math.max(1, jendela.getWidth()),
                    Math.max(1, jendela.getHeight()), BufferedImage.TYPE_INT_RGB);
            Graphics2D pena = gambar.createGraphics();
            jendela.printAll(pena);
            pena.dispose();
            File tujuan = new File(FOLDER, nama);
            ImageIO.write(gambar, "png", tujuan);
            System.out.println("Tersimpan: " + tujuan.getPath() + " (" + gambar.getWidth()
                    + "x" + gambar.getHeight() + ")");
        } catch (Exception kesalahan) {
            System.out.println("Gagal menyimpan " + nama + ": " + kesalahan.getMessage());
        }
    }

    private static void tunggu(long milidetik) {
        try {
            Thread.sleep(milidetik);
        } catch (InterruptedException kesalahan) {
            Thread.currentThread().interrupt();
        }
    }
}
