package me.crazyquests.voucher;

import me.crazyquests.CrazyQuestsPlugin;
import me.crazyquests.config.VoucherConfig;
import org.bukkit.Material;

public enum VoucherRarity {
    COMMON("<gray>Common", Material.PAPER, false, 1),
    UNCOMMON("<green>Uncommon", Material.BOOK, false, 2),
    RARE("<blue>Rare", Material.ENCHANTED_BOOK, true, 3),
    EPIC("<dark_purple>Epic", Material.NETHER_STAR, true, 4),
    LEGENDARY("<gold>Legendary", Material.DRAGON_EGG, true, 5);

    private final String defaultDisplayName;
    private final Material defaultMaterial;
    private final boolean defaultGlow;
    private final int defaultCeRarityThreshold;

    VoucherRarity(String defaultDisplayName, Material defaultMaterial, boolean defaultGlow, int defaultCeRarityThreshold) {
        this.defaultDisplayName = defaultDisplayName;
        this.defaultMaterial = defaultMaterial;
        this.defaultGlow = defaultGlow;
        this.defaultCeRarityThreshold = defaultCeRarityThreshold;
    }

    public String getDisplayName() {
        try {
            CrazyQuestsPlugin plugin = CrazyQuestsPlugin.getInstance();
            if (plugin != null) {
                VoucherConfig cfg = plugin.getVoucherConfig();
                if (cfg != null) {
                    return switch (this) {
                        case COMMON -> cfg.commonDisplayName();
                        case UNCOMMON -> cfg.uncommonDisplayName();
                        case RARE -> cfg.rareDisplayName();
                        case EPIC -> cfg.epicDisplayName();
                        case LEGENDARY -> cfg.legendaryDisplayName();
                    };
                }
            }
        } catch (Exception ignored) {}
        return defaultDisplayName;
    }

    public Material getMaterial() {
        try {
            CrazyQuestsPlugin plugin = CrazyQuestsPlugin.getInstance();
            if (plugin != null) {
                VoucherConfig cfg = plugin.getVoucherConfig();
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
        return defaultMaterial;
    }

    public boolean isGlow() {
        try {
            CrazyQuestsPlugin plugin = CrazyQuestsPlugin.getInstance();
            if (plugin != null) {
                VoucherConfig cfg = plugin.getVoucherConfig();
                if (cfg != null) {
                    return switch (this) {
                        case COMMON -> cfg.commonGlow();
                        case UNCOMMON -> cfg.uncommonGlow();
                        case RARE -> cfg.rareGlow();
                        case EPIC -> cfg.epicGlow();
                        case LEGENDARY -> cfg.legendaryGlow();
                    };
                }
            }
        } catch (Exception ignored) {}
        return defaultGlow;
    }

    public int getCeRarityThreshold() {
        try {
            CrazyQuestsPlugin plugin = CrazyQuestsPlugin.getInstance();
            if (plugin != null) {
                VoucherConfig cfg = plugin.getVoucherConfig();
                if (cfg != null) {
                    return switch (this) {
                        case COMMON -> cfg.commonCeThreshold();
                        case UNCOMMON -> cfg.uncommonCeThreshold();
                        case RARE -> cfg.rareCeThreshold();
                        case EPIC -> cfg.epicCeThreshold();
                        case LEGENDARY -> cfg.legendaryCeThreshold();
                    };
                }
            }
        } catch (Exception ignored) {}
        return defaultCeRarityThreshold;
    }
}