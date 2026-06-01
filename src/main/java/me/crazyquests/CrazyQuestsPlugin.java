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

public final class CrazyQuestsPlugin extends JavaPlugin {

    private static CrazyQuestsPlugin instance;

    private ConfigRegistry configRegistry;
    private DatabaseManager databaseManager;

    private QuestRegistry questRegistry;
    private ProfileManager profileManager;

    @Override
    public void onEnable() {
        instance = this;
        OumLib.init(this);

        configRegistry = new ConfigRegistry();

        questRegistry = new QuestRegistry(this);
        questRegistry.loadQuests();

        databaseManager = new DatabaseManager(this);
        profileManager = new ProfileManager(this);

        RewardDispatcher rewardDispatcher = new RewardDispatcher(this);
        VoucherManager voucherManager = new VoucherManager(this, rewardDispatcher);
        QuestManager questManager = new QuestManager(this, questRegistry, profileManager, voucherManager);

        new PlayerSessionListener(this, questManager, profileManager);
        new QuestProgressListener(questManager);
        new VoucherListener(voucherManager);

        new QuestCommand(this, questManager).register();
        new QuestAdminCommand(this, questManager, questRegistry, voucherManager).register();

        getLogger().info("CrazyQuests enabled successfully.");
    }

    @Override
    public void onDisable() {
        if (profileManager != null) profileManager.saveAll();
        if (databaseManager != null) databaseManager.close();
        OumLib.shutdown();
        getLogger().info("CrazyQuests disabled. All profiles saved.");
    }

    public static CrazyQuestsPlugin getInstance() {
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