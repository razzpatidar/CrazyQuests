package me.crazyquests.quest;

import dev.oum.oumlib.util.Permission;

public final class Permissions {

    private Permissions() {
    }

    public static final Permission QUEST_USE = Permission.builder("crazyquests.use")
            .description("Open /quest menu and abandon quests")
            .defaultValue(Permission.Default.TRUE)
            .build();

    public static final Permission QUEST_ADMIN = Permission.builder("crazyquests.admin")
            .description("Access /questadmin commands")
            .defaultValue(Permission.Default.OP)
            .build();

    public static final Permission BYPASS_COOLDOWN = Permission.builder("crazyquests.quest.bypass.cooldown")
            .description("Bypass quest cooldowns")
            .defaultValue(Permission.Default.FALSE)
            .build();
}
