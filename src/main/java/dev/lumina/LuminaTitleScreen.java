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

    private final float[] hovers = new float[5];

    private int buttonY(int i) {
        return height / 2 - 30 + i * 24;
    }

    private int buttonX() {
        return Math.max(20, width / 10);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int accent = Config.accent();
        int solid = 0xFF000000 | accent;
        int horizon = height * 62 / 100;
        g.fillGradient(0, 0, width, horizon, 0xFF04040A, 0xFF000000 | ((accent >> 2) & 0x3F3F3F));
        g.fill(0, horizon, width, height, 0xFF050509);

        // неоновое солнце из горизонтальных полос
        int sunX = width * 70 / 100, radius = Math.max(30, height / 5);
        for (int dy = -radius; dy < 0; dy += 4) {
            int half = (int) Math.sqrt(radius * radius - dy * dy);
            g.fill(sunX - half, horizon + dy, sunX + half, horizon + dy + 3, 0xB0000000 | accent);
        }
        // сетка, бегущая на зрителя
        double move = (System.currentTimeMillis() % 1200) / 1200.0;
        for (int i = 0; i < 9; i++) {
            double k = (i + move) / 9.0;
            int y = horizon + (int) (k * k * (height - horizon));
            g.fill(0, y, width, y + 1, 0x90000000 | accent);
        }
        for (int i = -9; i <= 9; i++) {
            for (int y = horizon; y < height; y += 2) {
                int x = sunX + i * (6 + (y - horizon) * 90 / Math.max(1, height - horizon));
                g.fill(x, y, x + 1, y + 2, 0x60000000 | accent);
            }
        }
        g.fill(0, horizon, width, horizon + 1, solid);

        // мерцающие звёзды
        long now = System.currentTimeMillis();
        for (int i = 0; i < 70; i++) {
            int px = (int) (i * 197L % Math.max(1, width));
            int py = (int) (i * 89L % Math.max(1, horizon - 10));
            int alpha = 60 + (int) (150 * Math.abs(Math.sin(now / 900.0 + i)));
            g.fill(px, py, px + 1, py + 1, alpha << 24 | 0xFFFFFF);
        }

        int bx = buttonX();
        Style.window(g, bx - 12, height / 2 - 88, 194, 180, Config.menuStyle);
        g.pose().pushMatrix();
        g.pose().translate(bx, height / 2f - 76);
        g.pose().scale(3.5f, 3.5f);
        g.text(font, "LUMINA", 1, 1, solid, false);
        g.text(font, "LUMINA", 0, 0, 0xFFFFFFFF, false);
        g.pose().popMatrix();
        g.text(font, "VISUALS // 26.3", bx, height / 2 - 46, Style.accent2(), true);

        String[] names = buttons();
        for (int i = 0; i < names.length; i++) {
            int y = buttonY(i);
            hovers[i] += ((inside(mouseX, mouseY, bx, y) ? 1f : 0f) - hovers[i]) * 0.2f;
            float h = hovers[i];
            Style.round(g, bx, y, 170, 20, Style.radius(), Style.mix(0x18FFFFFF, 0x30FFFFFF, h));
            if (h > 0.02f) {
                Style.gradient(g, bx, y, 170, 20, Style.radius(),
                        (int) (230 * h) << 24 | accent, (int) (230 * h) << 24 | Style.accent2() & 0xFFFFFF);
            }
            g.text(font, names[i], bx + 10 + (int) (8 * h), y + 6, 0xFFFFFFFF, true);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < 5; i++) {
            if (!inside(event.x(), event.y(), buttonX(), buttonY(i))) continue;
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
        return mx >= x && mx < x + 170 && my >= y && my < y + 20;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
