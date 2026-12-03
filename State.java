package dev.euro.client;

import java.util.EnumSet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class State {
    private static final EnumSet<Feature> ON =
            EnumSet.of(Feature.TARGET_PLAYERS, Feature.TARGET_MOBS);

    public static double flySpeed = 0.8;
    public static boolean pendingHub = false;

    private State() {}

    public static boolean on(Feature f) {
        return ON.contains(f);
    }

    public static void set(Feature f, boolean value) {
        if (value) ON.add(f); else ON.remove(f);
    }

    public static void toggle(Feature f) {
        set(f, !on(f));
    }

    /** Dipanggil dari mixin: apakah entitas ini harus diberi outline tembus tembok. */
    public static boolean shouldGlow(Entity e) {
        Minecraft mc = Minecraft.getInstance();
        if (e == mc.player) return false;
        if (on(Feature.ESP_PLAYER) && e instanceof Player) return true;
        return on(Feature.ESP_MOBS) && e instanceof Mob;
    }
}
