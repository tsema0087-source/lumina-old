package dev.lumina.mixin;

import dev.lumina.Config;
import dev.lumina.Hooks;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Растяг: сжимает или растягивает горизонталь в матрице проекции. */
@Mixin(GameRenderer.class)
public class StretchMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), require = 0)
    private void lumina$stretch(CallbackInfoReturnable<Matrix4f> cir) {
        Hooks.projection = true;
        if (!Config.on(Config.Feature.STRETCH)) return;
        Matrix4f m = cir.getReturnValue();
        m.m00(m.m00() * 100f / (60 + 5 * Config.get(Config.Opt.STRETCH_WIDTH)));
    }
}
