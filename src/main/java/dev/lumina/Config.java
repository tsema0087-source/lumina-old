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
        CHINA_HAT("China Hat (F5)", "China Hat (F5)"),
        TRAIL("Шлейф", "Trail"),
        AURA("Орбиты (F5)", "Orbits (F5)"),
        HIT_PARTICLES("Партиклы удара", "Hit particles"),
        JUMP_CIRCLE("Круг при прыжке", "Jump circle"),
        TARGET_HUD("Target HUD", "Target HUD"),
        WATERMARK("Водяной знак и FPS", "Watermark and FPS"),
        COORDS("Координаты", "Coordinates"),
        KEYSTROKES("Клавиши", "Keystrokes"),
        ARMOR("HUD брони", "Armor HUD"),
        TITLE_MENU("Главное меню", "Main menu");

        private final String ru, en;

        Feature(String ru, String en) {
            this.ru = ru;
            this.en = en;
        }

        public String title() {
            return Config.t(ru, en);
        }
    }

    public static final int[] COLORS = {0x8B5CF6, 0xEC4899, 0x06B6D4, 0x22C55E, 0xF59E0B, 0xEF4444};
    public static final int[] SKY = {-1, 0x8B5CF6, 0xF472B6, 0x0EA5E9, 0x16A34A, 0xF97316, 0xB91C1C, 0x05050A};

    private static final boolean[] ENABLED = new boolean[Feature.values().length];
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumina-v2.properties");

    public static int color, menuStyle, hudStyle, sky, death, lang;

    public static String t(String ru, String en) {
        return lang == 0 ? ru : en;
    }

    public static boolean on(Feature f) {
        return ENABLED[f.ordinal()];
    }

    public static void toggle(Feature f) {
        ENABLED[f.ordinal()] = !ENABLED[f.ordinal()];
        save();
    }

    public static int accent() {
        if (color < COLORS.length) return COLORS[color];
        float hue = (System.currentTimeMillis() % 4000L) / 4000f;
        return java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0xFFFFFF;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Feature f : Feature.values()) {
                ENABLED[f.ordinal()] = Boolean.parseBoolean(p.getProperty(f.name(), "false"));
            }
            color = read(p, "color", COLORS.length + 1);
            menuStyle = read(p, "menuStyle", 3);
            hudStyle = read(p, "hudStyle", 3);
            sky = read(p, "sky", SKY.length);
            death = read(p, "death", 6);
            lang = read(p, "lang", 2);
        } catch (IOException | NumberFormatException e) {
            System.err.println("[Lumina] config load failed: " + e);
        }
    }

    private static int read(Properties p, String key, int size) {
        return Math.floorMod(Integer.parseInt(p.getProperty(key, "0")), size);
    }

    public static void save() {
        Properties p = new Properties();
        for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(on(f)));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("menuStyle", String.valueOf(menuStyle));
        p.setProperty("hudStyle", String.valueOf(hudStyle));
        p.setProperty("sky", String.valueOf(sky));
        p.setProperty("death", String.valueOf(death));
        p.setProperty("lang", String.valueOf(lang));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Lumina");
        } catch (IOException e) {
            System.err.println("[Lumina] config save failed: " + e);
        }
    }
}
