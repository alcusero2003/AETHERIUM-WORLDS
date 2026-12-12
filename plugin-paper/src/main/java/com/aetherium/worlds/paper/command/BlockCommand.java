package com.aetherium.worlds.paper.command;

import com.aetherium.worlds.paper.blocks.AetheriumBlockRegistry;
import com.aetherium.worlds.paper.blocks.AetheriumBlockType;
import com.aetherium.worlds.paper.blocks.AetheriumMaterialRegistry;
import com.aetherium.worlds.paper.blocks.AetheriumMaterialType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BlockCommand implements CommandExecutor {
    private final AetheriumBlockRegistry registry;
    private final AetheriumMaterialRegistry materials;

    public BlockCommand(AetheriumBlockRegistry registry, AetheriumMaterialRegistry materials) {
        this.registry = registry;
        this.materials = materials;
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

        if (args.length == 3 && args[0].equalsIgnoreCase("giveitem")) {
            AetheriumMaterialType material = AetheriumMaterialType.byId(args[1]);
            if (material == null) {
                player.sendMessage("§cMineral desconocido. IDs: auralita, nebularis, vulkarita, draconita.");
                return true;
            }
            if (args[2].equalsIgnoreCase("raw")) {
                player.getInventory().addItem(materials.createRaw(material, 1));
                player.sendMessage("§aRecibiste: " + material.color() + material.rawName());
            } else if (args[2].equalsIgnoreCase("ingot")) {
                player.getInventory().addItem(materials.createIngot(material, 1));
                player.sendMessage("§aRecibiste: " + material.color() + material.ingotName());
            } else {
                player.sendMessage("§eUso: /aetheriumblock giveitem <mineral> <raw|ingot>");
            }
            return true;
        }

        if (args.length != 2 || !args[0].equalsIgnoreCase("give")) {
            player.sendMessage("§eUso: /aetheriumblock give <id>");
            player.sendMessage("§ePrueba de minerales: /aetheriumblock giveitem <auralita|nebularis|vulkarita|draconita> <raw|ingot>");
            player.sendMessage("§7Bloques: " + java.util.Arrays.stream(AetheriumBlockType.values())
                    .map(AetheriumBlockType::id).collect(java.util.stream.Collectors.joining(", ")));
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
