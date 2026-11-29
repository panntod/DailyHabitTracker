package com.dailyhabit.view.components;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Sidebar gelap: header profil, jam berjalan, grup "Home" (bisa dibuka/tutup),
 * dan menu dengan ikon berwarna. Memanggil onNavigate dengan nama card tujuan.
 * Seluruh sidebar bisa ditutup/dibuka (animasi geser) lewat {@link #toggle()},
 * biasanya dipicu tombol hamburger di header.
 */
public class Sidebar extends GradientPanel {
    private static final Color BLUE = Theme.ACCENT_BLUE;
    private static final Color GREEN = new Color(0x3DCB5F);
    private static final Color ORANGE = new Color(0xFF9500);
    private static final Color VIOLET = new Color(0xB026FF);
    private static final Color RED = new Color(0xF0455F);
    private static final Color TEXT_IDLE = new Color(0xB9B9BD);
    private static final Color TEXT_DIM = new Color(0x77777C);
    private static final int WIDTH = 230;

    private final Map<String, Row> rows = new LinkedHashMap<>();
    private final Row homeRow;
    private final JPanel subPanel = new JPanel();
    private boolean homeOpen = true;

    // buka/tutup seluruh sidebar
    private static final int SLIDE_DELAY_MS = 12;
    private final JPanel content = new JPanel();   // isi menu, lebar tetap WIDTH
    private boolean open = true;
    private int currentWidth = WIDTH;
    private final Timer slideTimer;

    public Sidebar(Consumer<String> onNavigate) {
        this("Pengguna", onNavigate, null);
    }

    public Sidebar(String userName, Consumer<String> onNavigate, Runnable onLogout) {
        super(Theme.SIDEBAR_DARK_TOP, Theme.SIDEBAR_DARK_BOTTOM);
        // Panel luar hanya "jendela" yang lebarnya dianimasikan; isi menu ada di
        // `content` (lebar tetap) dan digeser/di-clip agar tidak terjepit saat menutup.
        setLayout(null);
        setPreferredSize(new Dimension(WIDTH, 0));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 0, 16, 0));
        super.add(content);
        slideTimer = new Timer(SLIDE_DELAY_MS, e -> slideStep());

        content.add(new Profile(userName));
        content.add(new ClockRow());

        // grup Home: klik untuk buka/tutup submenu
        homeRow = new Row(Kind.HOME, "Home", "home", BLUE);
        homeRow.addActionListener(e -> toggleHome());
        content.add(homeRow);

        subPanel.setLayout(new BoxLayout(subPanel, BoxLayout.Y_AXIS));
        subPanel.setOpaque(false);
        subPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        addRow(subPanel, onNavigate, new Row(Kind.SUB, "Dashboard", null, null), "dashboard");
        addRow(subPanel, onNavigate, new Row(Kind.SUB, "Statistik", null, null), "stats");
        content.add(subPanel);
        content.add(Box.createVerticalStrut(6));

        addRow(content, onNavigate, new Row(Kind.ITEM, "Habit Hari Ini", "daily", GREEN), "daily");
        addRow(content, onNavigate, new Row(Kind.ITEM, "Kelola Habit", "manage", ORANGE), "manage");
        addRow(content, onNavigate, new Row(Kind.ITEM, "Riwayat", "history", VIOLET), "history");
        content.add(Box.createVerticalGlue());

        // Logout di dasar sidebar (bukan halaman, jadi tidak ikut ditandai aktif)
        if (onLogout != null) {
            Row logout = new Row(Kind.ITEM, "Logout", "logout", RED);
            logout.addActionListener(e -> onLogout.run());
            content.add(logout);
        }

        select("dashboard");
    }

    // ================= buka / tutup sidebar =================

    /** Buka jika sedang tertutup, tutup jika sedang terbuka. */
    public void toggle() {
        setOpen(!open);
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean value) {
        open = value;
        if (open) {
            content.setVisible(true);   // tampilkan lagi sebelum animasi membuka
        }
        if (!slideTimer.isRunning()) {
            slideTimer.start();
        }
    }

    private void slideStep() {
        int target = open ? WIDTH : 0;
        int diff = target - currentWidth;
        int step = Math.max(8, (int) Math.ceil(Math.abs(diff) * 0.25));   // easing-out
        currentWidth += Integer.signum(diff) * Math.min(Math.abs(diff), step);

        setPreferredSize(new Dimension(currentWidth, 0));
        revalidate();
        repaint();

        if (currentWidth == target) {
            slideTimer.stop();
            if (!open) {
                content.setVisible(false);   // saat tertutup, menu tidak ikut fokus keyboard
            }
        }
    }

    @Override
    public void doLayout() {
        // isi menu selalu selebar WIDTH; saat menyempit ia bergeser ke kiri (ter-clip)
        content.setBounds(Math.min(0, getWidth() - WIDTH), 0, WIDTH, getHeight());
    }

    /** Tandai menu aktif dari luar (mis. saat navigasi lewat kode). */
    public void setActiveKey(String key) {
        select(key);
    }

    private void addRow(JComponent parent, Consumer<String> onNavigate, Row row, String key) {
        row.addActionListener(e -> {
            select(key);
            onNavigate.accept(key);
        });
        rows.put(key, row);
        parent.add(row);
    }

    private void select(String key) {
        for (Map.Entry<String, Row> e : rows.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
        homeRow.setActive(key.equals("dashboard") || key.equals("stats"));
    }

    private void toggleHome() {
        homeOpen = !homeOpen;
        subPanel.setVisible(homeOpen);
        homeRow.setExpanded(homeOpen);
        content.revalidate();
        content.repaint();
    }

    // ================= header profil =================

    private static class Profile extends JComponent {
        private final String name;

        Profile(String name) {
            this.name = name;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(WIDTH, 92));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            int w = getWidth(), h = getHeight();

            // latar bergaya pegunungan
            g2.setPaint(new GradientPaint(0, 0, new Color(0x45557A), w, h, new Color(0x2A2028)));
            g2.fillRect(0, 0, w, h);
            Polygon far = new Polygon(
                    new int[]{0, w / 4, w / 2, w * 4 / 5, w, w},
                    new int[]{h, h / 3, h * 2 / 3, h / 5, h * 3 / 5, h}, 6);
            g2.setColor(new Color(176, 122, 104, 110));
            g2.fillPolygon(far);
            Polygon near = new Polygon(
                    new int[]{0, w / 3, w * 3 / 5, w, w},
                    new int[]{h, h * 3 / 5, h * 4 / 5, h / 2, h}, 5);
            g2.setColor(new Color(120, 80, 70, 120));
            g2.fillPolygon(near);
            g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 50), 0, h, new Color(20, 20, 22, 235)));
            g2.fillRect(0, 0, w, h);

            // avatar
            int d = 52, ax = 16, ay = (h - d) / 2, cx = ax + d / 2, cy = ay + d / 2;
            g2.setColor(new Color(0xDADADA));
            g2.fillOval(ax, ay, d, d);
            g2.setClip(new Ellipse2D.Float(ax, ay, d, d));
            g2.setColor(new Color(0x8E8E8E));
            g2.fillOval(cx - 8, cy - 16, 16, 16);
            g2.fillOval(cx - 16, cy + 3, 32, 32);
            g2.setClip(null);

            // nama
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 16));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(name, ax + d + 16, cy + fm.getAscent() / 2 - 1);
            g2.dispose();
        }
    }

    // ================= jam =================

    private static class ClockRow extends JComponent {
        private static final DateTimeFormatter FMT =
                DateTimeFormatter.ofPattern("EEE, d MMM yyyy HH:mm:ss", Locale.forLanguageTag("id-ID"));
        private String text;
        private final Timer timer;

        ClockRow() {
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(WIDTH, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            tick();
            timer = new Timer(1000, e -> tick());
        }

        private void tick() {
            text = LocalDateTime.now().format(FMT);
            repaint();
        }

        @Override public void addNotify() { super.addNotify(); timer.start(); }
        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            int cy = getHeight() / 2;
            g2.setColor(new Color(0xB4B4B8));
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(16, cy - 6, 12, 12);
            g2.drawLine(22, cy, 22, cy - 3);
            g2.drawLine(22, cy, 25, cy);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.PLAIN, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 38, cy + fm.getAscent() / 2 - 1);
            g2.dispose();
        }
    }

    // ================= baris menu =================

    private enum Kind { HOME, SUB, ITEM }

    private static class Row extends JButton {
        private final Kind kind;
        private final String icon;
        private final Color iconColor;
        private boolean selected;
        private boolean hover;
        private boolean expanded = true;

        Row(Kind kind, String text, String icon, Color iconColor) {
            super(text);
            this.kind = kind;
            this.icon = icon;
            this.iconColor = iconColor;
            int h = kind == Kind.SUB ? 30 : 44;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(WIDTH, h));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean s) { selected = s; repaint(); }
        void setExpanded(boolean e) { expanded = e; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            int w = getWidth(), h = getHeight();
            boolean highlight = kind != Kind.SUB && selected;

            if (highlight) {
                g2.setColor(BLUE);
                g2.fillRect(0, 0, w, h);
            } else if (hover && kind != Kind.SUB) {
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillRect(0, 0, w, h);
            }

            FontMetrics fm;
            if (kind == Kind.SUB) {
                g2.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 13));
                g2.setColor(selected ? Color.WHITE : (hover ? TEXT_IDLE : TEXT_DIM));
                fm = g2.getFontMetrics();
                g2.drawString(getText(), 56, (h - fm.getHeight()) / 2 + fm.getAscent());
            } else {
                int s = 28, ix = 16, iy = (h - s) / 2;
                g2.setColor(iconColor);
                g2.fillRoundRect(ix, iy, s, s, 8, 8);
                g2.setColor(Color.WHITE);
                drawIcon(g2, icon, ix + 6, iy + 6, 16);

                g2.setFont(Theme.font(Font.PLAIN, 14));
                g2.setColor(highlight ? Color.WHITE : TEXT_IDLE);
                fm = g2.getFontMetrics();
                g2.drawString(getText(), 56, (h - fm.getHeight()) / 2 + fm.getAscent());

                if (kind == Kind.HOME) {
                    g2.setColor(highlight ? Color.WHITE : TEXT_IDLE);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = w - 24, cy = h / 2;
                    if (expanded) {
                        g2.drawPolyline(new int[]{cx - 5, cx, cx + 5}, new int[]{cy - 2, cy + 3, cy - 2}, 3);
                    } else {
                        g2.drawPolyline(new int[]{cx - 2, cx + 3, cx - 2}, new int[]{cy - 5, cy, cy + 5}, 3);
                    }
                }
            }
            g2.dispose();
        }
    }

    private static void drawIcon(Graphics2D g, String kind, int x, int y, int s) {
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case "home" -> {   // speedometer
                g.drawArc(x, y + 1, s, s, -25, 230);
                g.drawLine(x + s / 2, y + 1 + s / 2, x + s / 2 + 4, y + 5);
                g.fillOval(x + s / 2 - 2, y + 1 + s / 2 - 2, 4, 4);
            }
            case "daily" -> {
                g.drawOval(x, y, s, s);
                g.drawPolyline(new int[]{x + 4, x + 7, x + 12}, new int[]{y + 8, y + 11, y + 5}, 3);
            }
            case "manage" -> {
                for (int i = 0; i < 3; i++) {
                    int yy = y + 2 + i * 5;
                    g.fillOval(x, yy - 1, 3, 3);
                    g.drawLine(x + 6, yy, x + s, yy);
                }
            }
            case "logout" -> {
                g.drawArc(x + 1, y + 1, s - 2, s - 2, 120, 300);
                g.drawLine(x + s / 2, y, x + s / 2, y + s / 2 - 1);
            }
            case "history" -> {
                g.drawOval(x, y, s, s);
                g.drawLine(x + s / 2, y + s / 2, x + s / 2, y + 3);
                g.drawLine(x + s / 2, y + s / 2, x + s - 4, y + s / 2);
            }
            default -> {
                g.fillRoundRect(x, y + 8, 4, s - 8, 2, 2);
                g.fillRoundRect(x + 6, y + 3, 4, s - 3, 2, 2);
                g.fillRoundRect(x + 12, y + 10, 4, s - 10, 2, 2);
            }
        }
    }
}
