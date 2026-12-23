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
            Style.rounded(g, x + 8, rowY(i), 184, 19, hover ? 0xFF2A2A38 : 0xFF1A1A24);
            g.centeredText(font, label(i), width / 2, rowY(i) + 6, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int step = event.button() == InputConstants.MOUSE_BUTTON_RIGHT ? -1 : 1;
        for (int i = 0; i < options.size() + 2; i++) {
            if (!inside(event.x(), event.y(), i)) continue;
            if (i < options.size()) Config.cycle(options.get(i), step);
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
