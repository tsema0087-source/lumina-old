package dev.lumina;

import dev.lumina.Config.Feature;
import dev.lumina.Config.Opt;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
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
            label(g, mc, "Lumina | " + mc.getFps() + " FPS", 4, Config.get(Opt.WATERMARK_STYLE));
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
        if (Config.on(Feature.TARGET_HUD) && t != null) {
            int pos = Config.get(Opt.TARGET_POS);
            int width = Math.max(130, 55 + mc.font.width(t.getName().getString()));
            int x = pos == 0 ? w / 2 + 16 : (w - width) / 2;
            int y = pos == 0 ? h / 2 + 12 : pos == 1 ? h - 112 : 8;
            target(g, mc, t, x, y);
        }
    }

    private static void label(GuiGraphicsExtractor g, Minecraft mc, String text, int y, int style) {
        Style.panel(g, 4, y, mc.font.width(text) + 12, 18, style == 0 ? 1 : style == 1 ? 0 : 2);
        g.text(mc.font, text, 10, y + 5, 0xFFFFFFFF, true);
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
        g.fill(x, y, x + width, y + 20, key.isDown() ? accent : 0xA0101018);
        g.centeredText(mc.font, label, x + width / 2, y + 6, 0xFFFFFFFF);
    }
}
