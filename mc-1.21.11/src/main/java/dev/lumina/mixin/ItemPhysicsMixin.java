package dev.lumina.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumina.Config;
import dev.lumina.ItemPose;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemPhysicsMixin {
    @Unique private final Matrix4f lumina$base = new Matrix4f();
    @Unique private final Matrix3f lumina$normal = new Matrix3f();

    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void lumina$extract(CallbackInfo ci, @Local(argsOnly = true) ItemEntity entity,
                                @Local(argsOnly = true) ItemEntityRenderState state) {
        ItemPose.STATES.put(state, new ItemPose.Info(entity.onGround(),
                entity.getItem().getItem() instanceof BlockItem, entity.getId()));
    }

    // запоминаем положение до того, как игра добавит покачивание и вращение
    @Inject(method = "submit", at = @At("HEAD"), require = 0)
    private void lumina$remember(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        lumina$base.set(pose.last().pose());
        lumina$normal.set(pose.last().normal());
    }

    @Inject(method = "submit", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;)V"))
    private void lumina$lay(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                            @Local(argsOnly = true) ItemEntityRenderState state) {
        ItemPose.Info info = ItemPose.STATES.get(state);
        if (info == null || !Config.on(Config.Feature.ITEM_PHYSICS)) return;

        Matrix4f m = pose.last().pose().set(lumina$base);
        Matrix3f n = pose.last().normal().set(lumina$normal);
        float yaw = info.id() * 2.4f;
        // в полёте предмет кувыркается, на земле ложится
        float spin = (System.currentTimeMillis() % 100000L) / 140f + info.id();

        if (info.block()) {
            m.translate(0f, info.onGround() ? -0.06f : 0f, 0f);
            m.rotateY(yaw);
            n.rotateY(yaw);
            if (!info.onGround()) {
                m.translate(0f, 0.19f, 0f).rotateX(spin).translate(0f, -0.19f, 0f);
                n.rotateX(spin);
            }
        } else if (info.onGround()) {
            // чуть разная высота, чтобы лежащие рядом предметы не мерцали
            m.translate(0f, 0.025f + (info.id() % 16) * 0.001f, 0f);
            m.rotateY(yaw);
            m.translate(0f, 0f, -0.125f);
            m.rotateX((float) (Math.PI / 2));
            n.rotateY(yaw);
            n.rotateX((float) (Math.PI / 2));
        } else {
            m.translate(0f, 0.125f, 0f).rotateY(yaw).rotateX(spin).translate(0f, -0.125f, 0f);
            n.rotateY(yaw);
            n.rotateX(spin);
        }
    }
}
