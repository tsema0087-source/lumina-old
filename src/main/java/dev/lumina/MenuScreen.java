package dev.lumina;

import dev.lumina.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 224;
    private static final int OPTIONS = 6;
    private final Screen parent;

    public MenuScreen(Screen parent) {
        super(Component.literal("Lumina"));
        this.parent = parent;
    }

    private String option(int i) {
        String[] menu = {Config.t("Тёмный", "Dark"), Config.t("Стекло", "Glass"), Config.t("Неон", "Neon")};
        String[] hud = {Config.t("Карточка", "Card"), Config.t("Тёмный", "Dark"), Config.t("Неон", "Neon")};
        String[] sky = Config.lang == 0
                ? new String[]{"Обычное", "Фиолет", "Розовое", "Голубое", "Зелёное", "Закат", "Красное", "Ночь"}
                : new String[]{"Default", "Violet", "Pink", "Blue", "Green", "Sunset", "Red", "Night"};
        String[] death = Config.lang == 0
                ? new String[]{"Нет", "Молния", "Души", "Сердца", "Взрыв", "Фейерверк"}
                : new String[]{"Off", "Lightning", "Souls", "Hearts", "Explosion", "Firework"};
        String[] color = Config.lang == 0
                ? new String[]{"Фиолет", "Розовый", "Голубой", "Зелёный", "Жёлтый", "Красный", "Радуга"}
                : new String[]{"Violet", "Pink", "Cyan", "Green", "Yellow", "Red", "Rainbow"};
        return switch (i) {
            case 0 -> Config.t("Меню: ", "Menu: ") + menu[Config.menuStyle];
            case 1 -> "Target: " + hud[Config.hudStyle];
            case 2 -> Config.t("Небо: ", "Sky: ") + sky[Config.sky];
            case 3 -> Config.t("Смерть: ", "Death: ") + death[Config.death];
            case 4 -> Config.t("Цвет: ", "Color: ") + color[Config.color];
            default -> Config.t("Язык: Русский", "Language: English");
        };
    }

    private void cycle(int i) {
        switch (i) {
            case 0 -> Config.menuStyle = (Config.menuStyle + 1) % 3;
            case 1 -> Config.hudStyle = (Config.hudStyle + 1) % 3;
            case 2 -> Config.sky = (Config.sky + 1) % Config.SKY.length;
            case 3 -> Config.death = (Config.death + 1) % 6;
            case 4 -> Config.color = (Config.color + 1) % (Config.COLORS.length + 1);
            default -> Config.lang = (Config.lang + 1) % 2;
        }
        Config.save();
    }

    private int cellX(int i) {
        return (width - W) / 2 + 8 + (i % 2) * 154;
    }

    private int featureY(int i) {
        return (height - H) / 2 + 26 + (i / 2) * 21;
    }

    private int optionY(int i) {
        return (height - H) / 2 + 158 + (i / 2) * 21;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = (width - W) / 2, y = (height - H) / 2;
        int accent = 0xFF000000 | Config.accent();
        boolean glass = Config.menuStyle == 1;
        Style.panel(g, x, y, W, H, Config.menuStyle);
        g.text(font, "LUMINA VISUALS", x + 10, y + 9, accent, true);

        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            int cx = cellX(i), cy = featureY(i);
            boolean on = Config.on(features[i]);
            cell(g, cx, cy, inside(mouseX, mouseY, cx, cy), glass);
            g.text(font, features[i].title(), cx + 6, cy + 5, on ? 0xFFFFFFFF : 0xFF9999AA, glass);
            g.fill(cx + 130, cy + 6, cx + 144, cy + 12, on ? accent : 0xFF3A3A48);
            int knob = on ? cx + 139 : cx + 129;
            g.fill(knob, cy + 4, knob + 6, cy + 14, 0xFFFFFFFF);
        }
        g.fill(x + 8, y + 153, x + W - 8, y + 154, accent);
        for (int i = 0; i < OPTIONS; i++) {
            int cx = cellX(i), cy = optionY(i);
            cell(g, cx, cy, inside(mouseX, mouseY, cx, cy), glass);
            g.centeredText(font, option(i), cx + 75, cy + 5, 0xFFFFFFFF);
        }
    }

    private void cell(GuiGraphicsExtractor g, int x, int y, boolean hover, boolean glass) {
        int color = glass ? (hover ? 0xC0404048 : 0x90303038) : (hover ? 0xFF2A2A38 : 0xFF1A1A24);
        Style.rounded(g, x, y, 150, 18, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        Feature[] features = Feature.values();
        for (int i = 0; i < features.length; i++) {
            if (inside(mx, my, cellX(i), featureY(i))) {
                Config.toggle(features[i]);
                return true;
            }
        }
        for (int i = 0; i < OPTIONS; i++) {
            if (inside(mx, my, cellX(i), optionY(i))) {
                cycle(i);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 150 && my >= y && my < y + 18;
    }

    @Override
    public void onClose() {
        Screen back = parent;
        if (back instanceof LuminaTitleScreen && !Config.on(Feature.TITLE_MENU)) back = new TitleScreen();
        minecraft.gui.setScreen(back);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
