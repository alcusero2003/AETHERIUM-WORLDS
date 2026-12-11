package com.aetherium.worlds.paper.command;

import com.aetherium.worlds.paper.blocks.AetheriumBlockRegistry;
import com.aetherium.worlds.paper.blocks.AetheriumBlockType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BlockCommand implements CommandExecutor {
    private final AetheriumBlockRegistry registry;

    public BlockCommand(AetheriumBlockRegistry registry) {
        this.registry = registry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cEste comando solo puede usarlo un jugador.");
            return true;
        }
        if (!player.hasPermission("aetherium.worlds.admin")) {
            player.sendMessage("§cNo tienes permiso.");
            return true;
        }
        if (args.length != 2 || !args[0].equalsIgnoreCase("give")) {
            player.sendMessage("§eUso: /aetheriumblock give <id>");
            player.sendMessage("§7IDs: celestial_soil, celestial_stone, celestial_crystal, aether_copper_ore, aether_diamond_ore, draconic_soil, draconic_stone, draconic_crystal, draconic_gold_ore, draconic_core_ore, draconic_lantern, draconic_wall_lamp, draconic_heart_lamp");
            return true;
        }
        AetheriumBlockType type = AetheriumBlockType.byId(args[1]);
        if (type == null) {
            player.sendMessage("§cID de bloque desconocido.");
            return true;
        }
        player.getInventory().addItem(registry.createItem(type)).values()
                .forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        player.sendMessage("§aRecibiste: " + type.color() + type.displayName());
        return true;
    }
}
