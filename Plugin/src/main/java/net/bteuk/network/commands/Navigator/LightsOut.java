package net.bteuk.network.commands.Navigator;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.extern.java.Log;
import net.bteuk.network.Network;
import net.bteuk.network.commands.AbstractCommand;
import net.bteuk.network.gui.BuildGui;
import net.bteuk.network.gui.GuiProvider;
import net.bteuk.network.utils.NetworkUser;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.entity.Player;

@Log
public class LightsOut extends AbstractCommand  {

    private final Network plugin;
    private final GuiProvider provider;

    public LightsOut(Network plugin, GuiProvider provider) {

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

        // Opens the lights out game
        if (user.lightsOut == null) {

            user.lightsOut = new net.bteuk.network.utils.LightsOut(provider, user);
            user.lightsOut.open(user.player);
        } else {

            user.lightsOut.open(user.player);
        }
    }

    @Override
    public String getLabel() {
        return "lightsout";
    }

    @Override
    public String getDescription() {
        return "Opens the Lights Out game.";
    }
}
