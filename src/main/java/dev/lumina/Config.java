package dev.lumina;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public enum Feature {
        CHINA_HAT("China Hat (вид F5)"),
        TRAIL("Шлейф за игроком"),
        AURA("Орбиты вокруг тебя"),
        HIT_PARTICLES("Партиклы при ударе"),
        JUMP_CIRCLE("Круг при прыжке"),
        TARGET_HUD("Target HUD"),
        WATERMARK("Водяной знак и FPS"),
        COORDS("Координаты"),
        KEYSTROKES("Нажатые клавиши"),
        ARMOR("HUD брони");

        public final String title;

        Feature(String title) {
            this.title = title;
        }
    }

    public static final int[] COLORS = {0x8B5CF6, 0xEC4899, 0x06B6D4, 0x22C55E, 0xF59E0B, 0xEF4444};
    private static final boolean[] ENABLED = new boolean[Feature.values().length];
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumina.properties");
    public static int color = 0;
    public static boolean rainbow = false;

    static {
        for (int i = 0; i < ENABLED.length; i++) ENABLED[i] = true;
    }

    public static boolean on(Feature f) {
        return ENABLED[f.ordinal()];
    }

    public static void toggle(Feature f) {
        ENABLED[f.ordinal()] = !ENABLED[f.ordinal()];
        save();
    }

    /** Акцентный цвет без альфа-канала. */
    public static int accent() {
        if (!rainbow) return COLORS[color];
        float hue = (System.currentTimeMillis() % 4000L) / 4000f;
        return java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0xFFFFFF;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Feature f : Feature.values()) {
                ENABLED[f.ordinal()] = Boolean.parseBoolean(p.getProperty(f.name(), "true"));
            }
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
            rainbow = Boolean.parseBoolean(p.getProperty("rainbow", "false"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("[Lumina] config load failed: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(on(f)));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("rainbow", String.valueOf(rainbow));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Lumina");
        } catch (IOException e) {
            System.err.println("[Lumina] config save failed: " + e);
        }
    }
}
