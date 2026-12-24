package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumina.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int CW = 92, GAP = 3, HEAD = 22, ROW = 18, TOTAL = CW * 5 + GAP * 4;
    private static final Feature[][] COLUMNS = {
            {Feature.CHINA_HAT, Feature.TRAIL, Feature.AURA, Feature.JUMP_CIRCLE, Feature.AUTO_SPRINT},
            {Feature.TARGET_HUD, Feature.HIT_PARTICLES, Feature.HIT_MARKER, Feature.DAMAGE, Feature.DEATH},
            {Feature.WATERMARK, Feature.COORDS, Feature.KEYSTROKES, Feature.ARMOR, Feature.SPEED},
            {Feature.SKY, Feature.FOG, Feature.STRETCH},
            {Feature.HAND_POS}};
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
        return (int) ((height / scale() - 170) / 2);
    }

    private int rows(int column) {
        return COLUMNS[column].length + (column == 4 ? 4 : 0);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        float scale = scale();
        double mx = mouseX / scale, my = mouseY / scale;
        int accent = 0xFF000000 | Config.accent();
        g.fill(0, 0, width, height, 0x70000000);
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);

        for (int c = 0; c < COLUMNS.length; c++) {
            // колонки по очереди падают сверху при открытии
            float t = Math.clamp((System.currentTimeMillis() - opened - c * 50) / 220f, 0f, 1f);
            int x = startX() + c * (CW + GAP);
            int y = startY() - (int) ((1 - t) * (1 - t) * 80);
            int h = HEAD + rows(c) * ROW + 3;
            Style.window(g, x, y, CW, h, Config.menuStyle);
            g.fill(x + Style.radius(), y, x + CW - Style.radius(), y + 2, Style.lit(accent));
            g.centeredText(font, columnName(c), x + CW / 2, y + 8, 0xFFFFFFFF);

            for (int r = 0; r < rows(c); r++) {
                int ry = y + HEAD + r * ROW;
                boolean hover = mx >= x && mx < x + CW && my >= ry && my < ry + ROW;
                boolean feature = r < COLUMNS[c].length;
                boolean on = feature && Config.on(COLUMNS[c][r]);
                Style.button(g, x + 3, ry, CW - 6, ROW - 2, on, hover);
                String text = feature ? COLUMNS[c][r].title() : option(r - COLUMNS[c].length);
                int color = Style.lit(on || !feature ? 0xFFFFFFFF : 0xFF8A8F9E);
                // у тумблера справа переключатель, поэтому текст прижат влево
                if (feature && Config.get(Config.Opt.BUTTON_STYLE) == 3) {
                    g.text(font, font.plainSubstrByWidth(text, CW - 24), x + 6, ry + 4, color, false);
                } else {
                    g.centeredText(font, text, x + CW / 2, ry + 4, color);
                }
            }
        }
        g.centeredText(font, Config.t("ЛКМ: вкл/выкл   ПКМ: настройки", "LMB: toggle   RMB: settings"),
                (int) (width / scale / 2), startY() + 158, 0xFFD0D3DD);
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
