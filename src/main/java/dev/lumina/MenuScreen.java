package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumina.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int W = 360, H = 190, SIDE = 92;
    private static final Feature[][] TABS = {
            {Feature.CHINA_HAT, Feature.TRAIL, Feature.AURA, Feature.JUMP_CIRCLE, Feature.AUTO_SPRINT},
            {Feature.TARGET_HUD, Feature.HIT_PARTICLES, Feature.HIT_MARKER, Feature.DAMAGE, Feature.DEATH},
            {Feature.WATERMARK, Feature.COORDS, Feature.KEYSTROKES, Feature.ARMOR, Feature.SPEED},
            {Feature.SKY, Feature.FOG, Feature.STRETCH, Feature.MECHANISMS},
            {Feature.HAND_POS},
            {}};
    private static int tab;
    private final Screen parent;

    public MenuScreen(Screen parent) {
        super(Component.literal("Lumina"));
        this.parent = parent;
    }

    private String tabName(int i) {
        String[] ru = {"Игрок", "Бой", "Интерфейс", "Мир", "Руки", "Настройки"};
        String[] en = {"Player", "Combat", "HUD", "World", "Hands", "Settings"};
        return Config.t(ru[i], en[i]);
    }

    private int rows() {
        return tab == TABS.length - 1 ? 3 : TABS[tab].length;
    }

    private String option(int i) {
        String[] menu = {Config.t("Стекло", "Glass"), Config.t("Матовое", "Frost"), Config.t("Неон", "Neon")};
        if (i == 0) return Config.t("Стиль меню: ", "Menu style: ") + menu[Config.menuStyle];
        if (i == 1) return Config.themeName();
        return Config.t("Язык: Русский", "Language: English");
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    private int rowY(int i) {
        return top() + 32 + i * 26;
    }

    private int tabY(int i) {
        return top() + 32 + i * 26;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = left(), y = top();
        int accent = 0xFF000000 | Config.accent();
        Style.panel(g, x, y, W, H, Config.menuStyle);
        g.text(font, "LUMINA", x + 14, y + 12, accent, true);
        g.text(font, tabName(tab), x + SIDE + 10, y + 12, 0xFFFFFFFF, true);
        g.fill(x + SIDE, y + 10, x + SIDE + 1, y + H - 10, 0x40FFFFFF);

        for (int i = 0; i < TABS.length; i++) {
            boolean hover = inside(mouseX, mouseY, x + 8, tabY(i), SIDE - 16);
            if (i == tab || hover) Style.cell(g, x + 8, tabY(i), SIDE - 16, 22, i == tab);
            g.text(font, tabName(i), x + 16, tabY(i) + 7, i == tab ? 0xFFFFFFFF : 0xFFB4B8C8, true);
        }

        int cx = x + SIDE + 10, cw = W - SIDE - 20;
        for (int i = 0; i < rows(); i++) {
            int cy = rowY(i);
            Style.cell(g, cx, cy, cw, 22, inside(mouseX, mouseY, cx, cy, cw));
            if (tab == TABS.length - 1) {
                g.centeredText(font, option(i), cx + cw / 2, cy + 7, 0xFFFFFFFF);
                continue;
            }
            boolean on = Config.on(TABS[tab][i]);
            g.text(font, TABS[tab][i].title(), cx + 10, cy + 7, on ? 0xFFFFFFFF : 0xFFB4B8C8, true);
            Style.rounded(g, cx + cw - 32, cy + 5, 24, 12, on ? accent : 0x60FFFFFF);
            Style.rounded(g, on ? cx + cw - 19 : cx + cw - 31, cy + 6, 10, 10, 0xFFFFFFFF);
        }
        if (tab != TABS.length - 1) {
            g.text(font, Config.t("ЛКМ: вкл, ПКМ: настройки", "LMB: toggle, RMB: settings"),
                    cx, y + H - 16, 0xFF9AA0B4, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        boolean right = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left() + 8, tabY(i), SIDE - 16)) {
                tab = i;
                return true;
            }
        }
        for (int i = 0; i < rows(); i++) {
            if (!inside(mx, my, left() + SIDE + 10, rowY(i), W - SIDE - 20)) continue;
            if (tab < TABS.length - 1) {
                if (right) minecraft.gui.setScreen(new SettingsScreen(this, TABS[tab][i]));
                else Config.toggle(TABS[tab][i]);
            } else {
                int step = right ? -1 : 1;
                if (i == 0) Config.menuStyle = Math.floorMod(Config.menuStyle + step, 3);
                else if (i == 1) Config.cycleTheme(step);
                else Config.lang = 1 - Config.lang;
                Config.save();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 22;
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
