package dev.lumina;

import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Constructor;

public class LuminaTitleScreen extends Screen {
    public LuminaTitleScreen() {
        super(Component.literal("Lumina"));
    }

    private String[] buttons() {
        return new String[]{
                Config.t("Одиночная игра", "Singleplayer"),
                Config.t("Сетевая игра", "Multiplayer"),
                "Lumina Visuals",
                Config.t("Настройки", "Options"),
                Config.t("Выйти из игры", "Quit game")};
    }

    private int buttonY(int i) {
        return height / 2 - 40 + i * 24;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int accent = Config.accent();
        g.fillGradient(0, 0, width, height, 0xFF08080F, 0xFF000000 | ((accent >> 2) & 0x3F3F3F));

        long time = System.currentTimeMillis();
        // медленно плавающие цветные капли под стеклом
        for (int i = 0; i < 5; i++) {
            double t = time / (4200.0 + i * 900) + i * 1.9;
            int cx = (int) (width * (0.5 + 0.38 * Math.cos(t)));
            int cy = (int) (height * (0.5 + 0.36 * Math.sin(t * 1.3)));
            int color = i % 2 == 0 ? accent : ((accent & 0xFF) << 16 | (accent >> 8 & 0xFFFF));
            for (int ring = 3; ring > 0; ring--) {
                int r = (18 + i * 5) * ring * 2 / 3;
                Style.glassFill(g, cx - r, cy - r, r * 2, r * 2, r, 0x0C000000 | color, 0x0C000000 | color);
            }
        }
        Style.panel(g, width / 2 - 108, height / 2 - 104, 216, 232, Config.menuStyle);

        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f - 84);
        g.pose().scale(3f, 3f);
        g.centeredText(font, "LUMINA", 0, 0, 0xFF000000 | accent);
        g.pose().popMatrix();
        g.centeredText(font, "Minecraft 26.3", width / 2, height / 2 - 56, 0xFFAAAABB);

        String[] names = buttons();
        for (int i = 0; i < names.length; i++) {
            int x = width / 2 - 90, y = buttonY(i);
            boolean hover = inside(mouseX, mouseY, x, y);
            Style.panel(g, x, y, 180, 20, Config.menuStyle);
            if (hover) Style.cell(g, x, y, 180, 20, true);
            g.centeredText(font, names[i], width / 2, y + 6, 0xFFFFFFFF);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < 5; i++) {
            if (!inside(event.x(), event.y(), width / 2 - 90, buttonY(i))) continue;
            switch (i) {
                case 0 -> minecraft.gui.setScreen(new SelectWorldScreen(this));
                case 1 -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
                case 2 -> minecraft.gui.setScreen(new MenuScreen(this));
                case 3 -> openOptions();
                default -> minecraft.stop();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    // Конструктор экрана настроек меняется между версиями, поэтому подбираем аргументы по типам
    private void openOptions() {
        for (Constructor<?> c : OptionsScreen.class.getConstructors()) {
            Class<?>[] types = c.getParameterTypes();
            Object[] args = new Object[types.length];
            for (int i = 0; i < types.length; i++) {
                if (types[i] == Screen.class) args[i] = this;
                else if (types[i] == Options.class) args[i] = minecraft.options;
                else if (types[i] == boolean.class) args[i] = false;
            }
            try {
                minecraft.gui.setScreen((Screen) c.newInstance(args));
                return;
            } catch (ReflectiveOperationException | IllegalArgumentException e) {
                System.err.println("[Lumina] options failed: " + e);
            }
        }
    }

    private static boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 180 && my >= y && my < y + 20;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
