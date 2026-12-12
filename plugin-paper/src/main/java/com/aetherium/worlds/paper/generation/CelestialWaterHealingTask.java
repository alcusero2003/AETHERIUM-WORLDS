package com.aetherium.worlds.paper.generation;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/** Applies gentle, periodic healing while a player is immersed in Celestial water. */
public final class CelestialWaterHealingTask extends BukkitRunnable {
    private static final String CELESTIAL_WORLD = "aetherium_celestial";
    private static final double HEAL_PER_SECOND = 1.0;

    private final JavaPlugin plugin;

    public CelestialWaterHealingTask(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (!CELESTIAL_WORLD.equals(player.getWorld().getName())) continue;
            Material feet = player.getLocation().getBlock().getType();
            Material eyes = player.getEyeLocation().getBlock().getType();
            if (feet != Material.WATER && eyes != Material.WATER) continue;

            double maxHealth = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
            if (player.getHealth() < maxHealth) {
                player.setHealth(Math.min(maxHealth, player.getHealth() + HEAL_PER_SECOND));
            }
        }
    }
}
