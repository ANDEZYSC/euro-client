package dev.euro.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Hub: tab kategori + tombol toggle. Tanpa render custom supaya aman di 26.1. */
public class HubScreen extends Screen {
    private static Feature.Category current = Feature.Category.MOVEMENT;

    public HubScreen() {
        super(Component.literal("Euro Client"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = Math.max(8, this.height / 2 - 70);

        Feature.Category[] cats = Feature.Category.values();
        int tw = 70;
        int startX = cx - (cats.length * (tw + 2)) / 2;
        for (int i = 0; i < cats.length; i++) {
            Feature.Category c = cats[i];
            Component label = Component.literal(c.label)
                    .withStyle(c == current ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.WHITE);
            this.addRenderableWidget(Button.builder(label, b -> {
                current = c;
                this.rebuildWidgets();
            }).bounds(startX + i * (tw + 2), top, tw, 20).build());
        }

        int row = 0, col = 0;
        for (Feature f : Feature.values()) {
            if (f.category != current) continue;
            int x = cx - 142 + col * 144;
            int y = top + 26 + row * 22;
            this.addRenderableWidget(Button.builder(label(f), b -> {
                State.toggle(f);
                b.setMessage(label(f));
            }).bounds(x, y, 140, 20).build());
            if (++col == 2) {
                col = 0;
                row++;
            }
        }

        int by = top + 26 + 3 * 22 + 4;
        this.addRenderableWidget(Button.builder(Component.literal("Scan sekarang"), b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.level != null) Scanner.scanNow(mc.player, mc.level);
        }).bounds(cx - 142, by, 140, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Tutup"), b -> this.onClose())
                .bounds(cx + 2, by, 140, 20).build());
    }

    private static Component label(Feature f) {
        boolean on = State.on(f);
        return Component.literal(f.label + ": ")
                .append(Component.literal(on ? "ON" : "OFF")
                        .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    // game tetap jalan saat hub terbuka (tanpa @Override supaya aman kalau nama berubah)
    public boolean isPauseScreen() {
        return false;
    }
}
