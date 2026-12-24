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
}
