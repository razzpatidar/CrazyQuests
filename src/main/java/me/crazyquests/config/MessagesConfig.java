package me.crazyquests.config;

import dev.oum.oumlib.config.Comment;
import dev.oum.oumlib.config.ConfigSection;

public record MessagesConfig(
        @Comment("Sent when a player has no active quests")
        String noActiveQuests,
        @Comment("Sent when quest slots are full")
        String questSlotsFull,
        @Comment("Sent when a quest cooldown is still active")
        String questOnCooldown,
        @Comment("Prefix for all CrazyQuests messages")
        String prefix,

        @Comment("Sent when a quest is assigned")
        String questAssigned,
        @Comment("Sent when a quest is completed")
        String questCompleted,
        @Comment("Subtitle sent below quest completed message")
        String questCompletedSubtitle,
        @Comment("Sent when a quest is abandoned")
        String questAbandoned,
        @Comment("Broadcast message sent when a voucher is opened")
        String voucherBroadcast,
        @Comment("Sent when an enchantment is received (as a book)")
        String enchantmentReceived,
        @Comment("Sent when an enchantment is applied directly to the held item")
        String enchantmentApplied,
        @Comment("Sent when fallback XP is given")
        String fallbackXpGiven
) implements ConfigSection {
}