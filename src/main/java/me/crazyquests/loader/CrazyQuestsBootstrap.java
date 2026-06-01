package me.crazyquests.loader;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import me.crazyquests.CrazyQuestsPlugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

final class CrazyQuestsBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(@NonNull BootstrapContext context) {
    }

    @Override
    public @NonNull JavaPlugin createPlugin(@NonNull PluginProviderContext context) {
        return new CrazyQuestsPlugin();
    }
}