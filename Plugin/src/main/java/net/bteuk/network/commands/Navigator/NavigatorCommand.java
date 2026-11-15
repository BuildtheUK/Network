package net.bteuk.network.commands.Navigator;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.extern.java.Log;
import net.bteuk.network.Network;
import net.bteuk.network.commands.AbstractCommand;
import net.bteuk.network.utils.Navigator;
import net.bteuk.network.utils.NetworkUser;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Log
public class NavigatorCommand extends AbstractCommand {

    private final Navigator navigator;
    private final Network plugin;

    public NavigatorCommand(Navigator navigator, Network plugin) {

        this.navigator = navigator;
        this.plugin = plugin;
    }


    @Override
    public void execute(@NotNull CommandSourceStack stack, String @NotNull [] args) {

        // Check if the sender is a player.
        Player player = getPlayer(stack);
        if (player == null) {
            return;
        }

        NetworkUser user = plugin.getUser(player);

        // If u is null, cancel.
        if (user == null) {
            log.severe("User " + player.getName() + " can not be found!");
            player.sendMessage(ChatUtils.error("User can not be found, please relog!"));
            return;
        }

        // If the player has a previous gui, open that.
        navigator.openNavigator(user);

    }

    @Override
    public String getLabel() {
        return "navigator";
    }

    @Override
    public String getDescription() {
        return "Opens the main gui, will always return to the previous menu if possible.";
    }

    @Override
    public List<String> getAliases() {
        return List.of("nav", "gui", "menu", "claim");
    }
}
