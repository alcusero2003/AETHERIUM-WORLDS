package com.aetherium.worlds.paper.command;

import com.aetherium.worlds.paper.tools.AetheriumToolRegistry;
import com.aetherium.worlds.paper.tools.AetheriumToolType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ToolCommand implements CommandExecutor {
    private final AetheriumToolRegistry registry;
    public ToolCommand(AetheriumToolRegistry registry) { this.registry = registry; }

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
        if (args.length != 3 || !args[0].equalsIgnoreCase("give")) {
            player.sendMessage("§eUso: /aetheriumtool give <auralita|nebularis|vulkarita|draconita> <pico|hacha|pala|azada|espada>");
            return true;
        }
        AetheriumToolType.ToolKind kind = AetheriumToolType.ToolKind.byId(args[2]);
        AetheriumToolType type = AetheriumToolType.byId(args[1] + "_" + args[2]);
        if (kind == null || type == null) {
            player.sendMessage("§cHerramienta desconocida. Revisa el material y la categoría.");
            return true;
        }
        player.getInventory().addItem(registry.createItem(type)).values()
                .forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        player.sendMessage("§aRecibiste: " + type.color() + type.displayName());
        return true;
    }
}
