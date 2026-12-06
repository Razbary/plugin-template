package razbary.plugin.plugin;

import org.bukkit.plugin.java.JavaPlugin;
import razbary.plugin.plugin.command.Ping;
import razbary.plugin.plugin.command.ReloadConfig;
import razbary.plugin.plugin.config.PluginConfig;

public final class Plugin extends JavaPlugin {

    private PluginConfig config;

    @Override
    public void onEnable() {
        config = new PluginConfig(this);
        registerCommand("ping", "Replies with pong.", new Ping(this));
        registerCommand("reloadconfig", "Reloads the config.", new ReloadConfig(this));
    }

    public PluginConfig config() {
        return config;
    }
}
