package dev.euro.client.mixin;

import dev.euro.client.State;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ESP Player/Mob: paksa outline glow (tembus tembok) di sisi client. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true, require = 0)
    private void euro$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (State.shouldGlow(entity)) {
            cir.setReturnValue(true);
        }
    }
}
