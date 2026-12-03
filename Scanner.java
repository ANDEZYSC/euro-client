package dev.euro.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/** Scanner teks: ESP Ore, ESP Chest, Base Finder (hasil dikirim ke chat). */
final class Scanner {
    record Hit(String key, String text) {}

    private static final String[] ORE_ORDER = {
            "Ancient Debris", "Diamond", "Emerald", "Gold", "Redstone", "Lapis", "Iron", "Copper", "Coal"
    };
    private static final String[] COMPASS = {
            "Timur", "Tenggara", "Selatan", "Barat Daya", "Barat", "Barat Laut", "Utara", "Timur Laut"
    };

    private static int timer = 99;
    private static String lastSig = "";

    private Scanner() {}

    static void tick(LocalPlayer p, ClientLevel lvl) {
        boolean ore = State.on(Feature.ESP_ORE);
        boolean chest = State.on(Feature.ESP_CHEST);
        boolean base = State.on(Feature.BASE_FINDER);
        if (!ore && !chest && !base) {
            lastSig = "";
            timer = 99;
            return;
        }
        if (++timer < 100) return; // sekitar tiap 5 detik
        timer = 0;

        List<Hit> hits = collect(p, lvl, ore, chest, base);
        String sig = hits.stream().map(Hit::key).collect(Collectors.joining("|"));
        if (sig.equals(lastSig)) return;
        lastSig = sig;
        for (Hit h : hits) EuroClient.say(h.text());
    }

    /** Dipakai command .scan dan tombol hub: scan semua sekali, tampilkan hasilnya. */
    static void scanNow(LocalPlayer p, ClientLevel lvl) {
        List<Hit> hits = collect(p, lvl, true, true, true);
        if (hits.isEmpty()) {
            EuroClient.say("Tidak ada temuan di sekitar.");
            return;
        }
        for (Hit h : hits) EuroClient.say(h.text());
    }

    private static List<Hit> collect(LocalPlayer p, ClientLevel lvl, boolean ore, boolean chest, boolean base) {
        List<Hit> out = new ArrayList<>();
        if (ore) scanOres(p, lvl, out);
        if (chest || base) scanBlockEntities(p, lvl, chest, base, out);
        return out;
    }

    // ---------- ORE ----------

    private static final class Acc {
        int n;
        BlockPos pos;
        double dist = Double.MAX_VALUE;
    }

    private static void scanOres(LocalPlayer p, ClientLevel lvl, List<Hit> out) {
        BlockPos c = p.blockPosition();
        int r = 16;
        Map<String, Acc> found = new HashMap<>();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    m.set(c.getX() + x, c.getY() + y, c.getZ() + z);
                    BlockState s = lvl.getBlockState(m);
                    if (s.isAir()) continue;
                    String name = oreName(s);
                    if (name == null) continue;
                    Acc a = found.computeIfAbsent(name, k -> new Acc());
                    a.n++;
                    double d = m.distSqr(c);
                    if (d < a.dist) {
                        a.dist = d;
                        a.pos = m.immutable();
                    }
                }
            }
        }

        int shown = 0;
        for (String name : ORE_ORDER) {
            Acc a = found.get(name);
            if (a == null) continue;
            out.add(new Hit(name + "@" + a.pos.asLong(),
                    name + " x" + a.n + " - terdekat " + (int) Math.sqrt(a.dist) + "m " + where(p, a.pos)));
            if (++shown >= 4) break;
        }
    }

    private static String oreName(BlockState s) {
        if (s.is(Blocks.ANCIENT_DEBRIS)) return "Ancient Debris";
        if (s.is(BlockTags.DIAMOND_ORES)) return "Diamond";
        if (s.is(BlockTags.EMERALD_ORES)) return "Emerald";
        if (s.is(BlockTags.GOLD_ORES)) return "Gold";
        if (s.is(BlockTags.REDSTONE_ORES)) return "Redstone";
        if (s.is(BlockTags.LAPIS_ORES)) return "Lapis";
        if (s.is(BlockTags.IRON_ORES)) return "Iron";
        if (s.is(BlockTags.COPPER_ORES)) return "Copper";
        if (s.is(BlockTags.COAL_ORES)) return "Coal";
        return null;
    }

    // ---------- CHEST + BASE ----------

    private static void scanBlockEntities(LocalPlayer p, ClientLevel lvl, boolean chest, boolean base, List<Hit> out) {
        int pcx = p.blockPosition().getX() >> 4;
        int pcz = p.blockPosition().getZ() >> 4;
        int cr = 6;

        List<BlockPos> chests = new ArrayList<>();
        List<int[]> bases = new ArrayList<>(); // {cx, cz, score}

        for (int cx = pcx - cr; cx <= pcx + cr; cx++) {
            for (int cz = pcz - cr; cz <= pcz + cr; cz++) {
                LevelChunk ch = lvl.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                int score = 0;
                for (BlockEntity be : ch.getBlockEntities().values()) {
                    if (isStorage(be)) chests.add(be.getBlockPos());
                    if (isBuilt(be)) score++;
                }
                if (score >= 3) bases.add(new int[] { cx, cz, score });
            }
        }

        if (chest) {
            chests.sort(Comparator.comparingDouble(b -> b.distSqr(p.blockPosition())));
            int n = Math.min(3, chests.size());
            for (int i = 0; i < n; i++) {
                BlockPos b = chests.get(i);
                int dist = (int) Math.sqrt(b.distSqr(p.blockPosition()));
                out.add(new Hit("c" + b.asLong(),
                        "Chest (" + chests.size() + " total) - " + dist + "m " + where(p, b)));
            }
        }

        if (base) {
            bases.sort(Comparator.comparingDouble(a -> {
                double dx = (a[0] * 16 + 8) - p.getX();
                double dz = (a[1] * 16 + 8) - p.getZ();
                return dx * dx + dz * dz;
            }));
            int n = Math.min(3, bases.size());
            for (int i = 0; i < n; i++) {
                int[] a = bases.get(i);
                BlockPos center = new BlockPos(a[0] * 16 + 8, p.blockPosition().getY(), a[1] * 16 + 8);
                out.add(new Hit("b" + a[0] + "," + a[1],
                        "Base? chunk " + a[0] + "," + a[1] + " - " + a[2] + " blok buatan, " + where(p, center)));
            }
        }
    }

    private static boolean isStorage(BlockEntity be) {
        return be instanceof ChestBlockEntity
                || be instanceof BarrelBlockEntity
                || be instanceof ShulkerBoxBlockEntity
                || be instanceof EnderChestBlockEntity;
    }

    private static boolean isBuilt(BlockEntity be) {
        return isStorage(be)
                || be instanceof AbstractFurnaceBlockEntity
                || be instanceof BedBlockEntity
                || be instanceof HopperBlockEntity
                || be instanceof SignBlockEntity
                || be instanceof BrewingStandBlockEntity
                || be instanceof EnchantingTableBlockEntity
                || be instanceof BannerBlockEntity;
    }

    // ---------- ARAH ----------

    private static String where(LocalPlayer p, BlockPos to) {
        Vec3 from = p.position();
        double dx = to.getX() + 0.5 - from.x;
        double dz = to.getZ() + 0.5 - from.z;
        double ang = Math.toDegrees(Math.atan2(dz, dx));
        int i = Math.floorMod((int) Math.round(ang / 45.0), 8);
        int dy = (int) Math.round(to.getY() - from.y);
        String v = dy > 1 ? ", " + dy + " di atas" : dy < -1 ? ", " + (-dy) + " di bawah" : ", sejajar";
        return COMPASS[i] + v + " (" + to.getX() + " " + to.getY() + " " + to.getZ() + ")";
    }
}
