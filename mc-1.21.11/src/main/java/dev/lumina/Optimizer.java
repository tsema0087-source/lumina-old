package dev.lumina;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Снижает тяжёлые настройки графики и возвращает прежние при выключении. */
public final class Optimizer {
    private static final Path BACKUP = FabricLoader.getInstance().getConfigDir().resolve("lumina-optimizer.properties");
    private static Properties backup;

    // настройка игры и значения для уровней: лёгкий, средний, максимум (null — не трогать)
    private static final String[][] RULES = {
            {"entityShadows", "false", "false", "false"},
            {"enableVsync", "false", "false", "false"},
            {"cloudStatus", "FAST", "OFF", "OFF"},
            {"particles", null, "DECREASED", "MINIMAL"},
            {"biomeBlendRadius", "1", "0", "0"},
            {"ambientOcclusion", null, null, "false"},
            {"entityDistanceScaling", null, "0.75", "0.5"},
            {"renderDistance", "12", "8", "6"},
            {"simulationDistance", "10", "6", "5"},
    };

    public static void tick(Minecraft mc) {
        if (backup == null) load();
        int want = Config.on(Config.Feature.OPTIMIZATION) ? Config.get(Config.Opt.OPTIMIZE_LEVEL) + 1 : 0;
        int applied = Integer.parseInt(backup.getProperty("level", "0"));
        if (want == applied) return;

        if (applied > 0) {
            for (String[] rule : RULES) {
                String old = backup.getProperty(rule[0]);
                if (old != null) change(mc, rule[0], old, true);
            }
            backup.clear();
        }
        if (want > 0) {
            for (String[] rule : RULES) {
                if (rule[want] == null) continue;
                String old = change(mc, rule[0], rule[want], false);
                if (old != null) backup.setProperty(rule[0], old);
            }
        }
        backup.setProperty("level", String.valueOf(want));
        mc.options.save();
        try (Writer w = Files.newBufferedWriter(BACKUP)) {
            backup.store(w, "Lumina optimizer");
        } catch (Exception e) {
            System.err.println("[Lumina] optimizer save failed: " + e);
        }
    }

    private static void load() {
        backup = new Properties();
        if (!Files.exists(BACKUP)) return;
        try (Reader r = Files.newBufferedReader(BACKUP)) {
            backup.load(r);
        } catch (Exception e) {
            System.err.println("[Lumina] optimizer load failed: " + e);
        }
    }

    /** Меняет настройку по имени и возвращает прежнее значение; null, если такой нет. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String change(Minecraft mc, String name, String value, boolean restoring) {
        try {
            OptionInstance option = switch (name) {
                case "entityShadows" -> mc.options.entityShadows();
                case "enableVsync" -> mc.options.enableVsync();
                case "cloudStatus" -> mc.options.cloudStatus();
                case "particles" -> mc.options.particles();
                case "biomeBlendRadius" -> mc.options.biomeBlendRadius();
                case "ambientOcclusion" -> mc.options.ambientOcclusion();
                case "entityDistanceScaling" -> mc.options.entityDistanceScaling();
                case "renderDistance" -> mc.options.renderDistance();
                default -> mc.options.simulationDistance();
            };
            Object current = option.get();
            Object next;
            if (current instanceof Boolean) next = Boolean.valueOf(value);
            else if (current instanceof Integer i) {
                // расстояния только уменьшаем, если игрок не выставил ещё меньше
                next = restoring ? Integer.valueOf(value) : Integer.valueOf(Math.min(i, Integer.parseInt(value)));
            } else if (current instanceof Double) next = Double.valueOf(value);
            else if (current instanceof Enum e) next = Enum.valueOf(e.getDeclaringClass(), value);
            else return null;
            option.set(next);
            return current instanceof Enum<?> e ? e.name() : String.valueOf(current);
        } catch (IllegalArgumentException e) {
            System.err.println("[Lumina] option " + name + " skipped: " + e);
            return null;
        }
    }
}
