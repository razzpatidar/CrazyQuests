package me.crazyquests.config;

import dev.oum.oumlib.config.Comment;
import dev.oum.oumlib.config.ConfigSection;
import java.util.List;

public record VoucherConfig(
        @Comment("Particle count spawned when opening a voucher")
        int particleCount,
        @Comment("Whether to give enchant books directly to inventory or apply to held item")
        boolean giveAsBook,
        @Comment("Whether opening a voucher broadcasts to all players")
        boolean broadcastOpen,

        @Comment("Particle type spawned when opening a voucher (e.g. HAPPY_VILLAGER, INSTANT_EFFECT)")
        String particleType,

        @Comment("Voucher item display settings")
        String voucherItemNameFormat,
        List<String> voucherItemLoreFormat,

        @Comment("Voucher opening title settings")
        String openTitleFormat,
        String openSubtitleFormat,
        int openFadeInTicks,
        int openStayTicks,
        int openFadeOutTicks,

        @Comment("Voucher rarity settings (DisplayName, Material, Glow, Sound, CEThreshold, MinLevel, MaxLevel, FallbackXP)")
        String commonDisplayName,
        String commonMaterial,
        boolean commonGlow,
        String commonSound,
        int commonCeThreshold,
        int commonMinLevel,
        int commonMaxLevel,
        int commonFallbackXp,

        String uncommonDisplayName,
        String uncommonMaterial,
        boolean uncommonGlow,
        String uncommonSound,
        int uncommonCeThreshold,
        int uncommonMinLevel,
        int uncommonMaxLevel,
        int uncommonFallbackXp,

        String rareDisplayName,
        String rareMaterial,
        boolean rareGlow,
        String rareSound,
        int rareCeThreshold,
        int rareMinLevel,
        int rareMaxLevel,
        int rareFallbackXp,

        String epicDisplayName,
        String epicMaterial,
        boolean epicGlow,
        String epicSound,
        int epicCeThreshold,
        int epicMinLevel,
        int epicMaxLevel,
        int epicFallbackXp,

        String legendaryDisplayName,
        String legendaryMaterial,
        boolean legendaryGlow,
        String legendarySound,
        int legendaryCeThreshold,
        int legendaryMinLevel,
        int legendaryMaxLevel,
        int legendaryFallbackXp
) implements ConfigSection {
}