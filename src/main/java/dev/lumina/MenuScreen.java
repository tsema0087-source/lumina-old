package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumina.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int CW = 92, GAP = 3, HEAD = 24, ROW = 19, TOTAL = CW * 5 + GAP * 4;
    private static final Feature[][] COLUMNS = {
            {Feature.CHINA_HAT, Feature.TRAIL, Feature.AURA, Feature.JUMP_CIRCLE, Feature.AUTO_SPRINT},
            {Feature.TARGET_HUD, Feature.HIT_PARTICLES, Feature.HIT_MARKER, Feature.DAMAGE, Feature.DEATH, Feature.NO_SHAKE},
            {Feature.WATERMARK, Feature.ARMOR, Feature.OPTIMIZATION,
                    Feature.SCREEN_PARTICLES, Feature.COMBO, Feature.LOW_HEALTH},
            {Feature.SKY, Feature.FOG, Feature.STRETCH, Feature.ITEM_PHYSICS, Feature.BLOCK_OUTLINE},
            {Feature.HAND_POS, Feature.PLACE_SOUND}};
    // плавность переходов для каждой функции
    private static final float[] ON = new float[Feature.values().length];
    private final float[][] hovered = new float[5][10];
    private long lastFrame = System.currentTimeMillis();
    private final Screen parent;
    private final long opened = System.currentTimeMillis();

    public MenuScreen(Screen parent) {
        super(Component.literal("Lumina"));
        this.parent = parent;
    }

    private String columnName(int i) {
        String[] ru = {"ИГРОК", "БОЙ", "HUD", "МИР", "ПРОЧЕЕ"};
        String[] en = {"PLAYER", "COMBAT", "HUD", "WORLD", "MISC"};
        return Config.t(ru[i], en[i]);
    }

    private String option(int i) {
        String[] style = {Config.t("Чёрный", "Black"), Config.t("Графит", "Slate"), Config.t("Контур", "Outline")};
        if (i == 0) return Config.t("Оформление >", "Appearance >");
        if (i == 1) return style[Config.menuStyle];
        if (i == 2) return Config.themeName();
        return Config.t("Язык: RU", "Lang: EN");
    }

    // на маленьких экранах меню уменьшается целиком
    private float scale() {
        return Math.min(1f, (width - 8f) / TOTAL);
    }

    private int startX() {
        return (int) ((width / scale() - TOTAL) / 2);
    }

    private int startY() {
        return (int) ((height / scale() - 134) / 2);
    }

    private int rows(int column) {
        return COLUMNS[column].length + (column == 4 ? 4 : 0);
    }

    private static String about(Feature f) {
        return switch (f) {
            case CHINA_HAT -> Config.t("Объёмная шляпа над головой (вид F5)", "A cone hat above your head (F5)");
            case TRAIL -> Config.t("Светящаяся лента за спиной", "A glowing ribbon behind you");
            case AURA -> Config.t("Огни летают вокруг тебя (вид F5)", "Lights orbit around you (F5)");
            case JUMP_CIRCLE -> Config.t("Волна под ногами при прыжке", "A wave under your feet on jump");
            case AUTO_SPRINT -> Config.t("Бег без клавиши спринта", "Sprint without the sprint key");
            case TARGET_HUD -> Config.t("Плашка с целью, в чате её можно таскать", "Target card, drag it in chat");
            case HIT_PARTICLES -> Config.t("Искры при ударе", "Sparks on hit");
            case HIT_MARKER -> Config.t("Крестик у прицела при ударе", "Cross at the crosshair on hit");
            case DAMAGE -> Config.t("Всплывающий урон", "Floating damage numbers");
            case DEATH -> Config.t("Эффект, когда цель погибает", "Effect when your target dies");
            case WATERMARK -> Config.t("Название, FPS и время", "Name, FPS and time");
            case ARMOR -> Config.t("Твоя броня на экране", "Your armor on screen");
            case SKY -> Config.t("Свой цвет неба", "Custom sky color");
            case FOG -> Config.t("Цветной туман", "Colored fog");
            case STRETCH -> Config.t("Растянутая картинка", "Stretched view");
            case HAND_POS -> Config.t("Сдвиг правой и левой руки", "Move your right and left hand");
            case ITEM_PHYSICS -> Config.t("Вещи кувыркаются и ложатся на землю", "Dropped items tumble and lie flat");
            case NO_SHAKE -> Config.t("Камера не трясётся от урона", "No camera shake on damage");
            case OPTIMIZATION -> Config.t("Выше FPS за счёт графики, ПКМ: уровень", "More FPS, lower graphics. RMB: level");
            case BLOCK_OUTLINE -> Config.t("Цветная рамка блока под прицелом", "Colored box on the aimed block");
            case PLACE_SOUND -> Config.t("Свой звук при установке блока", "Your sound when placing a block");
            case SCREEN_PARTICLES -> Config.t("Фигурки летают по экрану, ПКМ: настройки", "Shapes fly across the screen");
            case COMBO -> Config.t("Считает удары подряд", "Counts hits in a row");
            case LOW_HEALTH -> Config.t("Красные края при низком здоровье", "Red edges on low health");
            default -> "";
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        long now = System.currentTimeMillis();
        float ease = Math.min(1f, (now - lastFrame) / 90f);
        lastFrame = now;
        float scale = scale();
        double mx = mouseX / scale, my = mouseY / scale;
        int accent = 0xFF000000 | Config.accent();
        g.fillGradient(0, 0, width, height, 0x90000000, 0x60000000 | Config.accent());
        // медленно всплывающие искры на фоне
        for (int i = 0; i < 36; i++) {
            int px = (int) ((i * 131L + now / (90 + i % 4 * 30)) % Math.max(1, width));
            int py = height - (int) ((i * 71L + now / (35 + i % 5 * 12)) % Math.max(1, height));
            Style.round(g, px, py, 2 + i % 2, 2 + i % 2, 1, 0x70000000 | Config.accent());
        }
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        int middle = startX() + TOTAL / 2;
        g.centeredText(font, "L U M I N A", middle, startY() - 22, Style.lit(0xFFFFFFFF));
        Style.gradient(g, middle - 50, startY() - 11, 100, 2, 1, Style.lit(accent), Style.lit(Style.accent2()));

        String hint = Config.t("ЛКМ: вкл/выкл   ПКМ: настройки", "LMB: toggle   RMB: settings");
        for (int c = 0; c < COLUMNS.length; c++) {
            float t = Math.clamp((now - opened - c * 60) / 320f, 0f, 1f);
            float out = 1 - (1 - t) * (1 - t) * (1 - t);
            int x = startX() + c * (CW + GAP);
            int y = startY() + (int) ((1 - out) * 60);
            int h = HEAD + rows(c) * ROW + 3;
            Style.window(g, x, y, CW, h, Config.menuStyle);
            g.centeredText(font, columnName(c), x + CW / 2, y + 8, Style.lit(0xFFFFFFFF));
            Style.gradient(g, x + 14, y + HEAD - 4, CW - 28, 2, 1, Style.lit(accent), Style.lit(Style.accent2()));

            for (int r = 0; r < rows(c); r++) {
                int ry = y + HEAD + r * ROW;
                boolean hover = mx >= x && mx < x + CW && my >= ry && my < ry + ROW;
                boolean feature = r < COLUMNS[c].length;
                float on = 0f;
                if (feature) {
                    int id = COLUMNS[c][r].ordinal();
                    ON[id] += ((Config.on(COLUMNS[c][r]) ? 1f : 0f) - ON[id]) * ease;
                    on = ON[id];
                    if (hover) hint = about(COLUMNS[c][r]);
                }
                hovered[c][r] += ((hover ? 1f : 0f) - hovered[c][r]) * ease;
                Style.button(g, x + 3, ry, CW - 6, ROW - 2, on, hovered[c][r]);
                String text = feature ? COLUMNS[c][r].title() : option(r - COLUMNS[c].length);
                int color = Style.lit(feature ? Style.mix(0xFF9096A8, 0xFFFFFFFF, Math.max(on, hovered[c][r])) : 0xFFFFFFFF);
                if (feature && Config.get(Config.Opt.BUTTON_STYLE) == 3) {
                    g.text(font, font.plainSubstrByWidth(text, CW - 24), x + 6, ry + 5, color, false);
                } else {
                    g.centeredText(font, text, x + CW / 2 + (int) (2 * hovered[c][r]), ry + 5, color);
                }
            }
        }
        int hintWidth = font.width(hint) + 20;
        Style.round(g, middle - hintWidth / 2, startY() + 152, hintWidth, 16, Style.radius(), Style.lit(0xD00B0C13));
        g.centeredText(font, hint, middle, startY() + 156, Style.lit(0xFFD8DBE6));
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() / scale(), my = event.y() / scale();
        boolean right = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = startX() + c * (CW + GAP);
            for (int r = 0; r < rows(c); r++) {
                int ry = startY() + HEAD + r * ROW;
                if (mx < x || mx >= x + CW || my < ry || my >= ry + ROW) continue;
                if (r < COLUMNS[c].length) {
                    if (right) minecraft.gui.setScreen(new SettingsScreen(this, COLUMNS[c][r]));
                    else Config.toggle(COLUMNS[c][r]);
                } else {
                    int i = r - COLUMNS[c].length;
                    int step = right ? -1 : 1;
                    if (i == 0) minecraft.gui.setScreen(new SettingsScreen(this, Feature.LOOK));
                    else if (i == 1) Config.menuStyle = Math.floorMod(Config.menuStyle + step, 3);
                    else if (i == 2) Config.cycleTheme(step);
                    else Config.lang = 1 - Config.lang;
                    Config.save();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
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
