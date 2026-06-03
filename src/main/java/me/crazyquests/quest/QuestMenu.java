package me.crazyquests.quest;

import dev.oum.oumlib.inventory.ChestMenu;
import dev.oum.oumlib.inventory.ClickAction;
import dev.oum.oumlib.inventory.ItemBuilder;
import dev.oum.oumlib.text.Text;
import me.crazyquests.CrazyQuests;
import me.crazyquests.config.MainConfig;
import me.crazyquests.quest.player.QuestProfile;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class QuestMenu {

    private final QuestManager questManager;

    public QuestMenu(QuestManager questManager) {
        this.questManager = questManager;
    }

    public void open(@NonNull Player player) {
        CrazyQuests plugin = CrazyQuests.get();
        QuestProfile profile = plugin.getProfileManager().getOrLoad(player.getUniqueId());
        List<ActiveQuest> active = new ArrayList<>(profile.getActiveQuests());
        int max = plugin.getMainConfig().maxActiveQuests();

        String title = plugin.getMainConfig().menuTitle()
                .replace("<prefix>", plugin.getMessagesConfig().prefix())
                .replace("<active>", String.valueOf(active.size()))
                .replace("<max>", String.valueOf(max));

        ChestMenu.Builder builder = ChestMenu.builder()
                .title(title)
                .rows(plugin.getMainConfig().menuRows());

        String[] patternArray = plugin.getMainConfig().menuPattern().toArray(new String[0]);
        builder.pattern(patternArray);

        Material fillerMat;
        try {
            fillerMat = Material.valueOf(plugin.getMainConfig().menuFillerMaterial().toUpperCase());
        } catch (Exception e) {
            fillerMat = Material.GRAY_STAINED_GLASS_PANE;
        }

        builder.bind('#', ItemBuilder.of(fillerMat).name(plugin.getMainConfig().menuFillerName()).build());
        builder.bind('3', () -> buildStatsItem(profile));

        List<Integer> slots = plugin.getMainConfig().questSlots();
        builder.onClick(slots, ctx -> {
            int index = slots.indexOf(ctx.slot());
            if (index != -1 && index < active.size()) {
                ActiveQuest aq = active.get(index);
                if (ctx.action() instanceof ClickAction.RightClick) {
                    questManager.abandonQuest(ctx.player(), aq.getQuest().id());
                    ctx.player().playSound(ctx.player().getLocation(), Sound.ENTITY_ITEM_BREAK, 0.8f, 1f);
                    String msg = plugin.getMessagesConfig().questAbandoned()
                            .replace("<prefix>", plugin.getMessagesConfig().prefix())
                            .replace("{rarity_color}", aq.getQuest().rarity().getColorTag())
                            .replace("{quest_name}", aq.getQuest().displayName());
                    Text.send(ctx.player(), msg);
                    ctx.player().closeInventory();
                    open(ctx.player());
                }
            }
        });

        ChestMenu menu = builder.build();
        menu.open(player);

        for (int i = 0; i < slots.size(); i++) {
            int slot = slots.get(i);
            ItemStack item = i < active.size() ? buildQuestItem(active.get(i)) : buildEmptySlot();
            menu.setItem(player, slot, item);
        }
    }

    private ItemStack buildQuestItem(@NonNull ActiveQuest aq) {
        CrazyQuests plugin = CrazyQuests.get();
        int pct = (int) aq.progressPercent();
        long progress = aq.getProgress();
        long required = aq.getQuest().objective().required();

        Material mat = aq.getQuest().rarity().getMaterial();

        List<String> lore = plugin.getMainConfig().questItemLore().stream()
                .map(line -> line
                        .replace("{description}", aq.getQuest().description())
                        .replace("{type}", aq.getQuest().objective().type().name())
                        .replace("{target}", aq.getQuest().objective().target())
                        .replace("{progress}", String.valueOf(progress))
                        .replace("{required}", String.valueOf(required))
                        .replace("{percent}", String.valueOf(pct))
                        .replace("{progress_bar}", buildProgressBar(pct))
                        .replace("{reward}", aq.getQuest().rewardVoucher().getDisplayName())
                )
                .collect(Collectors.toList());

        return ItemBuilder.of(mat)
                .name(aq.getQuest().rarity().getColorTag() + aq.getQuest().displayName())
                .lore(lore.toArray(new String[0]))
                .build();
    }

    private ItemStack buildEmptySlot() {
        CrazyQuests plugin = CrazyQuests.get();
        Material emptyMat;
        try {
            emptyMat = Material.valueOf(plugin.getMainConfig().emptySlotMaterial().toUpperCase());
        } catch (Exception e) {
            emptyMat = Material.LIGHT_GRAY_STAINED_GLASS_PANE;
        }

        return ItemBuilder.of(emptyMat)
                .name(plugin.getMainConfig().emptySlotName())
                .lore(plugin.getMainConfig().emptySlotLore().toArray(new String[0]))
                .build();
    }

    private ItemStack buildStatsItem(@NonNull QuestProfile profile) {
        CrazyQuests plugin = CrazyQuests.get();
        Material statsMat;
        try {
            statsMat = Material.valueOf(plugin.getMainConfig().statsItemMaterial().toUpperCase());
        } catch (Exception e) {
            statsMat = Material.BOOK;
        }

        long cooldownCount = profile.getCooldowns().entrySet().stream()
                .filter(e -> System.currentTimeMillis() < e.getValue())
                .count();

        List<String> statsLore = plugin.getMainConfig().statsItemLore().stream()
                .map(line -> line
                        .replace("{completed}", String.valueOf(profile.getCompletedQuests().size()))
                        .replace("{active}", String.valueOf(profile.getActiveQuests().size()))
                        .replace("{cooldown}", String.valueOf(cooldownCount))
                )
                .collect(Collectors.toList());

        return ItemBuilder.of(statsMat)
                .name(plugin.getMainConfig().statsItemName())
                .lore(statsLore.toArray(new String[0]))
                .build();
    }

    private @NonNull String buildProgressBar(int percent) {
        MainConfig cfg = CrazyQuests.get().getMainConfig();
        int size = cfg.progressSize();
        int filled = percent * size / 100;
        String block = cfg.progressChar();
        String filledColor = cfg.progressFilledColor();
        String emptyColor = cfg.progressEmptyColor();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            if (i < filled) {
                sb.append(filledColor).append(block);
            } else if (i == filled && percent > 0 && percent < 100) {
                sb.append("<yellow>").append(block);
            } else {
                sb.append(emptyColor).append(block);
            }
        }
        return sb.toString();
    }
}