package me.crazyquests.quest.player;

import me.crazyquests.CrazyQuestsPlugin;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileManager {

    private final CrazyQuestsPlugin plugin;
    private final Map<UUID, QuestProfile> cache = new ConcurrentHashMap<>();

    public ProfileManager(@NonNull CrazyQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public QuestProfile getOrLoad(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> plugin.getDatabaseManager().loadProfile(id));
    }

    public void unload(UUID uuid) {
        cache.remove(uuid);
    }

    public void save(UUID uuid) {
        QuestProfile profile = cache.get(uuid);
        if (profile == null) return;
        plugin.getDatabaseManager().saveProfile(profile);
    }

    public void saveAll() {
        cache.values().forEach(profile -> plugin.getDatabaseManager().saveProfile(profile));
    }
}