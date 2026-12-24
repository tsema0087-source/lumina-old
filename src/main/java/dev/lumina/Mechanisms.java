package dev.lumina;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Подсветка механизмов сквозь стены. Работает только в одиночном мире. */
public final class Mechanisms {
    private record Found(int x, int y, int z, int color) {}

    private static final List<Found> found = new ArrayList<>();
    private static int age;

    private static boolean allowed(Minecraft mc) {
        return Config.on(Config.Feature.MECHANISMS) && mc.hasSingleplayerServer()
                && mc.player != null && mc.level != null;
    }

    public static void tick(Minecraft mc) {
        if (!allowed(mc)) {
            found.clear();
            return;
        }
        if (age++ % 20 != 0) return;
        found.clear();
        int r = new int[]{8, 16, 24}[Config.get(Config.Opt.MECHANISM_RADIUS)];
        int px = mc.player.getBlockX(), py = mc.player.getBlockY(), pz = mc.player.getBlockZ();
        for (BlockPos pos : BlockPos.betweenClosed(px - r, py - r, pz - r, px + r, py + r, pz + r)) {
            int color = color(mc.level.getBlockState(pos).getBlock());
            if (color != 0) found.add(new Found(pos.getX(), pos.getY(), pos.getZ(), color));
            if (found.size() >= 250) break;
        }
    }

    private static int color(Block block) {
        if (block instanceof PistonBaseBlock) return 0xFFF59E0B;
        if (block instanceof TntBlock) return 0xFFEF4444;
        if (block instanceof DispenserBlock) return 0xFF8B5CF6;
        if (block instanceof ObserverBlock) return 0xFF06B6D4;
        if (block instanceof TripWireBlock || block instanceof TripWireHookBlock) return 0xFFFFFFFF;
        if (block instanceof BasePressurePlateBlock) return 0xFF22C55E;
        return 0;
    }

    public static void render() {
        if (!allowed(Minecraft.getInstance())) return;
        for (Found f : found) {
            // 12 рёбер куба: из каждой вершины вдоль тех осей, где координата равна нулю
            for (int corner = 0; corner < 8; corner++) {
                for (int axis = 1; axis <= 4; axis <<= 1) {
                    if ((corner & axis) != 0) continue;
                    Gizmos.line(point(f, corner), point(f, corner | axis), f.color(), 2.5f).setAlwaysOnTop();
                }
            }
        }
    }

    private static Vec3 point(Found f, int corner) {
        return new Vec3(f.x() + (corner & 1), f.y() + ((corner >> 1) & 1), f.z() + ((corner >> 2) & 1));
    }
}
