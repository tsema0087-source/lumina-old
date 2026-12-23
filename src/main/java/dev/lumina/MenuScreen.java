package dev.lumina;

import dev.lumina.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 200, ROW = 26;
    private final long openedAt = System.currentTimeMillis();

    public MenuScreen() {
        super(Component.literal("Lumina"));
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = left(), y = top();
        int accent = 0xFF000000 | Config.accent();
        float progress = Math.min(1f, (System.currentTimeMillis() - openedAt) / 250f);
        int slide = (int) ((1 - progress) * (1 - progress) * 30);
        y += slide;

        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.fill(x, y, x + W, y + 2, accent);
        g.outline(x - 1, y - 1, W + 2, H + 2, 0x60000000 | Config.accent());
        g.text(font, "LUMINA VISUALS", x + 12, y + 12, accent, true);

        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            int cx = x + 8 + (i % 2) * 154;
            int cy = y + 30 + (i / 2) * ROW;
            boolean on = Config.on(features[i]);
            boolean hover = inside(mouseX, mouseY, cx, cy, 150, 22);
            g.fill(cx, cy, cx + 150, cy + 22, hover ? 0xFF262633 : 0xFF1A1A24);
            g.text(font, features[i].title, cx + 6, cy + 7, on ? 0xFFFFFFFF : 0xFF77778A, false);
            g.fill(cx + 130, cy + 8, cx + 144, cy + 14, on ? accent : 0xFF3A3A48);
            int knob = on ? cx + 139 : cx + 129;
            g.fill(knob, cy + 6, knob + 6, cy + 16, 0xFFFFFFFF);
        }

        int by = y + H - 24;
        g.text(font, "Цвет:", x + 12, by + 4, 0xFFBBBBCC, false);
        for (int i = 0; i < Config.COLORS.length; i++) {
            int cx = x + 48 + i * 20;
            if (!Config.rainbow && Config.color == i) g.outline(cx - 2, by - 2, 20, 20, 0xFFFFFFFF);
            g.fill(cx, by, cx + 16, by + 16, 0xFF000000 | Config.COLORS[i]);
        }
        g.fill(x + 180, by, x + 250, by + 16, Config.rainbow ? accent : 0xFF262633);
        g.centeredText(font, "Радуга", x + 215, by + 4, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left(), y = top();
        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            if (inside(mx, my, x + 8 + (i % 2) * 154, y + 30 + (i / 2) * ROW, 150, 22)) {
                Config.toggle(features[i]);
                return true;
            }
        }
        int by = y + H - 24;
        for (int i = 0; i < Config.COLORS.length; i++) {
            if (inside(mx, my, x + 48 + i * 20, by, 16, 16)) {
                Config.color = i;
                Config.rainbow = false;
                Config.save();
                return true;
            }
        }
        if (inside(mx, my, x + 180, by, 70, 16)) {
            Config.rainbow = !Config.rainbow;
            Config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
