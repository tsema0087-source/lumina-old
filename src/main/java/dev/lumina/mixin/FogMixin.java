package dev.lumina.mixin;

import dev.lumina.Config;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "setupFog", at = @At("RETURN"), require = 0)
    private void lumina$fog(CallbackInfoReturnable<FogData> cir) {
        FogData fog = cir.getReturnValue();
        if (fog == null || !Config.on(Config.Feature.FOG)) return;
        int distance = Config.get(Config.Opt.FOG_DISTANCE);
        fog.environmentalStart = new float[]{0f, 8f, 24f}[distance];
        fog.environmentalEnd = new float[]{32f, 72f, 160f}[distance];

        // тип поля цвета может отличаться между версиями, поэтому через reflection
        int c = Config.world(Config.Opt.FOG_COLOR);
        try {
            Field field = FogData.class.getField("color");
            if (field.getType().isAssignableFrom(Vector4f.class)) {
                field.set(fog, new Vector4f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f));
            }
        } catch (ReflectiveOperationException ignored) {
            // без цвета туман всё равно работает
        }
    }
}
