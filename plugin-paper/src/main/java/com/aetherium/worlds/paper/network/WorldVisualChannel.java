package com.aetherium.worlds.paper.network;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;

/**
 * Sends the current AETHERIUM world theme to compatible Fabric clients.
 * Payload format: one unsigned byte (0=vanilla, 1=celestial, 2=draconic).
 */
public final class WorldVisualChannel implements Listener {
    public static final String CHANNEL = "aetherium:world_theme";

    private static final byte VANILLA = 0;
    private static final byte CELESTIAL = 1;
    private static final byte DRACONIC = 2;

    private final JavaPlugin plugin;

    public WorldVisualChannel(JavaPlugin plugin) {
        this.plugin = plugin;
        Messenger messenger = Bukkit.getMessenger();
        messenger.registerOutgoingPluginChannel(plugin, CHANNEL);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        sendLater(event.getPlayer(), 10L);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        sendLater(event.getPlayer(), 1L);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        sendLater(event.getPlayer(), 1L);
    }

    private void sendLater(Player player, long delay) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                sendCurrentTheme(player);
            }
        }, delay);
    }

    private void sendCurrentTheme(Player player) {
        String worldName = player.getWorld().getName();
        byte theme = switch (worldName) {
            case "aetherium_celestial" -> CELESTIAL;
            case "aetherium_draconic" -> DRACONIC;
            default -> VANILLA;
        };
        player.sendPluginMessage(plugin, CHANNEL, new byte[]{theme});
    }

    public void unregister() {
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(plugin, CHANNEL);
    }
}
