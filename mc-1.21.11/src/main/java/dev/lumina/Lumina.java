package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class Lumina implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.lumina.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        // вторая клавиша меню; правый Shift тоже остаётся
        KeyMapping insertKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.lumina.menu_insert", GLFW.GLFW_KEY_INSERT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new MenuScreen(null));
            }
            while (insertKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new MenuScreen(null));
            }
            if (mc.screen != null
                    && mc.screen.getClass() == TitleScreen.class) {
                mc.setScreen(new LuminaTitleScreen());
            }
            Visuals.tick(mc);
            Blocks.tick(mc);
            Optimizer.tick(mc);
        });

        WorldRenderEvents.END_EXTRACTION.register(context -> {
            // сборщик гизмо открываем сами, иначе рисовать в мире некуда
            try (var ignored = Minecraft.getInstance().levelRenderer.collectPerFrameGizmos()) {
                Visuals.render();
                Blocks.render();
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ChatScreen)) return;
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) ->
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
