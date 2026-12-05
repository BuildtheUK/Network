package net.bteuk.network.utils;

import lombok.Getter;
import lombok.extern.java.Log;
import net.bteuk.network.Network;
import net.bteuk.network.api.entity.NetworkLocation;
import net.bteuk.network.core.Constants;
import net.bteuk.network.core.ServerType;
import org.apache.logging.log4j.util.Strings;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Log
public class NetworkConfigManager {

    @Getter
    private FileConfiguration config;

    private final Network instance;

    public NetworkConfigManager(Network instance) {
        this.instance = instance;

        // Create a config instance.
        config = instance.getConfig();
    }

    // Get old config version.
    private String configVersion() {

        String version = config.getString("version");
        // If null return default.
        return Objects.requireNonNullElse(version, "1.0.0");
    }

    // Get latest config version.
    private String latestVersion() {
        String version = Objects.requireNonNull(config.getDefaults()).getString("version");
        // If null return default.
        return Objects.requireNonNullElse(version, "1.11.0-SNAPSHOT");
    }

    // Update config if the version is outdated.
    public void updateConfig() {

        String version = configVersion();

        if (!version.equals(latestVersion())) {
            log.info("Your config version is outdated, updating to latest version!");

            // Get old config values, these are needed to add them back after updating.
            Map<String, Object> values = config.getValues(true);

            // Migrate the values if necessary.
            migrateConfig(values, ConfigVersion.parse(version), ConfigVersion.parse(latestVersion()));

            // Generate a new config file from the default config.
            // Copy any values that can be reused.
            // Delete the current config and set the new one.
            File configFile = new File(instance.getDataFolder(), "config.yml");

            if (!configFile.delete()) {

                // Something went wrong.
                log.warning("The old config file could not be deleted!");
                return;
            }

            // Copy the default config and get it.
            instance.saveDefaultConfig();
            instance.reloadConfig();
            config = instance.getConfig();

            for (Map.Entry<String, Object> value : values.entrySet()) {

                if (config.contains(value.getKey())) {

                    // Check if this is a configuration section, if true skip.
                    if (config.isConfigurationSection(value.getKey())) {
                        continue;
                    }

                    // Skip the version since that needs to be the latest value.
                    if (value.getKey().equals("version")) {
                        continue;
                    }
                    config.set(value.getKey(), value.getValue());
                }
            }

            instance.saveConfig();
            config = instance.getConfig();
            log.info("Updated config to version " + config.getString("version"));
        } else {
            log.info("The config is up to date!");
        }
    }

    /**
     * Migrates configuration values based on defined migration rules.
     *
     * @param values          the current configuration values
     * @param previousVersion the version of the config before the update
     * @param currentVersion  the version of the config after the update
     */
    private void migrateConfig(Map<String, Object> values, ConfigVersion previousVersion, ConfigVersion currentVersion) {
        for (ConfigMigration migration : ConfigMigration.values()) {
            // Check if the migration should be executed.
            // The migration is executed if the previous version is before the migration version,
            // and the current version is at or after the migration version.
            if (previousVersion.compareTo(migration.getVersion()) < 0 && currentVersion.compareTo(migration.getVersion()) >= 0) {
                // If the old key exists, migrate it to the new key.
                if (values.containsKey(migration.getOldKey())) {
                    Object value = values.remove(migration.getOldKey());
                    values.put(migration.getNewKey(), value);
                    log.info("Migrated config key '" + migration.getOldKey() + "' to '" + migration.getNewKey() + "' (migration version " + migration.getVersion() + ")");
                }
            }
        }
    }
}