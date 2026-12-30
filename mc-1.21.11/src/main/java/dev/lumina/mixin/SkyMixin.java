package dev.lumina.mixin;

import dev.lumina.Config;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SkyRenderer.class)
public class SkyMixin {
    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true, require = 0)
    private int lumina$skyColor(int original) {
        if (!Config.on(Config.Feature.SKY)) return original;
        return 0xFF000000 | Config.world(Config.Opt.SKY_COLOR);
    }
}
