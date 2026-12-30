package dev.lumina;

import net.minecraft.client.gui.GuiGraphics;

/** Неоновый стиль: скругления, градиенты и свечение. Стили: 0 чёрный, 1 графит, 2 контур. */
public final class Style {
    /** Имя и аргумент r оставлены для HUD, углы в этом стиле прямые. */
    public static void glassFill(GuiGraphics g, int x, int y, int w, int h, int r, int top, int bottom) {
        g.fillGradient(x, y, x + w, y + h, top, bottom);
    }

    public static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int style) {
        int accent = 0xFF000000 | Config.accent();
        int r = Math.min(7, h / 2);
        glow(g, x, y, w, h, r, style == 2 ? accent : 0xFF000000);
        if (style == 2) gradient(g, x - 1, y - 1, w + 2, h + 2, r + 1, accent, accent2());
        round(g, x, y, w, h, r, style == 1 ? 0xEC1C1F2C : 0xF20B0C13);
        if (style != 2) gradient(g, x + r, y + h - 2, w - r * 2, 2, 0, accent, accent2());
    }

    /** Второй цвет градиента: тот же акцент со сдвигом оттенка. */
    public static int accent2() {
        int c = Config.accent();
        float[] hsb = java.awt.Color.RGBtoHSB(c >> 16 & 255, c >> 8 & 255, c & 255, null);
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hsb[0] + 0.13f, hsb[1], 1f);
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = a >>> shift & 255, cb = b >>> shift & 255;
            out |= (int) (ca + (cb - ca) * t) << shift;
        }
        return out;
    }

    /** Горизонтальный градиент со скруглёнными углами, рисуется полосками по 2 пикселя. */
    public static void gradient(GuiGraphics g, int x, int y, int w, int h, int r, int left, int right) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < w; ) {
            boolean corner = i < r || i >= w - r;
            int step = corner ? 1 : Math.min(3, w - r - i);
            double dx = i < r ? r - i - 0.5 : i >= w - r ? i - (w - r) + 0.5 : 0;
            int inset = dx > 0 ? (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dx * dx))) : 0;
            g.fill(x + i, y + inset, x + i + step, y + h - inset, mix(left, right, i / (float) w));
            i += step;
        }
    }

    public static void glow(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        for (int i = 6; i > 0; i -= 2) {
            round(g, x - i, y - i, w + i * 2, h + i * 2, r + i, 0x12000000 | color & 0xFFFFFF);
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

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            double exact = r - Math.sqrt(r * r - dy * dy);
            int inset = (int) Math.ceil(exact);
            // полупрозрачный пиксель на краю сглаживает угол
            int soft = (int) ((color >>> 24) * (inset - exact)) << 24 | color & 0xFFFFFF;
            for (int line : new int[]{y + row, y + h - 1 - row}) {
                g.fill(x + inset, line, x + w - inset, line + 1, color);
                if (inset > 0) {
                    g.fill(x + inset - 1, line, x + inset, line + 1, soft);
                    g.fill(x + w - inset, line, x + w - inset + 1, line + 1, soft);
                }
            }
        }
        if (h > r * 2) g.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void window(GuiGraphics g, int x, int y, int w, int h, int style) {
        int accent = 0xFF000000 | Config.accent();
        int r = radius();
        glow(g, x, y, w, h, r, lit(accent));
        if (style == 2) gradient(g, x - 1, y - 1, w + 2, h + 2, r + 1, lit(accent), lit(accent2()));
        else round(g, x - 1, y - 1, w + 2, h + 2, r + 1, lit(0x38FFFFFF));
        round(g, x, y, w, h, r, lit(style == 1 ? 0xF61C1F2C : 0xF80B0C13));
    }

    /** Кнопка меню: on и hover от 0 до 1, чтобы переходы были плавными. */
    public static void button(GuiGraphics g, int x, int y, int w, int h, float on, float hover) {
        int a = lit(0xFF000000 | Config.accent()), b = lit(accent2());
        int style = Config.get(Config.Opt.BUTTON_STYLE);
        int r = Math.min(radius(), h / 2);
        int back = lit((int) (14 + 30 * hover) << 24 | 0xFFFFFF);
        int fadeA = (int) (255 * on) << 24 | a & 0xFFFFFF, fadeB = (int) (255 * on) << 24 | b & 0xFFFFFF;
        round(g, x, y, w, h, r, back);
        if (on < 0.02f) return;
        if (style == 0) {
            gradient(g, x, y, w, h, r, fadeA, fadeB);
        } else if (style == 1) {
            gradient(g, x, y, w, h, r, (int) (90 * on) << 24 | a & 0xFFFFFF, b & 0xFFFFFF);
            round(g, x + 2, y + 3, 2, h - 6, 1, fadeA);
        } else if (style == 2) {
            gradient(g, x, y, w, h, r, fadeA, fadeB);
            round(g, x + 1, y + 1, w - 2, h - 2, r - 1, lit(0xFF10111A));
        } else {
            round(g, x + w - 15, y + h / 2 - 3, 12, 6, 3, mix(0x60FFFFFF, a, on));
            round(g, x + w - 15 + (int) (6 * on), y + h / 2 - 3, 6, 6, 3, 0xFFFFFFFF);
        }
    }

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }
}
