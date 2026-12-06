package razbary.plugin.plugin.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import razbary.plugin.plugin.Plugin;

public final class Ping implements BasicCommand {

    private final Plugin plugin;

    public Ping(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        source.getSender().sendMessage(plugin.config().getMessage("ping-message", "<green>Pong</green>"));
    }

    @Override
    public boolean canUse(CommandSender sender) {
        return true;
    }
}
