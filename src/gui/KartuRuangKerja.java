package gui;

import model.RuangKerja;

import javax.accessibility.AccessibleAction;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * item daftar ruang kerja di panel kiri yang gelap dan bisa mendapat fokus
 * lewat keyboard. kode tampil dengan huruf berjarak tetap, tanda merah saat aktif, dan nama lengkap.
 */
final class KartuRuangKerja extends Kotak {

    private static final long serialVersionUID = 1L;
    private static final Icon TANDA_AKTIF = new Icon() {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(Gaya.AKSEN);
            g.fillRect(x, y, 6, 6);
        }

        @Override
        public int getIconWidth() {
            return 6;
        }

        @Override
        public int getIconHeight() {
            return 6;
        }
    };

    private final transient RuangKerja ruangKerja;
    private final transient Consumer<RuangKerja> saatDipilih;
    private final JLabel labelKode;
    private final JLabel labelInfo;
    private final JLabel labelNama;
    private boolean terpilih;
    private transient boolean kena;

    KartuRuangKerja(RuangKerja ruangKerja, Consumer<RuangKerja> saatDipilih) {
        super(new BorderLayout(0, 4), Gaya.REL, Gaya.RADIUS_KONTROL, 0, Gaya.REL_GARIS);
        this.ruangKerja = ruangKerja;
        this.saatDipilih = saatDipilih;
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(244, 62));
        setBorder(Gaya.jarak(10, 12, 10, 12));
        setToolTipText(ruangKerja.getNama() + " - " + ruangKerja.tampilkanInfo());

        labelKode = new JLabel(ruangKerja.getKode());
        labelKode.setFont(Gaya.monoTebal());
        labelKode.setIconTextGap(7);

        labelInfo = new JLabel(ruangKerja.getDaftarTugas().size() + " tugas · "
                + Gaya.formatPersen(ruangKerja.hitungProgres()));
        labelInfo.setFont(Gaya.monoKecil());

        labelNama = new JLabel(ruangKerja.getNama());
        labelNama.setFont(Gaya.teksMedium());

        JPanel barisAtas = new JPanel(new BorderLayout(8, 0));
        barisAtas.setOpaque(false);
        barisAtas.add(labelKode, BorderLayout.WEST);
        barisAtas.add(labelInfo, BorderLayout.EAST);

        add(barisAtas, BorderLayout.NORTH);
        add(labelNama, BorderLayout.CENTER);
        perbaruiTampilan();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent kejadian) {
                requestFocusInWindow();
                saatDipilih.accept(KartuRuangKerja.this.ruangKerja);
            }

            @Override
            public void mouseEntered(MouseEvent kejadian) {
                kena = true;
                perbaruiTampilan();
            }

            @Override
            public void mouseExited(MouseEvent kejadian) {
                kena = false;
                perbaruiTampilan();
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent kejadian) {
                perbaruiTampilan();
            }

            @Override
            public void focusLost(FocusEvent kejadian) {
                perbaruiTampilan();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent kejadian) {
                if (kejadian.getKeyCode() == KeyEvent.VK_ENTER
                        || kejadian.getKeyCode() == KeyEvent.VK_SPACE) {
                    saatDipilih.accept(KartuRuangKerja.this.ruangKerja);
                    kejadian.consume();
                }
            }
        });
    }

    RuangKerja getRuangKerja() {
        return ruangKerja;
    }

    void setTerpilih(boolean nilai) {
        if (terpilih != nilai) {
            terpilih = nilai;
            getAccessibleContext().firePropertyChange(AccessibleContext.ACCESSIBLE_STATE_PROPERTY,
                    nilai ? null : AccessibleState.CHECKED, nilai ? AccessibleState.CHECKED : null);
        }
        labelKode.setIcon(nilai ? TANDA_AKTIF : null);
        perbaruiTampilan();
    }

    boolean isTerpilih() {
        return terpilih;
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AksesRuangKerja();
        }
        return accessibleContext;
    }

    protected class AksesRuangKerja extends AccessibleJPanel implements AccessibleAction {
        private static final long serialVersionUID = 1L;

        @Override
        public String getAccessibleName() {
            return ruangKerja.getKode() + ", " + ruangKerja.getNama();
        }

        @Override
        public AccessibleRole getAccessibleRole() {
            return AccessibleRole.TOGGLE_BUTTON;
        }

        @Override
        public AccessibleStateSet getAccessibleStateSet() {
            AccessibleStateSet state = super.getAccessibleStateSet();
            if (terpilih) {
                state.add(AccessibleState.CHECKED);
            }
            return state;
        }

        @Override
        public AccessibleAction getAccessibleAction() {
            return this;
        }

        @Override
        public int getAccessibleActionCount() {
            return 1;
        }

        @Override
        public String getAccessibleActionDescription(int indeks) {
            return indeks == 0 ? "Pilih ruang kerja" : null;
        }

        @Override
        public boolean doAccessibleAction(int indeks) {
            if (indeks != 0 || !isEnabled()) {
                return false;
            }
            javax.swing.SwingUtilities.invokeLater(() -> saatDipilih.accept(ruangKerja));
            return true;
        }
    }

    private void perbaruiTampilan() {
        boolean fokus = isFocusOwner();
        if (terpilih) {
            setBingkai(Gaya.REL_AKTIF, 1, fokus ? Gaya.REL_TEKS : Gaya.REL_GARIS_AKTIF);
            labelKode.setForeground(Gaya.REL_TEKS);
            labelNama.setForeground(Gaya.REL_TEKS);
            labelInfo.setForeground(Gaya.REL_SEKUNDER);
        } else {
            setBingkai(kena ? Gaya.REL_HOVER : Gaya.REL, fokus ? 1 : 0, Gaya.REL_TEKS);
            labelKode.setForeground(kena || fokus ? Gaya.REL_TEKS : Gaya.REL_SEKUNDER);
            labelNama.setForeground(kena || fokus ? Gaya.REL_TEKS : Gaya.REL_SEKUNDER);
            labelInfo.setForeground(Gaya.REL_MUDA);
        }
    }
}
