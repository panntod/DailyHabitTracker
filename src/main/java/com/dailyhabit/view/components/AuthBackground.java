package com.dailyhabit.view.components;

import javax.swing.JComponent;
import java.awt.Dimension;

/**
 * Latar gradasi untuk layar Login/Registrasi. Kartu form ditempatkan di tengah dan
 * lebarnya mengikuti lebar jendela (dibatasi min/maks), sehingga tampilan tetap
 * proporsional saat jendela diperbesar, diperkecil, atau di-maximize.
 */
public class AuthBackground extends GradientPanel {
    private static final int MIN_CARD_WIDTH = 460;
    private static final int MAX_CARD_WIDTH = 800;
    private static final double WIDTH_RATIO = 0.55;
    private static final int MARGIN = 24;

    private final JComponent card;

    public AuthBackground(JComponent card) {
        super(Theme.SIDEBAR_TOP, Theme.SIDEBAR_BOTTOM);
        this.card = card;
        setLayout(null);
        add(card);
    }

    @Override
    public void doLayout() {
        int w = getWidth(), h = getHeight();
        Dimension pref = card.getPreferredSize();
        int cw = (int) Math.max(MIN_CARD_WIDTH, Math.min(MAX_CARD_WIDTH, w * WIDTH_RATIO));
        cw = Math.max(cw, pref.width);          // jangan lebih sempit dari ukuran ideal (agar isi tidak terjepit)
        cw = Math.min(cw, w - 2 * MARGIN);
        int ch = Math.min(pref.height, h - 2 * MARGIN);
        card.setBounds((w - cw) / 2, (h - ch) / 2, cw, ch);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1000, 720);
    }
}
