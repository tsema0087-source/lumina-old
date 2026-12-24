package dev.lumina;

import dev.lumina.Config.Feature;
import dev.lumina.Config.Opt;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static float shownHealth = 1f;

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        int accent = 0xFF000000 | Config.accent();
        int w = g.guiWidth(), h = g.guiHeight();

        if (Config.on(Feature.WATERMARK)) {
            watermark(g, mc);
        }
        if (Config.on(Feature.COORDS)) {
            label(g, mc, String.format("XYZ %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()), 26, Config.get(Opt.COORDS_STYLE));
        }
        if (Config.on(Feature.KEYSTROKES)) {
            int keys = 0xFF000000 | Config.color(Opt.KEYS_COLOR, 0f);
            int x = 6, y = h - 70;
            key(g, mc, mc.options.keyUp, "W", x + 22, y, 20, keys);
            key(g, mc, mc.options.keyLeft, "A", x, y + 22, 20, keys);
            key(g, mc, mc.options.keyDown, "S", x + 22, y + 22, 20, keys);
            key(g, mc, mc.options.keyRight, "D", x + 44, y + 22, 20, keys);
            key(g, mc, mc.options.keyJump, "SPACE", x, y + 44, 64, keys);
        }
        if (Config.on(Feature.ARMOR)) {
            int y = h / 2 - 36;
            int ax = Config.get(Opt.ARMOR_SIDE) == 0 ? w - 22 : 6;
            for (EquipmentSlot slot : ARMOR) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.item(stack, ax, y);
                    g.itemDecorations(mc.font, stack, ax, y);
                }
                y += 18;
            }
        }
        LivingEntity t = Visuals.target;
        if (Config.on(Feature.TARGET_HUD) && t != null && !(mc.gui.screen() instanceof ChatScreen)) {
            int width = targetWidth(mc, t);
            target(g, mc, t, targetX(w, width), targetY(h));
        }
        if (Config.on(Feature.SPEED)) {
            String text = String.format("%.1f %s", Visuals.speed, Config.t("бл/с", "b/s"));
            label(g, mc, text, 48, Config.get(Opt.SPEED_STYLE));
        }
        long now = System.currentTimeMillis();
        long hit = now - Visuals.lastHit;
        if (Config.on(Feature.HIT_MARKER) && hit < 250) {
            int c = (int) (255 * (1 - hit / 250f)) << 24 | Config.color(Opt.MARKER_COLOR, 0f);
            for (int i = 4; i < 9; i++) {
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        g.fill(w / 2 + sx * i, h / 2 + sy * i, w / 2 + sx * i + 1, h / 2 + sy * i + 1, c);
                    }
                }
            }
        }
        if (Config.on(Feature.DAMAGE)) {
            for (Visuals.Damage d : Visuals.damage) {
                float age = (now - d.born()) / 900f;
                if (age >= 1f) continue;
                int c = Math.max(8, (int) (255 * (1 - age))) << 24 | Config.color(Opt.DAMAGE_COLOR, 0f);
                g.centeredText(mc.font, String.format("-%.1f", d.amount()),
                        w / 2 + d.offset(), h / 2 - 14 - (int) (age * 26), c);
            }
        }
    }

    // ----- Target HUD: позиция и перетаскивание в чате -----
    private static boolean dragging;
    private static double grabX, grabY;

    private static int targetWidth(Minecraft mc, LivingEntity t) {
        return Math.max(130, 55 + mc.font.width(t.getName().getString()));
    }

    private static int targetX(int screen, int width) {
        int x = Config.hudX >= 0 ? (int) (Config.hudX * screen)
                : Config.get(Opt.TARGET_POS) == 0 ? screen / 2 + 16 : (screen - width) / 2;
        return Math.clamp(x, 0, Math.max(0, screen - width));
    }

    private static int targetY(int screen) {
        int pos = Config.get(Opt.TARGET_POS);
        int y = Config.hudY >= 0 ? (int) (Config.hudY * screen)
                : pos == 0 ? screen / 2 + 12 : pos == 1 ? screen - 112 : 8;
        return Math.clamp(y, 0, Math.max(0, screen - 52));
    }

    public static void renderEditor(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !Config.on(Feature.TARGET_HUD)) return;
        int w = g.guiWidth(), h = g.guiHeight();
        if (dragging) {
            Config.hudX = (float) Math.max(0, mouseX - grabX) / w;
            Config.hudY = (float) Math.max(0, mouseY - grabY) / h;
        }
        int width = targetWidth(mc, mc.player);
        int x = targetX(w, width), y = targetY(h);
        target(g, mc, mc.player, x, y);
        g.outline(x - 2, y - 2, width + 4, 56, 0xFF000000 | Config.accent());
    }

    public static boolean press(double mouseX, double mouseY, int screenW, int screenH) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !Config.on(Feature.TARGET_HUD)) return false;
        int width = targetWidth(mc, mc.player);
        int x = targetX(screenW, width), y = targetY(screenH);
        if (mouseX < x || mouseX >= x + width || mouseY < y || mouseY >= y + 52) return false;
        dragging = true;
        grabX = mouseX - x;
        grabY = mouseY - y;
        return true;
    }

    public static void release() {
        if (dragging) Config.save();
        dragging = false;
    }

    private static void watermark(GuiGraphicsExtractor g, Minecraft mc) {
        int style = Config.get(Opt.WATERMARK_STYLE);
        String name = "Lumina";
        String info = mc.getFps() + " FPS  •  "
                + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        int nameWidth = mc.font.width(name);
        int width = 34 + nameWidth + mc.font.width(info);
        Style.panel(g, 5, 4, width, 19, style == 0 ? 1 : style == 1 ? 0 : 2);
        Style.glassFill(g, 11, 10, 7, 7, 3, 0xFFFFFFFF, 0xFF000000 | Config.accent());
        g.text(mc.font, name, 22, 10, 0xFFFFFFFF, true);
        g.fill(27 + nameWidth, 8, 28 + nameWidth, 19, 0x60FFFFFF);
        g.text(mc.font, info, 33 + nameWidth, 10, 0xFFD8DCEA, true);
    }

    private static void label(GuiGraphicsExtractor g, Minecraft mc, String text, int y, int style) {
        Style.panel(g, 5, y, mc.font.width(text) + 14, 18, style == 0 ? 1 : style == 1 ? 0 : 2);
        g.text(mc.font, text, 12, y + 5, 0xFFFFFFFF, true);
    }

    private static void target(GuiGraphicsExtractor g, Minecraft mc, LivingEntity t, int x, int y) {
        int style = Config.get(Opt.TARGET_STYLE);
        String name = t.getName().getString();
        int width = Math.max(130, 49 + mc.font.width(name) + 6);
        Style.panel(g, x, y, width, 52, style == 0 ? 1 : style == 1 ? 0 : 2);
        int text = 0xFFFFFFFF;

        // Аватарка: лицо игрока или 3D-модель моба
        Style.rounded(g, x + 5, y + 6, 40, 40, 0x70202028);
        if (t instanceof AbstractClientPlayer player) {
            PlayerFaceExtractor.extractRenderState(g, player.getSkin(), x + 9, y + 10, 32);
        } else {
            int size = (int) Math.max(4f, 32f / Math.max(t.getBbHeight(), t.getBbWidth() * 1.3f));
            InventoryScreen.extractEntityInInventoryFollowsMouse(g, x + 5, y + 6, x + 45, y + 46,
                    size, 0.0625f, x + 5f, y + 20f, t);
        }

        g.text(mc.font, name, x + 49, y + 6, text, true);

        int slotX = x + 49;
        for (EquipmentSlot slot : ARMOR) {
            Style.rounded(g, slotX, y + 18, 18, 18, 0x70F4F4F4);
            ItemStack stack = t.getItemBySlot(slot);
            if (!stack.isEmpty()) g.item(stack, slotX + 1, y + 19);
            slotX += 20;
        }

        float health = Math.clamp(t.getHealth() / t.getMaxHealth(), 0f, 1f);
        shownHealth += (health - shownHealth) * 0.1f;
        int bar = width - 55;
        Style.rounded(g, x + 49, y + 40, bar, 7, 0xFF45454A);
        int filled = (int) (bar * shownHealth);
        int fill = style == 0 ? 0xFFE81E1E : 0xFF000000 | Config.accent();
        if (filled > 4) Style.rounded(g, x + 49, y + 40, filled, 7, fill);
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, KeyMapping key, String label,
                            int x, int y, int width, int accent) {
        Style.panel(g, x, y, width, 20, 0);
        if (key.isDown()) Style.glassFill(g, x, y, width, 20, 10, accent, accent & 0x90FFFFFF);
        g.centeredText(mc.font, label, x + width / 2, y + 6, 0xFFFFFFFF);
    }
}
