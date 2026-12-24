package dev.lumina.mixin;

import dev.lumina.Config;
import dev.lumina.Hooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Растяг: меняет ширину, по которой считается перспектива (четвёртый float). */
@Mixin(targets = "net.minecraft.client.renderer.Projection")
public class StretchMixin {
    @ModifyVariable(method = "setupPerspective", at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 0)
    private float lumina$stretch(float width) {
        Hooks.projection = true;
        if (!Config.on(Config.Feature.STRETCH)) return width;
        return width * (60 + 5 * Config.get(Config.Opt.STRETCH_WIDTH)) / 100f;
    }
}
