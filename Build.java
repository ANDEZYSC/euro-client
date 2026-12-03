package dev.euro.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class Build {
    private static final Direction[] ORDER = {
            Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    private Build() {}

    static void tick(Minecraft mc, LocalPlayer p, ClientLevel lvl) {
        if (mc.screen != null || mc.gameMode == null || State.on(Feature.FREECAM)) return;
        if (!(p.getMainHandItem().getItem() instanceof BlockItem)) return;

        if (State.on(Feature.FAST_BUILD)
                && mc.options.keyUse.isDown()
                && mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, hit);
            p.swing(InteractionHand.MAIN_HAND);
        }

        if (State.on(Feature.AUTO_BUILD)) {
            bridge(mc, p, lvl);
        }
    }

    /** Auto build: pasang blok di bawah kaki kalau kosong (jembatan/scaffold). */
    private static void bridge(Minecraft mc, LocalPlayer p, ClientLevel lvl) {
        BlockPos target = p.blockPosition().below();
        if (!lvl.getBlockState(target).canBeReplaced()) return;

        for (Direction d : ORDER) {
            BlockPos n = target.relative(d);
            BlockState st = lvl.getBlockState(n);
            if (st.isAir() || st.canBeReplaced()) continue;
            Direction face = d.getOpposite();
            Vec3 hit = Vec3.atCenterOf(n).add(
                    face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
            mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, n, false));
            p.swing(InteractionHand.MAIN_HAND);
            return;
        }
    }
}
