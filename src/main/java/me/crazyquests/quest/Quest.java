package me.crazyquests.quest;

import me.crazyquests.voucher.VoucherRarity;

public record Quest(
        String id,
        String displayName,
        String description,
        QuestRarity rarity,
        QuestObjective objective,
        VoucherRarity rewardVoucher,
        long cooldownHours,
        boolean autoAssign,
        boolean repeatable
) {}