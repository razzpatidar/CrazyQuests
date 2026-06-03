package me.crazyquests.listener;

import dev.oum.oumlib.event.Events;
import dev.oum.oumlib.scheduler.Scheduler;
import me.crazyquests.CrazyQuests;
import me.crazyquests.quest.player.ProfileManager;
import me.crazyquests.quest.QuestManager;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerSessionListener {

    private final QuestManager questManager;
    private final ProfileManager profileManager;

    public PlayerSessionListener(QuestManager questManager, ProfileManager profileManager) {
        this.questManager = questManager;
        this.profileManager = profileManager;
        register();
    }

    private void register() {
        Events.listen(PlayerJoinEvent.class, event -> {
            var player = event.getPlayer();
            Scheduler.runAsync(() -> {
                profileManager.getOrLoad(player.getUniqueId());
                if (CrazyQuests.get().getMainConfig().autoAssignOnJoin()) {
                    Scheduler.run(() -> {
                        if (player.isOnline()) questManager.assignInitialQuests(player);
                    });
                }
            });
        });

        Events.listen(PlayerQuitEvent.class, event -> {
            var uuid = event.getPlayer().getUniqueId();
            Scheduler.runAsync(() -> {
                profileManager.save(uuid);
                profileManager.unload(uuid);
            });
        });
    }
}