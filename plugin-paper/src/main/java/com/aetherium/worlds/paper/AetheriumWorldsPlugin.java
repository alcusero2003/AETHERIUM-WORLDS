package com.aetherium.worlds.paper;

import com.aetherium.worlds.paper.blocks.AetheriumBlockRegistry;
import com.aetherium.worlds.paper.blocks.AetheriumMaterialRegistry;
import com.aetherium.worlds.paper.blocks.CustomBlockListener;
import com.aetherium.worlds.paper.command.BlockCommand;
import com.aetherium.worlds.paper.command.WorldCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumWorldsPlugin extends JavaPlugin {
    private AetheriumBlockRegistry blockRegistry;
    private AetheriumMaterialRegistry materialRegistry;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        blockRegistry = new AetheriumBlockRegistry(this);
        materialRegistry = new AetheriumMaterialRegistry(this);
        materialRegistry.registerSmeltingRecipes();
        getServer().getPluginManager().registerEvents(
                new CustomBlockListener(blockRegistry, materialRegistry), this);

        PluginCommand worldCommand = getCommand("aetheriumworld");
        if (worldCommand == null) {
            getLogger().severe("No se pudo registrar /aetheriumworld. Revisa plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        worldCommand.setExecutor(new WorldCommand());

        PluginCommand blockCommand = getCommand("aetheriumblock");
        if (blockCommand == null) {
            getLogger().severe("No se pudo registrar /aetheriumblock. Revisa plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        blockCommand.setExecutor(new BlockCommand(blockRegistry, materialRegistry));

        getLogger().info("AETHERIUM-WORLDS iniciado. Mundos: celestial, draconic. Bloques propios: "
                + com.aetherium.worlds.paper.blocks.AetheriumBlockType.values().length
                + ". Minerales fundibles: " + com.aetherium.worlds.paper.blocks.AetheriumMaterialType.values().length);
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM-WORLDS detenido.");
    }
}
