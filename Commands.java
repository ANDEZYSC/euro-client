package dev.euro.client;

import java.util.Locale;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;

/** Command lewat chat, diawali titik. Contoh: .hub  .t fly  .tpme Steve */
final class Commands {
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

    private Commands() {}

    /** return false = pesan tidak dikirim ke server. */
    static boolean onChat(String message) {
        if (!message.startsWith(".")) return true;
        String[] a = message.substring(1).trim().split("\\s+");
        String cmd = a[0].toLowerCase(Locale.ROOT);
        Minecraft mc = Minecraft.getInstance();

        switch (cmd) {
            case "hub", "menu" -> State.pendingHub = true;
            case "help", "" -> help();
            case "list" -> list();
            case "t", "toggle" -> toggle(a);
            case "speed" -> speed(a);
            case "tpme" -> tp(mc, a, true);
            case "tpto" -> tp(mc, a, false);
            case "scan" -> {
                if (mc.player != null && mc.level != null) Scanner.scanNow(mc.player, mc.level);
            }
            case "skin" -> EuroClient.say("Ganti skin belum ada di v1 - menyusul di v2.");
            default -> EuroClient.say("Perintah tidak dikenal. Ketik .help");
        }
        return false;
    }

    private static void help() {
        EuroClient.say(".hub = buka menu | .list = daftar fitur | .t <fitur> = on/off");
        EuroClient.say(".speed <0.1-5> = kecepatan fly/freecam | .scan = scan ore/chest/base");
        EuroClient.say(".tpme <nama> = tarik pemain ke aku | .tpto <nama> = ke pemain (butuh cheat/op)");
    }

    private static void list() {
        StringBuilder sb = new StringBuilder();
        for (Feature f : Feature.values()) {
            sb.append(f.id).append(State.on(f) ? "[ON] " : " ");
        }
        EuroClient.say(sb.toString().trim());
    }

    private static void toggle(String[] a) {
        if (a.length < 2) {
            list();
            return;
        }
        Feature f = Feature.fromId(a[1]);
        if (f == null) {
            EuroClient.say("Fitur '" + a[1] + "' tidak ada. Ketik .list");
            return;
        }
        State.toggle(f);
        EuroClient.say(f.label + ": " + (State.on(f) ? "ON" : "OFF"));
    }

    private static void speed(String[] a) {
        if (a.length < 2) {
            EuroClient.say("Kecepatan sekarang: " + State.flySpeed);
            return;
        }
        try {
            double v = Double.parseDouble(a[1]);
            State.flySpeed = Math.max(0.1, Math.min(5.0, v));
            EuroClient.say("Kecepatan: " + State.flySpeed);
        } catch (NumberFormatException e) {
            EuroClient.say("Angka tidak valid.");
        }
    }

    private static void tp(Minecraft mc, String[] a, boolean toMe) {
        if (mc.player == null) return;
        if (a.length < 2 || !NAME.matcher(a[1]).matches()) {
            EuroClient.say("Pakai: ." + (toMe ? "tpme" : "tpto") + " <namaPemain>");
            return;
        }
        String cmd = toMe ? "tp " + a[1] + " @s" : "tp @s " + a[1];
        mc.player.connection.sendCommand(cmd);
        EuroClient.say("Mengirim /" + cmd + " (butuh cheat aktif / op).");
    }
}
