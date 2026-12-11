package com.aetherium.worlds.paper.blocks;

import org.bukkit.GameMode;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.Material;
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

    public CustomBlockListener(AetheriumBlockRegistry registry) {
        this.registry = registry;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        AetheriumBlockType type = registry.typeFromItem(event.getItemInHand());
        if (type == null) return;
        registry.place(event.getBlockPlaced(), type);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        AetheriumBlockType type = registry.typeFromBlock(block);
        if (type == null) return;

        registry.removeLampLight(block, type);
        event.setDropItems(false);
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
            if (!type.canHarvestWith(tool.getType())) {
                return;
            }
            boolean silkTouch = tool.containsEnchantment(Enchantment.SILK_TOUCH);
            ItemStack drop;

            if (type.dropsResource() && !silkTouch) {
                int amount = 1;
                int fortune = tool.getEnchantmentLevel(Enchantment.FORTUNE);
                if (type.supportsFortune() && fortune > 0) {
                    amount += Math.max(0, ThreadLocalRandom.current().nextInt(fortune + 2) - 1);
                }
                drop = new ItemStack(type.drop(), amount);
            } else {
                // Silk Touch preserves the custom ore block and its AETHERIUM identity.
                drop = registry.createItem(type);
            }
            block.getWorld().dropItemNaturally(block.getLocation(), drop);
        }
    }
    // Note Blocks are only carrier states for AETHERIUM blocks. Prevent players
    // from retuning them and prevent physics updates from changing their identity.
    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked != null && (registry.typeFromBlock(clicked) != null
                || (clicked.getType() == Material.NOTE_BLOCK
                && clicked.getWorld().getName().startsWith("aetherium_")))) {
            // Prevent players from tuning a vanilla Note Block into a reserved
            // AETHERIUM carrier state inside either custom world.
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onNotePlay(NotePlayEvent event) {
        if (registry.typeFromBlock(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPhysics(BlockPhysicsEvent event) {
        if (registry.typeFromBlock(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(block -> registry.typeFromBlock(block) != null)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(block -> registry.typeFromBlock(block) != null)) {
            event.setCancelled(true);
        }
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
        if (registry.typeFromBlock(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

}
