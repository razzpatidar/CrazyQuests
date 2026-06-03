package me.crazyquests.quest.player;

import me.crazyquests.CrazyQuests;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileManager {

    private final Map<UUID, QuestProfile> cache = new ConcurrentHashMap<>();

    public ProfileManager() {
    }

    public QuestProfile getOrLoad(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> CrazyQuests.get().getDatabaseManager().loadProfile(id));
    }

    public void unload(UUID uuid) {
        cache.remove(uuid);
    }

    public void save(UUID uuid) {
        QuestProfile profile = cache.get(uuid);
        if (profile == null) return;
        CrazyQuests.get().getDatabaseManager().saveProfile(profile);
    }

    public void saveAll() {
        cache.values().forEach(profile -> CrazyQuests.get().getDatabaseManager().saveProfile(profile));
    }
}