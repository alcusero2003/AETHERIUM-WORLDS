package com.aetherium.worlds.paper;

import com.aetherium.worlds.paper.blocks.AetheriumBlockRegistry;
import com.aetherium.worlds.paper.blocks.AetheriumMaterialRegistry;
import com.aetherium.worlds.paper.blocks.CustomBlockListener;
import com.aetherium.worlds.paper.command.BlockCommand;
import com.aetherium.worlds.paper.command.ToolCommand;
import com.aetherium.worlds.paper.command.WorldCommand;
import com.aetherium.worlds.paper.generation.CelestialWaterHealingTask;
import com.aetherium.worlds.paper.network.WorldVisualChannel;
import com.aetherium.worlds.paper.tools.AetheriumToolRegistry;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumWorldsPlugin extends JavaPlugin {
    private AetheriumBlockRegistry blockRegistry;
    private AetheriumMaterialRegistry materialRegistry;
    private AetheriumToolRegistry toolRegistry;
    private WorldVisualChannel worldVisualChannel;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        new CelestialWaterHealingTask(this).runTaskTimer(this, 20L, 20L);
        worldVisualChannel = new WorldVisualChannel(this);

        blockRegistry = new AetheriumBlockRegistry(this);
        materialRegistry = new AetheriumMaterialRegistry(this);
        materialRegistry.registerSmeltingRecipes();
        toolRegistry = new AetheriumToolRegistry(this, materialRegistry);
        toolRegistry.registerRecipes();
        getServer().getPluginManager().registerEvents(
                new CustomBlockListener(blockRegistry, materialRegistry), this);

        WorldCommand worldExecutor = new WorldCommand(this);
        PluginCommand worldCommand = getCommand("aetheriumworld");
        if (worldCommand == null) {
            getLogger().severe("No se pudo registrar /aetheriumworld. Revisa plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        worldCommand.setExecutor(worldExecutor);
        worldCommand.setTabCompleter(worldExecutor);

        PluginCommand blockCommand = getCommand("aetheriumblock");
        if (blockCommand == null) {
            getLogger().severe("No se pudo registrar /aetheriumblock. Revisa plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        blockCommand.setExecutor(new BlockCommand(blockRegistry, materialRegistry));

        PluginCommand toolCommand = getCommand("aetheriumtool");
        if (toolCommand == null) {
            getLogger().severe("No se pudo registrar /aetheriumtool. Revisa plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        toolCommand.setExecutor(new ToolCommand(toolRegistry));

        getLogger().info("AETHERIUM-WORLDS iniciado. Mundos: celestial, draconic. Bloques propios: "
                + com.aetherium.worlds.paper.blocks.AetheriumBlockType.values().length
                + ". Minerales fundibles: " + com.aetherium.worlds.paper.blocks.AetheriumMaterialType.values().length
                + ". Herramientas AETHERIUM: " + com.aetherium.worlds.paper.tools.AetheriumToolType.values().length);
    }

    @Override
    public void onDisable() {
        if (worldVisualChannel != null) {
            worldVisualChannel.unregister();
        }
        getLogger().info("AETHERIUM-WORLDS detenido.");
    }
}
