package com.aetherium.worlds.paper.blocks;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Light;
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
        // 1.21.4 reads this value through the custom_model_data float list.
        // The resource pack maps 1001-1015 to the matching AETHERIUM block models.
        meta.setCustomModelData(type.itemModelData());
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
        if (!type.isLamp()) return;

        // Never replace an existing light or another block. The helper is only
        // created in an empty space, so removing it cannot erase a pre-existing light.
        Block lightBlock = block.getRelative(0, 1, 0);
        if (lightBlock.getType() != Material.AIR) return;

        Light light = (Light) org.bukkit.Bukkit.createBlockData(Material.LIGHT);
        light.setLevel(14);
        lightBlock.setBlockData(light, false);
    }

    public void removeLampLight(Block block, AetheriumBlockType type) {
        if (!type.isLamp()) return;
        Block lightBlock = block.getRelative(0, 1, 0);
        if (lightBlock.getBlockData() instanceof Light light && light.getLevel() == 14) {
            lightBlock.setType(Material.AIR, false);
        }
    }

    public AetheriumBlockType typeFromBlock(Block block) {
        return AetheriumBlockType.fromCarrier(block.getBlockData());
    }
}
