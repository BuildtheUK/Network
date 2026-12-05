package net.bteuk.network.commands.Navigator;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.extern.java.Log;
import net.bteuk.network.Network;
import net.bteuk.network.commands.AbstractCommand;
import net.bteuk.network.core.Constants;
import net.bteuk.network.core.ServerType;
import net.bteuk.network.gui.GuiProvider;
import net.bteuk.network.gui.tutorials.TutorialsGui;
import net.bteuk.network.utils.NetworkUser;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.entity.Player;

import java.util.List;

@Log
public class Tutorials extends AbstractCommand  {

    private final Network plugin;
    private final GuiProvider provider;

    public Tutorials(Network plugin, GuiProvider provider) {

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

        if (constants.serverType() == ServerType.TUTORIAL) {
            user.player.closeInventory();
            user.player.performCommand("tutorials");
        } else if (constants.standalone() || provider.globalSQL().hasRow("SELECT name FROM server_data WHERE " + "type='TUTORIAL' AND online=1;")) {
            user.mainGui = new TutorialsGui(provider, user);
            user.mainGui.open(user.player);
        } else {
            user.player.closeInventory();
            user.player.sendMessage(ChatUtils.error("The tutorials server is offline! Please tell staff for brownie points!"));
        }
    }

    @Override
    public String getLabel() {
        return "tutorials";
    }

    @Override
    public String getDescription() {
        return "Opens the tutorial gui.";
    }

    @Override
    public List<String> getAliases() {return List.of("apply");}
}
