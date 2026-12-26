package dev.lumina;

import dev.lumina.Config.Feature;
import dev.lumina.Config.Opt;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Выделение блока под прицелом и свой звук установки. */
public final class Blocks {
    private static final String[] SOUNDS = {"block.note_block.bell", "block.note_block.pling",
            "block.amethyst_block.chime", "entity.experience_orb.pickup", "block.note_block.hat",
            "entity.item.pickup"};

    private static BlockPos first, second;
    private static BlockState firstBefore, secondBefore;
    private static int waiting;

    /** Игрок кликнул по блоку: запоминаем, что было на двух местах, куда блок может встать. */
    public static void beforeUse(BlockHitResult hit) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !Config.on(Feature.PLACE_SOUND)) return;
        first = hit.getBlockPos();
        second = first.relative(hit.getDirection());
        firstBefore = mc.level.getBlockState(first);
        secondBefore = mc.level.getBlockState(second);
        waiting = 3;
    }

    public static void tick(Minecraft mc) {
        if (waiting <= 0 || mc.level == null) return;
        waiting--;
        if (placed(mc.level.getBlockState(first), firstBefore)
                || placed(mc.level.getBlockState(second), secondBefore)) {
            waiting = 0;
            play();
        }
    }

    private static boolean placed(BlockState now, BlockState before) {
        return !now.isAir() && now.getBlock() != before.getBlock();
    }

    public static void play() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SoundEvent sound = SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath("minecraft", SOUNDS[Config.get(Opt.SOUND_TYPE)]));
        float volume = new float[]{0.3f, 0.6f, 1f}[Config.get(Opt.SOUND_VOLUME)];
        float pitch = new float[]{0.7f, 1f, 1.5f}[Config.get(Opt.SOUND_PITCH)];
        mc.player.playSound(sound, volume, pitch);
    }

    public static void render() {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.on(Feature.BLOCK_OUTLINE) || mc.level == null
                || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() == HitResult.Type.MISS) return;
        BlockPos pos = hit.getBlockPos();
        VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return;
        AABB box = shape.bounds();
        double g = 0.003;
        double[] x = {pos.getX() + box.minX - g, pos.getX() + box.maxX + g};
        double[] y = {pos.getY() + box.minY - g, pos.getY() + box.maxY + g};
        double[] z = {pos.getZ() + box.minZ - g, pos.getZ() + box.maxZ + g};
        Vec3[] p = new Vec3[8];
        for (int i = 0; i < 8; i++) p[i] = new Vec3(x[i & 1], y[i >> 1 & 1], z[i >> 2 & 1]);

        int rgb = Config.color(Opt.OUTLINE_COLOR, 0f);
        float width = new float[]{2f, 4f, 7f}[Config.get(Opt.OUTLINE_WIDTH)];
        for (int corner = 0; corner < 8; corner++) {
            for (int axis = 1; axis <= 4; axis <<= 1) {
                if ((corner & axis) == 0) Gizmos.line(p[corner], p[corner | axis], 0xFF000000 | rgb, width);
            }
        }
        int fill = new int[]{0, 0x30, 0x70}[Config.get(Opt.OUTLINE_FILL)];
        if (fill == 0) return;
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        GizmoStyle style = GizmoStyle.fill(fill << 24 | rgb);
        for (int[] f : faces) Gizmos.rect(p[f[0]], p[f[1]], p[f[2]], p[f[3]], style);
    }
}
