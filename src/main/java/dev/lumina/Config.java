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
        JUMP_CIRCLE("Прыжок-круг", "Jump circle"),
        DEATH("Эффект смерти", "Death effect"),
        TARGET_HUD("Target HUD", "Target HUD"),
        WATERMARK("Водяной знак", "Watermark"),
        ARMOR("HUD брони", "Armor HUD"),
        SKY("Цвет неба", "Sky color"),
        FOG("Туман", "Fog"),
        HIT_MARKER("Хитмаркер", "Hit marker"),
        DAMAGE("Цифры урона", "Damage numbers"),
        HAND_POS("Положение рук", "Hand position"),
        STRETCH("Растяг экрана", "Screen stretch"),
        AUTO_SPRINT("Автоспринт", "Auto sprint"),
        ITEM_PHYSICS("Физика вещей", "Item physics"),
        NO_SHAKE("Без тряски", "No hurt shake"),
        OPTIMIZATION("Оптимизация", "Optimization"),
        BLOCK_OUTLINE("Выделение блока", "Block outline"),
        PLACE_SOUND("Звук блоков", "Place sound"),
        SCREEN_PARTICLES("Партиклы экрана", "Screen particles"),
        COMBO("Счётчик комбо", "Combo counter"),
        LOW_HEALTH("Мало здоровья", "Low health"),
        LOOK("Оформление", "Appearance");

        private final String ru, en;

        Feature(String ru, String en) {
            this.ru = ru;
            this.en = en;
        }

        public String title() {
            return t(ru, en);
        }
    }

    // Наборы значений: "русский|english"
    private static final String[] COLOR = {"Тема|Theme", "Фиолет|Violet", "Розовый|Pink", "Голубой|Cyan",
            "Зелёный|Green", "Жёлтый|Yellow", "Красный|Red", "Радуга|Rainbow"};
    private static final String[] WORLD = {"Фиолет|Violet", "Розовый|Pink", "Голубой|Blue", "Зелёный|Green",
            "Закат|Sunset", "Красный|Red", "Ночь|Night", "Белый|White"};
    private static final String[] SIZE = {"Маленький|Small", "Средний|Medium", "Большой|Large"};
    private static final String[] AMOUNT = {"Мало|Few", "Средне|Medium", "Много|Many"};
    private static final String[] TIME = {"Коротко|Short", "Средне|Medium", "Долго|Long"};
    private static final String[] YESNO = {"Да|Yes", "Нет|No"};
    private static final String[] HUD = {"Графит|Slate", "Чёрный|Black", "Контур|Outline"};

    private static final String[] SHIFT = range(-50, 50, 5, "");
    private static final String[] RATIO = range(60, 140, 5, "%");

    private static final String[] ROUND = range(0, 10, 1, "");
    private static final String[] BRIGHT = range(40, 160, 10, "%");

    private static String[] range(int from, int to, int step, String unit) {
        String[] out = new String[(to - from) / step + 1];
        for (int i = 0; i < out.length; i++) {
            int v = from + i * step;
            out[i] = v + unit + "|" + v + unit;
        }
        return out;
    }

    public enum Opt {
        HAT_COLOR(Feature.CHINA_HAT, "Цвет", "Color", COLOR, 0),
        HAT_SIZE(Feature.CHINA_HAT, "Размер", "Size", SIZE, 1),
        HAT_OPACITY(Feature.CHINA_HAT, "Плотность", "Opacity",
                new String[]{"Прозрачная|Light", "Средняя|Medium", "Плотная|Solid"}, 1),
        HAT_LINES(Feature.CHINA_HAT, "Контур", "Outline", YESNO, 0),
        TRAIL_COLOR(Feature.TRAIL, "Цвет", "Color", COLOR, 0),
        TRAIL_LENGTH(Feature.TRAIL, "Длина", "Length", TIME, 1),
        TRAIL_HEIGHT(Feature.TRAIL, "Высота", "Height", SIZE, 1),
        AURA_COLOR(Feature.AURA, "Цвет", "Color", COLOR, 0),
        AURA_COUNT(Feature.AURA, "Количество", "Count", AMOUNT, 1),
        AURA_SPEED(Feature.AURA, "Скорость", "Speed",
                new String[]{"Медленно|Slow", "Средне|Medium", "Быстро|Fast"}, 1),
        HIT_COLOR(Feature.HIT_PARTICLES, "Цвет", "Color", COLOR, 0),
        HIT_SHAPE(Feature.HIT_PARTICLES, "Форма", "Shape",
                new String[]{"Звёзды|Stars", "Сердца|Hearts", "Ромбы|Diamonds"}, 0),
        HIT_COUNT(Feature.HIT_PARTICLES, "Количество", "Count", AMOUNT, 1),
        HIT_SIZE(Feature.HIT_PARTICLES, "Размер", "Size", SIZE, 1),
        JUMP_COLOR(Feature.JUMP_CIRCLE, "Цвет", "Color", COLOR, 0),
        JUMP_SIZE(Feature.JUMP_CIRCLE, "Размер", "Size", SIZE, 1),
        JUMP_TIME(Feature.JUMP_CIRCLE, "Длительность", "Duration", TIME, 1),
        DEATH_TYPE(Feature.DEATH, "Эффект", "Effect",
                new String[]{"Молния|Lightning", "Души|Souls", "Сердца|Hearts", "Взрыв|Shockwave", "Фейерверк|Firework"}, 0),
        DEATH_COLOR(Feature.DEATH, "Цвет", "Color", COLOR, 0),
        DEATH_SIZE(Feature.DEATH, "Размер", "Size", SIZE, 1),
        TARGET_STYLE(Feature.TARGET_HUD, "Стиль Target HUD", "Target HUD style",
                new String[]{"Карточка|Card", "Компакт|Compact", "Контур|Outline", "Капсула|Capsule"}, 0),
        TARGET_HOLD(Feature.TARGET_HUD, "Задержка", "Hide delay",
                new String[]{"Сразу|Instant", "1 сек|1 s", "2 сек|2 s", "3 сек|3 s", "5 сек|5 s"}, 0),
        TARGET_POS(Feature.TARGET_HUD, "Позиция", "Position",
                new String[]{"Справа|Right", "Снизу|Bottom", "Сверху|Top"}, 0),
        WATERMARK_STYLE(Feature.WATERMARK, "Водяной знак", "Watermark",
                new String[]{"Панель|Panel", "Капсула|Capsule", "Минимал|Minimal", "Блоки|Blocks"}, 0),
        ARMOR_SIDE(Feature.ARMOR, "Сторона", "Side", new String[]{"Справа|Right", "Слева|Left"}, 0),
        SKY_COLOR(Feature.SKY, "Цвет", "Color", WORLD, 0),
        MARKER_COLOR(Feature.HIT_MARKER, "Цвет", "Color", COLOR, 0),
        DAMAGE_COLOR(Feature.DAMAGE, "Цвет", "Color", COLOR, 6),
        HAND_RIGHT_X(Feature.HAND_POS, "Правая: вбок", "Right: side", SHIFT, 10),
        HAND_RIGHT_Y(Feature.HAND_POS, "Правая: высота", "Right: height", SHIFT, 10),
        HAND_RIGHT_Z(Feature.HAND_POS, "Правая: дальше", "Right: depth", SHIFT, 10),
        HAND_LEFT_X(Feature.HAND_POS, "Левая: вбок", "Left: side", SHIFT, 10),
        HAND_LEFT_Y(Feature.HAND_POS, "Левая: высота", "Left: height", SHIFT, 10),
        HAND_LEFT_Z(Feature.HAND_POS, "Левая: дальше", "Left: depth", SHIFT, 10),
        STRETCH_WIDTH(Feature.STRETCH, "Ширина обзора", "View width", RATIO, 3),
        BUTTON_STYLE(Feature.LOOK, "Кнопки", "Buttons",
                new String[]{"Заливка|Filled", "Полоска|Stripe", "Контур|Outline", "Тумблер|Switch"}, 0),
        ROUNDING(Feature.LOOK, "Скругление", "Rounding", ROUND, 4),
        BRIGHTNESS(Feature.LOOK, "Яркость меню", "Menu brightness", BRIGHT, 6),
        OPTIMIZE_LEVEL(Feature.OPTIMIZATION, "Уровень", "Level",
                new String[]{"Лёгкий|Light", "Средний|Medium", "Максимум|Maximum"}, 1),
        OUTLINE_COLOR(Feature.BLOCK_OUTLINE, "Цвет", "Color", COLOR, 0),
        OUTLINE_WIDTH(Feature.BLOCK_OUTLINE, "Толщина", "Width",
                new String[]{"Тонкая|Thin", "Средняя|Medium", "Толстая|Thick"}, 1),
        OUTLINE_FILL(Feature.BLOCK_OUTLINE, "Заливка", "Fill",
                new String[]{"Нет|None", "Лёгкая|Light", "Плотная|Solid"}, 1),
        SOUND_TYPE(Feature.PLACE_SOUND, "Звук", "Sound",
                new String[]{"Пузырь|Bubble", "Поп|Pop", "Клик|Click", "Клавиатура|Keyboard", "Дерево|Wood", "Стекло|Glass", "Кристалл|Crystal", "Монетка|Coin", "Лазер|Laser", "Капля|Water drop", "Удар|Punch", "Ретро|Retro", "Магия|Magic", "Мягкий|Soft", "Щелчок|Snap", "Пружина|Boing"}, 0),
        SOUND_VOLUME(Feature.PLACE_SOUND, "Громкость", "Volume",
                new String[]{"Тихо|Quiet", "Средне|Medium", "Громко|Loud"}, 1),
        SOUND_PITCH(Feature.PLACE_SOUND, "Тон", "Pitch",
                new String[]{"Низкий|Low", "Обычный|Normal", "Высокий|High"}, 1),
        PART_COLOR(Feature.SCREEN_PARTICLES, "Цвет", "Color", COLOR, 0),
        PART_SHAPE(Feature.SCREEN_PARTICLES, "Форма", "Shape",
                new String[]{"Кружки|Dots", "Звёзды|Stars", "Сердца|Hearts", "Ромбы|Diamonds"}, 0),
        PART_MOTION(Feature.SCREEN_PARTICLES, "Движение", "Motion",
                new String[]{"Снегопад|Snowfall", "Вверх|Rising", "Ветер|Wind", "Вихрь|Swirl", "Парение|Floating"}, 0),
        PART_SPEED(Feature.SCREEN_PARTICLES, "Скорость", "Speed",
                new String[]{"Медленно|Slow", "Средне|Medium", "Быстро|Fast"}, 1),
        PART_COUNT(Feature.SCREEN_PARTICLES, "Количество", "Count", AMOUNT, 1),
        PART_SIZE(Feature.SCREEN_PARTICLES, "Размер", "Size", SIZE, 0),
        PART_OPACITY(Feature.SCREEN_PARTICLES, "Плотность", "Opacity",
                new String[]{"Прозрачные|Light", "Средние|Medium", "Яркие|Solid"}, 1),
        COMBO_STYLE(Feature.COMBO, "Стиль", "Style",
                new String[]{"Панель|Panel", "Капсула|Capsule", "Крупный|Big", "Огонь|Fire"}, 0),
        HEALTH_LIMIT(Feature.LOW_HEALTH, "Порог", "Threshold",
                new String[]{"3 сердца|3 hearts", "5 сердец|5 hearts", "7 сердец|7 hearts"}, 1),
        FOG_COLOR(Feature.FOG, "Цвет", "Color", WORLD, 0),
        FOG_DISTANCE(Feature.FOG, "Расстояние", "Distance",
                new String[]{"Близко|Near", "Средне|Medium", "Далеко|Far"}, 1);

        public final Feature feature;
        private final String ru, en;
        private final String[] values;
        private final int def;

        Opt(Feature feature, String ru, String en, String[] values, int def) {
            this.feature = feature;
            this.ru = ru;
            this.en = en;
            this.values = values;
            this.def = def;
        }

        public boolean slider() {
            return feature == Feature.HAND_POS || feature == Feature.STRETCH
                    || this == ROUNDING || this == BRIGHTNESS;
        }

        public int steps() {
            return values.length;
        }

        public String label() {
            String[] v = values[get(this)].split("\\|");
            return t(ru, en) + ": " + t(v[0], v[1]);
        }
    }

    private static final int[] COLORS = {0x8B5CF6, 0xEC4899, 0x06B6D4, 0x22C55E, 0xF59E0B, 0xEF4444};
    private static final int[] WORLD_COLORS = {0x8B5CF6, 0xF472B6, 0x0EA5E9, 0x16A34A, 0xF97316, 0xB91C1C, 0x05050A, 0xE5E7EB};
    private static final boolean[] ENABLED = new boolean[Feature.values().length];
    private static final int[] VALUES = new int[Opt.values().length];
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumina-v3.properties");
    public static int color, menuStyle, lang;
    /** Позиция Target HUD в долях экрана; отрицательная означает позицию из настроек. */
    public static float hudX = -1, hudY = -1;
    public static float comboX = -1, comboY = -1;
    /** Значение наклона камеры до включения «Без тряски»; отрицательное означает «не менялось». */
    public static float oldTilt = -1;

    static {
        for (Opt o : Opt.values()) VALUES[o.ordinal()] = o.def;
    }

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

    public static int get(Opt o) {
        return VALUES[o.ordinal()];
    }

    public static void cycle(Opt o, int step) {
        VALUES[o.ordinal()] = Math.floorMod(get(o) + step, o.values.length);
        if (o == Opt.TARGET_POS) hudX = hudY = -1;
        save();
    }

    /** Для слайдера: значение без записи на диск, сохраняется при отпускании мыши. */
    public static void set(Opt o, int value) {
        VALUES[o.ordinal()] = Math.clamp(value, 0, o.values.length - 1);
    }

    public static String themeName() {
        String[] v = COLOR[color + 1].split("\\|");
        return t("Цвет: ", "Color: ") + t(v[0], v[1]);
    }

    public static void cycleTheme(int step) {
        color = Math.floorMod(color + step, COLORS.length + 1);
        save();
    }

    private static int rainbow(float shift) {
        float hue = (System.currentTimeMillis() % 4000L) / 4000f + shift;
        return java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0xFFFFFF;
    }

    /** Цвет темы без альфа-канала. */
    public static int accent() {
        return color < COLORS.length ? COLORS[color] : rainbow(0f);
    }

    /** Цвет функции; shift сдвигает оттенок радуги. */
    public static int color(Opt o, float shift) {
        int i = get(o);
        if (i == 0) return color < COLORS.length ? COLORS[color] : rainbow(shift);
        return i <= COLORS.length ? COLORS[i - 1] : rainbow(shift);
    }

    public static int world(Opt o) {
        return WORLD_COLORS[get(o)];
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Feature f : Feature.values()) {
                ENABLED[f.ordinal()] = Boolean.parseBoolean(p.getProperty(f.name(), "false"));
            }
            for (Opt o : Opt.values()) {
                int v = Integer.parseInt(p.getProperty(o.name(), String.valueOf(o.def)));
                VALUES[o.ordinal()] = Math.floorMod(v, o.values.length);
            }
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length + 1);
            menuStyle = Math.floorMod(Integer.parseInt(p.getProperty("menuStyle", "0")), 3);
            lang = Math.floorMod(Integer.parseInt(p.getProperty("lang", "0")), 2);
            hudX = Float.parseFloat(p.getProperty("hudX", "-1"));
            hudY = Float.parseFloat(p.getProperty("hudY", "-1"));
            comboX = Float.parseFloat(p.getProperty("comboX", "-1"));
            comboY = Float.parseFloat(p.getProperty("comboY", "-1"));
            oldTilt = Float.parseFloat(p.getProperty("oldTilt", "-1"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("[Lumina] config load failed: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(on(f)));
        for (Opt o : Opt.values()) p.setProperty(o.name(), String.valueOf(get(o)));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("menuStyle", String.valueOf(menuStyle));
        p.setProperty("lang", String.valueOf(lang));
        p.setProperty("hudX", String.valueOf(hudX));
        p.setProperty("hudY", String.valueOf(hudY));
        p.setProperty("comboX", String.valueOf(comboX));
        p.setProperty("comboY", String.valueOf(comboY));
        p.setProperty("oldTilt", String.valueOf(oldTilt));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Lumina");
        } catch (IOException e) {
            System.err.println("[Lumina] config save failed: " + e);
        }
    }
}
