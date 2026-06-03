package me.crazyquests;

import dev.oum.oumlib.OumLib;
import me.crazyquests.command.QuestAdminCommand;
import me.crazyquests.command.QuestCommand;
import me.crazyquests.loader.ConfigRegistry;
import me.crazyquests.config.MainConfig;
import me.crazyquests.config.MessagesConfig;
import me.crazyquests.config.VoucherConfig;
import me.crazyquests.loader.DatabaseManager;
import me.crazyquests.listener.PlayerSessionListener;
import me.crazyquests.listener.QuestProgressListener;
import me.crazyquests.listener.VoucherListener;
import me.crazyquests.quest.player.ProfileManager;
import me.crazyquests.quest.QuestManager;
import me.crazyquests.quest.QuestRegistry;
import me.crazyquests.voucher.RewardDispatcher;
import me.crazyquests.voucher.VoucherManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class CrazyQuests extends JavaPlugin {

    private static CrazyQuests instance;

    private ConfigRegistry configRegistry;
    private DatabaseManager databaseManager;

    private QuestRegistry questRegistry;
    private ProfileManager profileManager;

    @Override
    public void onEnable() {
        instance = this;
        OumLib.init(this);

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        configRegistry = new ConfigRegistry();

        questRegistry = new QuestRegistry();
        questRegistry.loadQuests();

        databaseManager = new DatabaseManager();
        profileManager = new ProfileManager();

        RewardDispatcher rewardDispatcher = new RewardDispatcher();
        VoucherManager voucherManager = new VoucherManager(rewardDispatcher);
        QuestManager questManager = new QuestManager(questRegistry, profileManager, voucherManager);

        new PlayerSessionListener(questManager, profileManager);
        new QuestProgressListener(questManager);
        new VoucherListener(voucherManager);

        new QuestCommand(questManager).register();
        new QuestAdminCommand(questManager, questRegistry, voucherManager).register();

        getLogger().info("CrazyQuests enabled successfully.");
    }

    @Override
    public void onDisable() {
        if (profileManager != null) profileManager.saveAll();
        if (databaseManager != null) databaseManager.close();
        OumLib.shutdown();
        getLogger().info("CrazyQuests disabled. All profiles saved.");
    }

    public static CrazyQuests get() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public MainConfig getMainConfig() {
        return configRegistry.getMainConfig();
    }

    public VoucherConfig getVoucherConfig() {
        return configRegistry.getVoucherConfig();
    }

    public MessagesConfig getMessagesConfig() {
        return configRegistry.getMessagesConfig();
    }

    public QuestRegistry getQuestRegistry() {
        return questRegistry;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }
}