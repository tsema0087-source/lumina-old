package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumina.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 214;
    private final Screen parent;

    public MenuScreen(Screen parent) {
        super(Component.literal("Lumina"));
        this.parent = parent;
    }

    private String option(int i) {
        String[] menu = {Config.t("Тёмный", "Dark"), Config.t("Стекло", "Glass"), Config.t("Неон", "Neon")};
        if (i == 0) return Config.t("Меню: ", "Menu: ") + menu[Config.menuStyle];
        if (i == 1) return Config.themeName();
        return Config.t("Язык: RU", "Lang: EN");
    }

    private int cellX(int i) {
        return (width - W) / 2 + 8 + (i % 2) * 154;
    }

    private int cellY(int i) {
        return (height - H) / 2 + 26 + (i / 2) * 21;
    }

    private int optionX(int i) {
        return (width - W) / 2 + 8 + i * 102;
    }

    private int optionY() {
        return (height - H) / 2 + 178;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = (width - W) / 2, y = (height - H) / 2;
        int accent = 0xFF000000 | Config.accent();
        Style.panel(g, x, y, W, H, Config.menuStyle);
        g.text(font, "LUMINA VISUALS", x + 10, y + 9, accent, true);

        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            int cx = cellX(i), cy = cellY(i);
            boolean on = Config.on(features[i]);
            cell(g, cx, cy, 150, inside(mouseX, mouseY, cx, cy, 150));
            g.text(font, features[i].title(), cx + 6, cy + 5, on ? 0xFFFFFFFF : 0xFF9999AA, false);
            g.fill(cx + 130, cy + 6, cx + 144, cy + 12, on ? accent : 0xFF3A3A48);
            int knob = on ? cx + 139 : cx + 129;
            g.fill(knob, cy + 4, knob + 6, cy + 14, 0xFFFFFFFF);
        }
        for (int i = 0; i < 3; i++) {
            cell(g, optionX(i), optionY(), 99, inside(mouseX, mouseY, optionX(i), optionY(), 99));
            g.centeredText(font, option(i), optionX(i) + 49, optionY() + 5, 0xFFFFFFFF);
        }
        g.centeredText(font, Config.t("ЛКМ: вкл/выкл, ПКМ: настройки", "LMB: toggle, RMB: settings"),
                width / 2, y + 201, 0xFF9999AA);
    }

    private void cell(GuiGraphicsExtractor g, int x, int y, int w, boolean hover) {
        boolean glass = Config.menuStyle == 1;
        int color = glass ? (hover ? 0xC0404048 : 0x90303038) : (hover ? 0xFF2A2A38 : 0xFF1A1A24);
        Style.rounded(g, x, y, w, 18, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        boolean right = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            if (!inside(mx, my, cellX(i), cellY(i), 150)) continue;
            if (right) minecraft.gui.setScreen(new SettingsScreen(this, features[i]));
            else Config.toggle(features[i]);
            return true;
        }
        for (int i = 0; i < 3; i++) {
            if (!inside(mx, my, optionX(i), optionY(), 99)) continue;
            int step = right ? -1 : 1;
            if (i == 0) Config.menuStyle = Math.floorMod(Config.menuStyle + step, 3);
            else if (i == 1) Config.cycleTheme(step);
            else Config.lang = 1 - Config.lang;
            Config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 18;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
