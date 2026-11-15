package net.bteuk.network.gui;

import net.bteuk.network.api.EventAPI;
import net.bteuk.network.api.ServerAPI;
import net.bteuk.network.api.entity.NetworkLocation;
import net.bteuk.network.commands.Nightvision;
import net.bteuk.network.commands.navigation.Back;
import net.bteuk.network.core.Constants;
import net.bteuk.network.core.ServerType;
import net.bteuk.network.gui.navigation.ExploreGui;
import net.bteuk.network.gui.tutorials.TutorialsGui;
import net.bteuk.network.lobby.Lobby;
import net.bteuk.network.papercore.LocationAdapter;
import net.bteuk.network.papercore.PlayerAdapter;
import net.bteuk.network.sql.GlobalSQL;
import net.bteuk.network.survey.SurveyBook;
import net.bteuk.network.utils.LightsOut;
import net.bteuk.network.utils.NetworkUser;
import net.bteuk.network.utils.Roles;
import net.bteuk.network.utils.Utils;
import net.bteuk.network.utils.staff.Moderation;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

public class NavigatorGui extends NetworkGui {

    public NavigatorGui(GuiProvider provider, Player player) {
        super(provider, 9, Component.text("Navigator", NamedTextColor.AQUA, TextDecoration.BOLD));

        Constants constants = provider.constants();
        GlobalSQL globalSQL = provider.globalSQL();
        Nightvision nightvision = provider.nightvision();
        Lobby lobby = provider.lobby();
        Back back = provider.back();
        EventAPI eventAPI = provider.eventAPI();
        ServerAPI serverAPI = provider.serverAPI();
        Roles roleAPI = provider.roles();
        Moderation moderation = provider.moderation();

        // Spawn
        if (!constants.standalone()) {
            setItem(1, Utils.createItem(Material.PURPLE_BED, 1, Utils.title("Lobby"), Utils.line("Teleport to the lobby.")), (NetworkUser u) -> {
                u.player.closeInventory();

                // If server is Lobby, teleport to spawn.
                NetworkLocation location = LocationAdapter.adapt(u.player.getLocation());
                if (constants.serverType() == ServerType.LOBBY) {

                    provider.previousLocationTracker().setPreviousCoordinate(u.player.getUniqueId().toString(), location);
                    u.player.teleport(lobby.getSpawn());
                    u.player.sendMessage(ChatUtils.success("Teleported to spawn."));
                } else {

                    // Set teleport event to go to spawn.
                    u.player.closeInventory();
                    eventAPI.createTeleportEvent(true, u.player.getUniqueId().toString(), "teleport spawn", location);
                    serverAPI.switchServer(PlayerAdapter.adapt(u.player), globalSQL.getString("SELECT " + "name FROM server_data WHERE type='LOBBY';"));
                }
            });
        }

        //Build
        setItem(3, Utils.createItem(Material.DIAMOND_PICKAXE, 1, Utils.title("Build"), Utils.line("Click to open the build menu.")), (NetworkUser u) -> {
            // Switch to the build menu.
            u.mainGui = new BuildGui(provider, u);
            u.mainGui.open(u.player);
        });

        // Explore
        setItem(5, Utils.createItem(Material.SPRUCE_BOAT, 1, Utils.title("Explore"), Utils.line("Click to open the explore menu.")), (NetworkUser u) -> {

            // Click Action
            if (constants.warpsEnabled()) {
                u.mainGui = new ExploreGui(provider, u);
                u.mainGui.open(u.player);
            }
            else if (constants.warpsAlternativeEnabled()) {
                u.player.closeInventory();
                u.player.performCommand(constants.warpsAlternativeCommand());
            } else {
                u.player.closeInventory();
                u.player.sendMessage(ChatUtils.error("Warps are currently not enabled!"));
            }
        });

        // Settings
        setItem(7, Utils.createItem(Material.NETHER_STAR, 1, Utils.title("Settings"), Utils.line("Adjust player settings.")),
                (NetworkUser u) -> {
                    u.mainGui = new Settings(provider, u);
                    u.mainGui.open(u.player);
                });

        // Moderation
        if (moderation.isMuted(player.getUniqueId().toString())) {
            String endTime = moderation.getMuteEndTime(player.getUniqueId().toString());
            setItem(8, Utils.createItem(Material.REDSTONE_BLOCK, 1, Utils.title("You are muted"), Utils.line("Until "+endTime)));
        }

        // setItem(6, Utils.createItem(Material.KNOWLEDGE_BOOK, 1, Utils.title("Tutorials"), Utils.line("Click to open the tutorials menu.")), (NetworkUser u) -> {
        //     // Switch to the tutorials menu if it's online and enabled.
        //     // If the current server is already tutorials, don't open the gui.
        //     if (constants.serverType() == ServerType.TUTORIAL) {
        //         u.player.closeInventory();
        //         u.player.sendMessage(ChatUtils.error("You are already in the tutorials server, please use the" + " menu in slot 8."));
        //     } else if (constants.tutorials()) {
        //         if (constants.standalone() || globalSQL.hasRow("SELECT name FROM server_data WHERE " + "type='TUTORIAL' AND online=1;")) {
        //
        //             u.mainGui = new TutorialsGui(provider, u);
        //             u.mainGui.open(u.player);
        //         } else {
        //             u.player.closeInventory();
        //             u.player.sendMessage(ChatUtils.error("The tutorials server is offline!"));
        //         }
        //     } else {
        //         u.player.closeInventory();
        //         u.player.sendMessage(ChatUtils.error("Tutorials are currently not enabled!"));
        //     }
        // });

        // // Survey
        // if (constants.UKSurvey())
        //     setItem(18, Utils.createItem(Material.PAPER, 1, Utils.title("UK Survey"), Utils.line("Assist us with our PR strategy.")), (NetworkUser u) -> {
        //         SurveyBook.openSurvey(u, globalSQL);
        //     });

        // setItem(19, Utils.createItem(Material.REDSTONE_LAMP, 1, Utils.title("Lights Out"), Utils.line("Play a game of Lights Out.")), (NetworkUser u) -> {
        //     if (u.lightsOut == null) {
        //
        //         u.lightsOut = new LightsOut(provider, u);
        //         u.lightsOut.open(u.player);
        //     } else {
        //
        //         u.lightsOut.open(u.player);
        //     }
        // });

        // // Set rules.
        // setItem(21, Utils.createItem(Material.ENCHANTED_BOOK, 1, Utils.title("Rules"), Utils.line("Click to view the rules.")), (NetworkUser u) -> {
        //     u.player.closeInventory();
        //     u.player.openBook(lobby.getRules());
        // });

    }
}
