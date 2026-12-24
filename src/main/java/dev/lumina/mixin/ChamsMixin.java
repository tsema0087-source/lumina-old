package dev.lumina.mixin;

import dev.lumina.Config;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Подменяет текстуру руки от первого лица на сплошной цвет. */
@Mixin(targets = "net.minecraft.client.renderer.entity.player.AvatarRenderer")
public class ChamsMixin {
    @ModifyVariable(method = {"renderRightHand", "renderLeftHand"}, at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier lumina$chams(Identifier skin) {
        if (!Config.on(Config.Feature.HAND_CHAMS)) return skin;
        return Identifier.fromNamespaceAndPath("lumina", "textures/chams/c" + Config.chamsIndex()
                + "_" + Config.get(Config.Opt.CHAMS_OPACITY) + ".png");
    }
}
