package net.bteuk.network.utils;

import lombok.extern.java.Log;
import net.bteuk.network.api.entity.NetworkLocation;
import net.bteuk.network.core.Constants;
import net.bteuk.network.core.ServerType;
import org.apache.logging.log4j.util.Strings;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Log
public class NetworkConfig {
    private final NetworkConfigManager configManager;

    private Constants constants;

    public NetworkConfig(NetworkConfigManager configManager) {
        this.configManager = configManager;
    }

    public void reloadConfig() {
        log.info("Loading constants from config file...");

        // Get config file
        FileConfiguration config = configManager.getConfig();

        // Set the server name from config.
        String serverName = config.getString("server_name");

        // Set the server type from config.
        ServerType serverType = ServerType.valueOf(config.getString("server_type"));

        // Basically indicates that this server is not running in a network.
        boolean standalone = config.getBoolean("standalone");

        boolean regionsEnabled = config.getBoolean("regions.enabled");

        // days * 24 hours * 60 minutes * 60 seconds * 1000 milliseconds
        long regionInactivity = config.getInt("regions.inactivity_days") * 24L * 60L * 60L * 1000L;

        boolean tpllEnabled = config.getBoolean("tpll.enabled");
        boolean tpllRequiredPermission = config.getBoolean("tpll.requires_permission");

        int maxY = config.getInt("tpll.max_y");
        int minY = config.getInt("tpll.min_y");

        boolean staffChat = config.getBoolean("staff.chat.enabled");

        boolean tips = config.getBoolean("chat.tips.enabled");

        boolean tutorials = config.getBoolean("tutorials.enabled");
        boolean compulsoryTutorial = config.getBoolean("tutorials.compulsory_tutorial");

        boolean llEnabled = config.getBoolean("ll_enabled");

        boolean progression = config.getBoolean("progression.enabled");
        boolean announceOverallLevelUps = config.getBoolean("progression.announce_level-ups.overall");
        boolean announceSeasonalLevelUps = config.getBoolean("progression.announce_level-ups.seasonal");

        boolean sidebarEnabled = config.getBoolean("sidebar.enabled");
        String sidebarTitle = config.getString("sidebar.title", Strings.EMPTY);

        List<?> sidebarTextConfig = config.getList("sidebar.text");
        List<String> sidebarText = new ArrayList<>();
        if (sidebarTextConfig != null && !sidebarTextConfig.isEmpty()) {
            sidebarTextConfig.forEach(listItem -> {
                if (listItem instanceof String listTextItem) {
                    sidebarText.add(listTextItem);
                }
            });
        }

        List<String> sidebarTextList = Collections.unmodifiableList(sidebarText);

        boolean motdEnabled = config.getBoolean("motd.enabled");
        String motdText = config.getString("motd.text", "");

        String earthDimension = config.getString("regions.earth_dimension", "overworld");

        String minrankGeneration = config.getString("minrank_generation", "Jr.Builder");
        String minrankRegionClaim = config.getString("minrank_regionclaim", "Jr.Builder");
        String minrankZoneJoin = config.getString("minrank_zonejoin", "Jr.Builder");

        boolean plotSystemEnabled = config.getBoolean("plot_system_enabled");

        boolean moderationEnabled = config.getBoolean("staff.moderation.enabled");

        boolean warpsEnabled = config.getBoolean("explore.warps_enabled");
        boolean alternativeWarpsEnabled = config.getBoolean("explore.alternative_command.enabled");
        String alternativeWarpsCommand = config.getString("explore.alternative_command.command");

        boolean traineeRoomEnabled = config.getBoolean("build.trainee_room_enabled");
        boolean alternativeBuildEnabled = config.getBoolean("build.alternative_command.enabled");
        String alternativeBuildCommand = config.getString("build.alternative_command.command");

        boolean homesEnabled = config.getBoolean("homes_enabled");

        boolean announcePromotions = config.getBoolean("chat.announce_promotions");

        boolean skullsEnabled = config.getBoolean("skulls_plugin_enabled");

        String chatSocketOutputIP = config.getString("chat.socket.output.IP");
        int chatSocketOutputPort = config.getInt("chat.socket.output.port");
        int chatSocketInputPort = config.getInt("chat.socket.input.port");

        int tipsFrequency = config.getInt("chat.tips.frequency");

        boolean regionStaffRequestAlways = config.getBoolean("regions.staff_request.always");
        int regionStaffRequestRadius = config.getInt("regions.staff_request.radius", 0);

        int navigationRadius = config.getInt("navigation_radius", 200);

        int afkTime = config.getInt("afk", 5);

        boolean mapEnabled = config.getBoolean("map.enabled");
        String mapServer = config.getString("map.server");
        NetworkLocation mapLocation = new NetworkLocation(config.getString("map.location.world"), config.getDouble("map.location.x", 0), config.getDouble("map.location.y", 0),
                config.getDouble("map.location.z", 0), (float) config.getDouble("map.location.yaw", 0),
                (float) config.getDouble("map.location.pitch", 0));

        NetworkLocation spawnLocation = new NetworkLocation(config.getString("spawn.world"), config.getDouble("spawn.x"), config.getDouble("spawn.y"),
                config.getDouble("spawn.z"), (float) config.getDouble("spawn.yaw"), (float) config.getDouble("spawn.pitch"));

        boolean UKSurvey = config.getBoolean("UKSurvey_enabled");

        String discordLink = config.getString("links.discord", null);
        String websiteLink = config.getString("links.website", null);
        String progressMapLink = config.getString("links.progress_map", null);

        log.info("Loaded constants from config.");

        constants = new Constants(serverName, serverType, standalone, regionsEnabled, regionInactivity, tpllEnabled, tpllRequiredPermission, maxY, minY, staffChat, tips,
                tutorials, llEnabled, progression, announceOverallLevelUps, announceSeasonalLevelUps, sidebarEnabled, sidebarTitle, sidebarTextList, motdEnabled,
                motdText, minrankGeneration, minrankRegionClaim, minrankZoneJoin, plotSystemEnabled, moderationEnabled, warpsEnabled, alternativeWarpsEnabled,
                alternativeWarpsCommand,
                traineeRoomEnabled, alternativeBuildEnabled, alternativeBuildCommand, homesEnabled, announcePromotions,
                skullsEnabled, chatSocketOutputIP, chatSocketOutputPort, chatSocketInputPort, tipsFrequency, regionStaffRequestAlways, regionStaffRequestRadius, navigationRadius,
                compulsoryTutorial, afkTime, mapEnabled, mapServer, mapLocation, spawnLocation, UKSurvey, discordLink, websiteLink, progressMapLink, earthDimension);
    }

    public Constants getConstants() {
        if (constants == null)
            reloadConfig();
        return constants;
    }
}
