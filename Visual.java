package dev.euro.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

final class Visual {
    private static boolean applied = false;

    private Visual() {}

    static void tick(LocalPlayer p) {
        if (State.on(Feature.FULLBRIGHT)) {
            if (!p.hasEffect(MobEffects.NIGHT_VISION)) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 32000, 0, false, false, false));
                applied = true;
            }
        } else if (applied) {
            p.removeEffect(MobEffects.NIGHT_VISION);
            applied = false;
        }
    }
}
