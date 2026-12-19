package com.aetherium.worlds.paper;

import com.aetherium.integration.AetheriumCoreLink;
import com.aetherium.worlds.paper.blocks.AetheriumBlockRegistry;
import com.aetherium.worlds.paper.blocks.AetheriumMaterialRegistry;
import com.aetherium.worlds.paper.blocks.CustomBlockListener;
import com.aetherium.worlds.paper.command.BlockCommand;
import com.aetherium.worlds.paper.command.ToolCommand;
import com.aetherium.worlds.paper.command.WorldCommand;
import com.aetherium.worlds.paper.generation.CelestialWaterHealingTask;
import com.aetherium.worlds.paper.generation.WorldTheme;
import com.aetherium.worlds.paper.listener.WorldEntrySpawnListener;
import com.aetherium.worlds.paper.network.MenuCommand;
import com.aetherium.worlds.paper.network.WorldVisualChannel;
import com.aetherium.worlds.paper.tools.AetheriumToolRegistry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumWorldsPlugin extends JavaPlugin {
    private AetheriumBlockRegistry blockRegistry;
    private AetheriumMaterialRegistry materialRegistry;
    private AetheriumToolRegistry toolRegistry;
    private WorldVisualChannel worldVisualChannel;
    private MenuCommand menuCommand;
    private AetheriumCoreLink coreLink;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        new CelestialWaterHealingTask(this).runTaskTimer(this, 20L, 20L);
        worldVisualChannel = new WorldVisualChannel(this);
        menuCommand = new MenuCommand(this);
        getServer().getPluginManager().registerEvents(new WorldEntrySpawnListener(this), this);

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

        coreLink = AetheriumCoreLink.connect(this, "aetherium:worlds");
        getLogger().info("AETHERIUM-WORLDS iniciado. Mundos: celestial, draconic. Bloques propios: "
                + com.aetherium.worlds.paper.blocks.AetheriumBlockType.values().length
                + ". Minerales fundibles: " + com.aetherium.worlds.paper.blocks.AetheriumMaterialType.values().length
                + ". Herramientas AETHERIUM: " + com.aetherium.worlds.paper.tools.AetheriumToolType.values().length);
    }

    /**
     * Gets the configured lobby spawn. If none has been set, use the world's
     * generated default spawn until an administrator defines the lobby.
     */
    public Location getAetheriumSpawn(WorldTheme theme) {
        World world = Bukkit.getWorld("aetherium_" + theme.id());
        if (world == null) {
            return null;
        }

        String path = "world-spawns." + theme.id();
        if (!getConfig().contains(path + ".x")) {
            return world.getSpawnLocation();
        }

        String savedWorld = getConfig().getString(path + ".world", world.getName());
        if (!world.getName().equalsIgnoreCase(savedWorld)) {
            getLogger().warning("El spawn configurado para " + theme.id()
                    + " apunta a otro mundo; se usará el spawn del mundo.");
            return world.getSpawnLocation();
        }

        return new Location(
                world,
                getConfig().getDouble(path + ".x"),
                getConfig().getDouble(path + ".y"),
                getConfig().getDouble(path + ".z"),
                (float) getConfig().getDouble(path + ".yaw"),
                (float) getConfig().getDouble(path + ".pitch")
        );
    }

    /**
     * Stores the exact player location in config.yml and also updates Bukkit's
     * world spawn for vanilla respawn behavior.
     */
    public boolean setAetheriumSpawn(WorldTheme theme, Location location) {
        if (location == null || location.getWorld() == null) {
            return false;
        }

        World world = location.getWorld();
        if (!world.getName().equalsIgnoreCase("aetherium_" + theme.id())) {
            return false;
        }

        String path = "world-spawns." + theme.id();
        getConfig().set(path + ".world", world.getName());
        getConfig().set(path + ".x", location.getX());
        getConfig().set(path + ".y", location.getY());
        getConfig().set(path + ".z", location.getZ());
        getConfig().set(path + ".yaw", location.getYaw());
        getConfig().set(path + ".pitch", location.getPitch());

        world.setSpawnLocation(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        try {
            saveConfig();
            return true;
        } catch (IllegalArgumentException exception) {
            getLogger().severe("No se pudo guardar el spawn de " + theme.id()
                    + ": " + exception.getMessage());
            return false;
        }
    }

    @Override
    public void onDisable() {
        if (coreLink != null) coreLink.close();
        if (menuCommand != null) {
            menuCommand.unregister();
        }
        if (worldVisualChannel != null) {
            worldVisualChannel.unregister();
        }
        getLogger().info("AETHERIUM-WORLDS detenido.");
    }
}
