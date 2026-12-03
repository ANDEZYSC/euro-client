package dev.euro.client;

import java.util.Locale;

public enum Feature {
    FLY("Fly", Category.MOVEMENT),
    JETPACK("Jetpack", Category.MOVEMENT),
    NO_FALL("No Fall", Category.MOVEMENT),
    FREECAM("Free Cam", Category.MOVEMENT),

    AIMLOCK("Aimlock", Category.COMBAT),
    AIM_ASSIST("Aim Assist", Category.COMBAT),
    TRIGGER("Trigger", Category.COMBAT),
    TARGET_PLAYERS("Target: Player", Category.COMBAT),
    TARGET_MOBS("Target: Mob", Category.COMBAT),

    FULLBRIGHT("Fullbright", Category.RENDER),
    ESP_PLAYER("ESP Player", Category.RENDER),
    ESP_MOBS("ESP Mob", Category.RENDER),
    ESP_ORE("ESP Ore", Category.RENDER),
    ESP_CHEST("ESP Chest", Category.RENDER),
    BASE_FINDER("Base Finder", Category.RENDER),

    FAST_BUILD("Fast Build", Category.BUILD),
    AUTO_BUILD("Auto Build", Category.BUILD);

    public final String label;
    public final Category category;
    public final String id;

    Feature(String label, Category category) {
        this.label = label;
        this.category = category;
        this.id = name().toLowerCase(Locale.ROOT).replace("_", "");
    }

    public static Feature fromId(String s) {
        String key = s.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        for (Feature f : values()) {
            if (f.id.equals(key)) return f;
        }
        return null;
    }

    public enum Category {
        MOVEMENT("Gerak"),
        COMBAT("Tempur"),
        RENDER("Visual"),
        BUILD("Bangun");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }
}
