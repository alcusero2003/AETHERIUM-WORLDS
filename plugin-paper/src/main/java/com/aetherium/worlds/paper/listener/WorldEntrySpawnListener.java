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

/**
 * Routes players to the configured world lobby whenever they enter an AETHERIUM
 * world from another world (including portal/plugin teleports). First-time joins
 * are handled separately so reconnecting players are not unexpectedly moved.
 */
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
        WorldTheme theme = themeFor(event.getPlayer().getWorld().getName());
        if (theme != null) {
            routeToLobby(event.getPlayer(), theme, true);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        WorldTheme theme = themeFor(player.getWorld().getName());
        if (theme == null) {
            return;
        }

        NamespacedKey visitedKey = visitedKey(theme);
        if (!player.getPersistentDataContainer().has(visitedKey, PersistentDataType.BYTE)) {
            routeToLobby(player, theme, true);
        }
    }

    private void routeToLobby(Player player, WorldTheme theme, boolean markVisited) {
        String expectedWorldName = player.getWorld().getName();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline() || !player.getWorld().getName().equals(expectedWorldName)) {
                return;
            }

            Location lobbySpawn = plugin.getAetheriumSpawn(theme);
            if (lobbySpawn == null || lobbySpawn.getWorld() == null) {
                plugin.getLogger().warning("No hay lobby disponible para " + theme.id()
                        + "; se conserva el destino de entrada.");
                return;
            }

            if (player.teleport(lobbySpawn)) {
                if (markVisited) {
                    player.getPersistentDataContainer().set(
                            visitedKey(theme), PersistentDataType.BYTE, (byte) 1);
                }
                player.sendMessage("§bHas llegado al lobby de §f"
                        + theme.displayName() + "§b.");
            }
        });
    }

    private NamespacedKey visitedKey(WorldTheme theme) {
        return theme == WorldTheme.CELESTIAL ? celestialVisited : draconicVisited;
    }

    private WorldTheme themeFor(String worldName) {
        if ("aetherium_celestial".equalsIgnoreCase(worldName)) return WorldTheme.CELESTIAL;
        if ("aetherium_draconic".equalsIgnoreCase(worldName)) return WorldTheme.DRACONIC;
        return null;
    }
}
