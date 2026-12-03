package dev.euro.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class EuroClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(EuroClient::onTick);
        ClientSendMessageEvents.ALLOW_CHAT.register(Commands::onChat);
    }

    private static void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel lvl = mc.level;
        if (p == null || lvl == null) {
            Freecam.release(mc);
            return;
        }
        if (State.pendingHub && mc.screen == null) {
            State.pendingHub = false;
            mc.setScreen(new HubScreen());
        }
        Freecam.tick(mc, p, lvl);
        Movement.tick(mc, p);
        Combat.tick(mc, p, lvl);
        Build.tick(mc, p, lvl);
        Visual.tick(p);
        Scanner.tick(p, lvl);
    }

    public static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.displayClientMessage(
                Component.literal("[Euro] " + text).withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }
}
