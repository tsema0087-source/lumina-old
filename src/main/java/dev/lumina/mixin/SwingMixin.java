package dev.lumina.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumina.Config;
import dev.lumina.Visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer")
public class SwingMixin {
    @Inject(method = "submitArmWithItem", require = 0,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    ordinal = 0, shift = At.Shift.AFTER))
    private void lumina$swing(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                              @Local(argsOnly = true) InteractionHand hand) {
        if (Config.on(Config.Feature.HAND_POS)) lumina$offset(pose, hand);
        if (!Config.on(Config.Feature.SWING) || hand != InteractionHand.MAIN_HAND) return;
        float t = (System.currentTimeMillis() - Visuals.swingStart) / (float) Visuals.swingLength();
        if (t < 0 || t >= 1) return;
        float k = new float[]{0.6f, 1f, 1.5f}[Config.get(Config.Opt.SWING_POWER)];
        float wave = (float) Math.sin(t * Math.PI) * k;

        float rx = 0, ry = 0, rz = 0, x = 0, y = 0, z = 0;
        switch (Config.get(Config.Opt.SWING_TYPE)) {
            case 0 -> z = -0.45f * wave;
            case 1 -> {
                rz = 1.2f * wave;
                ry = 0.6f * wave;
                x = -0.25f * wave;
            }
            case 2 -> rz = (float) (t * Math.PI * 2);
            case 3 -> {
                rx = -1.4f * wave;
                y = 0.15f * wave;
            }
            default -> {
                ry = 1.3f * wave;
                x = -0.35f * wave;
            }
        }
        // поворот вокруг самой руки, а не вокруг камеры
        Matrix4f m = pose.last().pose();
        m.translate(0.56f + x, -0.52f + y, -0.72f + z);
        m.rotateXYZ(rx, ry, rz);
        m.translate(-0.56f, 0.52f, 0.72f);
        Matrix3f normal = pose.last().normal();
        normal.rotateXYZ(rx, ry, rz);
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
