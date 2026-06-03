package me.crazyquests.command;

import dev.oum.oumlib.command.Arguments;
import dev.oum.oumlib.command.Commands;
import dev.oum.oumlib.text.Text;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.crazyquests.CrazyQuests;
import me.crazyquests.quest.Permissions;
import me.crazyquests.quest.Quest;
import me.crazyquests.quest.QuestManager;
import me.crazyquests.quest.QuestMenu;
import org.bukkit.entity.Player;

public final class QuestCommand {

    private final QuestManager questManager;

    public QuestCommand(QuestManager questManager) {
        this.questManager = questManager;
    }

    public void register() {
        var questIdArg = Arguments.word("quest_id")
                .suggests((ctx, builder) -> {
                    if (ctx.getSource() instanceof CommandSourceStack source && source.getSender() instanceof Player p) {
                        CrazyQuests.get().getProfileManager().getOrLoad(p.getUniqueId())
                                .getActiveQuests().stream()
                                .map(aq -> aq.getQuest().id())
                                .forEach(builder::suggest);
                    }
                    return builder.buildFuture();
                });

        Commands.create("quest")
                .permission(Permissions.QUEST_USE)
                .aliases("quests", "cq")
                .executes(ctx -> {
                    if (!ctx.isPlayer()) {
                        Text.Preset.error(ctx.sender(), "Only players can use /quest.");
                        return;
                    }
                    new QuestMenu(questManager).open(ctx.playerOrThrow());
                })
                .subcommand(sub -> sub
                        .label("abandon")
                        .argument(questIdArg)
                        .executes(ctx -> {
                            if (!ctx.isPlayer()) return;
                            Player player = ctx.playerOrThrow();
                            String id = ctx.args().get(questIdArg);
                            if (id == null || id.isBlank()) {
                                Text.Preset.error(ctx.sender(), "Specify a quest ID to abandon.");
                                return;
                            }
                            Quest q = CrazyQuests.get().getQuestRegistry().getQuest(id);
                            if (questManager.abandonQuest(player, id)) {
                                String msg = CrazyQuests.get().getMessagesConfig().questAbandoned()
                                        .replace("{prefix}", CrazyQuests.get().getMessagesConfig().prefix())
                                        .replace("{rarity_color}", q != null ? q.rarity().getColorTag() : "<yellow>")
                                        .replace("{quest_name}", q != null ? q.displayName() : id);
                                Text.send(player, msg);
                            } else {
                                Text.Preset.error(ctx.sender(), "You don't have that quest active.");
                            }
                        })
                )
                .register();
    }
}