package dev.lumina;

import dev.lumina.Config.Feature;
import dev.lumina.Config.Opt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;

/** Эффекты поверх экрана: партиклы, счётчик комбо и предупреждение о здоровье. */
public final class Overlay {
    private static final String[] HEART = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."};
    private static final String[] STAR = {"...#...", "...#...", "..###..", "#######", "..###..", "...#...", "...#..."};
    private static final String[] DIAMOND = {"..#..", ".###.", "#####", ".###.", "..#.."};
    private static final String[] DOT = {".###.", "#####", "#####", "#####", ".###."};

    public static void render(GuiGraphicsExtractor g, Minecraft mc) {
        int w = g.guiWidth(), h = g.guiHeight();
        if (Config.on(Feature.SCREEN_PARTICLES)) particles(g, w, h);
        if (Config.on(Feature.LOW_HEALTH)) warning(g, mc, w, h);
        // в чате вместо счётчика рисуется перетаскиваемый пример
        if (Config.on(Feature.COMBO) && Visuals.combo > 1 && !(mc.gui.screen() instanceof ChatScreen)) {
            combo(g, mc, Visuals.combo, comboX(w), comboY(h));
        }
    }

    public static final int COMBO_W = 90, COMBO_H = 24;

    public static int comboX(int screen) {
        int x = Config.comboX >= 0 ? (int) (Config.comboX * screen) : (screen - COMBO_W) / 2;
        return Math.clamp(x, 0, Math.max(0, screen - COMBO_W));
    }

    public static int comboY(int screen) {
        int y = Config.comboY >= 0 ? (int) (Config.comboY * screen) : screen / 2 + 60;
        return Math.clamp(y, 0, Math.max(0, screen - COMBO_H));
    }

    /** Рисует счётчик внутри рамки COMBO_W на COMBO_H с левым верхним углом x, y. */
    public static void combo(GuiGraphicsExtractor g, Minecraft mc, int value, int x, int y) {
        int accent = 0xFF000000 | Config.accent();
        int middle = x + COMBO_W / 2;
        String text = value + " COMBO";
        int width = mc.font.width(text) + 16;
        switch (Config.get(Opt.COMBO_STYLE)) {
            case 1 -> {
                Style.round(g, middle - width / 2 - 3, y + 3, width + 6, 18, 9, 0xE0101118);
                Style.gradient(g, middle - width / 2 - 1, y + 5, width + 2, 14, 7, accent, Style.accent2());
                g.centeredText(mc.font, text, middle, y + 8, 0xFFFFFFFF);
            }
            case 2 -> {
                g.pose().pushMatrix();
                g.pose().translate(middle, y);
                g.pose().scale(2f, 2f);
                g.centeredText(mc.font, "x" + value, 0, 1, accent);
                g.pose().popMatrix();
                g.centeredText(mc.font, "COMBO", middle, y + 17, 0xFFFFFFFF);
            }
            case 3 -> {
                // языки пламени за плашкой растут вместе с комбо
                double t = System.currentTimeMillis() / 90.0;
                for (int i = 0; i < width; i += 3) {
                    int height = (int) (4 + Math.min(value, 10) * 0.6 + 3 * Math.sin(t + i * 0.9));
                    g.fillGradient(middle - width / 2 + i, y + 6 - height, middle - width / 2 + i + 2, y + 6,
                            0x00FF3000, 0xF0FF9000);
                }
                Style.round(g, middle - width / 2, y + 6, width, 17, 5, 0xF0200A05);
                g.centeredText(mc.font, text, middle, y + 10, 0xFFFFB020);
            }
            default -> {
                Style.panel(g, middle - width / 2, y + 4, width, 17, 0);
                g.centeredText(mc.font, text, middle, y + 8, accent);
            }
        }
    }

    private static void particles(GuiGraphicsExtractor g, int w, int h) {
        int count = new int[]{25, 50, 90}[Config.get(Opt.PART_COUNT)];
        int cell = 1 + Config.get(Opt.PART_SIZE);
        double speed = new double[]{8, 20, 45}[Config.get(Opt.PART_SPEED)];
        int alpha = new int[]{70, 140, 230}[Config.get(Opt.PART_OPACITY)];
        String[] shape = switch (Config.get(Opt.PART_SHAPE)) {
            case 1 -> STAR;
            case 2 -> HEART;
            case 3 -> DIAMOND;
            default -> DOT;
        };
        int motion = Config.get(Opt.PART_MOTION);
        double t = (System.currentTimeMillis() % 3_600_000L) / 1000.0;

        for (int i = 0; i < count; i++) {
            // у каждой частицы своя постоянная «случайность» по номеру
            double a = frac(i * 0.6180339), b = frac(i * 0.7548776), k = 0.6 + frac(i * 0.5698403) * 0.8;
            double x = a * w, y = b * h;
            double move = t * speed * k;
            double wobble = Math.sin(t * k + i) * 8;
            switch (motion) {
                case 0 -> { y += move; x += wobble; }          // снег
                case 1 -> { y -= move; x += wobble; }          // вверх
                case 2 -> { x += move * 2; y += wobble; }      // ветер
                case 3 -> {                                     // вихрь
                    double angle = a * Math.PI * 2 + move / 90;
                    double r = 20 + b * Math.max(w, h) * 0.55;
                    x = w / 2.0 + Math.cos(angle) * r;
                    y = h / 2.0 + Math.sin(angle) * r * 0.6;
                }
                default -> {                                    // парение
                    x += Math.sin(t * speed / 60 * k + i) * 30;
                    y += Math.cos(t * speed / 75 * k + i * 2) * 30;
                }
            }
            int px = (int) (motion == 3 ? x : mod(x, w));
            int py = (int) (motion == 3 ? y : mod(y, h));
            int color = alpha << 24 | Config.color(Opt.PART_COLOR, (float) a);
            sprite(g, shape, px, py, cell, color);
        }
    }

    private static void sprite(GuiGraphicsExtractor g, String[] shape, int x, int y, int cell, int color) {
        for (int row = 0; row < shape.length; row++) {
            String line = shape[row];
            int from = -1;
            for (int col = 0; col <= line.length(); col++) {
                boolean on = col < line.length() && line.charAt(col) == '#';
                if (on && from < 0) from = col;
                if (!on && from >= 0) {
                    g.fill(x + from * cell / 2, y + row * cell / 2,
                            x + col * cell / 2, y + (row + 1) * cell / 2, color);
                    from = -1;
                }
            }
        }
    }

    private static void warning(GuiGraphicsExtractor g, Minecraft mc, int w, int h) {
        float limit = new float[]{6f, 10f, 14f}[Config.get(Opt.HEALTH_LIMIT)];
        if (mc.player.getHealth() > limit || mc.player.isDeadOrDying()) return;
        double pulse = 0.6 + 0.4 * Math.sin(System.currentTimeMillis() / 160.0);
        int red = (int) (130 * pulse) << 24 | 0xFF2030;
        int clear = 0x00FF2030;
        int edge = Math.max(16, h / 7);
        g.fillGradient(0, 0, w, edge, red, clear);
        g.fillGradient(0, h - edge, w, h, clear, red);
        Style.gradient(g, 0, 0, edge, h, 0, red, clear);
        Style.gradient(g, w - edge, 0, edge, h, 0, clear, red);
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    private static double mod(double v, double m) {
        return ((v % m) + m) % m;
    }
}
