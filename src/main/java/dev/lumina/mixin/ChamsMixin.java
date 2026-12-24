package dev.lumina.mixin;

import dev.lumina.Config;
import dev.lumina.Hooks;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Подменяет текстуру руки от первого лица на сплошной цвет. */
@Mixin(targets = "net.minecraft.client.renderer.entity.player.AvatarRenderer")
public class ChamsMixin {
    // обе руки проходят через один приватный renderHand
    @ModifyVariable(method = "renderHand", at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier lumina$chams(Identifier skin) {
        Hooks.chams = true;
        if (!Config.on(Config.Feature.HAND_CHAMS)) return skin;
        return Identifier.fromNamespaceAndPath("lumina", "textures/chams/c" + Config.chamsIndex()
                + "_" + Config.get(Config.Opt.CHAMS_OPACITY) + ".png");
    }
}
