package com.sqdstudios.sqdlib.paper.config;

import org.bukkit.configuration.file.YamlConfiguration;

/**
 * An interface which plugins should implement to create custom config upgraders
 */
public interface ConfigUpgrader {
    /**
     * Upgrade the config. This should also update the version in the config
     *
     * @param config         the config which currently exists
     * @param currentVersion the version out of the config of the plugin resource
     */
    void upgrade(YamlConfiguration config, int currentVersion);
}