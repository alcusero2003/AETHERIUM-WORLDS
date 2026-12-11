package com.aetherium.worlds.paper;

import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumWorldsPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("AETHERIUM-WORLDS iniciado. Perfiles virtuales preparados: "
                + getConfig().getConfigurationSection("world-profiles").getKeys(false).size());
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM-WORLDS detenido.");
    }
}
