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

    public void place(Block block, AetheriumBlockType type, boolean hanging) {
        block.setBlockData(type.carrierData(hanging), false);
        if (!type.emitsLight()) return;

        // A floor-mounted light illuminates the cell above; a hanging dragon lamp illuminates
        // the cell below. Never overwrite an existing block or light source.
        Block lightBlock = lampLightBlock(block, hanging);
        if (lightBlock.getType() != Material.AIR) return;

        Light light = (Light) org.bukkit.Bukkit.createBlockData(Material.LIGHT);
        light.setLevel(14);
        lightBlock.setBlockData(light, false);
    }

    public void place(Block block, AetheriumBlockType type) {
        place(block, type, false);
    }

    public void removeLampLight(Block block, AetheriumBlockType type) {
        if (!type.emitsLight()) return;
        boolean hanging = type.isLamp()
                && block.getBlockData() instanceof org.bukkit.block.data.type.NoteBlock note
                && note.isPowered();
        Block lightBlock = lampLightBlock(block, hanging);
        if (!(lightBlock.getBlockData() instanceof Light light) || light.getLevel() != 14) return;

        // Two nearby fixtures can share the same auxiliary light cell.
        // Keep it while another AETHERIUM light source still illuminates that cell.
        boolean shared = java.util.stream.Stream.of(
                lightBlock.getRelative(0, -1, 0),
                lightBlock.getRelative(0, 1, 0))
                .anyMatch(source -> {
                    AetheriumBlockType other = typeFromBlock(source);
                    if (other == null || !other.emitsLight()) return false;
                    boolean otherHanging = other.isLamp()
                            && source.getBlockData() instanceof org.bukkit.block.data.type.NoteBlock note
                            && note.isPowered();
                    return lampLightBlock(source, otherHanging).equals(lightBlock);
                });
        if (!shared) lightBlock.setType(Material.AIR, false);
    }

    private Block lampLightBlock(Block block, boolean hanging) {
        return block.getRelative(0, hanging ? -1 : 1, 0);
    }

    /**
     * AETHERIUM blocks use reserved Note Block states only inside AETHERIUM worlds.
     * Vanilla Note Blocks in every other world must remain ordinary vanilla blocks,
     * even when their instrument/note happen to match one of our carrier states.
     */
    public AetheriumBlockType typeFromBlock(Block block) {
        if (block == null || block.getWorld() == null) return null;
        String worldName = block.getWorld().getName();
        if (worldName == null || !worldName.toLowerCase(java.util.Locale.ROOT)
                .startsWith("aetherium_")) {
            return null;
        }
        return AetheriumBlockType.fromCarrier(block.getBlockData());
    }
}
