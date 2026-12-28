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

import java.util.List;

@Log
public class Build extends AbstractCommand  {

    private final Network plugin;
    private final GuiProvider provider;

    public Build(Network plugin, GuiProvider provider) {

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

        // Switch to the build menu.
        user.mainGui = new BuildGui(provider, user);
        user.mainGui.open(user.player);
    }

    @Override
    public String getLabel() {
        return "build";
    }

    @Override
    public String getDescription() {
        return "Opens the building gui.";
    }

    @Override
    public List<String> getAliases() {
        return List.of("claim");
    }
}
