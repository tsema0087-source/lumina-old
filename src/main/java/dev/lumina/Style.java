package dev.lumina;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Liquid glass. Стили: 0 стекло, 1 матовое, 2 неон. */
public final class Style {
    /** Прямоугольник с круглыми углами и вертикальным градиентом, края сглажены. */
    public static void glassFill(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int top, int bottom) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int color = mix(top, bottom, h <= 1 ? 0f : row / (float) (h - 1));
            double dy = row < r ? r - row - 0.5 : row >= h - r ? row - (h - r) + 0.5 : 0;
            double inset = dy > 0 ? r - Math.sqrt(r * r - dy * dy) : 0;
            int whole = (int) inset;
            float edge = (float) (1 - (inset - whole));
            if (inset > 0) {
                int soft = alpha(color, edge);
                g.fill(x + whole, y + row, x + whole + 1, y + row + 1, soft);
                g.fill(x + w - whole - 1, y + row, x + w - whole, y + row + 1, soft);
                whole++;
            }
            g.fill(x + whole, y + row, x + w - whole, y + row + 1, color);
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
        int r = Math.min(11, h / 2);
        // мягкая тень
        for (int i = 4; i > 0; i--) {
            glassFill(g, x - i, y - i + 2, w + i * 2, h + i * 2, r + i, 0x0C000000, 0x0C000000);
        }
        // светящаяся кромка
        int rim = style == 2 ? 0xF0000000 | accent : 0x70FFFFFF;
        glassFill(g, x - 1, y - 1, w + 2, h + 2, r + 1, rim, style == 2 ? 0x80000000 | accent : 0x20FFFFFF);
        // само стекло
        int top = style == 1 ? 0xD08A93A6 : 0xD8242A3A;
        int bottom = style == 1 ? 0xD05A6274 : 0xE00E111C;
        glassFill(g, x, y, w, h, r, top, bottom);
        glassFill(g, x, y, w, h, r, 0x00000000 | accent, 0x26000000 | accent);
        // блик сверху
        glassFill(g, x + 3, y + 1, w - 6, Math.max(3, Math.min(h / 3, 14)), r - 2, 0x38FFFFFF, 0x02FFFFFF);
        // бегущий отсвет по верхней кромке
        int shine = Math.min(36, w / 3);
        int pos = (int) ((System.currentTimeMillis() / 14) % (w + shine * 3)) - shine;
        for (int i = 0; i < shine; i++) {
            int px = x + pos + i;
            if (px <= x + r || px >= x + w - r) continue;
            int a = (int) (170 * Math.sin(Math.PI * i / shine));
            g.fill(px, y, px + 1, y + 1, a << 24 | 0xFFFFFF);
        }
    }

    private static int alpha(int argb, float k) {
        return (int) ((argb >>> 24) * k) << 24 | argb & 0xFFFFFF;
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
