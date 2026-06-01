package me.crazyquests.config;

import dev.oum.oumlib.config.Comment;
import dev.oum.oumlib.config.ConfigSection;
import java.util.List;

public record MainConfig(
        @Comment("Maximum active quests a player can hold at once")
        int maxActiveQuests,
        @Comment("Automatically assign quests when a player joins")
        boolean autoAssignOnJoin,
        @Comment("Automatically assign a new quest when one is completed")
        boolean autoAssignOnComplete,

        @Comment("Quest menu settings")
        String menuTitle,
        int menuRows,
        List<String> menuPattern,
        List<Integer> questSlots,
        String menuFillerMaterial,
        String menuFillerName,
        String emptySlotMaterial,
        String emptySlotName,
        List<String> emptySlotLore,
        String statsItemMaterial,
        String statsItemName,
        List<String> statsItemLore,
        int statsItemSlot,

        @Comment("Progress bar settings")
        String progressChar,
        String progressFilledColor,
        String progressEmptyColor,
        int progressSize,

        @Comment("Quest item settings")
        List<String> questItemLore,

        @Comment("Quest rarity settings (Material/ColorTag)")
        String commonMaterial,
        String commonColor,
        String uncommonMaterial,
        String uncommonColor,
        String rareMaterial,
        String rareColor,
        String epicMaterial,
        String epicColor,
        String legendaryMaterial,
        String legendaryColor
) implements ConfigSection {
}