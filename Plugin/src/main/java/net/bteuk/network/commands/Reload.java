package net.bteuk.network.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.bteuk.network.utils.NetworkConfig;
import org.bukkit.command.CommandSender;

public class Reload extends AbstractCommand {

    private final NetworkConfig networkConfig;

    public Reload(NetworkConfig networkConfig) {
        this.networkConfig = networkConfig;
    }

    @Override
    public String getLabel() {
        return "reload";
    }

    @Override
    public String getDescription() {
        return "reloads the configuration";
    }

    /**
     * Executes the command with the given {@link CommandSourceStack} and arguments.
     *
     * @param commandSourceStack the commandSourceStack of the command
     * @param args               the arguments of the command ignoring repeated spaces
     */
    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) {
        CommandSender sender = commandSourceStack.getSender();
        if (hasPermission(sender, "uknet.admin.reload")) {
            networkConfig.reloadConfig();
            sender.sendMessage("Network Config reloaded!");
        }
    }
}
