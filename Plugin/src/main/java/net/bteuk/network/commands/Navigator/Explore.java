package net.bteuk.network.commands.Navigator;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.extern.java.Log;
import net.bteuk.network.Network;
import net.bteuk.network.commands.AbstractCommand;
import net.bteuk.network.core.Constants;
import net.bteuk.network.gui.GuiProvider;
import net.bteuk.network.gui.navigation.ExploreGui;
import net.bteuk.network.utils.NetworkUser;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.entity.Player;

@Log
public class Explore extends AbstractCommand  {

    private final Network plugin;
    private final GuiProvider provider;

    public Explore(Network plugin, GuiProvider provider) {

        this.plugin = plugin;
        this.provider = provider;
    }

    @Override
    public void execute(CommandSourceStack stack, String[] args) {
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

        Constants constants = provider.constants();

        if (constants.warpsEnabled()) {
            user.mainGui = new ExploreGui(provider, user);
            user.mainGui.open(player);
        }
        else if (constants.warpsAlternativeEnabled()) {
            user.player.closeInventory();
            user.player.performCommand(constants.warpsAlternativeCommand());
        } else {
            user.player.closeInventory();
            user.player.sendMessage(ChatUtils.error("Warps are currently not enabled!"));
        }
    }

    @Override
    public String getLabel() {
        return "explore";
    }

    @Override
    public String getDescription() {
        return "Opens the exploration gui.";
    }
}
