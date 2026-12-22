package com.sqdstudios.sqdlib.paper.util;

import com.sqdstudios.sqdlib.paper.config.ConfigUpgrader;
import com.sqdstudios.sqdlib.util.log.LogType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Utility class for loading, creating and adapting configs
 *
 * @see ConfigUtil#loadDataFile(Plugin, String)
 * @see ConfigUtil#loadOrAdapt(Plugin, String, List)
 * @see ConfigUtil#loadOrAdapt(Plugin, String)
 */
@NullMarked
@SuppressWarnings("unused")
public final class ConfigUtil {

    /**
     * You cannot construct {@link ConfigUtil}, as all of its methods are static
     */
    private ConfigUtil() {
    }

    /**
     * Loads a configuration file, or creates it.
     * Merges missing keys into the existing file, if it found missing keys.
     *
     * @param plugin     The plugin instance
     * @param fileName   The name of the file (With the {@code .yml} extension included)
     * @param missedKeys The keys to skip when merging the keys
     * @return The loaded {@link YamlConfiguration}
     */
    public static YamlConfiguration loadOrAdapt(Plugin plugin, String fileName, List<String> missedKeys) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        var resourceStream = plugin.getResource(fileName);
        if (resourceStream != null) {
            try (InputStreamReader reader = new InputStreamReader(resourceStream, StandardCharsets.UTF_8)) {
                YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(reader);
                boolean changed = false;
                for (String key : defaultConfig.getKeys(true)) {
                    if (!config.contains(key)) {
                        AtomicBoolean shouldSkipKey = new AtomicBoolean(true);
                        missedKeys.forEach(missedKey -> {
                            if (key.startsWith(missedKey)) {
                                shouldSkipKey.set(false);
                            }
                        });
                        if (shouldSkipKey.get()) {
                            config.set(key, defaultConfig.get(key));
                            changed = true;
                        }
                    }
                }
                if (changed) {
                    try {
                        config.save(file);
                    } catch (IOException e) {
                        LoggerUtil.log(LogType.SEVERE, "Could not save adapted config " + fileName + ": " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                LoggerUtil.log(LogType.SEVERE, "Could not read default config: " + e.getMessage());
            }

        }
        return config;
    }

    /**
     * Loads a configuration file, or creates it.
     * Merges missing keys into the existing file, if it found missing keys.
     *
     * @param plugin   The plugin instance
     * @param fileName The name of the file (With the {@code .yml} extension included)
     * @return The loaded {@link YamlConfiguration}
     */
    public static YamlConfiguration loadOrAdapt(Plugin plugin, String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        var resourceStream = plugin.getResource(fileName);
        if (resourceStream != null) {
            try (InputStreamReader reader = new InputStreamReader(resourceStream, StandardCharsets.UTF_8)) {
                YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(reader);
                boolean changed = false;
                for (String key : defaultConfig.getKeys(true)) {
                    if (!config.contains(key)) {
                        config.set(key, defaultConfig.get(key));
                        changed = true;
                    }
                }
                if (changed) {
                    try {
                        config.save(file);
                    } catch (IOException e) {
                        LoggerUtil.log(LogType.SEVERE, "Could not save adapted config " + fileName + ": " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                LoggerUtil.log(LogType.SEVERE, "Could not read default config: " + e.getMessage());
            }

        }
        return config;
    }

    /**
     * Loads a configuration file, without merging the missing keys
     *
     * @param plugin   The plugin instance
     * @param fileName The name of the file (With the {@code .yml} extension included)
     * @return The loaded {@link YamlConfiguration}
     */
    public static YamlConfiguration loadDataFile(Plugin plugin, String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    /**
     * Loads a configuration file, and if it is an older version from the one bundled with the plugin, calls the config upgrader to upgrade it
     *
     * @param plugin   The plugin instance
     * @param fileName The name of the file (With the {@code .yml} extension included)
     * @return The loaded {@link YamlConfiguration}
     */
    public static YamlConfiguration loadOrUpgrade(Plugin plugin, String fileName, ConfigUpgrader configUpgrader) {
        YamlConfiguration config = loadDataFile(plugin, fileName);

        InputStream resource = plugin.getResource(fileName);
        if (resource != null) {
            Reader reader = new InputStreamReader(resource);
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(reader);

            int currentVer = config.getInt("version");
            if (defaultConfig.getInt("version") > currentVer) {
                configUpgrader.upgrade(config, currentVer);
            }
        }

        return config;
    }
}
