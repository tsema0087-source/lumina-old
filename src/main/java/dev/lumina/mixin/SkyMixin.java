package dev.lumina.mixin;

import dev.lumina.Config;
import net.minecraft.client.renderer.SkyRenderer;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SkyRenderer.class)
public class SkyMixin {
    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true, require = 0)
    private Vector3fc lumina$skyColor(Vector3fc original) {
        if (!Config.on(Config.Feature.SKY)) return original;
        int c = Config.world(Config.Opt.SKY_COLOR);
        return new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f);
    }
}
