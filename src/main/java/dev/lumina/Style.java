package dev.lumina;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Три стиля панелей: 0 тёмный, 1 стекло, 2 неон. */
public final class Style {
    public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int style) {
        int accent = 0xFF000000 | Config.accent();
        if (style == 1) {
            rounded(g, x, y, w, h, 0x80D9DDD5);
        } else if (style == 2) {
            rounded(g, x - 1, y - 1, w + 2, h + 2, accent);
            rounded(g, x, y, w, h, 0xF0050508);
        } else {
            rounded(g, x, y, w, h, 0xE0101018);
            g.fill(x + 2, y, x + w - 2, y + 1, accent);
        }
    }
}
