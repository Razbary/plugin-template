package razbary.plugin.plugin.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import razbary.plugin.plugin.Plugin;

import java.util.Locale;

public final class ReloadConfig implements BasicCommand {

    private final Plugin plugin;

    public ReloadConfig(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        plugin.config().reload();
        source.getSender().sendPlainMessage("Config reloaded.");
    }

    @Override
    public String permission() {
        return plugin.getName().toLowerCase(Locale.ROOT) + ".reload";
    }
}
