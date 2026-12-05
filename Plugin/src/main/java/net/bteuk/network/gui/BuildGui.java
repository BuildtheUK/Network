package net.bteuk.network.gui;

import lombok.extern.java.Log;
import net.bteuk.network.api.EventAPI;
import net.bteuk.network.api.entity.Role;
import net.bteuk.network.commands.navigation.Back;
import net.bteuk.network.core.Constants;
import net.bteuk.network.core.ServerType;
import net.bteuk.network.gui.plotsystem.PlotInfo;
import net.bteuk.network.gui.plotsystem.MyPlots;
import net.bteuk.network.gui.plotsystem.PlotsystemMenu;
import net.bteuk.network.gui.regions.RegionInfo;
import net.bteuk.network.gui.regions.MyRegions;
import net.bteuk.network.gui.tutorials.TutorialsGui;
import net.bteuk.network.papercore.PlayerAdapter;
import net.bteuk.network.regions.Region;
import net.bteuk.network.regions.RegionManager;
import net.bteuk.network.regions.RegionStatus;
import net.bteuk.network.regions.RegionUser;
import net.bteuk.network.sql.GlobalSQL;
import net.bteuk.network.sql.PlotSQL;
import net.bteuk.network.utils.NetworkUser;
import net.bteuk.network.utils.PlotUtils;
import net.bteuk.network.utils.Roles;
import net.bteuk.network.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.btuk.network.lib.utils.ChatUtils;
import org.bukkit.Material;
import teachingtutorials.guis.Event;
import teachingtutorials.guis.EventType;
import teachingtutorials.tutorialobjects.LessonObject;
import teachingtutorials.tutorialobjects.Tutorial;
import teachingtutorials.utils.User;

import java.util.ArrayList;
import java.util.Optional;

@Log
public class BuildGui extends NetworkRefreshableGui {

    private final NetworkUser user;
    private final PlotSQL plotSQL;
    private final Constants constants;
    private final Back back;
    private final EventAPI eventAPI;
    private final RegionManager regionManager;
    private final Roles roleAPI;
    private final GlobalSQL globalSQL;

    public BuildGui(GuiProvider provider, NetworkUser user) {
        super(provider, 27, Component.text("Building Menu", NamedTextColor.AQUA, TextDecoration.BOLD));
        this.user = user;
        this.plotSQL = provider.plotSQL();
        this.constants = provider.constants();
        this.back = provider.back();
        this.eventAPI = provider.eventAPI();
        this.regionManager = provider.regionManager();
        this.roleAPI = provider.roles();
        this.globalSQL = provider.globalSQL();
    }

    protected void createGui() {

        // Return
        setItem(26, Utils.createItem(Material.SPRUCE_DOOR, 1, Utils.title("Return"), Utils.line("Open the navigator main menu.")), (NetworkUser u) -> {

            // Delete this gui.
            this.delete();
            u.mainGui = null;

            // Switch to the navigation menu.
            NavigatorGui navMenu = new NavigatorGui(provider, u.player);
            navMenu.open(u.player);
        });

        // Handles tutorial options - Shows only tutorial menu for newbies, else adds the tutorial option to the build menu if enabled.
        if (constants.tutorials()) {
            // Gets the information about the Tutorials User
            User tutorialsUser = new User(this.user.player);
            tutorialsUser.fetchDetailsByUUID(provider.tutorialsDBConnection(), log);

            // Get compulsory tutorial
            Tutorial[] compulsoryTutorials = Tutorial.fetchAll(true, true, null, provider.tutorialsDBConnection(), log);
            Tutorial compulsoryTutorial = (compulsoryTutorials.length == 0) ? null : compulsoryTutorials[0];

            // Stage 1 - No Tutorial Done - Applicable if tutorials and compulsory tutorial is enabled only
            if (constants.compulsoryTutorial() && compulsoryTutorial != null && !tutorialsUser.bHasCompletedCompulsory &&
                    !user.player.hasPermission("uknet.tutorial.completed")) {
                createGuestBuildGui(compulsoryTutorial);
                return;
            } else {
                // Add tutorials menu option
                addTutorialsOption(2);
            }
        }

        // Add plots option
        if (constants.plotSystemEnabled())
            addPlotsOption(6);

        // Add building utils
        addBuildingUtilsOption(8);

        // My regions option
        boolean regionsJoinable = constants.regionsEnabled() && user.player.hasPermission("uknet.regions.join");
        if (regionsJoinable)
            addMyRegionsOption(4);

            // Trainee room option
        else {
            boolean trEnabled = constants.traineeRoomEnabled();
            boolean trHidden = user.player.hasPermission("uknet.traineeroom.hide");
            // Hide the trainee room option if regions are enabled and the player has perms to build in them.
            // Or if they have the specific permission node for hiding the trainee room
            if (trEnabled && !trHidden)
                addTraineeRoomOption(4);
        }

        // Server specific middle button: (Either claim plot or join region)
        if (constants.plotSystemEnabled() && constants.serverType() == ServerType.PLOT)
            addClaimCurrentPlotOption(13);
        else if (constants.regionsEnabled())
            addJoinCurrentRegionOption(13);

        // Plots list - shown if plots is enabled but regions aren't joinable
        if (constants.plotSystemEnabled() && !regionsJoinable) {

            ArrayList<Integer> plots =
                    plotSQL.getIntList("SELECT id FROM plot_members WHERE uuid='" + user.player.getUniqueId() + "' ORDER " +
                            "BY last_enter DESC;");

            int iSlotUpTo = Math.min(plots.size(), 7); // Display either all plots or 7 of them
            if (plots.size() > 7) {
                // If there are more than 7 plots, set the penultimate slot to a link to the full list. (final slot is return)
                addMyPlotsOption(25);
            }

            // Make a button for each plot.
            for (int i = 0; i < iSlotUpTo; i++) {

                int finalI = i;

                // Change the colour of the material for plot owners/members.
                // Lime for owners, yellow for members.
                int difficulty = plotSQL.getInt("SELECT difficulty FROM plot_data WHERE id=" + plots.get(i) + ";");
                boolean isOwner = plotSQL.hasRow("SELECT uuid FROM plot_members WHERE uuid='" + user.player.getUniqueId() + "' AND id=" + plots.get(i) + " AND is_owner=1;");
                setItem(i + 18,
                        Utils.createItem(PlotUtils.getPlotIcon(difficulty, isOwner), 1, Utils.title("Plot " + plots.get(i)), Utils.line("Click to open the menu of this plot.")),
                        (NetworkUser u) -> {
                            // Delete this gui.
                            this.delete();
                            u.mainGui = null;

                            // Switch to plot info.
                            u.mainGui = new PlotInfo(provider, u, plots.get(finalI), this);
                            u.mainGui.open(u.player);
                        });
            }
        }
    }

    private void createGuestBuildGui(Tutorial compulsoryTutorial) {

        Role applicant = roleAPI.getRoleById("applicant");

        // Get the current unfinished lessons of the player
        LessonObject[] currentLessons = LessonObject.getUnfinishedLessonsOfPlayer(user.player.getUniqueId(), provider.tutorialsDBConnection(), log);

        LessonObject compulsoryLesson = null;
        for (LessonObject lesson : currentLessons) {
            if (lesson.getTutorialID() == compulsoryTutorial.getTutorialID()) {
                compulsoryLesson = lesson;
                break;
            }
        }

        if (compulsoryLesson == null) {
            // Compulsory not started
            setItem(13, Utils.createItem(Material.KNOWLEDGE_BOOK, 1, Utils.title("Begin the Starter Tutorial"),
                            Utils.line("Gain the ").append(applicant == null ? Utils.line("Applicant") : applicant.getColouredRoleName()).append(Utils.line(" rank!"))),
                    (NetworkUser u) -> {
                        // Switch to the tutorial.
                        if (Event.addEvent(EventType.START_TUTORIAL, user.player.getUniqueId(), compulsoryTutorial.getTutorialID(), provider.tutorialsDBConnection(), log)) {
                            switchServer(user);
                        } else {
                            user.sendMessage(Utils.error("A problem occurred, please let staff know"));
                        }
                    });
        } else {
            final LessonObject compulsoryLessonF = compulsoryLesson;

            // Restart compulsory
            super.setItem(11, Utils.createItem(Material.BOOK, 1, Utils.title("Restart the Starter Tutorial"),
                            Utils.line("Gain the ").append(applicant == null ? Utils.line("Applicant") : applicant.getColouredRoleName()).append(Utils.line(" rank!"))),
                    (NetworkUser u) -> {
                        // Switch to the tutorial.
                        if (Event.addEvent(EventType.RESTART_LESSON, user.player.getUniqueId(), compulsoryLessonF.getLessonID(), provider.tutorialsDBConnection(), log))
                            switchServer(user);
                        else
                            user.sendMessage(Utils.error("A problem occurred, please let staff know"));
                    });

            // Resume compulsory
            super.setItem(15, Utils.createItem(Material.WRITABLE_BOOK, 1, Utils.title("Resume the Starter Tutorial"),
                            Utils.line("Gain the ").append(applicant == null ? Utils.line("Applicant") : applicant.getColouredRoleName()).append(Utils.line(" rank!"))),
                    (NetworkUser u) -> {
                        // Switch to the tutorial.
                        if (Event.addEvent(EventType.CONTINUE_LESSON, user.player.getUniqueId(), compulsoryLessonF.getLessonID(), provider.tutorialsDBConnection(), log))
                            switchServer(user);
                        else
                            user.sendMessage(Utils.error("A problem occurred, please let staff know"));
                    });
        }
    }

    private void addTutorialsOption(int slot) {
        setItem(slot, Utils.createItem(Material.KNOWLEDGE_BOOK, 1, Utils.title("Tutorials"), Utils.line("Click to open the tutorials menu.")), (NetworkUser u) -> {
            // Switch to the tutorials menu if it's online and enabled.
            // If the current server is already tutorials, run /tutorials to open the menu.
            if (constants.serverType() == ServerType.TUTORIAL) {
                u.player.closeInventory();
                u.player.performCommand("tutorials");
            } else if (constants.standalone() || globalSQL.hasRow("SELECT name FROM server_data WHERE " + "type='TUTORIAL' AND online=1;")) {
                u.mainGui = new TutorialsGui(provider, u);
                u.mainGui.open(u.player);
            } else {
                u.player.closeInventory();
                u.player.sendMessage(ChatUtils.error("The tutorials server is offline! Please tell staff for brownie points!"));
            }
        });
    }

    private void addPlotsOption(int slot) {
        setItem(slot, Utils.createItem(Material.ACACIA_FENCE, 1, Utils.title("Plots"), Utils.line("Open the plots menu.")), (NetworkUser u) -> {
            this.delete();
            u.mainGui = new PlotsystemMenu(provider, u);
            u.mainGui.open(u.player);
        });
    }

    private void addTraineeRoomOption(int slot) {
        setItem(slot, Utils.createItem(Material.COPPER_DOOR, 1, Utils.title("Trainee Room"), Utils.line("Teleport to the Trainee Room.")), (NetworkUser u) -> {
        });
    }

    private void addBuildingUtilsOption(int slot) {
        // Building utils menu.
        setItem(slot, Utils.createItem(Material.NETHERITE_AXE, 1, Utils.title("Building Utils"), Utils.line("Open the building utils menu.")), (NetworkUser u) -> {
            this.delete();
            u.mainGui = new UtilsGui(provider);
            u.mainGui.open(u.player);
        });
    }

    private void addMyRegionsOption(int slot) {
        // Region menu.
        setItem(slot, Utils.createItem(Material.ORANGE_SHULKER_BOX, 1, Utils.title("My Regions"), Utils.line("View all regions you can build in.")), (NetworkUser u) -> {
            this.delete();

            // Switch to the region menu.
            u.mainGui = new MyRegions(provider, u);
            u.mainGui.open(u.player);
        });

    }

    private void addClaimCurrentPlotOption(int slot) {
        setItem(slot, Utils.createItem(Material.EMERALD, 1, Utils.title("Claim Plot"), Utils.line("Click to claim the plot you are currently standing in.")), (NetworkUser u) -> {

            // Set the claim event.
            u.player.closeInventory();
            eventAPI.createEvent(u.player.getUniqueId().toString(), constants.serverName(), "claim plot");
        });
    }

    private void addJoinCurrentRegionOption(int slot) {

            /*
            Region Join Button

            Claimable:
            -   No active owner
                - uknet.regions.staff_request.always: Always requires request
                - uknet.regions.staff_request.bypass: Join region without request.
                - Check radius if any nearby region is claimed.
            -   Has active owner
                - Default (Owner request)
                - Public (No request needed)

            */

        // Join region (Users with uknet.regions.join only)
        // If region is claimable.
        // Check if the player is in a region.
        Optional<RegionUser> optionalRegionUser = regionManager.getUserByPlayer(user.player);
        if (optionalRegionUser.isPresent() && optionalRegionUser.get().hasTrackedRegion()) {
            Region region = optionalRegionUser.get().getTrackedRegion();

            // Check if you're an owner or member of this region.
            // If true then open the region info menu instead.
            // If you're already waiting for you request to be reviewed then show that.
            if (regionManager.isOwner(region, user.player.getUniqueId().toString())) {

                setItem(slot, Utils.createItem(Material.LIME_GLAZED_TERRACOTTA, 1, Utils.title("Region " + regionManager.getTag(region, user.player.getUniqueId().toString())),
                        Utils.line("You are the owner of this region."), Utils.line("Click to open the menu of this region.")), (NetworkUser u) -> {

                    // Switch to region info.
                    u.mainGui = new RegionInfo(provider, region, u.player.getUniqueId().toString(), this);
                    u.mainGui.open(u.player);
                });
            } else if (regionManager.isMember(region, user.player.getUniqueId().toString())) {

                setItem(slot, Utils.createItem(Material.YELLOW_GLAZED_TERRACOTTA, 1, Utils.title("Region " + regionManager.getTag(region, user.player.getUniqueId().toString())),
                        Utils.line("You are a member of this region."), Utils.line("Click to open the menu of this plot.")), (NetworkUser u) -> {

                    // Switch to region info.
                    u.mainGui = new RegionInfo(provider, region, u.player.getUniqueId().toString(), this);
                    u.mainGui.open(u.player);
                });
            } else if (regionManager.hasRequest(region, user.getUuid())) {

                setItem(slot, Utils.createItem(Material.ORANGE_GLAZED_TERRACOTTA, 1, Utils.title("Region " + regionManager.getTag(region, user.player.getUniqueId().toString())),
                                Utils.line("You have requested to join this region."), Utils.line("The request is still pending."), Utils.line("Click to cancel the request.")),
                        (NetworkUser u) -> {

                            // Close the gui.
                            u.player.closeInventory();

                            // Cancel the request.
                            regionManager.cancelRequest(region, u.player);
                        });
            } else if (user.player.hasPermission("uknet.regions.join")) {

                // Check if the region is claimable.
                if (regionManager.isClaimable(region)) {

                    boolean hasOwner = regionManager.hasActiveOwner(region);
                    String owner = (hasOwner) ? regionManager.ownerName(region) : "noone";
                    boolean alwaysStaffApproval = user.player.hasPermission("uknet.regions.staff_request.always");

                    // If the region has an owner.
                    if (hasOwner) {

                        if (alwaysStaffApproval)
                            setItem(slot, Utils.createItem(Material.DARK_OAK_DOOR, 1, Utils.title("Join Region"), Utils.line("Click to join the region you are standing in."),
                                    Utils.line("The region is owned by ").append(Component.text(owner, NamedTextColor.GRAY)),
                                    Utils.line("They must accept the request for you to join."),
                                    Utils.line("You must also receive staff approval to join this region.")), (NetworkUser u) -> {
                                regionManager.requestRegion(region, u.player, RegionManager.RequestType.BOTH);
                                u.player.closeInventory();
                            });

                            // Check if the region is public.
                        else if (regionManager.status(region) == RegionStatus.PUBLIC)
                            setItem(slot, Utils.createItem(Material.DARK_OAK_DOOR, 1, Utils.title("Join Region"), Utils.line("Click to join the region you are standing in."),
                                    Utils.line("The region is owned by ").append(Component.text(owner, NamedTextColor.GRAY)),
                                    Utils.line("The region is public, so they don't need to accept your request.")), (NetworkUser u) -> {
                                regionManager.joinRegion(region, u.player);
                                u.player.closeInventory();
                            });

                        else
                            // Join requires owner to approve request.
                            setItem(slot, Utils.createItem(Material.DARK_OAK_DOOR, 1, Utils.title("Join Region"),
                                    Utils.line("Click to request to join the region you are standing in."),
                                    Utils.line("The region is owned by ").append(Component.text(owner, NamedTextColor.GRAY)),
                                    Utils.line("They must accept the request for you to join.")), (NetworkUser u) -> {

                                regionManager.requestRegion(region, u.player, RegionManager.RequestType.OWNER);
                                u.player.closeInventory();
                            });
                    } else { // No Owner

                        boolean staffApproval = alwaysStaffApproval;
                        // If not automatic staff approval, and the player does not have the bypass permission
                        // Check if the region was previously claimed or staff request is always required
                        // Check if any nearby regions are claimed by someone else.
                        // If true then the region needs to be checked by a staff member.
                        if (!staffApproval && !user.player.hasPermission("uknet.regions.staff_request.bypass")) {

                            staffApproval = constants.regionStaffRequestAlways() || regionManager.wasClaimed(region);

                            // If still not requiring staff approval, check the neighbour regions
                            if (!staffApproval) {

                                // Get region coords.
                                int x = Integer.parseInt(region.regionName().split(",")[0]);
                                int z = Integer.parseInt(region.regionName().split(",")[1]);

                                // Get the radius.
                                int radius = constants.regionStaffRequestRadius();

                                // For zero radius, skip.
                                if (radius != 0) {

                                    // Subtract the config radius value.
                                    x -= radius;
                                    z -= radius;

                                    // Iterate through all regions in the radius.
                                    for (int i = x; (i <= x + radius * 2) && !staffApproval; i++) {
                                        for (int j = z; (j <= z + radius * 2) && !staffApproval; j++) {

                                            String regionName = i + "," + j;

                                            // If the region exists, check if it has an owner that is
                                            // not the player.
                                            if (regionManager.exists(regionName)) {
                                                Region regionInRadius = regionManager.getRegion(regionName);
                                                if (regionManager.hasOwner(regionInRadius)) {
                                                    if (!regionManager.getOwner(regionInRadius).equals(user.player.getUniqueId().toString())) {
                                                        // Staff approval is required.
                                                        staffApproval = true;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (staffApproval)

                            // Join region.
                            setItem(slot, Utils.createItem(Material.DARK_OAK_DOOR, 1, Utils.title("Join Region"), Utils.line("Click to join the region you are standing in."),
                                    Utils.line("The region currently has no active owner."), Utils.line("Joining the region will make you the region owner."),
                                    Utils.line("You will require staff approval to join this region.")), (NetworkUser u) -> {
                                regionManager.requestRegion(region, u.player, RegionManager.RequestType.STAFF);
                                u.player.closeInventory();
                            });
                        else

                            setItem(slot, Utils.createItem(Material.DARK_OAK_DOOR, 1, Utils.title("Join Region"), Utils.line("Click to join the region you are standing in."),
                                            Utils.line("The region currently has no active owner."), Utils.line("Joining the region will make you the region owner.")),
                                    (NetworkUser u) -> {
                                        regionManager.joinRegion(region, u.player);
                                        u.player.closeInventory();
                                    });
                    }
                } else {

                    // If the region is open.
                    if (regionManager.status(region) == RegionStatus.OPEN) {
                        setItem(slot, Utils.createItem(Material.SPYGLASS, 1, Utils.title("Open Region"), Utils.line("This region is open to all Jr.Builder+."),
                                Utils.line("They can build here without claiming.")));
                    } else {

                        // This region is not claimable.
                        setItem(slot, Utils.createItem(Material.IRON_DOOR, 1, Utils.title("Locked Region"), Utils.line("This region can not be claimed."),
                                Utils.line("It is either locked or used in the plot system.")));
                    }
                }
            } else {

                // Can't claim since you don't have regions.join.
                setItem(slot, Utils.createItem(Material.STRUCTURE_VOID, 1, Utils.title("Unable to Join Region"), Utils.line("To be able to join a region you"),
                        Utils.line("must gain at least " + constants.minrankRegionClaim() + " or above."),
                        Utils.line("For more information type ").append(Component.text("/help building", NamedTextColor.GRAY))));
            }
        } else {
            // Show that the user is not in a region.
            setItem(slot, Utils.createItem(Material.STRUCTURE_VOID, 1, Utils.title("No Region"), Utils.line("You are currently not standing in a valid region."),
                    Utils.line("This is likely due to being in a lobby.")));
        }
    }

    private void addMyPlotsOption(int slot) {
        // Plot menu.
        setItem(slot, Utils.createItem(Material.CHEST, 1, Utils.title("All Plots"), Utils.line("View all your active plots.")), (NetworkUser u) -> {
            // Switch to the plot menu.
            u.mainGui = new MyPlots(provider, u, this);
            u.mainGui.open(u.player);
        });
    }

    void switchServer(NetworkUser user) {
        provider.serverAPI().switchServer(PlayerAdapter.adapt(user.player), provider.globalSQL().getString("SELECT name FROM server_data WHERE type='TUTORIAL';"));
        user.player.closeInventory();
    }
}
