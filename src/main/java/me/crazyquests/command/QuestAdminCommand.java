package me.crazyquests.command;

import dev.oum.oumlib.command.Arguments;
import dev.oum.oumlib.command.Commands;
import dev.oum.oumlib.text.Text;
import dev.oum.oumlib.util.Format;
import me.crazyquests.CrazyQuestsPlugin;
import me.crazyquests.quest.player.QuestProfile;
import me.crazyquests.quest.QuestManager;
import me.crazyquests.quest.QuestRegistry;
import me.crazyquests.voucher.VoucherManager;
import me.crazyquests.voucher.VoucherRarity;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Arrays;

public final class QuestAdminCommand {

    private final CrazyQuestsPlugin plugin;
    private final QuestManager questManager;
    private final QuestRegistry questRegistry;
    private final VoucherManager voucherManager;

    public QuestAdminCommand(CrazyQuestsPlugin plugin, QuestManager questManager,
                             QuestRegistry questRegistry, VoucherManager voucherManager) {
        this.plugin = plugin;
        this.questManager = questManager;
        this.questRegistry = questRegistry;
        this.voucherManager = voucherManager;
    }

    public void register() {
        var playerArg = Arguments.word("player")
                .suggests((_, builder) -> {
                    plugin.getServer().getOnlinePlayers().stream()
                            .map(Player::getName)
                            .forEach(builder::suggest);
                    return builder.buildFuture();
                });

        var questIdArg = Arguments.word("quest_id")
                .suggests((_, builder) -> {
                    questRegistry.getAllQuests().keySet().forEach(builder::suggest);
                    return builder.buildFuture();
                });

        var rarityArg = Arguments.word("rarity")
                .suggests((_, builder) -> {
                    Arrays.stream(VoucherRarity.values())
                            .map(Enum::name)
                            .forEach(builder::suggest);
                    return builder.buildFuture();
                });

        Commands.create("questadmin")
                .permission("crazyquests.admin")
                .aliases("qa")
                .subcommand(sub -> sub
                        .label("reload")
                        .executes(ctx -> {
                            questRegistry.loadQuests();
                            Text.Preset.success(ctx.sender(), "CrazyQuests reloaded.");
                        })
                )
                .subcommand(sub -> sub
                        .label("give")
                        .argument(playerArg)
                        .argument(questIdArg)
                        .executes(ctx -> {
                            String name = ctx.args().get(playerArg);
                            String id = ctx.args().get(questIdArg);
                            Player target = plugin.getServer().getPlayer(name);
                            if (target == null) {
                                Text.Preset.error(ctx.sender(), "Player not found.");
                                return;
                            }
                            if (questRegistry.getQuest(id) == null) {
                                Text.Preset.error(ctx.sender(), "Quest not found.");
                                return;
                            }
                            questManager.forceAssign(target, id);
                            Text.Preset.success(ctx.sender(), "Assigned <yellow>" + id + "<reset> to " + target.getName());
                        })
                )
                .subcommand(sub -> sub
                        .label("givevoucher")
                        .argument(playerArg)
                        .argument(rarityArg)
                        .executes(ctx -> {
                            String name = ctx.args().get(playerArg);
                            String r = ctx.args().get(rarityArg);
                            Player target = plugin.getServer().getPlayer(name);
                            if (target == null) {
                                Text.Preset.error(ctx.sender(), "Player not found.");
                                return;
                            }
                            try {
                                VoucherRarity rarity = VoucherRarity.valueOf(r.toUpperCase());
                                voucherManager.giveVoucher(target, rarity);
                                Text.Preset.success(ctx.sender(), "Gave <yellow>" + rarity.name()
                                        + "<reset> voucher to " + target.getName());
                            } catch (IllegalArgumentException e) {
                                Text.Preset.error(ctx.sender(), "Invalid rarity: " + r);
                            }
                        })
                )
                .subcommand(sub -> sub
                        .label("reset")
                        .argument(playerArg)
                        .executes(ctx -> {
                            String name = ctx.args().get(playerArg);
                            Player target = plugin.getServer().getPlayer(name);
                            if (target == null) {
                                Text.Preset.error(ctx.sender(), "Player not found.");
                                return;
                            }
                            questManager.resetPlayer(target.getUniqueId());
                            Text.Preset.success(ctx.sender(), "Reset quests for " + target.getName());
                        })
                )
                .subcommand(sub -> sub
                        .label("debug")
                        .argument(playerArg)
                        .executes(ctx -> {
                            String name = ctx.args().get(playerArg);
                            Player target = plugin.getServer().getPlayer(name);
                            if (target == null) {
                                Text.Preset.error(ctx.sender(), "Player not found.");
                                return;
                            }
                            QuestProfile profile = plugin.getProfileManager().getOrLoad(target.getUniqueId());
                            Text.send(ctx.sender(), "<yellow>   Quest Debug: " + target.getName() + "   ");
                            Text.send(ctx.sender(), "<gray>Active: <white>" + profile.getActiveQuests().size());
                            profile.getActiveQuests().forEach(aq ->
                                    Text.send(ctx.sender(), "<gray>  » <white>" + aq.getQuest().id() +
                                            " <dark_gray>[" + aq.getProgress() + "/" + aq.getQuest().objective().required() + "]")
                            );
                            Text.send(ctx.sender(), "<gray>Completed: <white>" + profile.getCompletedQuests().size());
                            profile.getCooldowns().entrySet().stream()
                                    .filter(e -> System.currentTimeMillis() < e.getValue())
                                    .forEach(e -> {
                                        long remaining = e.getValue() - System.currentTimeMillis();
                                        Text.send(ctx.sender(), "<gray>  cooldown » <white>" + e.getKey() +
                                                " <dark_gray>(" + Format.duration(Duration.ofMillis(remaining)) + ")");
                                    });
                        })
                )
                .register();
    }
}