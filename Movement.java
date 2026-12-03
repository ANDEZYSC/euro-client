package dev.euro.client;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

final class Movement {
    private Movement() {}

    static void tick(Minecraft mc, LocalPlayer p) {
        if (State.on(Feature.FREECAM)) return;
        Options o = mc.options;

        if (State.on(Feature.FLY)) {
            fly(o, p);
        } else if (State.on(Feature.JETPACK)) {
            jetpack(o, p);
        }
        if (State.on(Feature.NO_FALL)) {
            noFall(mc, p);
        }
    }

    private static void fly(Options o, LocalPlayer p) {
        double sp = State.flySpeed;
        double rad = Math.toRadians(p.getYRot());
        double fx = -Math.sin(rad), fz = Math.cos(rad);
        double rx = -Math.cos(rad), rz = -Math.sin(rad);

        double f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double s = (o.keyRight.isDown() ? 1 : 0) - (o.keyLeft.isDown() ? 1 : 0);
        double mx = fx * f + rx * s;
        double mz = fz * f + rz * s;
        double len = Math.sqrt(mx * mx + mz * mz);
        if (len > 1.0E-4) {
            mx /= len;
            mz /= len;
        }
        double my = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);
        p.setDeltaMovement(mx * sp, my * sp * 0.8, mz * sp);
        p.resetFallDistance();
    }

    private static void jetpack(Options o, LocalPlayer p) {
        if (!o.keyJump.isDown()) return;
        double rad = Math.toRadians(p.getYRot());
        Vec3 v = p.getDeltaMovement();
        double vy = Math.min(v.y + 0.15, 0.9);
        double hx = v.x, hz = v.z;
        if (o.keyUp.isDown()) {
            hx += -Math.sin(rad) * 0.06;
            hz += Math.cos(rad) * 0.06;
        }
        p.setDeltaMovement(hx, vy, hz);
    }

    private static void noFall(Minecraft mc, LocalPlayer p) {
        p.resetFallDistance();
        IntegratedServer srv = mc.getSingleplayerServer();
        if (srv != null) {
            UUID id = p.getUUID();
            srv.execute(() -> {
                ServerPlayer sp = srv.getPlayerList().getPlayer(id);
                if (sp != null) sp.resetFallDistance();
            });
        }
    }
}
