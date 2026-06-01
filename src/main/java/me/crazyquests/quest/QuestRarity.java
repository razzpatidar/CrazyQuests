package me.crazyquests.quest;

import me.crazyquests.CrazyQuestsPlugin;
import me.crazyquests.config.MainConfig;
import org.bukkit.Material;

public enum QuestRarity {
    COMMON("<gray>"),
    UNCOMMON("<green>"),
    RARE("<blue>"),
    EPIC("<dark_purple>"),
    LEGENDARY("<gold>");

    private final String defaultColorTag;

    QuestRarity(String defaultColorTag) {
        this.defaultColorTag = defaultColorTag;
    }

    public String getColorTag() {
        try {
            CrazyQuestsPlugin plugin = CrazyQuestsPlugin.getInstance();
            if (plugin != null) {
                MainConfig cfg = plugin.getMainConfig();
                if (cfg != null) {
                    return switch (this) {
                        case COMMON -> cfg.commonColor();
                        case UNCOMMON -> cfg.uncommonColor();
                        case RARE -> cfg.rareColor();
                        case EPIC -> cfg.epicColor();
                        case LEGENDARY -> cfg.legendaryColor();
                    };
                }
            }
        } catch (Exception ignored) {}
        return defaultColorTag;
    }

    public Material getMaterial() {
        try {
            CrazyQuestsPlugin plugin = CrazyQuestsPlugin.getInstance();
            if (plugin != null) {
                MainConfig cfg = plugin.getMainConfig();
                if (cfg != null) {
                    String matStr = switch (this) {
                        case COMMON -> cfg.commonMaterial();
                        case UNCOMMON -> cfg.uncommonMaterial();
                        case RARE -> cfg.rareMaterial();
                        case EPIC -> cfg.epicMaterial();
                        case LEGENDARY -> cfg.legendaryMaterial();
                    };
                    return Material.valueOf(matStr.toUpperCase());
                }
            }
        } catch (Exception ignored) {}
        return switch (this) {
            case COMMON -> Material.PAPER;
            case UNCOMMON -> Material.BOOK;
            case RARE -> Material.ENCHANTED_BOOK;
            case EPIC -> Material.NETHER_STAR;
            case LEGENDARY -> Material.DRAGON_EGG;
        };
    }
}