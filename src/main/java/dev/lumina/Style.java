package dev.lumina;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Liquid glass. Стили: 0 стекло, 1 матовое, 2 неон. */
public final class Style {
    /** Круглые углы: построчно рисуются только они, середина одним градиентом. */
    public static void glassFill(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int top, int bottom) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            int low = h - 1 - row;
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, mix(top, bottom, row / (float) h));
            g.fill(x + inset, y + low, x + w - inset, y + low + 1, mix(top, bottom, low / (float) h));
        }
        if (h > r * 2) {
            g.fillGradient(x, y + r, x + w, y + h - r,
                    mix(top, bottom, r / (float) h), mix(top, bottom, (h - r) / (float) h));
        }
    }

    public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        glassFill(g, x, y, w, h, 7, color, color);
    }

    /** Маленькая стеклянная плитка: кнопка, ячейка, клавиша. */
    public static void cell(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean active) {
        int accent = Config.accent();
        glassFill(g, x, y, w, h, 7, active ? 0x70000000 | accent : 0x38FFFFFF,
                active ? 0x40000000 | accent : 0x14FFFFFF);
        g.fill(x + 6, y, x + w - 6, y + 1, 0x60FFFFFF);
    }

    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int style) {
        int accent = Config.accent();
        int r = Math.min(9, h / 2);
        glassFill(g, x - 2, y, w + 4, h + 4, r + 2, 0x20000000, 0x30000000);
        int rim = style == 2 ? 0xF0000000 | accent : 0x60FFFFFF;
        glassFill(g, x - 1, y - 1, w + 2, h + 2, r + 1, rim, style == 2 ? 0x80000000 | accent : 0x20FFFFFF);
        int top = style == 1 ? 0xD88A93A6 : 0xE0283042;
        int bottom = style == 1 ? 0xE05A6274 : 0xE8101420;
        glassFill(g, x, y, w, h, r, top, bottom);
        g.fill(x + r, y, x + w - r, y + 1, 0x90FFFFFF);
        g.fill(x + r, y + 1, x + w - r, y + 3, 0x20FFFFFF);
    }

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = a >>> shift & 255, cb = b >>> shift & 255;
            out |= (int) (ca + (cb - ca) * t) << shift;
        }
        return out;
    }
}
