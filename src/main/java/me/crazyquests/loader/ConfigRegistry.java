package me.crazyquests.loader;

import dev.oum.oumlib.config.ConfigManager;
import me.crazyquests.config.MainConfig;
import me.crazyquests.config.MessagesConfig;
import me.crazyquests.config.VoucherConfig;

import java.util.List;

public final class ConfigRegistry {

    private final ConfigManager<MainConfig> mainConfigManager;
    private final ConfigManager<VoucherConfig> voucherConfigManager;
    private final ConfigManager<MessagesConfig> messagesConfigManager;

    public ConfigRegistry() {
        this.mainConfigManager = ConfigManager.of(
                MainConfig.class,
                "config.yml",
                () -> new MainConfig(
                        3,
                        true,
                        true,
                        "<prefix>Your Quests <dark_gray>(<active>/<max>)",
                        4,
                        List.of(
                                "#########",
                                "#       #",
                                "#  ###  #",
                                "####3####"
                        ),
                        List.of(10, 11, 12, 13, 14, 19, 20, 21, 22, 23),
                        "GRAY_STAINED_GLASS_PANE",
                        " ",
                        "LIGHT_GRAY_STAINED_GLASS_PANE",
                        "<gray>Empty Quest Slot",
                        List.of("<dark_gray>Quests are assigned automatically."),
                        "BOOK",
                        "<gold>Quest Statistics",
                        List.of(
                                "<gray>Completed: <white>{completed}",
                                "<gray>Active: <white>{active}",
                                "<gray>On Cooldown: <white>{cooldown}"
                        ),
                        31,
                        "█",
                        "<green>",
                        "<dark_gray>",
                        10,
                        List.of(
                                "{description}",
                                "",
                                "<gray>Type: <white>{type} <dark_gray>›<white> {target}",
                                "<gray>Progress: <white>{progress}<dark_gray>/<white>{required} <dark_gray>(<yellow>{percent}%<dark_gray>)",
                                "{progress_bar}",
                                "",
                                "<gray>Reward: {reward} <gray>Voucher",
                                "",
                                "<dark_red>❌ Right-click to abandon"
                        ),
                        "PAPER",
                        "<gray>",
                        "BOOK",
                        "<green>",
                        "ENCHANTED_BOOK",
                        "<blue>",
                        "NETHER_STAR",
                        "<dark_purple>",
                        "DRAGON_EGG",
                        "<gold>"
                )
        ).enableAutoReload();

        this.voucherConfigManager = ConfigManager.of(
                VoucherConfig.class,
                "vouchers.yml",
                () -> new VoucherConfig(
                        30,
                        true,
                        false,
                        "HAPPY_VILLAGER",
                        "{rarity_color}{rarity_name} <white>Quest Voucher",
                        List.of(
                                "",
                                "Right-click to unlock a random",
                                "{rarity_color}{rarity_name} <gray>CrazyEnchantment!",
                                "",
                                "<dark_gray>Rarity: {rarity_color}{rarity_name}",
                                ""
                        ),
                        "{rarity_color}{rarity_name}",
                        "<yellow>✦ Opening Voucher ✦",
                        3,
                        36,
                        8,
                        "<gray>Common",
                        "PAPER",
                        false,
                        "entity.experience_orb.pickup",
                        1,
                        1,
                        1,
                        5,
                        "<green>Uncommon",
                        "BOOK",
                        false,
                        "entity.player.levelup",
                        2,
                        1,
                        2,
                        15,
                        "<blue>Rare",
                        "ENCHANTED_BOOK",
                        true,
                        "block.enchantment_table.use",
                        3,
                        2,
                        3,
                        30,
                        "<dark_purple>Epic",
                        "NETHER_STAR",
                        true,
                        "entity.ender_dragon.flap",
                        4,
                        3,
                        4,
                        60,
                        "<gold>Legendary",
                        "DRAGON_EGG",
                        true,
                        "ui.toast.challenge_complete",
                        5,
                        -1,
                        -1,
                        100
                )
        ).enableAutoReload();

        this.messagesConfigManager = ConfigManager.of(
                MessagesConfig.class,
                "messages.yml",
                () -> new MessagesConfig(
                        "<gray>You have no active quests.",
                        "<red>Your quest slots are full.",
                        "<red>This quest is on cooldown.",
                        "<dark_gray>[<gold>CrazyQuests<dark_gray>] ",
                        "<prefix>{rarity_color}{quest_name} <gray>assigned! <dark_gray>{description}",
                        "<prefix><green>Quest Complete! {rarity_color}{quest_name} <green>→ {voucher_name} <green>Voucher added to inventory!",
                        "<dark_gray>  Right-click the voucher to unlock a random CrazyEnchantment.",
                        "<prefix><yellow>Abandoned: {rarity_color}{quest_name}",
                        "<prefix><yellow>{player} <gray>opened a {rarity_color}{rarity_name} <gray>Quest Voucher!",
                        "<green>✦ Enchantment Received: <yellow>{enchantment} {level}",
                        "<green>✦ Enchantment Applied: <yellow>{enchantment} {level}",
                        "<green>✦ Reward: <yellow>{levels} XP Levels <gray>(CrazyEnchantments unavailable)"
                )
        ).enableAutoReload();
    }

    public MainConfig getMainConfig() {
        return mainConfigManager.get();
    }

    public VoucherConfig getVoucherConfig() {
        return voucherConfigManager.get();
    }

    public MessagesConfig getMessagesConfig() {
        return messagesConfigManager.get();
    }
}
