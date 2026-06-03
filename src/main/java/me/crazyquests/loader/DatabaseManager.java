package me.crazyquests.loader;

import dev.oum.oumlib.database.Database;
import me.crazyquests.CrazyQuests;
import me.crazyquests.quest.ActiveQuest;
import me.crazyquests.quest.Quest;
import me.crazyquests.quest.player.QuestProfile;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.UUID;

public final class DatabaseManager {

    private final Database database;

    public DatabaseManager() {
        CrazyQuests plugin = CrazyQuests.get();

        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        File dbFile = new File(dataFolder, "data.db");
        this.database = Database.sqlite(dbFile);
        setupTables();
    }

    private void setupTables() {
        String script =
                """
                        CREATE TABLE IF NOT EXISTS cq_completed_quests (uuid VARCHAR(36), quest_id VARCHAR(64), PRIMARY KEY (uuid, quest_id));
                        CREATE TABLE IF NOT EXISTS cq_active_quests (uuid VARCHAR(36), quest_id VARCHAR(64), progress BIGINT, start_time BIGINT, PRIMARY KEY (uuid, quest_id));
                        CREATE TABLE IF NOT EXISTS cq_cooldowns (uuid VARCHAR(36), quest_id VARCHAR(64), cooldown_end BIGINT, PRIMARY KEY (uuid, quest_id));""";
        try {
            database.executeScript(script).toCompletableFuture().join();
        } catch (Exception e) {
            CrazyQuests.get().getLogger().severe("Failed to initialize database tables: " + e.getMessage());
        }
    }

    private record DbCooldown(String questId, long cooldownEnd) {
    }

    private record DbActive(String questId, long progress, long startTime) {
    }

    public @NonNull QuestProfile loadProfile(UUID uuid) {
        QuestProfile profile = new QuestProfile(uuid);
        String uuidStr = uuid.toString();

        try {
            var completedFuture = database.executeQuery("SELECT quest_id FROM cq_completed_quests WHERE uuid = ?",
                    rs -> rs.getString("quest_id"),
                    uuidStr).toCompletableFuture();

            var cooldownsFuture = database.executeQuery("SELECT quest_id, cooldown_end FROM cq_cooldowns WHERE uuid = ?",
                    rs -> new DbCooldown(rs.getString("quest_id"), rs.getLong("cooldown_end")),
                    uuidStr).toCompletableFuture();

            var activeFuture = database.executeQuery("SELECT quest_id, progress, start_time FROM cq_active_quests WHERE uuid = ?",
                    rs -> new DbActive(rs.getString("quest_id"), rs.getLong("progress"),
                            rs.getLong("start_time")),
                    uuidStr).toCompletableFuture();

            List<String> completed = completedFuture.join();
            for (String questId : completed) {
                profile.markCompleted(questId);
            }

            List<DbCooldown> cooldowns = cooldownsFuture.join();
            for (DbCooldown cooldown : cooldowns) {
                profile.setCooldownEnd(cooldown.questId(), cooldown.cooldownEnd());
            }

            List<DbActive> active = activeFuture.join();
            for (DbActive row : active) {
                Quest quest = CrazyQuests.get().getQuestRegistry().getQuest(row.questId());
                if (quest != null) {
                    ActiveQuest aq = new ActiveQuest(uuid, quest, row.progress(), row.startTime());
                    if (!aq.isCompleted()) {
                        profile.addActiveQuest(aq);
                    }
                }
            }
        } catch (Exception e) {
            CrazyQuests.get().getLogger().warning("Failed to load profile for " + uuid + ": " + e.getMessage());
        }

        return profile;
    }

    public void saveProfile(@NonNull QuestProfile profile) {
        String uuidStr = profile.getUuid().toString();

        database.transaction(conn -> {
            try (PreparedStatement deleteCompleted = conn.prepareStatement("DELETE FROM cq_completed_quests WHERE uuid = ?");
                 PreparedStatement deleteActive = conn.prepareStatement("DELETE FROM cq_active_quests WHERE uuid = ?");
                 PreparedStatement deleteCooldowns = conn.prepareStatement("DELETE FROM cq_cooldowns WHERE uuid = ?")) {

                deleteCompleted.setString(1, uuidStr);
                deleteCompleted.executeUpdate();

                deleteActive.setString(1, uuidStr);
                deleteActive.executeUpdate();

                deleteCooldowns.setString(1, uuidStr);
                deleteCooldowns.executeUpdate();
            }

            try (PreparedStatement insertCompleted = conn.prepareStatement("INSERT INTO cq_completed_quests (uuid, quest_id) VALUES (?, ?)");
                 PreparedStatement insertCooldowns = conn.prepareStatement("INSERT INTO cq_cooldowns (uuid, quest_id, cooldown_end) VALUES (?, ?, ?)");
                 PreparedStatement insertActive = conn.prepareStatement("INSERT INTO cq_active_quests (uuid, quest_id, progress, start_time) VALUES (?, ?, ?, ?)")) {

                if (!profile.getCompletedQuests().isEmpty()) {
                    for (String questId : profile.getCompletedQuests()) {
                        insertCompleted.setString(1, uuidStr);
                        insertCompleted.setString(2, questId);
                        insertCompleted.addBatch();
                    }
                    insertCompleted.executeBatch();
                }

                if (!profile.getCooldowns().isEmpty()) {
                    for (var entry : profile.getCooldowns().entrySet()) {
                        insertCooldowns.setString(1, uuidStr);
                        insertCooldowns.setString(2, entry.getKey());
                        insertCooldowns.setLong(3, entry.getValue());
                        insertCooldowns.addBatch();
                    }
                    insertCooldowns.executeBatch();
                }

                if (!profile.getActiveQuests().isEmpty()) {
                    for (ActiveQuest aq : profile.getActiveQuests()) {
                        insertActive.setString(1, uuidStr);
                        insertActive.setString(2, aq.getQuest().id());
                        insertActive.setLong(3, aq.getProgress());
                        insertActive.setLong(4, aq.getStartTime());
                        insertActive.addBatch();
                    }
                    insertActive.executeBatch();
                }
            }
            return null;
        }).whenComplete(
                _ -> {},
                err -> {
                    CrazyQuests.get().getLogger().warning("Failed to save profile for " + uuidStr + ": " + err.getMessage());
                    err.printStackTrace();
                }
        );
    }

    public void close() {
        if (database != null) {
            database.close();
        }
    }
}