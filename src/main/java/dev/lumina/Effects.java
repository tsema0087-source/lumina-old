package dev.lumina;

import dev.lumina.Config.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Все эффекты клиентские: их видишь только ты. */
public final class Effects {
    public static LivingEntity target;
    private static int targetTicks;
    private static int age;
    private static boolean wasOnGround = true;

    public static void onAttack(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (entity instanceof LivingEntity living) {
            target = living;
            targetTicks = 60;
        }
        if (mc.level == null || !Config.on(Feature.HIT_PARTICLES)) return;
        for (int i = 0; i < 24; i++) {
            double a = Math.PI * 2 * i / 24;
            mc.level.addParticle(dust(1f), entity.getX() + Math.cos(a) * 0.6,
                    entity.getY() + entity.getBbHeight() * Math.random(),
                    entity.getZ() + Math.sin(a) * 0.6, 0, 0, 0);
            if (i % 3 == 0) {
                mc.level.addParticle(ParticleTypes.END_ROD, entity.getX(),
                        entity.getY() + entity.getBbHeight() / 2, entity.getZ(),
                        Math.cos(a) * 0.15, 0.08, Math.sin(a) * 0.15);
            }
        }
    }

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            target = null;
            return;
        }
        if (mc.isPaused()) return;
        age++;

        if (mc.crosshairPickEntity instanceof LivingEntity living) {
            target = living;
            targetTicks = 40;
        } else if (targetTicks > 0 && --targetTicks == 0) {
            target = null;
        }
        if (target != null && (!target.isAlive() || target.level() != level)) target = null;

        double x = player.getX(), y = player.getY(), z = player.getZ();
        boolean thirdPerson = !mc.options.getCameraType().isFirstPerson();
        boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.003;

        if (Config.on(Feature.CHINA_HAT) && thirdPerson && age % 2 == 0) {
            double top = y + player.getBbHeight() + 0.35;
            for (int ring = 1; ring <= 4; ring++) {
                double r = ring * 0.15;
                int points = ring * 10;
                for (int i = 0; i < points; i++) {
                    double a = Math.PI * 2 * i / points;
                    add(level, dust(0.3f), x + Math.cos(a) * r, top - ring * 0.07, z + Math.sin(a) * r);
                }
            }
        }
        if (Config.on(Feature.TRAIL) && moving) {
            add(level, dust(1.2f), x, y + 0.15, z);
        }
        if (Config.on(Feature.AURA) && thirdPerson) {
            for (int i = 0; i < 3; i++) {
                double a = age * 0.2 + Math.PI * 2 * i / 3;
                add(level, dust(0.7f), x + Math.cos(a) * 0.9,
                        y + 1 + Math.sin(age * 0.1 + i) * 0.5, z + Math.sin(a) * 0.9);
            }
        }
        boolean onGround = player.onGround();
        if (Config.on(Feature.JUMP_CIRCLE) && wasOnGround && !onGround && player.getDeltaMovement().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                add(level, dust(1f), x + Math.cos(a) * 0.8, y + 0.05, z + Math.sin(a) * 0.8);
            }
        }
        wasOnGround = onGround;
    }

    private static DustParticleOptions dust(float scale) {
        return new DustParticleOptions(Config.accent(), scale);
    }

    private static void add(ClientLevel level, ParticleOptions p, double x, double y, double z) {
        level.addParticle(p, x, y, z, 0, 0, 0);
    }
}
