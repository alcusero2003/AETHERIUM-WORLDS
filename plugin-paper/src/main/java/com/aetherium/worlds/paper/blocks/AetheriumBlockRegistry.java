package com.aetherium.worlds.paper.blocks;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;

public final class AetheriumBlockRegistry {
    private final NamespacedKey itemIdKey;
    private final Map<String, AetheriumBlockType> byState = new HashMap<>();

    public AetheriumBlockRegistry(Plugin plugin) {
        this.itemIdKey = new NamespacedKey(plugin, "custom_block_id");
        for (AetheriumBlockType type : AetheriumBlockType.values()) {
            byState.put(stateKey(type.instrument(), type.note()), type);
        }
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
        NoteBlock data = (NoteBlock) Bukkit.createBlockData(Material.NOTE_BLOCK);
        data.setInstrument(type.instrument());
        data.setNote(new org.bukkit.Note(type.note()));
        data.setPowered(false);
        block.setBlockData(data, false);
    }

    public AetheriumBlockType typeFromBlock(Block block) {
        if (!(block.getBlockData() instanceof NoteBlock data)) return null;
        if (data.isPowered()) return null;
        return byState.get(stateKey(data.getInstrument(), data.getNote().getId()));
    }

    private String stateKey(org.bukkit.Instrument instrument, int note) {
        return instrument.name() + ":" + note;
    }
}
