package com.dailyhabit;

import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.Theme;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class CustomButtonTest {

    private BufferedImage render(CustomButton btn) {
        int w = btn.getPreferredSize().width;
        int h = btn.getPreferredSize().height;
        btn.setSize(w, h);
        btn.doLayout();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        btn.paint(g2);
        g2.dispose();
        return img;
    }

    private int rgbAt(BufferedImage img, int x, int y) {
        return img.getRGB(x, y) & 0xFFFFFF;
    }

    @Test
    public void testSolidPrimaryIsPurple() {
        CustomButton btn = new CustomButton("Simpan").compact(100);
        BufferedImage img = render(btn);
        assertEquals(Theme.PURPLE.getRGB() & 0xFFFFFF, rgbAt(img, 10, 10));
        assertEquals(Color.WHITE, btn.getForeground());
    }

    @Test
    public void testDangerButtonIsRed() {
        CustomButton btn = new CustomButton("Hapus", CustomButton.DANGER).compact(100);
        BufferedImage img = render(btn);
        assertEquals(CustomButton.DANGER[0].getRGB() & 0xFFFFFF, rgbAt(img, 10, 10));
        assertEquals(Color.WHITE, btn.getForeground());
    }

    @Test
    public void testOutlineNeutralHasWhiteFillAndVisibleBorder() {
        CustomButton btn = new CustomButton("Batal", CustomButton.NEUTRAL).outline().compact(100);
        BufferedImage img = render(btn);
        // Bagian dalam tombol putih, bukan ungu
        assertEquals(0xFFFFFF, rgbAt(img, 10, 10));
        // Garis tepi atas (x tengah, y=1) bukan putih
        assertNotEquals(0xFFFFFF, rgbAt(img, 50, 1));
        assertNotEquals(Theme.PURPLE.getRGB() & 0xFFFFFF, btn.getForeground().getRGB() & 0xFFFFFF);
    }

    @Test
    public void testOutlinePrimaryHasWhiteFillAndPurpleBorder() {
        CustomButton btn = new CustomButton("Edit", CustomButton.ACCENT).outline().compact(100);
        BufferedImage img = render(btn);
        assertEquals(0xFFFFFF, rgbAt(img, 10, 10));
        assertEquals(Theme.PURPLE, btn.getForeground());
    }

    @Test
    public void testCompletedButtonIsGray() {
        CustomButton btn = new CustomButton("Selesai").completed();
        BufferedImage img = render(btn);
        assertEquals(0x9AA0B4, rgbAt(img, 10, 10));
    }
}
