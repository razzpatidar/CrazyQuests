package me.crazyquests.quest;

import dev.oum.oumlib.scheduler.Scheduler;
import me.crazyquests.CrazyQuests;
import me.crazyquests.quest.player.ProfileManager;
import me.crazyquests.quest.player.QuestProfile;
import me.crazyquests.voucher.VoucherManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.*;

public final class QuestManager {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Random RNG = new Random();

    private final QuestRegistry registry;
    private final ProfileManager profileManager;
    private final VoucherManager voucherManager;

    public QuestManager(QuestRegistry registry, ProfileManager profileManager, VoucherManager voucherManager) {
        this.registry = registry;
        this.profileManager = profileManager;
        this.voucherManager = voucherManager;
    }

    public void assignInitialQuests(@NonNull Player player) {
        QuestProfile profile = profileManager.getOrLoad(player.getUniqueId());
        int max = CrazyQuests.get().getMainConfig().maxActiveQuests();
        int slots = max - profile.getActiveQuests().size();
        for (int i = 0; i < slots; i++) {
            if (!assignRandomQuest(player, profile)) break;
        }
        Scheduler.runAsync(() -> profileManager.save(player.getUniqueId()));
    }

    public boolean assignRandomQuest(Player player, @NonNull QuestProfile profile) {
        if (profile.getActiveQuests().size() >= CrazyQuests.get().getMainConfig().maxActiveQuests()) {
            player.sendMessage(MM.deserialize(CrazyQuests.get().getMessagesConfig().questSlotsFull()));
            return false;
        }

        List<Quest> pool = new ArrayList<>(registry.getAutoAssignPool());
        pool.removeIf(q -> profile.getActiveQuests().stream()
                .anyMatch(aq -> aq.getQuest().id().equals(q.id())));
        pool.removeIf(q -> !q.repeatable() && profile.isCompleted(q.id()));
        pool.removeIf(q -> !Permissions.BYPASS_COOLDOWN.has(player)
                && System.currentTimeMillis() < profile.getCooldownEnd(q.id()));

        if (pool.isEmpty()) return false;

        Quest chosen = pool.get(RNG.nextInt(pool.size()));
        profile.addActiveQuest(new ActiveQuest(player.getUniqueId(), chosen));

        String msg = CrazyQuests.get().getMessagesConfig().questAssigned()
                .replace("<prefix>", CrazyQuests.get().getMessagesConfig().prefix())
                .replace("{rarity_color}", chosen.rarity().getColorTag())
                .replace("{quest_name}", chosen.displayName())
                .replace("{description}", chosen.description());
        player.sendMessage(MM.deserialize(msg));
        return true;
    }

    public void progressQuest(@NonNull Player player, QuestType type, String target, long amount) {
        QuestProfile profile = profileManager.getOrLoad(player.getUniqueId());
        List<ActiveQuest> justCompleted = new ArrayList<>();

        for (ActiveQuest aq : profile.getActiveQuests()) {
            if (aq.isCompleted()) continue;
            QuestObjective obj = aq.getQuest().objective();
            if (obj.type() != type || !obj.matches(target)) continue;
            aq.increment(amount);
            if (aq.isCompleted()) justCompleted.add(aq);
        }

        if (justCompleted.isEmpty()) return;

        justCompleted.forEach(aq -> handleCompletion(player, profile, aq));
        Scheduler.runAsync(() -> profileManager.save(player.getUniqueId()));
    }

    private void handleCompletion(Player player, @NonNull QuestProfile profile, @NonNull ActiveQuest aq) {
        Quest q = aq.getQuest();
        profile.removeActiveQuest(aq);
        profile.markCompleted(q.id());
        profile.setCooldownEnd(q.id(), System.currentTimeMillis() + q.cooldownHours() * 3_600_000L);

        voucherManager.giveVoucher(player, q.rewardVoucher());

        String msg = CrazyQuests.get().getMessagesConfig().questCompleted()
                .replace("<prefix>", CrazyQuests.get().getMessagesConfig().prefix())
                .replace("{rarity_color}", q.rarity().getColorTag())
                .replace("{quest_name}", q.displayName())
                .replace("{voucher_name}", q.rewardVoucher().getDisplayName());
        player.sendMessage(MM.deserialize(msg));

        String sub = CrazyQuests.get().getMessagesConfig().questCompletedSubtitle()
                .replace("<prefix>", CrazyQuests.get().getMessagesConfig().prefix())
                .replace("{rarity_color}", q.rarity().getColorTag())
                .replace("{quest_name}", q.displayName())
                .replace("{voucher_name}", q.rewardVoucher().getDisplayName());
        player.sendMessage(MM.deserialize(sub));

        if (CrazyQuests.get().getMainConfig().autoAssignOnComplete()) {
            Scheduler.run(() -> {
                if (player.isOnline()) assignRandomQuest(player, profile);
            });
        }
    }

    public boolean abandonQuest(@NonNull Player player, String questId) {
        QuestProfile profile = profileManager.getOrLoad(player.getUniqueId());
        Optional<ActiveQuest> found = profile.getActiveQuests().stream()
                .filter(aq -> aq.getQuest().id().equals(questId))
                .findFirst();
        if (found.isEmpty()) return false;
        profile.removeActiveQuest(found.get());
        Scheduler.runAsync(() -> profileManager.save(player.getUniqueId()));
        return true;
    }

    public void forceAssign(Player player, String questId) {
        Quest q = registry.getQuest(questId);
        if (q == null) return;
        QuestProfile profile = profileManager.getOrLoad(player.getUniqueId());
        profile.addActiveQuest(new ActiveQuest(player.getUniqueId(), q));
        Scheduler.runAsync(() -> profileManager.save(player.getUniqueId()));
        player.sendMessage(MM.deserialize(
                CrazyQuests.get().getMessagesConfig().prefix() + "<yellow>Quest assigned: " + q.displayName()
        ));
    }

    public void resetPlayer(UUID uuid) {
        QuestProfile profile = profileManager.getOrLoad(uuid);
        profile.reset();
        Scheduler.runAsync(() -> profileManager.save(uuid));
    }

    public QuestRegistry getRegistry() {
        return registry;
    }
}