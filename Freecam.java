package dev.euro.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.Options;
import net.minecraft.world.phys.Vec3;

/** Free cam: kamera lepas dari badan. Badan asli dibekukan di posisi awal. */
final class Freecam {
    private static RemotePlayer cam;
    private static Vec3 origin;
    private static Vec3 camEye;

    private Freecam() {}

    static void tick(Minecraft mc, LocalPlayer p, ClientLevel lvl) {
        if (!State.on(Feature.FREECAM)) {
            if (cam != null) release(mc);
            return;
        }
        if (cam != null && cam.level() != lvl) {
            cam = null;
        }
        if (cam == null) {
            cam = new RemotePlayer(lvl, p.getGameProfile());
            origin = p.position();
            camEye = p.getEyePosition();
            mc.setCameraEntity(cam);
        }

        // bekukan badan asli
        p.setPos(origin.x, origin.y, origin.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();

        // gerakkan kamera
        Options o = mc.options;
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

        Vec3 prev = camEye;
        camEye = camEye.add(mx * sp, my * sp, mz * sp);
        double baseY = camEye.y - cam.getEyeHeight();
        cam.xo = prev.x;
        cam.yo = prev.y - cam.getEyeHeight();
        cam.zo = prev.z;
        cam.setPos(camEye.x, baseY, camEye.z);
        cam.setYRot(p.getYRot());
        cam.setXRot(p.getXRot());
        cam.yRotO = p.yRotO;
        cam.xRotO = p.xRotO;
    }

    static void release(Minecraft mc) {
        if (cam != null) {
            if (mc.player != null) mc.setCameraEntity(mc.player);
            cam = null;
        }
    }
}
