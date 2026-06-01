package me.crazyquests.loader;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.crazyquests.CrazyQuestsPlugin;
import me.crazyquests.quest.player.QuestProfile;
import me.crazyquests.quest.ActiveQuest;
import me.crazyquests.quest.Quest;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class DatabaseManager {

    private final CrazyQuestsPlugin plugin;
    private final HikariDataSource dataSource;

    public DatabaseManager(@NonNull CrazyQuestsPlugin plugin) {
        this.plugin = plugin;

        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        File dbFile = new File(dataFolder, "data.db");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setMaximumPoolSize(1);
        config.setConnectionTestQuery("SELECT 1");

        this.dataSource = new HikariDataSource(config);
        setupTables();
    }

    private void setupTables() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement s1 = conn.prepareStatement(
                     "CREATE TABLE IF NOT EXISTS cq_completed_quests (" +
                     "uuid VARCHAR(36), " +
                     "quest_id VARCHAR(64), " +
                     "PRIMARY KEY (uuid, quest_id))");
             PreparedStatement s2 = conn.prepareStatement(
                     "CREATE TABLE IF NOT EXISTS cq_active_quests (" +
                     "uuid VARCHAR(36), " +
                     "quest_id VARCHAR(64), " +
                     "progress BIGINT, " +
                     "start_time BIGINT, " +
                     "PRIMARY KEY (uuid, quest_id))");
             PreparedStatement s3 = conn.prepareStatement(
                     "CREATE TABLE IF NOT EXISTS cq_cooldowns (" +
                     "uuid VARCHAR(36), " +
                     "quest_id VARCHAR(64), " +
                     "cooldown_end BIGINT, " +
                     "PRIMARY KEY (uuid, quest_id))")) {
            s1.execute();
            s2.execute();
            s3.execute();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize database tables: " + e.getMessage());
        }
    }

    public @NonNull QuestProfile loadProfile(UUID uuid) {
        QuestProfile profile = new QuestProfile(uuid);
        String uuidStr = uuid.toString();

        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("SELECT quest_id FROM cq_completed_quests WHERE uuid = ?")) {
                stmt.setString(1, uuidStr);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        profile.markCompleted(rs.getString("quest_id"));
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement("SELECT quest_id, cooldown_end FROM cq_cooldowns WHERE uuid = ?")) {
                stmt.setString(1, uuidStr);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        profile.setCooldownEnd(rs.getString("quest_id"), rs.getLong("cooldown_end"));
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement("SELECT quest_id, progress, start_time FROM cq_active_quests WHERE uuid = ?")) {
                stmt.setString(1, uuidStr);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String questId = rs.getString("quest_id");
                        Quest quest = plugin.getQuestRegistry().getQuest(questId);
                        if (quest != null) {
                            ActiveQuest aq = new ActiveQuest(uuid, quest, rs.getLong("progress"), rs.getLong("start_time"));
                            if (!aq.isCompleted()) {
                                profile.addActiveQuest(aq);
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed to load profile for " + uuid + ": " + e.getMessage());
        }

        return profile;
    }

    public void saveProfile(@NonNull QuestProfile profile) {
        String uuidStr = profile.getUuid().toString();

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM cq_completed_quests WHERE uuid = ?")) {
                    stmt.setString(1, uuidStr);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM cq_active_quests WHERE uuid = ?")) {
                    stmt.setString(1, uuidStr);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM cq_cooldowns WHERE uuid = ?")) {
                    stmt.setString(1, uuidStr);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO cq_completed_quests (uuid, quest_id) VALUES (?, ?)")) {
                    for (String questId : profile.getCompletedQuests()) {
                        stmt.setString(1, uuidStr);
                        stmt.setString(2, questId);
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }

                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO cq_cooldowns (uuid, quest_id, cooldown_end) VALUES (?, ?, ?)")) {
                    for (var entry : profile.getCooldowns().entrySet()) {
                        stmt.setString(1, uuidStr);
                        stmt.setString(2, entry.getKey());
                        stmt.setLong(3, entry.getValue());
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }

                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO cq_active_quests (uuid, quest_id, progress, start_time) VALUES (?, ?, ?, ?)")) {
                    for (ActiveQuest aq : profile.getActiveQuests()) {
                        stmt.setString(1, uuidStr);
                        stmt.setString(2, aq.getQuest().id());
                        stmt.setLong(3, aq.getProgress());
                        stmt.setLong(4, aq.getStartTime());
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed to save profile for " + uuidStr + ": " + e.getMessage());
        }
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
