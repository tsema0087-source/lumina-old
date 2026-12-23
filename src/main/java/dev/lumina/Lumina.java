package dev.lumina;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class Lumina implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lumina.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen(null));
            }
            if (mc.gui.screen() != null
                    && mc.gui.screen().getClass() == TitleScreen.class) {
                mc.gui.setScreen(new LuminaTitleScreen());
            }
            Visuals.tick(mc);
        });

        LevelRenderEvents.BEFORE_GIZMOS.register(context -> Visuals.render());

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) Visuals.onAttack(entity);
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("lumina", "hud"), Hud::render);
    }
}
