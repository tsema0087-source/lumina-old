package dev.lumina;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Плоский неоновый стиль: острые углы и яркие акцентные линии. Стили: 0 чёрный, 1 графит, 2 контур. */
public final class Style {
    /** Имя и аргумент r оставлены для HUD, углы в этом стиле прямые. */
    public static void glassFill(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int top, int bottom) {
        g.fillGradient(x, y, x + w, y + h, top, bottom);
    }

    public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int style) {
        int accent = 0xFF000000 | Config.accent();
        if (style == 1) {
            g.fill(x, y, x + w, y + h, 0xE61B1E29);
            g.fill(x, y + h - 2, x + w, y + h, accent);
        } else if (style == 2) {
            g.fill(x, y, x + w, y + h, 0xD0000000);
            g.outline(x - 1, y - 1, w + 2, h + 2, accent);
        } else {
            g.fill(x, y, x + w, y + h, 0xF0090A0F);
            g.fill(x, y, x + 2, y + h, accent);
        }
    }

    // ----- меню: скругление и яркость -----
    public static int radius() {
        return Config.get(Config.Opt.ROUNDING);
    }

    /** Меняет яркость цвета по настройке меню, прозрачность не трогает. */
    public static int lit(int argb) {
        float f = (40 + 10 * Config.get(Config.Opt.BRIGHTNESS)) / 100f;
        int out = argb & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int c = argb >> shift & 255;
            c = f <= 1 ? (int) (c * f) : Math.min(255, c + (int) ((f - 1) * 110));
            out |= c << shift;
        }
        return out;
    }

    public static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - 1 - row, x + w - inset, y + h - row, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void window(GuiGraphicsExtractor g, int x, int y, int w, int h, int style) {
        int accent = 0xFF000000 | Config.accent();
        int r = radius();
        if (style == 2) round(g, x - 1, y - 1, w + 2, h + 2, r + 1, lit(accent));
        round(g, x, y, w, h, r, lit(style == 1 ? 0xF01B1E29 : 0xF4090A0F));
    }

    /** Кнопка меню в выбранном стиле: 0 заливка, 1 полоска, 2 контур, 3 тумблер. */
    public static void button(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean on, boolean hover) {
        int accent = lit(0xFF000000 | Config.accent());
        int style = Config.get(Config.Opt.BUTTON_STYLE);
        int r = Math.min(radius(), h / 2);
        int back = lit(hover ? 0x40FFFFFF : 0x16FFFFFF);
        if (style == 2 && on) {
            round(g, x, y, w, h, r, accent);
            round(g, x + 1, y + 1, w - 2, h - 2, r - 1, lit(hover ? 0xFF262833 : 0xFF12131A));
            return;
        }
        round(g, x, y, w, h, r, style == 0 && on ? accent : back);
        if (style == 1 && on) g.fill(x + 2, y + 3, x + 4, y + h - 3, accent);
        if (style == 3) {
            round(g, x + w - 15, y + h / 2 - 3, 12, 6, 3, on ? accent : 0x60FFFFFF);
            round(g, on ? x + w - 9 : x + w - 15, y + h / 2 - 3, 6, 6, 3, 0xFFFFFFFF);
        }
    }
}
