package com.aetherium.worlds.paper.blocks;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.NotePlayEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import java.util.concurrent.ThreadLocalRandom;

public final class CustomBlockListener implements Listener {
    private final AetheriumBlockRegistry registry;
    private final AetheriumMaterialRegistry materials;

    public CustomBlockListener(AetheriumBlockRegistry registry, AetheriumMaterialRegistry materials) {
        this.registry = registry;
        this.materials = materials;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        AetheriumBlockType type = registry.typeFromItem(event.getItemInHand());
        if (type == null) return;
        // Right-clicking the underside of a solid block suspends a lamp.
        // Top/side placements keep the normal floor-mounted orientation.
        boolean hanging = type.isLamp()
                && event.getBlockAgainst().getY() > event.getBlockPlaced().getY()
                && event.getBlockAgainst().getType().isSolid();
        registry.place(event.getBlockPlaced(), type, hanging);
        playPlacementFeedback(event.getBlockPlaced(), type);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        AetheriumBlockType type = registry.typeFromBlock(block);
        if (type == null) return;

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE
                && type.dropsResource() && !type.canHarvestWith(tool.getType())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cEsta mena es demasiado resistente. Necesitas un pico de netherite.");
            return;
        }

        registry.removeLampLight(block, type);
        playBreakFeedback(block, type);
        event.setDropItems(false);
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        boolean silkTouch = tool.containsEnchantment(org.bukkit.enchantments.Enchantment.SILK_TOUCH);
        if (type.dropsResource() && !silkTouch) {
            int amount = 1;
            int fortune = tool.getEnchantmentLevel(org.bukkit.enchantments.Enchantment.FORTUNE);
            if (type.supportsFortune() && fortune > 0) {
                amount += Math.max(0, ThreadLocalRandom.current().nextInt(fortune + 2) - 1);
            }
            block.getWorld().dropItemNaturally(block.getLocation(),
                    materials.createRaw(type.material(), amount));
        } else {
            block.getWorld().dropItemNaturally(block.getLocation(), registry.createItem(type));
        }
    }

    private void playPlacementFeedback(Block block, AetheriumBlockType type) {
        if (type == AetheriumBlockType.CELESTIAL_CRYSTAL) {
            block.getWorld().spawnParticle(Particle.END_ROD, block.getLocation().add(0.5, 0.7, 0.5),
                    10, 0.25, 0.35, 0.25, 0.015);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.7f, 1.35f);
        } else if (type == AetheriumBlockType.DRACONIC_CRYSTAL) {
            block.getWorld().spawnParticle(Particle.FLAME, block.getLocation().add(0.5, 0.6, 0.5),
                    12, 0.25, 0.3, 0.25, 0.015);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_FIRE_AMBIENT, 0.7f, 0.8f);
        } else if (type == AetheriumBlockType.CELESTIAL_RUNIC_PILLAR
                || type == AetheriumBlockType.CELESTIAL_JADE_PEDESTAL) {
            block.getWorld().spawnParticle(Particle.END_ROD, block.getLocation().add(0.5, 0.8, 0.5),
                    8, 0.2, 0.45, 0.2, 0.008);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.55f, 1.45f);
        } else if (type == AetheriumBlockType.CELESTIAL_SKY_LANTERN) {
            block.getWorld().spawnParticle(Particle.END_ROD, block.getLocation().add(0.5, 0.7, 0.5),
                    14, 0.18, 0.3, 0.18, 0.012);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_LANTERN_PLACE, 0.7f, 1.2f);
        } else if (type == AetheriumBlockType.DRACONIC_SCALE_PILLAR) {
            block.getWorld().spawnParticle(Particle.FLAME, block.getLocation().add(0.5, 0.8, 0.5),
                    6, 0.18, 0.4, 0.18, 0.004);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_PLACE, 0.7f, 0.75f);
        } else if (type == AetheriumBlockType.DRACONIC_EMBER_BRAZIER) {
            block.getWorld().spawnParticle(Particle.FLAME, block.getLocation().add(0.5, 0.9, 0.5),
                    16, 0.22, 0.25, 0.22, 0.012);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_FIRE_AMBIENT, 0.8f, 0.9f);
        } else if (type == AetheriumBlockType.CELESTIAL_MARBLE_BRICKS
                || type == AetheriumBlockType.DRACONIC_BASALT_BRICKS
                || type == AetheriumBlockType.DRACONIC_OBSIDIAN_TILES) {
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_PLACE, 0.65f, 1.1f);
        }
    }

    private void playBreakFeedback(Block block, AetheriumBlockType type) {
        if (type == AetheriumBlockType.CELESTIAL_CRYSTAL) {
            block.getWorld().spawnParticle(Particle.END_ROD, block.getLocation().add(0.5, 0.5, 0.5),
                    18, 0.35, 0.35, 0.35, 0.025);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 0.8f, 1.1f);
        } else if (type == AetheriumBlockType.DRACONIC_CRYSTAL
                || type == AetheriumBlockType.DRACONIC_EMBER_BRAZIER) {
            block.getWorld().spawnParticle(Particle.LAVA, block.getLocation().add(0.5, 0.5, 0.5),
                    14, 0.3, 0.3, 0.3, 0.02);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_BREAK, 0.8f, 0.9f);
        } else if (type == AetheriumBlockType.CELESTIAL_RUNIC_PILLAR
                || type == AetheriumBlockType.CELESTIAL_JADE_PEDESTAL
                || type == AetheriumBlockType.CELESTIAL_SKY_LANTERN) {
            block.getWorld().spawnParticle(Particle.END_ROD, block.getLocation().add(0.5, 0.5, 0.5),
                    10, 0.25, 0.25, 0.25, 0.02);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 0.7f, 1.1f);
        } else if (type == AetheriumBlockType.DRACONIC_SCALE_PILLAR) {
            block.getWorld().spawnParticle(Particle.ASH, block.getLocation().add(0.5, 0.5, 0.5),
                    10, 0.25, 0.25, 0.25, 0.012);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_BREAK, 0.7f, 0.8f);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        ItemStack held = event.getItem();
        boolean placingBlock = held != null && (registry.typeFromItem(held) != null
                || held.getType().isBlock());
        if (placingBlock) return;

        if (registry.typeFromBlock(clicked) != null
                || (clicked.getType() == Material.NOTE_BLOCK
                && clicked.getWorld().getName().startsWith("aetherium_"))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onNotePlay(NotePlayEvent event) {
        if (registry.typeFromBlock(event.getBlock()) != null) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPhysics(BlockPhysicsEvent event) {
        if (registry.typeFromBlock(event.getBlock()) != null) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(block -> registry.typeFromBlock(block) != null)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(block -> registry.typeFromBlock(block) != null)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> registry.typeFromBlock(block) != null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> registry.typeFromBlock(block) != null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBurn(BlockBurnEvent event) {
        if (registry.typeFromBlock(event.getBlock()) != null) event.setCancelled(true);
    }
}
