package com.aetherium.worlds.paper.blocks;

import org.bukkit.GameMode;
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
    private final AetheriumMaterialRegistry materials;

    public CustomBlockListener(AetheriumBlockRegistry registry, AetheriumMaterialRegistry materials) {
        this.registry = registry;
        this.materials = materials;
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

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE\n                && type.dropsResource() && !type.canHarvestWith(tool.getType())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cEsta mena es demasiado resistente. Necesitas un pico de netherite.");
            return;
        }

        registry.removeLampLight(block, type);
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
