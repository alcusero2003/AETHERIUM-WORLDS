package com.aetherium.worlds.paper.listener;

import com.aetherium.worlds.paper.AetheriumWorldsPlugin;
import com.aetherium.worlds.paper.generation.WorldTheme;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

public final class WorldEntrySpawnListener implements Listener {
    private final AetheriumWorldsPlugin plugin;
    private final NamespacedKey celestialVisited;
    private final NamespacedKey draconicVisited;

    public WorldEntrySpawnListener(AetheriumWorldsPlugin plugin) {
        this.plugin = plugin;
        this.celestialVisited = new NamespacedKey(plugin, "visited_celestial");
        this.draconicVisited = new NamespacedKey(plugin, "visited_draconic");
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        sendFirstVisitToLobby(event.getPlayer());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        sendFirstVisitToLobby(event.getPlayer());
    }

    private void sendFirstVisitToLobby(Player player) {
        WorldTheme theme = themeFor(player.getWorld().getName());
        if (theme == null) {
            return;
        }

        NamespacedKey visitedKey = theme == WorldTheme.CELESTIAL
                ? celestialVisited : draconicVisited;
        if (player.getPersistentDataContainer().has(visitedKey, PersistentDataType.BYTE)) {
            return;
        }

        String expectedWorldName = player.getWorld().getName();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline() || !player.getWorld().getName().equals(expectedWorldName)
                    || player.getPersistentDataContainer().has(visitedKey, PersistentDataType.BYTE)) {
                return;
            }

            Location lobbySpawn = plugin.getAetheriumSpawn(theme);
            if (lobbySpawn == null) {
                return;
            }

            if (player.teleport(lobbySpawn)) {
                player.getPersistentDataContainer().set(visitedKey, PersistentDataType.BYTE, (byte) 1);
                player.sendMessage("§bBienvenido por primera vez al mundo §f"
                        + theme.displayName() + "§b.");
            }
        });
    }

    private WorldTheme themeFor(String worldName) {
        if ("aetherium_celestial".equalsIgnoreCase(worldName)) return WorldTheme.CELESTIAL;
        if ("aetherium_draconic".equalsIgnoreCase(worldName)) return WorldTheme.DRACONIC;
        return null;
    }
}
