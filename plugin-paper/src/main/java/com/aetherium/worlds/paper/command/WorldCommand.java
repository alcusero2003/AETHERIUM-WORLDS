package com.aetherium.worlds.paper.command;

import com.aetherium.worlds.paper.generation.FloatingIslandsGenerator;
import com.aetherium.worlds.paper.generation.WorldTheme;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class WorldCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 2 || !args[0].equalsIgnoreCase("create")) {
            sender.sendMessage("§eUso: /aetheriumworld create celestial|draconic");
            return true;
        }

        WorldTheme theme = WorldTheme.fromId(args[1]);
        if (theme == null) {
            sender.sendMessage("§cMundo desconocido. Opciones: celestial, draconic.");
            return true;
        }

        if (!sender.hasPermission("aetherium.worlds.admin")) {
            sender.sendMessage("§cNo tienes permiso para crear mundos AETHERIUM.");
            return true;
        }

        String worldName = "aetherium_" + theme.id();
        World existing = Bukkit.getWorld(worldName);
        if (existing != null) {
            sender.sendMessage("§eEl mundo " + theme.displayName() + " ya está cargado.");
            if (sender instanceof Player player) player.teleport(existing.getSpawnLocation());
            return true;
        }

        WorldCreator creator = new WorldCreator(worldName);
        creator.generator(new FloatingIslandsGenerator(theme));
        creator.generateStructures(false);
        World world = Bukkit.createWorld(creator);

        if (world == null) {
            sender.sendMessage("§cNo se pudo crear el mundo. Revisa la consola.");
            return true;
        }

        FloatingIslandsGenerator generator = new FloatingIslandsGenerator(theme);
        world.setSpawnLocation(new FloatingIslandsGenerator(theme).getRecommendedSpawn(world));
        sender.sendMessage("§aMundo creado: §f" + theme.displayName()
                + " §7(" + worldName + ").");
        if (sender instanceof Player player) player.teleport(world.getSpawnLocation());
        return true;
    }
}
