package me.crazyquests.quest;

import me.crazyquests.CrazyQuestsPlugin;
import me.crazyquests.voucher.VoucherRarity;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class QuestRegistry {

    private final CrazyQuestsPlugin plugin;
    private final Map<String, Quest> quests = new HashMap<>();
    private final List<Quest> autoAssignPool = new ArrayList<>();

    public QuestRegistry(CrazyQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadQuests() {
        quests.clear();
        autoAssignPool.clear();

        File questsDir = new File(plugin.getDataFolder(), "quests");
        if (!questsDir.exists()) {
            questsDir.mkdirs();
            generateDefaultQuestFiles(questsDir);
        }

        File[] files = questsDir.listFiles(f -> f.getName().endsWith(".yml"));
        if (files == null) return;

        for (File f : files) {
            FileConfiguration cfg = YamlConfiguration.loadConfiguration(f);
            for (String id : cfg.getKeys(false)) {
                Quest q = parseQuest(id, cfg);
                if (q == null) continue;
                quests.put(id, q);
                if (q.autoAssign()) autoAssignPool.add(q);
            }
        }

        plugin.getLogger().info("Loaded " + quests.size() + " quests (" + autoAssignPool.size() + " auto-assignable).");
    }

    private @Nullable Quest parseQuest(String id, FileConfiguration cfg) {
        String p = id + ".";
        try {
            String displayName = cfg.getString(p + "display-name", id);
            String description = cfg.getString(p + "description", "");
            QuestRarity rarity = QuestRarity.valueOf(cfg.getString(p + "rarity", "COMMON").toUpperCase());
            QuestType type = QuestType.valueOf(cfg.getString(p + "type", "KILL").toUpperCase());
            String target = cfg.getString(p + "target", "ANY");
            long amount = cfg.getLong(p + "amount", 10);
            VoucherRarity reward = VoucherRarity.valueOf(cfg.getString(p + "reward-voucher", "COMMON").toUpperCase());
            long cooldown = cfg.getLong(p + "cooldown-hours", 24);
            boolean autoAssign = cfg.getBoolean(p + "auto-assign", true);
            boolean repeatable = cfg.getBoolean(p + "repeatable", true);
            return new Quest(id, displayName, description, rarity, new QuestObjective(type, target, amount),
                    reward, cooldown, autoAssign, repeatable);
        } catch (Exception e) {
            plugin.getLogger().warning("Skipping malformed quest '" + id + "': " + e.getMessage());
            return null;
        }
    }

    private void generateDefaultQuestFiles(File dir) {
        saveDefaultFile(dir, "kill_quests.yml", killQuestDefaults());
        saveDefaultFile(dir, "mine_quests.yml", mineQuestDefaults());
        saveDefaultFile(dir, "misc_quests.yml", miscQuestDefaults());
    }

    private void saveDefaultFile(File dir, String name, @NonNull FileConfiguration cfg) {
        try {
            cfg.save(new File(dir, name));
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save default " + name + ": " + e.getMessage());
        }
    }

    private @NonNull FileConfiguration killQuestDefaults() {
        FileConfiguration c = new YamlConfiguration();
        writeQuest(c, "zombie_slayer", "<red>Zombie Slayer", "Kill 50 zombies.", "UNCOMMON",
                "KILL", "ZOMBIE", 50, "UNCOMMON", 24, true, true);
        writeQuest(c, "skeleton_hunter", "<white>Skeleton Hunter", "Kill 30 skeletons.", "COMMON",
                "KILL", "SKELETON", 30, "COMMON", 12, true, true);
        writeQuest(c, "creeper_buster", "<green>Creeper Buster", "Kill 20 creepers.", "COMMON",
                "KILL", "CREEPER", 20, "COMMON", 12, true, true);
        writeQuest(c, "blaze_runner", "<gold>Blaze Runner", "Kill 25 blazes.", "RARE",
                "KILL", "BLAZE", 25, "RARE", 36, true, true);
        writeQuest(c, "wither_slayer", "<dark_gray>Wither Slayer", "Kill the Wither.", "EPIC",
                "KILL", "WITHER", 1, "EPIC", 72, true, true);
        writeQuest(c, "dragon_hunter", "<dark_purple>Dragon Hunter", "Slay the Ender Dragon.", "LEGENDARY",
                "KILL", "ENDER_DRAGON", 1, "LEGENDARY", 168, true, true);
        return c;
    }

    private @NonNull FileConfiguration mineQuestDefaults() {
        FileConfiguration c = new YamlConfiguration();
        writeQuest(c, "stone_breaker", "<gray>Stone Breaker", "Mine 200 stone blocks.", "COMMON",
                "MINE", "STONE", 200, "COMMON", 24, true, true);
        writeQuest(c, "coal_miner", "<dark_gray>Coal Miner", "Mine 50 coal ore.", "COMMON",
                "MINE", "COAL_ORE", 50, "COMMON", 24, true, true);
        writeQuest(c, "iron_miner", "<white>Iron Miner", "Mine 30 iron ore.", "UNCOMMON",
                "MINE", "IRON_ORE", 30, "UNCOMMON", 24, true, true);
        writeQuest(c, "gold_miner", "<gold>Gold Miner", "Mine 20 gold ore.", "UNCOMMON",
                "MINE", "GOLD_ORE", 20, "UNCOMMON", 36, true, true);
        writeQuest(c, "diamond_miner", "<aqua>Diamond Miner", "Mine 10 diamond ore.", "RARE",
                "MINE", "DIAMOND_ORE", 10, "RARE", 48, true, true);
        writeQuest(c, "ancient_debris", "<dark_red>Nether Miner", "Mine 5 ancient debris.", "EPIC",
                "MINE", "ANCIENT_DEBRIS", 5, "EPIC", 72, true, true);
        return c;
    }

    private @NonNull FileConfiguration miscQuestDefaults() {
        FileConfiguration c = new YamlConfiguration();
        writeQuest(c, "fisher", "<blue>Fisher", "Catch 20 fish.", "UNCOMMON",
                "FISH", "ANY", 20, "UNCOMMON", 24, true, true);
        writeQuest(c, "craftsman", "<yellow>Craftsman", "Craft 50 items.", "COMMON",
                "CRAFT", "ANY", 50, "COMMON", 24, true, true);
        writeQuest(c, "breeder", "<pink>Breeder", "Breed 10 animals.", "UNCOMMON",
                "BREED", "ANY", 10, "UNCOMMON", 36, true, true);
        writeQuest(c, "enchanter", "<dark_purple>Enchanter", "Enchant 5 items.", "RARE",
                "ENCHANT", "ANY", 5, "RARE", 48, true, true);
        return c;
    }

    private void writeQuest(@NonNull FileConfiguration c, String id, String name, String desc,
                            String rarity, String type, String target, long amount,
                            String voucher, long cooldown, boolean auto, boolean repeat) {
        String p = id + ".";
        c.set(p + "display-name", name);
        c.set(p + "description", desc);
        c.set(p + "rarity", rarity);
        c.set(p + "type", type);
        c.set(p + "target", target);
        c.set(p + "amount", amount);
        c.set(p + "reward-voucher", voucher);
        c.set(p + "cooldown-hours", cooldown);
        c.set(p + "auto-assign", auto);
        c.set(p + "repeatable", repeat);
    }

    public Quest getQuest(String id) {
        return quests.get(id);
    }

    @Contract(pure = true)
    public @NonNull @UnmodifiableView Map<String, Quest> getAllQuests() {
        return Collections.unmodifiableMap(quests);
    }

    @Contract(pure = true)
    public @NonNull @UnmodifiableView List<Quest> getAutoAssignPool() {
        return Collections.unmodifiableList(autoAssignPool);
    }
}