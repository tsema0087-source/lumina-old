package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumina.Config.Feature;
import dev.lumina.Config.Opt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private final Feature feature;
    private final List<Opt> options;

    private Opt dragged;

    public SettingsScreen(Screen parent, Feature feature) {
        super(Component.literal(feature.title()));
        this.parent = parent;
        this.feature = feature;
        this.options = Arrays.stream(Opt.values()).filter(o -> o.feature == feature).toList();
    }

    private int panelHeight() {
        return 36 + (options.size() + 2) * 22;
    }

    private int rowY(int i) {
        return (height - panelHeight()) / 2 + 28 + i * 22;
    }

    private String label(int i) {
        if (i < options.size()) return options.get(i).label();
        if (i == options.size()) {
            return Config.on(feature) ? Config.t("Функция включена", "Enabled")
                    : Config.t("Функция выключена", "Disabled");
        }
        return Config.t("< Назад", "< Back");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = width / 2 - 100, y = (height - panelHeight()) / 2;
        Style.panel(g, x, y, 200, panelHeight(), Config.menuStyle);
        g.centeredText(font, feature.title(), width / 2, y + 10, 0xFF000000 | Config.accent());
        for (int i = 0; i < options.size() + 2; i++) {
            boolean hover = inside(mouseX, mouseY, i);
            g.fill(x + 8, rowY(i), x + 192, rowY(i) + 19, hover ? 0x50FFFFFF : 0x20FFFFFF);
            g.fill(x + 8, rowY(i), x + 10, rowY(i) + 19, 0xFF000000 | Config.accent());
            if (i < options.size() && options.get(i).slider()) {
                Opt o = options.get(i);
                if (o == dragged) slide(o, mouseX);
                int knob = width / 2 - 86 + Config.get(o) * 172 / (o.steps() - 1);
                g.centeredText(font, label(i), width / 2, rowY(i) + 2, 0xFFFFFFFF);
                g.fill(width / 2 - 86, rowY(i) + 14, width / 2 + 86, rowY(i) + 15, 0x60FFFFFF);
                g.fill(width / 2 - 86, rowY(i) + 14, knob, rowY(i) + 15, 0xFF000000 | Config.accent());
                Style.rounded(g, knob - 4, rowY(i) + 11, 8, 8, 0xFFFFFFFF);
            } else {
                g.centeredText(font, label(i), width / 2, rowY(i) + 6, 0xFFFFFFFF);
            }
        }
        String status = null;
        if (feature == Feature.STRETCH) status = status(Hooks.projection);
        if (status != null) g.centeredText(font, status, width / 2, y + panelHeight() + 6, 0xFFDDDDEE);
    }

    private static String status(boolean works) {
        return works ? Config.t("Подключено к игре", "Hooked")
                : Config.t("Не подключено (или рука ещё не рисовалась)", "Not hooked yet");
    }

    private void slide(Opt o, double mouseX) {
        double t = (mouseX - (width / 2 - 86)) / 172.0;
        Config.set(o, (int) Math.round(t * (o.steps() - 1)));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged != null) {
            dragged = null;
            Config.save();
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int step = event.button() == InputConstants.MOUSE_BUTTON_RIGHT ? -1 : 1;
        for (int i = 0; i < options.size() + 2; i++) {
            if (!inside(event.x(), event.y(), i)) continue;
            if (i < options.size() && options.get(i).slider()) {
                dragged = options.get(i);
                slide(dragged, event.x());
            } else if (i < options.size()) Config.cycle(options.get(i), step);
            else if (i == options.size()) Config.toggle(feature);
            else onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean inside(double mx, double my, int i) {
        return mx >= width / 2 - 92 && mx < width / 2 + 92 && my >= rowY(i) && my < rowY(i) + 19;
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
