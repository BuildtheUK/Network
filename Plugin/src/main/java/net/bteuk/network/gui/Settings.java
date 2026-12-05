package net.bteuk.network.gui;

import net.bteuk.network.commands.Nightvision;
import net.bteuk.network.socket.MessageSender;
import net.bteuk.network.sql.GlobalSQL;
import net.bteuk.network.utils.NetworkUser;
import net.bteuk.network.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

public class Settings extends NetworkRefreshableGui {

    private final GlobalSQL globalSQL;
    private final Nightvision nightvision;
    private final MessageSender messageSender;

    public Settings(GuiProvider provider, NetworkUser user) {
        super(provider, 27, Component.text("Settings", NamedTextColor.AQUA, TextDecoration.BOLD));
        globalSQL = provider.globalSQL();
        nightvision = provider.nightvision();
        messageSender = provider.messageSender();

        createGui();
    }

    @Override
    protected void createGui() {

        setItem(3, Utils.createItem(Material.NETHER_STAR, 1, Utils.title("Toggle Navigator"), Utils.line("Click to toggle the navigator in your inventory."),
                Utils.line("You can always open this menu with ").append(Component.text("/navigator", NamedTextColor.GRAY))), (NetworkUser u) -> {

            if (u.isNavigatorEnabled()) {

                // Set navigator to false and remove the navigator from the inventory.
                u.setNavigatorEnabled(false);
                u.player.getInventory().setItem(8, null);

                // Disable navigator in database.
                globalSQL.update("UPDATE player_data SET navigator=0 WHERE uuid='" + u.player.getUniqueId() + "';");

                u.player.sendMessage(ChatUtils.success("Disabled navigator in inventory."));
            } else {

                // Set navigator to true.
                u.setNavigatorEnabled(true);

                // Enable navigator in database.
                globalSQL.update("UPDATE player_data SET navigator=1 WHERE uuid='" + u.player.getUniqueId() + "';");

                u.player.sendMessage(ChatUtils.success("Enabled navigator in inventory."));
            }
        });

        setItem(5, Utils.createPotion(Material.SPLASH_POTION, PotionEffectType.NIGHT_VISION, 1, Utils.title("Toggle Nightvision"), Utils.line("Click to toggle nightvision."),
                Utils.line("You can also use the command ").append(Component.text("/nightvision", NamedTextColor.GRAY)).append(Utils.line(" or "))
                        .append(Component.text("/nv", NamedTextColor.GRAY))), nightvision::toggleNightvision);

        setItem(18, Utils.createItem(Material.RESIN_BRICKS, 1, Utils.title("Toggle focus mode"), Utils.line("Click to toggle focus mode."),
                Utils.line("You can also use the command ").append(Component.text("/focus", NamedTextColor.GRAY))), (NetworkUser u) -> u.toggleFocus(messageSender));

        setItem(21, Utils.createItem(Material.WARPED_SIGN, 1, Utils.title("Toggle tips"), Utils.line("Click to toggle tips."),
                Utils.line("You can also use the command ").append(Component.text("/tips", NamedTextColor.GRAY))), NetworkUser::toggleTips);

        setItem(23, Utils.createItem(Material.WEATHERED_COPPER_DOOR, 1, Utils.title("Toggle tp"), Utils.line("Click to toggle whether people can tp to you."),
                Utils.line("You can also use the command ").append(Component.text("/tptoggle", NamedTextColor.GRAY))), (NetworkUser u) -> u.toggleTP(globalSQL));

        // Return
        setItem(26, Utils.createItem(Material.SPRUCE_DOOR, 1, Utils.title("Return"), Utils.line("Open the navigator main menu.")), (NetworkUser u) -> {

            // Delete this gui.
            this.delete();
            u.mainGui = null;

            // Switch to the navigation menu.
            NavigatorGui navMenu = new NavigatorGui(provider, u.player);
            navMenu.open(u.player);
        });
    }
}
