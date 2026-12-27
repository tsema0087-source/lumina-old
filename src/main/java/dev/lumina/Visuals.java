package dev.lumina;

import dev.lumina.Config.Feature;
import dev.lumina.Config.Opt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Все эффекты клиентские и рисуются настоящей геометрией в мире. */
public final class Visuals {
    private static final int STAR = 0, HEART = 1, DIAMOND = 2;

    private record Bit(Vec3 start, Vec3 speed, double gravity, long born, long life,
                       int shape, double size, int color) {}
    private record Ring(Vec3 center, double radius, long born, long life, int color) {}
    private record Bolt(List<Vec3> points, long born, long life, int color) {}
    private record Point(Vec3 pos, long time) {}

    private static final List<Bit> bits = new ArrayList<>();
    private static final List<Ring> rings = new ArrayList<>();
    private static final List<Bolt> bolts = new ArrayList<>();
    private static final ArrayDeque<Point> trail = new ArrayDeque<>();
    private static final Set<Integer> dead = new HashSet<>();

    public record Damage(float amount, long born, int offset) {}
    public static final List<Damage> damage = new ArrayList<>();
    public static long lastHit;
    private static LivingEntity watched;
    private static float watchedHealth;

    // тот, кого ты бил последним: на серверах он часто исчезает без анимации смерти
    private static LivingEntity victim;
    private static Vec3 victimPos;
    private static boolean victimHidden;
    private static long victimTime;

    public static int combo;
    private static long comboTime;

    public static LivingEntity target;
    private static int targetTicks;
    private static boolean wasOnGround = true;
    private static Object lastLevel;

    private static int holdTicks() {
        int[] ticks = {1, 20, 40, 60, 100};
        return ticks[Config.get(Opt.TARGET_HOLD)];
    }

    public static void onAttack(Entity entity) {
        if (entity instanceof LivingEntity living) {
            target = living;
            targetTicks = holdTicks();
            lastHit = now();
            // чаще раза в полсекунды урон всё равно не проходит
            if (now() - comboTime >= 450) {
                combo++;
                comboTime = now();
            }
            victim = living;
            victimPos = living.position();
            victimHidden = living.isInvisible();
            victimTime = now();
            if (watched != living) {
                watched = living;
                watchedHealth = living.getHealth();
            }
        }
        if (!Config.on(Feature.HIT_PARTICLES)) return;
        int count = new int[]{8, 18, 36}[Config.get(Opt.HIT_COUNT)];
        double size = new double[]{0.07, 0.11, 0.17}[Config.get(Opt.HIT_SIZE)];
        Vec3 c = entity.position().add(0, entity.getBbHeight() * 0.6, 0);
        for (int i = 0; i < count; i++) {
            Vec3 v = new Vec3(rnd(2.6), Math.random() * 2.2, rnd(2.6));
            bits.add(new Bit(c, v, 3.0, now(), 700 + (long) (Math.random() * 500),
                    Config.get(Opt.HIT_SHAPE), size, Config.color(Opt.HIT_COLOR, i / (float) count)));
        }
    }

    public static void tick(Minecraft mc) {
        noShake(mc);
        LocalPlayer player = mc.player;
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            bits.clear();
            rings.clear();
            bolts.clear();
            trail.clear();
            dead.clear();
            target = null;
            victim = null;
        }
        if (player == null || mc.level == null || mc.isPaused()) return;
        // комбо сбрасывается, если ударили тебя или пауза дольше трёх секунд
        if (player.hurtTime > 0 || now() - comboTime > 3000) combo = 0;

        if (mc.crosshairPickEntity instanceof LivingEntity living) {
            target = living;
            targetTicks = holdTicks();
        } else if (targetTicks > 0 && --targetTicks == 0) {
            target = null;
        }
        if (target != null && !target.isAlive()) target = null;

        // урон считаем по изменению здоровья того, кого ты ударил
        if (watched != null) {
            float health = watched.getHealth();
            if (health < watchedHealth) {
                damage.add(new Damage(watchedHealth - health, now(), (int) rnd(40)));
            }
            watchedHealth = health;
            if (!watched.isAlive() || now() - lastHit > 3000) watched = null;
        }
        damage.removeIf(d -> now() - d.born() > 900);

        // бежим сами, когда игра и так разрешила бы спринт
        if (Config.on(Feature.AUTO_SPRINT) && mc.gui.screen() == null && mc.options.keyUp.isDown()
                && !player.isShiftKeyDown() && !player.isUsingItem() && !player.horizontalCollision
                && player.getFoodData().getFoodLevel() > 6) {
            player.setSprinting(true);
        }

        Set<Integer> current = new HashSet<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity living) || e == player || !living.isDeadOrDying()) continue;
            current.add(e.getId());
            if (Config.on(Feature.DEATH) && !dead.contains(e.getId())) {
                death(living.position(), living.getBbHeight());
            }
        }
        dead.clear();
        dead.addAll(current);
        checkVictim(player);

        boolean onGround = player.onGround();
        if (Config.on(Feature.JUMP_CIRCLE) && wasOnGround && !onGround && player.getDeltaMovement().y > 0) {
            double r = new double[]{0.9, 1.5, 2.4}[Config.get(Opt.JUMP_SIZE)];
            long life = new long[]{450, 800, 1400}[Config.get(Opt.JUMP_TIME)];
            rings.add(new Ring(player.position().add(0, 0.05, 0), r, now(), life,
                    Config.color(Opt.JUMP_COLOR, 0)));
        }
        wasOnGround = onGround;
    }

    /** Убийство на сервере: жертва пропала, стала невидимой или её телепортировало сразу после удара. */
    private static void checkVictim(LocalPlayer player) {
        if (victim == null) return;
        if (dead.contains(victim.getId()) || now() - victimTime > 3000) {
            victim = null;
            return;
        }
        boolean gone = victim.isRemoved()
                || (!victimHidden && victim.isInvisible())
                || victim.position().distanceToSqr(victimPos) > 64;
        if (!gone) {
            victimPos = victim.position();
            return;
        }
        // далеко от тебя это скорее выход из прорисовки, чем убийство
        if (Config.on(Feature.DEATH) && player.position().distanceToSqr(victimPos) < 144) {
            death(victimPos, victim.getBbHeight());
        }
        if (target == victim) target = null;
        victim = null;
    }

    /** Тряска камеры при уроне это настройка самой игры: ставим 0 и потом возвращаем как было. */
    private static void noShake(Minecraft mc) {
        var tilt = mc.options.damageTiltStrength();
        if (Config.on(Feature.NO_SHAKE)) {
            if (tilt.get() > 0) {
                Config.oldTilt = tilt.get().floatValue();
                tilt.set(0.0);
                Config.save();
            }
        } else if (Config.oldTilt >= 0) {
            tilt.set((double) Config.oldTilt);
            Config.oldTilt = -1;
            Config.save();
        }
    }

    private static void death(Vec3 base, double height) {
        int type = Config.get(Opt.DEATH_TYPE);
        double k = new double[]{0.7, 1.0, 1.5}[Config.get(Opt.DEATH_SIZE)];
        int color = Config.color(Opt.DEATH_COLOR, 0);
        Vec3 mid = base.add(0, height / 2, 0);
        long now = now();
        if (type == 0) {
            for (int b = 0; b < 3; b++) {
                List<Vec3> points = new ArrayList<>();
                points.add(base);
                for (int i = 1; i <= 12; i++) points.add(base.add(rnd(0.9 * k), i * 0.7 * k, rnd(0.9 * k)));
                bolts.add(new Bolt(points, now, 600, color));
            }
            rings.add(new Ring(base.add(0, 0.05, 0), 2.0 * k, now, 700, color));
        } else if (type == 3) {
            for (int i = 0; i < 3; i++) {
                rings.add(new Ring(base.add(0, 0.1 + i * height / 2, 0), (2.5 + i) * k, now, 900, color));
            }
        }
        int count = type == 4 ? 70 : type == 0 ? 20 : 30;
        for (int i = 0; i < count; i++) {
            Vec3 v;
            double gravity;
            long life = 1100 + (long) (Math.random() * 700);
            int shape = STAR;
            if (type == 1 || type == 2) {
                v = new Vec3(rnd(0.5), 0.6 + Math.random() * 1.2, rnd(0.5));
                gravity = -0.3;
                shape = type == 2 ? HEART : DIAMOND;
            } else {
                double a = Math.random() * Math.PI * 2, up = rnd(2);
                double s = (type == 4 ? 4 : 2.5) * k, flat = Math.sqrt(1 - up * up);
                v = new Vec3(Math.cos(a) * flat * s, up * s, Math.sin(a) * flat * s);
                gravity = 2.0;
            }
            int c = type == 4 ? Config.color(Opt.DEATH_COLOR, i / (float) count) : color;
            bits.add(new Bit(mid.add(rnd(0.5), rnd(height / 2), rnd(0.5)), v, gravity, now,
                    life, shape, 0.13 * k, c));
        }
    }

    /** Вызывается каждый кадр из LevelRenderEvents.BEFORE_GIZMOS. */
    public static void render() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 pos = player.getPosition(partial);
        boolean third = !mc.options.getCameraType().isFirstPerson();

        float yaw = player.getViewYRot(partial);
        Vec3 look = Vec3.directionFromRotation(player.getViewXRot(partial), yaw);
        double rad = Math.toRadians(yaw);
        Vec3 right = new Vec3(-Math.cos(rad), 0, -Math.sin(rad));
        Vec3 up = right.cross(look);

        if (third && Config.on(Feature.CHINA_HAT)) hat(player, pos);
        if (third && Config.on(Feature.AURA)) aura(pos, right, up);
        trail(player, pos);

        long now = now();
        bits.removeIf(b -> now - b.born() > b.life());
        rings.removeIf(r -> now - r.born() > r.life());
        bolts.removeIf(b -> now - b.born() > b.life());

        for (Bit b : bits) {
            double s = (now - b.born()) / 1000.0;
            float left = 1f - (now - b.born()) / (float) b.life();
            Vec3 p = b.start().add(b.speed().scale(s)).add(0, -0.5 * b.gravity() * s * s, 0);
            shape(p, right, up, b.shape(), b.size(), b.color(), left);
        }
        for (Ring r : rings) {
            float t = (now - r.born()) / (float) r.life();
            double radius = r.radius() * (1 - (1 - t) * (1 - t));
            band(r.center(), radius * 0.75, radius, argb(r.color(), (1 - t) * 0.55f));
            circle(r.center(), radius, argb(r.color(), 1 - t), 4f);
        }
        for (Bolt b : bolts) {
            float a = 1f - (now - b.born()) / (float) b.life();
            for (int i = 1; i < b.points().size(); i++) {
                Gizmos.line(b.points().get(i - 1), b.points().get(i), argb(b.color(), a * 0.5f), 12f);
                Gizmos.line(b.points().get(i - 1), b.points().get(i), argb(0xFFFFFF, a), 4f);
            }
        }
    }

    private static void hat(LocalPlayer player, Vec3 pos) {
        double radius = new double[]{0.45, 0.6, 0.8}[Config.get(Opt.HAT_SIZE)];
        float alpha = new float[]{0.3f, 0.55f, 0.85f}[Config.get(Opt.HAT_OPACITY)];
        double rimY = pos.y + player.getBbHeight() - 0.02;
        Vec3 apex = new Vec3(pos.x, rimY + radius * 0.55, pos.z);
        int parts = 32;
        for (int i = 0; i < parts; i++) {
            double a = Math.PI * 2 * i / parts, b = Math.PI * 2 * (i + 1) / parts;
            Vec3 p1 = new Vec3(pos.x + Math.cos(a) * radius, rimY, pos.z + Math.sin(a) * radius);
            Vec3 p2 = new Vec3(pos.x + Math.cos(b) * radius, rimY, pos.z + Math.sin(b) * radius);
            int c = Config.color(Opt.HAT_COLOR, i / (float) parts);
            // затенение по кругу, чтобы конус выглядел объёмным
            float light = 0.75f + 0.25f * (float) Math.cos(a - 0.8);
            Gizmos.rect(apex, p1, p2, p2, GizmoStyle.fill(argb(shade(c, light), alpha)));
            if (Config.get(Opt.HAT_LINES) == 0) Gizmos.line(p1, p2, argb(c, 1f), 3f);
        }
    }

    private static void aura(Vec3 pos, Vec3 right, Vec3 up) {
        int count = new int[]{2, 3, 6}[Config.get(Opt.AURA_COUNT)];
        double speed = new double[]{1.2, 2.5, 5}[Config.get(Opt.AURA_SPEED)];
        double time = now() / 1000.0 * speed;
        for (int i = 0; i < count; i++) {
            int c = Config.color(Opt.AURA_COLOR, i / (float) count);
            for (int tail = 0; tail < 7; tail++) {
                double a = time - tail * 0.18 + Math.PI * 2 * i / count;
                Vec3 p = pos.add(Math.cos(a) * 0.9, 1 + Math.sin(a * 0.7 + i) * 0.5, Math.sin(a) * 0.9);
                float left = 1f - tail / 7f;
                shape(p, right, up, DIAMOND, 0.09 * left, c, left);
            }
        }
    }

    private static void trail(LocalPlayer player, Vec3 pos) {
        long now = now();
        long life = new long[]{350, 800, 1600}[Config.get(Opt.TRAIL_LENGTH)];
        trail.removeIf(p -> now - p.time() > life);
        if (!Config.on(Feature.TRAIL)) {
            trail.clear();
            return;
        }
        Point last = trail.peekLast();
        if (last == null || last.pos().distanceToSqr(pos) > 0.06) {
            if (last != null && last.pos().distanceToSqr(pos) > 16) trail.clear();
            trail.addLast(new Point(pos, now));
        }
        double height = new double[]{0.3, 0.8, 1.5}[Config.get(Opt.TRAIL_HEIGHT)];
        Point prev = null;
        int i = 0;
        for (Point p : trail) {
            if (prev != null) {
                float left = 1f - (now - p.time()) / (float) life;
                int c = Config.color(Opt.TRAIL_COLOR, i * 0.02f);
                Vec3 a = prev.pos().add(0, 0.1, 0), b = p.pos().add(0, 0.1, 0);
                Gizmos.rect(a, b, b.add(0, height, 0), a.add(0, height, 0),
                        GizmoStyle.fill(argb(c, left * 0.4f)));
                Gizmos.line(a, b, argb(c, left), 3f);
            }
            prev = p;
            i++;
        }
    }

    private static void shape(Vec3 p, Vec3 right, Vec3 up, int shape, double size, int color, float alpha) {
        if (shape == HEART) {
            GizmoStyle fill = GizmoStyle.fill(argb(color, alpha));
            Vec3 tip = at(p, right, up, 0, -size);
            Vec3 notch = at(p, right, up, 0, size * 0.35);
            for (int side = -1; side <= 1; side += 2) {
                Vec3 outer = at(p, right, up, side * size, size * 0.25);
                Vec3 top = at(p, right, up, side * size * 0.55, size * 0.8);
                Gizmos.rect(tip, outer, top, notch, fill);
            }
            return;
        }
        if (size < 0.1 && shape == DIAMOND) {
            diamond(p, right, up, size, size * 0.65, argb(color, alpha));
            return;
        }
        double thin = shape == STAR ? 0.28 : 1.0;
        // свечение, основная форма и белая сердцевина
        diamond(p, right, up, size * 1.6, size * 1.6 * thin, argb(color, alpha * 0.25f));
        diamond(p, right, up, size, size * 0.65 * thin, argb(color, alpha));
        if (shape == STAR) diamond(p, right, up, size * thin, size, argb(color, alpha));
        diamond(p, right, up, size * 0.3, size * 0.3, argb(0xFFFFFF, alpha));
    }

    private static void diamond(Vec3 p, Vec3 right, Vec3 up, double h, double w, int argb) {
        Gizmos.rect(at(p, right, up, 0, h), at(p, right, up, w, 0),
                at(p, right, up, 0, -h), at(p, right, up, -w, 0), GizmoStyle.fill(argb));
    }

    private static Vec3 at(Vec3 p, Vec3 right, Vec3 up, double x, double y) {
        return p.add(right.scale(x)).add(up.scale(y));
    }

    private static Vec3 onCircle(Vec3 c, double r, int i) {
        double a = Math.PI * 2 * i / 40;
        return c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    private static void circle(Vec3 c, double r, int argb, float width) {
        for (int i = 0; i < 40; i++) Gizmos.line(onCircle(c, r, i), onCircle(c, r, i + 1), argb, width);
    }

    private static void band(Vec3 c, double inner, double outer, int argb) {
        GizmoStyle style = GizmoStyle.fill(argb);
        for (int i = 0; i < 40; i++) {
            Gizmos.rect(onCircle(c, inner, i), onCircle(c, outer, i),
                    onCircle(c, outer, i + 1), onCircle(c, inner, i + 1), style);
        }
    }

    private static int argb(int rgb, float alpha) {
        return (int) (Math.clamp(alpha, 0.02f, 1f) * 255) << 24 | rgb;
    }

    private static int shade(int rgb, float k) {
        return (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    private static double rnd(double range) {
        return (Math.random() - 0.5) * range;
    }

    private static long now() {
        return System.currentTimeMillis();
    }
}
