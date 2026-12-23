package dev.lumina;

import dev.lumina.Config.Feature;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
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
            String text = "Lumina | " + mc.getFps() + " FPS";
            panel(g, 4, 4, mc.font.width(text) + 12, 18, accent);
            g.text(mc.font, text, 10, 9, 0xFFFFFFFF, true);
        }
        if (Config.on(Feature.COORDS)) {
            String text = String.format("XYZ %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            panel(g, 4, 26, mc.font.width(text) + 12, 18, accent);
            g.text(mc.font, text, 10, 31, 0xFFFFFFFF, true);
        }
        if (Config.on(Feature.KEYSTROKES)) {
            int x = 6, y = h - 70;
            key(g, mc, mc.options.keyUp, "W", x + 22, y, 20, accent);
            key(g, mc, mc.options.keyLeft, "A", x, y + 22, 20, accent);
            key(g, mc, mc.options.keyDown, "S", x + 22, y + 22, 20, accent);
            key(g, mc, mc.options.keyRight, "D", x + 44, y + 22, 20, accent);
            key(g, mc, mc.options.keyJump, "SPACE", x, y + 44, 64, accent);
        }
        if (Config.on(Feature.ARMOR)) {
            int y = h / 2 - 36;
            for (EquipmentSlot slot : ARMOR) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.item(stack, w - 22, y);
                    g.itemDecorations(mc.font, stack, w - 22, y);
                }
                y += 18;
            }
        }
        LivingEntity t = Effects.target;
        if (Config.on(Feature.TARGET_HUD) && t != null) target(g, mc, t, w / 2 + 16, h / 2 + 12);
    }

    private static void target(GuiGraphicsExtractor g, Minecraft mc, LivingEntity t, int x, int y) {
        rounded(g, x, y, 126, 42, 0x80D9DDD5);

        if (t instanceof AbstractClientPlayer player) {
            PlayerFaceExtractor.extractRenderState(g, player.getSkin(), x + 5, y + 5, 32);
        } else {
            String letter = mc.font.plainSubstrByWidth(t.getName().getString(), 12);
            rounded(g, x + 5, y + 5, 32, 32, 0xC0303038);
            g.centeredText(mc.font, letter, x + 21, y + 17, 0xFFFFFFFF);
        }

        int slotX = x + 43;
        for (EquipmentSlot slot : ARMOR) {
            rounded(g, slotX, y + 6, 18, 18, 0xA0F4F4F4);
            ItemStack stack = t.getItemBySlot(slot);
            if (!stack.isEmpty()) g.item(stack, slotX + 1, y + 7);
            slotX += 20;
        }

        float health = Math.clamp(t.getHealth() / t.getMaxHealth(), 0f, 1f);
        shownHealth += (health - shownHealth) * 0.1f;
        rounded(g, x + 43, y + 29, 78, 7, 0xFF45454A);
        int filled = (int) (78 * shownHealth);
        if (filled > 2) rounded(g, x + 43, y + 29, filled, 7, 0xFFE81E1E);
    }

    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, KeyMapping key, String label,
                            int x, int y, int width, int accent) {
        g.fill(x, y, x + width, y + 20, key.isDown() ? accent : 0xA0101018);
        g.centeredText(mc.font, label, x + width / 2, y + 6, 0xFFFFFFFF);
    }

    private static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent) {
        g.fill(x, y, x + w, y + h, 0xC0101018);
        g.fill(x, y, x + 2, y + h, accent);
    }
}
