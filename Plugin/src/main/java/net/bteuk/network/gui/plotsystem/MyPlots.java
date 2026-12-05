package net.bteuk.network.gui.plotsystem;

import net.bteuk.network.gui.BuildGui;
import net.bteuk.network.gui.GuiProvider;
import net.bteuk.network.gui.NetworkRefreshableGui;
import net.bteuk.network.sql.PlotSQL;
import net.bteuk.network.utils.NetworkUser;
import net.bteuk.network.utils.PlotUtils;
import net.bteuk.network.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.btuk.minecraft.gui.Gui;
import org.bukkit.Material;

import java.util.ArrayList;

public class MyPlots extends NetworkRefreshableGui {

    private final NetworkUser user;
    private final PlotSQL plotSQL;
    private final Gui parentGui;

    public MyPlots(GuiProvider provider, NetworkUser user) {

        super(provider, 45, Component.text("My Plots", NamedTextColor.AQUA, TextDecoration.BOLD));

        this.user = user;
        this.plotSQL = provider.plotSQL();
        this.parentGui = null;
    }

    // Used when opening the "My Plots" menu from the build menu directly, where the plots fill the bottom row
    public MyPlots(GuiProvider provider, NetworkUser user, Gui parentGui) {

        super(provider, 45, Component.text("My Plots", NamedTextColor.AQUA, TextDecoration.BOLD));

        this.user = user;
        this.plotSQL = provider.plotSQL();
        this.parentGui = parentGui;
    }

    protected void createGui() {

        ArrayList<Integer> plots =
                plotSQL.getIntList("SELECT id FROM plot_members WHERE uuid='" + user.player.getUniqueId() + "' ORDER " +
                        "BY last_enter DESC;");

        // Slot count.
        int slot = 10;

        // Make a button for each plot.
        for (int i = 0; i < plots.size(); i++) {

            int finalI = i;

            // Change the colour of the material for plot owners/members.
            // Lime for owners, yellow for members.
            int difficulty = plotSQL.getInt("SELECT difficulty FROM plot_data WHERE id=" + plots.get(i) + ";");
            boolean isOwner = plotSQL.hasRow("SELECT uuid FROM plot_members WHERE uuid='" + user.player.getUniqueId() + "' AND id=" + plots.get(i) + " AND is_owner=1;");
            setItem(slot, Utils.createItem(PlotUtils.getPlotIcon(difficulty, isOwner), 1, Utils.title("Plot " + plots.get(i)), Utils.line("Click to open the menu of this plot.")),
                    (NetworkUser u) -> {
                        // Delete this gui.
                        this.delete();
                        u.mainGui = null;

                        // Switch to plot info.
                        u.mainGui = new PlotInfo(provider, u, plots.get(finalI), this);
                        u.mainGui.open(u.player);
                    });

            // Increase slot accordingly.
            if (slot % 9 == 7) {
                // Increase row, basically add 3.
                slot += 3;
            } else {
                // Increase value by 1.
                slot++;
            }
        }

        // Verified review menu.
        if (plotSQL.hasRow("SELECT 1 FROM plot_verification WHERE review_id IN (SELECT review_id FROM plot_review " +
                "WHERE reviewer='" + user.getUuid() + "');")) {
            setItem(4, Utils.createItem(Material.LECTERN, 1,
                            Utils.title("Verified Reviews"),
                            Utils.line("Click to view all verifications"),
                            Utils.line("on plots that you have reviewed.")),
                    (NetworkUser u) -> {
                        // Delete this gui.
                        this.delete();
                        u.mainGui = null;

                        u.mainGui = new VerificationMenu(provider, u);
                        u.mainGui.open(u.player);
                    });
        }

        // Accepted plots menu.
        setItem(40, Utils.createItem(Material.CLOCK, 1,
                        Utils.title("Accepted Plots"),
                        Utils.line("Click to view your accepted plots.")),
                (NetworkUser u) -> {
                    // Delete this gui.
                    this.delete();
                    u.mainGui = null;

                    // Switch to plot info.
                    u.mainGui = new AcceptedPlotMenu(provider, u);
                    u.mainGui.open(u.player);
                });

        // Return Info
        Component returnInfo = switch (parentGui) {
            case null -> Utils.line("Open the plots menu.");
            case BuildGui _ -> Utils.line("Open the building menu.");
            case PlotsystemMenu _ -> Utils.line("Open the plots menu.");
            default -> Utils.line("Return to the last menu.");
        };

        setItem(44, Utils.createItem(Material.SPRUCE_DOOR, 1, Utils.title("Return"), returnInfo), (NetworkUser u) -> {

            // Switch back to the build menu or plots menu.
            if (parentGui != null) {
                this.deleteThis();
                u.mainGui = parentGui;
                parentGui.open(u.player);
            } else {
                this.delete();
                u.mainGui = new PlotsystemMenu(provider, u);
                u.mainGui.open(u.player);
            }
        });
    }

    @Override
    public void delete() {
        if (parentGui != null) {
            parentGui.delete();
        }
        deleteThis();
    }

    // Deletes this menu only, not any parent menus. Used when using the back button only.
    // All other closing of the menu should delete the parent menu to, through delete().
    public void deleteThis() {
        super.delete();
    }
}
