package com.aetherium.worlds.paper;

import com.aetherium.worlds.paper.command.WorldCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumWorldsPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        PluginCommand worldCommand = getCommand("aetheriumworld");
        if (worldCommand == null) {
            getLogger().severe("No se pudo registrar /aetheriumworld. Revisa plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        worldCommand.setExecutor(new WorldCommand());

        getLogger().info("AETHERIUM-WORLDS iniciado. Mundos disponibles: celestial, draconic.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM-WORLDS detenido.");
    }
}
