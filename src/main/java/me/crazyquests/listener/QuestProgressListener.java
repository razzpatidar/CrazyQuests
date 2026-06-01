package me.crazyquests.listener;

import dev.oum.oumlib.event.Events;
import me.crazyquests.quest.QuestManager;
import me.crazyquests.quest.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.TradeSelectEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class QuestProgressListener {

    private final QuestManager questManager;
    private final Map<UUID, Long> travelTracker = new ConcurrentHashMap<>();

    public QuestProgressListener(QuestManager questManager) {
        this.questManager = questManager;
        register();
    }

    private void register() {
        Events.listen(EntityDeathEvent.class)
                .filter(e -> e.getEntity().getKiller() != null)
                .handler(e -> questManager.progressQuest(
                        Objects.requireNonNull(e.getEntity().getKiller()),
                        QuestType.KILL,
                        e.getEntityType().name(),
                        1
                ));

        Events.listen(BlockBreakEvent.class)
                .ignoreCancelled()
                .handler(e -> questManager.progressQuest(
                        e.getPlayer(),
                        QuestType.MINE,
                        e.getBlock().getType().name(),
                        1
                ));

        Events.listen(CraftItemEvent.class)
                .ignoreCancelled()
                .filter(e -> e.getWhoClicked() instanceof Player)
                .handler(e -> questManager.progressQuest(
                        (Player) e.getWhoClicked(),
                        QuestType.CRAFT,
                        e.getRecipe().getResult().getType().name(),
                        1
                ));

        Events.listen(PlayerFishEvent.class)
                .filter(e -> e.getState() == PlayerFishEvent.State.CAUGHT_FISH)
                .handler(e -> questManager.progressQuest(e.getPlayer(), QuestType.FISH, "ANY", 1));

        Events.listen(EntityBreedEvent.class)
                .ignoreCancelled()
                .filter(e -> e.getBreeder() instanceof Player)
                .handler(e -> questManager.progressQuest(
                        (Player) Objects.requireNonNull(e.getBreeder()),
                        QuestType.BREED,
                        e.getEntityType().name(),
                        1
                ));

        Events.listen(EnchantItemEvent.class)
                .ignoreCancelled()
                .handler(e -> questManager.progressQuest(e.getEnchanter(), QuestType.ENCHANT, "ANY", 1));

        Events.listen(FurnaceSmeltEvent.class)
                .ignoreCancelled()
                .handler(e -> {
                    if (!(e.getBlock().getWorld().getPlayers().isEmpty())) {
                        e.getBlock().getWorld().getPlayers().stream()
                                .filter(p -> p.getLocation().distanceSquared(e.getBlock().getLocation()) <= 64)
                                .findFirst()
                                .ifPresent(p -> questManager.progressQuest(p, QuestType.MINE, e.getSource().getType().name(), 1));
                    }
                });

        Events.listen(TradeSelectEvent.class)
                .ignoreCancelled()
                .filter(e -> e.getWhoClicked() instanceof Player)
                .handler(e -> questManager.progressQuest(
                        (Player) e.getWhoClicked(),
                        QuestType.TRADE,
                        "ANY",
                        1
                ));

        Events.listen(PlayerMoveEvent.class)
                .ignoreCancelled()
                .filter(PlayerMoveEvent::hasChangedBlock)
                .handler(e -> {
                    UUID uuid = e.getPlayer().getUniqueId();
                    long prev = travelTracker.getOrDefault(uuid, 0L);
                    long next = prev + 1;
                    if (next >= 100) {
                        questManager.progressQuest(e.getPlayer(), QuestType.TRAVEL, "ANY", next / 100);
                        travelTracker.put(uuid, next % 100);
                    } else {
                        travelTracker.put(uuid, next);
                    }
                });
    }
}