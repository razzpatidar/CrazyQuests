package me.crazyquests.quest.player;

import me.crazyquests.quest.ActiveQuest;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;

import java.util.*;

public final class QuestProfile {

    private final UUID uuid;
    private final List<ActiveQuest> activeQuests = new ArrayList<>();
    private final Set<String> completedQuests = new HashSet<>();
    private final Map<String, Long> cooldowns = new HashMap<>();

    public QuestProfile(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    @Contract(pure = true)
    public @NonNull @UnmodifiableView List<ActiveQuest> getActiveQuests() {
        return Collections.unmodifiableList(activeQuests);
    }

    public void addActiveQuest(ActiveQuest aq) {
        activeQuests.add(aq);
    }

    public void removeActiveQuest(ActiveQuest aq) {
        activeQuests.removeIf(a -> a.getQuest().id().equals(aq.getQuest().id()));
    }

    public boolean isCompleted(String questId) {
        return completedQuests.contains(questId);
    }

    public void markCompleted(String questId) {
        completedQuests.add(questId);
    }

    public long getCooldownEnd(String questId) {
        return cooldowns.getOrDefault(questId, 0L);
    }

    public void setCooldownEnd(String questId, long ts) {
        cooldowns.put(questId, ts);
    }

    @Contract(pure = true)
    public @NonNull @UnmodifiableView Set<String> getCompletedQuests() {
        return Collections.unmodifiableSet(completedQuests);
    }

    @Contract(pure = true)
    public @NonNull @UnmodifiableView Map<String, Long> getCooldowns() {
        return Collections.unmodifiableMap(cooldowns);
    }

    public void reset() {
        activeQuests.clear();
        completedQuests.clear();
        cooldowns.clear();
    }
}