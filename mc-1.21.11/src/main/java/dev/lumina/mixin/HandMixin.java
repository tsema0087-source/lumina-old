package dev.lumina.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumina.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "renderArmWithItem", require = 0,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    ordinal = 0, shift = At.Shift.AFTER))
    private void lumina$hand(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                              @Local(argsOnly = true) InteractionHand hand) {
        if (Config.on(Config.Feature.HAND_POS)) lumina$offset(pose, hand);
    }

    private static void lumina$offset(PoseStack pose, InteractionHand hand) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        // основная рука может быть и левой, если так выбрано в настройках игры
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        float x = (Config.get(right ? Config.Opt.HAND_RIGHT_X : Config.Opt.HAND_LEFT_X) - 10) * 0.05f;
        float y = (Config.get(right ? Config.Opt.HAND_RIGHT_Y : Config.Opt.HAND_LEFT_Y) - 10) * 0.05f;
        float z = (Config.get(right ? Config.Opt.HAND_RIGHT_Z : Config.Opt.HAND_LEFT_Z) - 10) * 0.05f;
        // минус по Z у камеры означает дальше, поэтому "+" отодвигает руку
        pose.last().pose().translate(x, y, -z);
    }
}
