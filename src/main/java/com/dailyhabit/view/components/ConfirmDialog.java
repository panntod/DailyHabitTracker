package com.dailyhabit.view.components;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Dialog konfirmasi kustom dengan hirarki tombol yang jelas:
 * tombol aksi utama solid (ungu atau merah untuk aksi hapus) dan tombol batal/tidak bergaya outliner.
 */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    /** Menampilkan dialog konfirmasi aksi biasa (Ya = ungu solid, Tidak = outliner netral). */
    public static boolean confirm(Component parent, String title, String message,
                                  String confirmText, String cancelText) {
        return show(parent, title, message, confirmText, cancelText, false);
    }

    /** Menampilkan dialog konfirmasi aksi destruktif/hapus (Ya = merah solid, Batal = outliner netral). */
    public static boolean confirmDanger(Component parent, String title, String message,
                                        String confirmText, String cancelText) {
        return show(parent, title, message, confirmText, cancelText, true);
    }

    private static boolean show(Component parent, String title, String message,
                                String confirmText, String cancelText, boolean danger) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : (parent != null ? SwingUtilities.getWindowAncestor(parent) : null);

        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        boolean[] confirmed = { false };

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 20, 26));

        // Header: ikon kecil + judul
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(new BadgeIcon(danger), BorderLayout.WEST);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.font(Font.BOLD, 16));
        lblTitle.setForeground(Theme.TEXT);
        header.add(lblTitle, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Pesan dengan wrap otomatis dan dukungan baris baru (\n)
        JLabel lblMessage = new JLabel(toWrappedHtml(message));
        lblMessage.setFont(Theme.font(Font.PLAIN, 13));
        lblMessage.setForeground(Theme.MUTED);
        lblMessage.setBorder(new EmptyBorder(0, 44, 0, 0));
        root.add(lblMessage, BorderLayout.CENTER);

        // Tombol aksi: Outliner (batal/tidak) + Solid (ya/hapus)
        CustomButton btnCancel = new CustomButton(cancelText, CustomButton.NEUTRAL)
                .outline()
                .compact(fitWidth(cancelText));
        CustomButton btnConfirm = (danger
                ? new CustomButton(confirmText, CustomButton.DANGER)
                : new CustomButton(confirmText))
                .compact(fitWidth(confirmText));

        btnCancel.addActionListener(e -> dialog.dispose());
        btnConfirm.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnCancel);
        actions.add(btnConfirm);
        root.add(actions, BorderLayout.SOUTH);

        // Tekan ESC untuk membatalkan
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        dialog.getRootPane().getActionMap().put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        // Untuk aksi non-destruktif, Enter memicu tombol utama
        if (!danger) {
            dialog.getRootPane().setDefaultButton(btnConfirm);
        }

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return confirmed[0];
    }

    private static int fitWidth(String text) {
        FontMetrics fm = new JLabel().getFontMetrics(Theme.font(Font.BOLD, 12));
        return Math.max(96, fm.stringWidth(text) + 36);
    }

    private static String toWrappedHtml(String text) {
        String safe = text == null ? "" : text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
        return "<html><body style='width: 340px;'>" + safe + "</body></html>";
    }

    private static final class BadgeIcon extends JComponent {
        private final boolean danger;

        BadgeIcon(boolean danger) {
            this.danger = danger;
            setPreferredSize(new Dimension(32, 32));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            Color bg = danger ? new Color(0xFEE2E2) : new Color(0xEDE9FE);
            Color fg = danger ? CustomButton.DANGER[0] : Theme.PRIMARY;

            g2.setColor(bg);
            g2.fillOval(0, 0, 32, 32);

            g2.setColor(fg);
            g2.setFont(Theme.font(Font.BOLD, 16));
            String symbol = danger ? "!" : "?";
            FontMetrics fm = g2.getFontMetrics();
            int x = (32 - fm.stringWidth(symbol)) / 2;
            int y = (32 - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(symbol, x, y);
            g2.dispose();
        }
    }
}
