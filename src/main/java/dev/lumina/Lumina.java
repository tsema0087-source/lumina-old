package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class Lumina implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lumina.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        // вторая клавиша меню; правый Shift тоже остаётся
        KeyMapping insertKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lumina.menu_insert", InputConstants.KEY_INSERT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen(null));
            }
            while (insertKey.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen(null));
            }
            if (mc.gui.screen() != null
                    && mc.gui.screen().getClass() == TitleScreen.class) {
                mc.gui.setScreen(new LuminaTitleScreen());
            }
            Visuals.tick(mc);
            Blocks.tick(mc);
            Optimizer.tick(mc);
        });

        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            Visuals.render();
            Blocks.render();
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ChatScreen)) return;
            ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, delta) ->
                    Hud.renderEditor(graphics, mouseX, mouseY));
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) ->
                    !(event.button() == InputConstants.MOUSE_BUTTON_LEFT
                            && Hud.press(event.x(), event.y(), width, height)));
            ScreenMouseEvents.allowMouseRelease(screen).register((s, event) -> {
                Hud.release();
                return true;
            });
            ScreenEvents.remove(screen).register(s -> Hud.release());
        });

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide()) Blocks.beforeUse(hit);
            return InteractionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) Visuals.onAttack(entity);
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("lumina", "hud"), Hud::render);
    }
}
