package net.bteuk.network.gui.plotsystem;

import net.bteuk.network.api.EventAPI;
import net.bteuk.network.api.ServerAPI;
import net.bteuk.network.api.entity.NetworkLocation;
import net.bteuk.network.core.Constants;
import net.bteuk.network.gui.BuildGui;
import net.bteuk.network.gui.GuiProvider;
import net.bteuk.network.gui.NetworkRefreshableGui;
import net.bteuk.network.papercore.LocationAdapter;
import net.bteuk.network.papercore.PlayerAdapter;
import net.bteuk.network.sql.PlotSQL;
import net.bteuk.network.utils.NetworkUser;
import net.bteuk.network.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.Material;

public class PlotsystemMenu extends NetworkRefreshableGui {

    private final NetworkUser user;
    private final PlotSQL plotSQL;
    private final Constants constants;
    private final EventAPI eventAPI;
    private final ServerAPI serverAPI;

    public PlotsystemMenu(GuiProvider provider, NetworkUser user) {
        super(provider, 27, Component.text("Plots Menu", NamedTextColor.AQUA, TextDecoration.BOLD));

        this.user = user;
        this.plotSQL = provider.plotSQL();
        this.constants = provider.constants();
        this.eventAPI = provider.eventAPI();
        this.serverAPI = provider.serverAPI();
    }

    protected void createGui() {
        // Return.
        setItem(26, Utils.createItem(Material.SPRUCE_DOOR, 1, Utils.title("Return"), Utils.line("Open the building menu.")), (NetworkUser u) -> {

            // Delete this gui.
            this.delete();
            u.mainGui = null;

            // Switch to the navigation menu.
            u.mainGui = new BuildGui(provider, user);
            u.mainGui.open(u.player);
        });

        // My Zones.
        if (user.player.hasPermission("uknet.zones.join"))
            addMyZonesOption(4);

        // My Plots.
        addMyPlotsOption(10);

        // Choose new plot from location and difficulty.
        addFindNewPlotOption(12);

        // Teleport to random unclaimed plot.
        addRandomPlotOption(14);

        // Menu to explore plotsystem locations.
        addTravelToPSLocationOption(16);
    }

    private void addMyPlotsOption(int slot) {
        setItem(slot, Utils.createItem(Material.LIME_SHULKER_BOX, 1, Utils.title("My Plots"), Utils.line("View your active plots."), Utils.line("View your completed plots.")),
                (NetworkUser u) -> {
                    // Switch to the plot menu.
                    u.mainGui = new MyPlots(provider, u, this);
                    u.mainGui.open(u.player);
                });
    }

    private void addMyZonesOption(int slot) {
        setItem(slot, Utils.createItem(Material.BARREL, 1, Utils.title("My Zones"), Utils.line("View all zones you can build in.")), (NetworkUser u) -> {
            // // Must have zone joining perms to open this menu.
            // if (u.player.hasPermission("uknet.zones.join")) {

            // Delete this gui.
            this.delete();

            // Switch to the zone menu.
            u.mainGui = new ZoneMenu(provider, u);
            u.mainGui.open(u.player);
            // } else {
            //
            //     u.player.sendMessage(ChatUtils.error("You must be at least " + constants.minrankZoneJoin() + " to join zones."));
            // }
        });
    }

    private void addFindNewPlotOption(int slot) {
        setItem(slot, Utils.createItem(Material.DIAMOND_PICKAXE, 1, Utils.title("Find New Plot"), Utils.line("Click to select a location and difficulty.")),
                (NetworkUser u) -> {
                    // Delete this gui.
                    this.delete();

                    // Switch to the plot location gui.
                    u.mainGui = new FindNewPlot(provider, u);
                    u.mainGui.open(u.player);
                });
    }

    private void addRandomPlotOption(int slot) {
        setItem(slot, Utils.createItem(Material.ENDER_EYE, 1, Utils.title("Random Plot"), Utils.line("Click teleport to a random claimable plot."),
                        Utils.line("Available plots of each difficulty:"), Utils.line("Easy: ")
                                .append(Component.text(plotSQL.getInt("SELECT count(id) " + "FROM plot_data WHERE status='unclaimed' AND difficulty=1;"), NamedTextColor.GRAY)),
                        Utils.line("Normal: ")
                                .append(Component.text(plotSQL.getInt("SELECT count(id) " + "FROM plot_data WHERE status='unclaimed' AND difficulty=2;"), NamedTextColor.GRAY)),
                        Utils.line("Hard: ")
                                .append(Component.text(plotSQL.getInt("SELECT count(id) " + "FROM plot_data WHERE status='unclaimed' AND difficulty=3;"),
                                        NamedTextColor.GRAY))),
                (NetworkUser u) -> {

                    int id;

                    if (u.player.hasPermission("uknet.plots.suggested.all")) {

                        // Select a random plot of any difficulty.
                        id = plotSQL.getInt("SELECT id FROM plot_data WHERE " + "status='unclaimed' ORDER BY RAND() LIMIT 1;");
                    } else if (u.player.hasPermission("uknet.plots.suggested.hard")) {

                        // Select a random plot of the hard difficulty.
                        // Since this is the next plot difficulty to get Builder.
                        id = plotSQL.getInt("SELECT id FROM plot_data WHERE " + "status='unclaimed' AND difficulty=3 ORDER BY RAND() LIMIT 1;");
                    } else if (u.player.hasPermission("uknet.plots.suggested.normal")) {

                        // Select a random plot of the normal difficulty.
                        // Since this is the next plot difficulty to get Jr.Builder.
                        id = plotSQL.getInt("SELECT id FROM plot_data WHERE " + "status='unclaimed' AND difficulty=2 ORDER BY RAND() LIMIT 1;");
                    } else if (u.player.hasPermission("uknet.plots.suggested.easy")) {

                        // Select a random plot of the easy difficulty.
                        // Since this is the next plot difficulty to get Apprentice.
                        id = plotSQL.getInt("SELECT id FROM plot_data WHERE " + "status='unclaimed' AND difficulty=1 ORDER BY RAND() LIMIT 1;");
                    } else {

                        // Select a random plot of any difficulty.
                        id = plotSQL.getInt("SELECT id FROM plot_data WHERE " + "status='unclaimed' ORDER BY RAND() LIMIT 1;");
                    }

                    if (id == 0) {

                        u.player.sendMessage(ChatUtils.error("There are no plots available, please wait for new plots" + " to be added."));
                        u.player.closeInventory();
                    } else {

                        // Get the server of the plot.
                        String server = plotSQL.getString(
                                "SELECT server FROM " + "location_data WHERE name='" + plotSQL.getString("SELECT location FROM plot_data WHERE " + "id=" + id + ";") + "';");

                        // If the plot is on the current server teleport them directly.
                        // Else teleport them to the correct server and them teleport them to the plot.
                        NetworkLocation location = LocationAdapter.adapt(u.player.getLocation());
                        if (server.equals(constants.serverName())) {

                            u.player.closeInventory();

                            // Set current location for /back
                            provider.previousLocationTracker().setPreviousCoordinate(u.player.getUniqueId().toString(), location);

                            eventAPI.createTeleportEvent(false, u.player.getUniqueId().toString(), "plotsystemteleport plot " + id, location);
                        } else {
                            u.player.closeInventory();

                            // Set the server join event.
                            eventAPI.createTeleportEvent(true, u.player.getUniqueId().toString(), "plotsystemteleport plot " + id, location);

                            // Teleport them to another server.
                            serverAPI.switchServer(PlayerAdapter.adapt(u.player), server);
                        }
                    }
                });
    }

    private void addTravelToPSLocationOption(int slot) {
        setItem(slot, Utils.createItem(Material.PALE_OAK_BOAT, 1, Utils.title("Explore Locations"), Utils.line("Of the Plotsystem.")),
                (NetworkUser u) -> {

                    this.delete();

                    u.mainGui = new PlotsystemLocations(provider);
                    u.mainGui.open(u.player);
                });
    }
}
