package com.aetherium.worlds.paper.network;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Opens the AETHERIUM client menu through the Fabric plugin-message channel.
 * The dedicated command avoids colliding with AETHERIUM-CORE's /aetherium command.
 */
public final class MenuCommand implements CommandExecutor {
    public static final String CHANNEL = "aetherium:open_menu";

    private final JavaPlugin plugin;

    public MenuCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand command = plugin.getCommand("aetheriummenu");
        if (command == null) {
            throw new IllegalStateException("Falta /aetheriummenu en plugin.yml");
        }
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
        command.setExecutor(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Solo los jugadores pueden abrir el menú de AETHERIUM.");
            return true;
        }
        if (!player.getListeningPluginChannels().contains(CHANNEL)) {
            player.sendMessage("Necesitás el mod AETHERIUM VISUALS actualizado para abrir este menú.");
            return true;
        }
        player.sendPluginMessage(plugin, CHANNEL, new byte[]{1});
        return true;
    }

    public void unregister() {
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(plugin, CHANNEL);
    }
}
