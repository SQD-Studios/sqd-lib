package com.sqdstudios.sqdlib.paper;

import com.sqdstudios.sqdlib.paper.config.ConfigReloadable;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;

public class SqdPlugin extends JavaPlugin {
    private final ArrayList<ConfigReloadable> configReloadableList = new ArrayList<>();

    public void registerConfigReloadable(ConfigReloadable configReloadable) {
        configReloadableList.add(configReloadable);
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        configReloadableList.forEach(ConfigReloadable::reload);
    }
}
