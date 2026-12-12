package com.aetherium.worlds.paper.command;

import com.aetherium.worlds.paper.AetheriumWorldsPlugin;
import com.aetherium.worlds.paper.generation.FloatingIslandsGenerator;
import com.aetherium.worlds.paper.generation.WorldTheme;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public final class WorldCommand implements CommandExecutor, TabCompleter {
    private static final String TELEPORT_PERMISSION = "aetherium.worlds.teleport";
    private static final String ADMIN_PERMISSION = "aetherium.worlds.admin";

    private final AetheriumWorldsPlugin plugin;

    public WorldCommand(AetheriumWorldsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }

        String action = args[0].toLowerCase();

        // Short form: /aw celestial or /aw draconic
        WorldTheme directTheme = WorldTheme.fromId(action);
        if (directTheme != null && args.length == 1) {
            return teleportToTheme(sender, directTheme);
        }

        if (action.equals("tp") || action.equals("teleport")
                || action.equals("go") || action.equals("ir")) {
            if (args.length != 2) {
                sender.sendMessage("§eUso: /aw tp celestial|draconic");
                return true;
            }

            WorldTheme theme = WorldTheme.fromId(args[1]);
            if (theme == null) {
                sender.sendMessage("§cMundo desconocido. Opciones: celestial, draconic.");
                return true;
            }
            return teleportToTheme(sender, theme);
        }

        if (action.equals("create")) {
            if (args.length != 2) {
                sender.sendMessage("§eUso: /aetheriumworld create celestial|draconic");
                return true;
            }
            if (!sender.hasPermission(ADMIN_PERMISSION)) {
                sender.sendMessage("§cNo tienes permiso para crear mundos AETHERIUM.");
                return true;
            }

            WorldTheme theme = WorldTheme.fromId(args[1]);
            if (theme == null) {
                sender.sendMessage("§cMundo desconocido. Opciones: celestial, draconic.");
                return true;
            }

            World world = loadOrCreateWorld(theme, sender);
            if (world == null) {
                sender.sendMessage("§cNo se pudo cargar o crear el mundo. Revisa la consola.");
                return true;
            }

            sender.sendMessage("§aMundo disponible: §f" + theme.displayName()
                    + " §7(" + world.getName() + ").");
            if (sender instanceof Player player) {
                player.teleport(world.getSpawnLocation());
                player.sendMessage("§bHas viajado a §f" + theme.displayName() + "§b.");
            }
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private boolean teleportToTheme(CommandSender sender, WorldTheme theme) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cEste comando solo puede usarlo un jugador.");
            return true;
        }
        if (!player.hasPermission(TELEPORT_PERMISSION)
                && !player.hasPermission(ADMIN_PERMISSION)) {
            player.sendMessage("§cNo tienes permiso para viajar a mundos AETHERIUM.");
            return true;
        }

        World world = loadOrCreateWorld(theme, player);
        if (world == null) {
            player.sendMessage("§cNo se pudo cargar o crear el mundo. Revisa la consola.");
            return true;
        }

        boolean teleported = player.teleport(world.getSpawnLocation());
        if (teleported) {
            player.sendMessage("§bViajaste a §f" + theme.displayName() + "§b.");
        } else {
            player.sendMessage("§cNo se pudo completar el teletransporte.");
        }
        return true;
    }

    /**
     * Returns the loaded world, loads its saved folder after a restart, or creates it
     * on first use. Existing worlds keep their saved spawn and terrain.
     */
    private World loadOrCreateWorld(WorldTheme theme, CommandSender sender) {
        String worldName = "aetherium_" + theme.id();
        World loaded = Bukkit.getWorld(worldName);
        if (loaded != null) {
            return loaded;
        }

        Path worldFolder = Bukkit.getWorldContainer().toPath().resolve(worldName);
        boolean worldAlreadyExists = Files.isDirectory(worldFolder);

        FloatingIslandsGenerator generator = new FloatingIslandsGenerator(theme);
        WorldCreator creator = new WorldCreator(worldName);
        creator.generator(generator);
        creator.generateStructures(false);

        try {
            World world = Bukkit.createWorld(creator);
            if (world == null) {
                return null;
            }

            // Only initialize the spawn on first creation. Never overwrite a saved
            // spawn when a player returns to an existing world.
            if (!worldAlreadyExists) {
                world.setSpawnLocation(generator.getRecommendedSpawn(world));
                plugin.getLogger().info("Mundo AETHERIUM creado por primera vez: " + worldName);
            } else {
                plugin.getLogger().info("Mundo AETHERIUM existente cargado: " + worldName);
            }
            return world;
        } catch (RuntimeException exception) {
            plugin.getLogger().log(Level.SEVERE,
                    "No se pudo cargar o crear el mundo " + worldName, exception);
            sender.sendMessage("§cError cargando " + worldName + ". Revisa la consola.");
            return null;
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§lAETHERIUM §8» §fViajes entre mundos");
        sender.sendMessage("§e/aw celestial §7- Viajar al mundo Celestial");
        sender.sendMessage("§e/aw draconic §7- Viajar al mundo Dracónico");
        sender.sendMessage("§e/aw tp <mundo> §7- Teletransporte explícito");
        if (sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage("§e/aetheriumworld create <mundo> §7- Cargar o crear un mundo");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        List<String> candidates = new ArrayList<>();
        if (args.length == 1) {
            candidates.addAll(List.of("tp", "teleport", "celestial", "draconic", "help"));
            if (sender.hasPermission(ADMIN_PERMISSION)) {
                candidates.add("create");
            }
            return StringUtil.copyPartialMatches(args[0], candidates, new ArrayList<>());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("tp")
                || args[0].equalsIgnoreCase("teleport")
                || args[0].equalsIgnoreCase("go") || args[0].equalsIgnoreCase("ir")
                || (args[0].equalsIgnoreCase("create")
                && sender.hasPermission(ADMIN_PERMISSION)))) {
            candidates.addAll(List.of("celestial", "draconic"));
            return StringUtil.copyPartialMatches(args[1], candidates, new ArrayList<>());
        }
        return List.of();
    }
}
