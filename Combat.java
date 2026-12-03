package dev.euro.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

final class Combat {
    private Combat() {}

    static void tick(Minecraft mc, LocalPlayer p, ClientLevel lvl) {
        if (mc.screen != null || State.on(Feature.FREECAM)) return;

        if (State.on(Feature.AIMLOCK)) {
            LivingEntity t = best(p, lvl, 12.0, 180.0);
            if (t != null) {
                float[] r = rots(p, t);
                p.setYRot(r[0]);
                p.setXRot(r[1]);
            }
        } else if (State.on(Feature.AIM_ASSIST)) {
            LivingEntity t = best(p, lvl, 6.0, 55.0);
            if (t != null) {
                float[] r = rots(p, t);
                float dy = Mth.wrapDegrees(r[0] - p.getYRot());
                float dp = r[1] - p.getXRot();
                p.setYRot(p.getYRot() + dy * 0.3f);
                p.setXRot(Mth.clamp(p.getXRot() + dp * 0.3f, -90.0f, 90.0f));
            }
        }

        if (State.on(Feature.TRIGGER)
                && mc.gameMode != null
                && mc.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity le
                && valid(p, le)
                && p.getAttackStrengthScale(0.0f) >= 0.95f) {
            mc.gameMode.attack(p, le);
            p.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static boolean valid(LocalPlayer p, LivingEntity e) {
        if (e == p || !e.isAlive()) return false;
        if (e instanceof Player pl) {
            if (pl.isCreative() || pl.isSpectator()) return false;
            return State.on(Feature.TARGET_PLAYERS);
        }
        if (e instanceof Enemy) return State.on(Feature.TARGET_MOBS);
        return false;
    }

    private static LivingEntity best(LocalPlayer p, ClientLevel lvl, double range, double maxAngle) {
        AABB box = p.getBoundingBox().inflate(range);
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, box, x -> valid(p, x))) {
            if (p.distanceTo(e) > range || !p.hasLineOfSight(e)) continue;
            float[] r = rots(p, e);
            double diff = Math.hypot(Mth.wrapDegrees(r[0] - p.getYRot()), r[1] - p.getXRot());
            if (diff > maxAngle) continue;
            if (diff < bestScore) {
                best = e;
                bestScore = diff;
            }
        }
        return best;
    }

    private static float[] rots(LocalPlayer p, LivingEntity e) {
        Vec3 from = p.getEyePosition();
        Vec3 to = new Vec3(e.getX(), e.getY() + e.getBbHeight() * 0.7, e.getZ());
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90.0f;
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));
        return new float[] { yaw, Mth.clamp(pitch, -90.0f, 90.0f) };
    }
}
