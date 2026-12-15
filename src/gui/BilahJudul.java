package gui;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/** Dekorasi yang dipakai jendela utama dan semua dialog Duelivra. */
final class BilahJudul {
    private static final int TINGGI = 36;
    private static final int LEBAR_TOMBOL = 44;
    private static final int TEPI = 4;
    private static final Color ARANG = new Color(0x242321);
    private static final Color SOROT = new Color(0x3B3936);
    private static final Color TEKAN = new Color(0x494643);
    private static final Icon LOGO = new ImageIcon(buatLogo(18));

    private BilahJudul() {}

    static void pasang(JFrame frame, JPanel isi) {
        frame.setUndecorated(true);
        frame.setIconImages(List.of(buatLogo(16), buatLogo(32), buatLogo(48), buatLogo(64)));
        pasang(frame, frame, isi, frame.getTitle(), frame.isResizable(), frame);
    }

    static void pasang(JDialog dialog, JPanel isi) {
        dialog.setUndecorated(true);
        pasang(dialog, dialog, isi, dialog.getTitle(), dialog.isResizable(), null);
    }

    private static void pasang(Window jendela, RootPaneContainer akar, JPanel isi, String teks,
                               boolean bisaUbahUkuran, JFrame frame) {
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setBackground(ARANG);
        if (bisaUbahUkuran) {
            wadah.setBorder(BorderFactory.createEmptyBorder(TEPI, TEPI, TEPI, TEPI));
            PengubahUkuran pengubah = new PengubahUkuran(jendela);
            wadah.addMouseListener(pengubah);
            wadah.addMouseMotionListener(pengubah);
        }

        JPanel bilah = new JPanel(new BorderLayout());
        bilah.setBackground(ARANG);
        bilah.setCursor(Cursor.getDefaultCursor());
        isi.setCursor(Cursor.getDefaultCursor());
        bilah.setPreferredSize(new Dimension(0, TINGGI - (bisaUbahUkuran ? TEPI : 0)));

        JPanel kontrol = new JPanel(new GridLayout(1, 0));
        kontrol.setOpaque(false);
        if (frame != null) {
            kontrol.add(new TombolJendela(Simbol.MINIM, "Minimalkan",
                    () -> frame.setExtendedState(frame.getExtendedState() | Frame.ICONIFIED)));

            TombolJendela maksimum = new TombolJendela(Simbol.MAKSIM, "Maksimalkan",
                    () -> ubahMaksimum(frame));
            maksimum.setEnabled(bisaUbahUkuran);
            frame.addWindowStateListener(e -> {
                boolean maksimal = (e.getNewState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
                maksimum.setIcon(maksimal ? Simbol.PULIHKAN : Simbol.MAKSIM);
                maksimum.aturNama(maksimal ? "Pulihkan ukuran" : "Maksimalkan");
            });
            kontrol.add(maksimum);
        }
        kontrol.add(new TombolJendela(Simbol.TUTUP, "Tutup",
                () -> jendela.dispatchEvent(new WindowEvent(jendela, WindowEvent.WINDOW_CLOSING))));

        JLabel logo = new JLabel(LOGO, SwingConstants.LEFT);
        logo.setBorder(Gaya.jarak(0, bisaUbahUkuran ? 8 : 12, 0, 0));
        logo.setPreferredSize(kontrol.getPreferredSize());
        JLabel judul = new JLabel(teks, SwingConstants.CENTER);
        judul.setFont(Gaya.teksTebal());
        judul.setForeground(Gaya.REL_TEKS);
        jendela.addPropertyChangeListener("title", e -> judul.setText((String) e.getNewValue()));

        MouseAdapter geser = new MouseAdapter() {
            private Point pegangan;

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && !sedangMaksimal(jendela)) {
                    Point kursor = e.getLocationOnScreen();
                    pegangan = new Point(kursor.x - jendela.getX(), kursor.y - jendela.getY());
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (pegangan != null) {
                    jendela.setLocation(e.getXOnScreen() - pegangan.x, e.getYOnScreen() - pegangan.y);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pegangan = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (frame != null && SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    ubahMaksimum(frame);
                }
            }
        };
        for (Component komponen : List.of(bilah, logo, judul)) {
            komponen.addMouseListener(geser);
            komponen.addMouseMotionListener(geser);
        }
        bilah.add(logo, BorderLayout.WEST);
        bilah.add(judul, BorderLayout.CENTER);
        bilah.add(kontrol, BorderLayout.EAST);
        wadah.add(bilah, BorderLayout.NORTH);
        wadah.add(isi, BorderLayout.CENTER);
        akar.setContentPane(wadah);
    }

    private static boolean sedangMaksimal(Window jendela) {
        return jendela instanceof Frame frame && (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) != 0;
    }

    private static void ubahMaksimum(JFrame frame) {
        if (!frame.isResizable()) {
            return;
        }
        int keadaan = frame.getExtendedState();
        if (sedangMaksimal(frame)) {
            frame.setExtendedState(keadaan & ~Frame.MAXIMIZED_BOTH);
            return;
        }
        GraphicsConfiguration layar = frame.getGraphicsConfiguration();
        Rectangle area = layar.getBounds();
        Insets batas = Toolkit.getDefaultToolkit().getScreenInsets(layar);
        area.setBounds(area.x + batas.left, area.y + batas.top,
                area.width - batas.left - batas.right, area.height - batas.top - batas.bottom);
        frame.setMaximizedBounds(area);
        frame.setExtendedState(keadaan | Frame.MAXIMIZED_BOTH);
    }

    private static BufferedImage buatLogo(int sisi) {
        BufferedImage gambar = new BufferedImage(sisi, sisi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = gambar.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Gaya.AKSEN);
        g.fillRoundRect(0, 0, sisi, sisi, sisi / 4, sisi / 4);
        Ikon.CENTANG.gambar(g, sisi, Gaya.REL_TEKS);
        g.dispose();
        return gambar;
    }

    private static final class TombolJendela extends JButton {
        private static final long serialVersionUID = 1L;

        TombolJendela(Simbol simbol, String nama, Runnable aksi) {
            super(simbol);
            setPreferredSize(new Dimension(LEBAR_TOMBOL, TINGGI));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setRequestFocusEnabled(false);
            setDefaultCapable(false);
            aturNama(nama);
            addActionListener(e -> aksi.run());
        }

        void aturNama(String nama) {
            setToolTipText(nama);
            getAccessibleContext().setAccessibleName(nama);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (getModel().isPressed() && getModel().isArmed()) {
                g.setColor(getIcon() == Simbol.TUTUP ? Gaya.AKSEN_TEKAN : TEKAN);
            } else if (getModel().isRollover() || hasFocus()) {
                g.setColor(getIcon() == Simbol.TUTUP ? Gaya.AKSEN : SOROT);
            } else {
                g.setColor(ARANG);
            }
            g.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    }

    private enum Simbol implements Icon {
        MINIM, MAKSIM, PULIHKAN, TUTUP;

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(c.isEnabled() ? Gaya.REL_TEKS : Gaya.REL_MUDA);
            switch (this) {
                case MINIM -> g.drawLine(x + 1, y + 6, x + 10, y + 6);
                case MAKSIM -> g.drawRect(x + 1, y + 1, 9, 9);
                case PULIHKAN -> {
                    g.drawRect(x + 1, y + 4, 6, 6);
                    g.drawPolyline(new int[]{x + 4, x + 4, x + 10, x + 10, x + 8},
                            new int[]{y + 3, y + 1, y + 1, y + 7, y + 7}, 5);
                }
                case TUTUP -> {
                    g.drawLine(x + 1, y + 1, x + 10, y + 10);
                    g.drawLine(x + 10, y + 1, x + 1, y + 10);
                }
            }
        }
    }

    private static final class PengubahUkuran extends MouseAdapter {
        private static final int SUDUT = 12;
        private static final int[][] KURSOR = {
                {Cursor.NW_RESIZE_CURSOR, Cursor.N_RESIZE_CURSOR, Cursor.NE_RESIZE_CURSOR},
                {Cursor.W_RESIZE_CURSOR, Cursor.DEFAULT_CURSOR, Cursor.E_RESIZE_CURSOR},
                {Cursor.SW_RESIZE_CURSOR, Cursor.S_RESIZE_CURSOR, Cursor.SE_RESIZE_CURSOR}
        };
        private final Window jendela;
        private Point tekan;
        private Rectangle awal;
        private int arahX;
        private int arahY;

        PengubahUkuran(Window jendela) {
            this.jendela = jendela;
        }

        private Point arahTepi(MouseEvent e) {
            int lebar = e.getComponent().getWidth();
            int tinggi = e.getComponent().getHeight();
            int x = arah(e.getX(), lebar, TEPI);
            int y = arah(e.getY(), tinggi, TEPI);
            if (x != 0) {
                y = arah(e.getY(), tinggi, SUDUT);
            } else if (y != 0) {
                x = arah(e.getX(), lebar, SUDUT);
            }
            return new Point(x, y);
        }

        private int arah(int posisi, int ukuran, int jarak) {
            return posisi < jarak ? -1 : posisi >= ukuran - jarak ? 1 : 0;
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            Point arah = arahTepi(e);
            e.getComponent().setCursor(sedangMaksimal(jendela)
                    ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(KURSOR[arah.y + 1][arah.x + 1]));
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (!SwingUtilities.isLeftMouseButton(e) || sedangMaksimal(jendela)) {
                return;
            }
            Point arah = arahTepi(e);
            if (arah.x == 0 && arah.y == 0) {
                return;
            }
            arahX = arah.x;
            arahY = arah.y;
            tekan = e.getLocationOnScreen();
            awal = jendela.getBounds();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (tekan == null) {
                return;
            }
            Dimension minimum = jendela.isMinimumSizeSet() ? jendela.getMinimumSize() : new Dimension(160, 80);
            int lebar = Math.max(minimum.width, awal.width + arahX * (e.getXOnScreen() - tekan.x));
            int tinggi = Math.max(minimum.height, awal.height + arahY * (e.getYOnScreen() - tekan.y));
            int x = arahX < 0 ? awal.x + awal.width - lebar : awal.x;
            int y = arahY < 0 ? awal.y + awal.height - tinggi : awal.y;
            jendela.setBounds(x, y, lebar, tinggi);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            tekan = null;
        }
    }
}
