package com.aetherium.worlds.paper.blocks;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class AetheriumBlockRegistry {
    private final NamespacedKey itemIdKey;

    public AetheriumBlockRegistry(Plugin plugin) {
        this.itemIdKey = new NamespacedKey(plugin, "custom_block_id");
    }

    public ItemStack createItem(AetheriumBlockType type) {
        ItemStack item = new ItemStack(Material.NOTE_BLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(type.color() + type.displayName());
        meta.setLore(java.util.List.of("§7Bloque de AETHERIUM", "§8ID: " + type.id()));
        meta.getPersistentDataContainer().set(itemIdKey, PersistentDataType.STRING, type.id());
        item.setItemMeta(meta);
        return item;
    }

    public AetheriumBlockType typeFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer()
                .get(itemIdKey, PersistentDataType.STRING);
        return id == null ? null : AetheriumBlockType.byId(id);
    }

    public void place(Block block, AetheriumBlockType type) {
        block.setBlockData(type.carrierData(), false);
    }

    public AetheriumBlockType typeFromBlock(Block block) {
        return AetheriumBlockType.fromCarrier(block.getBlockData());
    }
}
