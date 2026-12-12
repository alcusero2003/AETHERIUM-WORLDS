package com.aetherium.worlds.paper.blocks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Instrument;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.inventory.ItemStack;

public enum AetheriumBlockType {
    CELESTIAL_SOIL("celestial_soil", "Tierra Celestial", ChatColor.AQUA, Instrument.FLUTE, 1, Material.DIRT),
    CELESTIAL_STONE("celestial_stone", "Piedra Celestial", ChatColor.WHITE, Instrument.CHIME, 2, Material.STONE),
    CELESTIAL_CRYSTAL("celestial_crystal", "Cristal Celestial", ChatColor.LIGHT_PURPLE, Instrument.BELL, 3, Material.AMETHYST_SHARD),
    AETHER_COPPER_ORE("aether_copper_ore", "Mena de Cobre Aetérico", ChatColor.GOLD, Instrument.BANJO, 4, Material.RAW_COPPER),
    AETHER_DIAMOND_ORE("aether_diamond_ore", "Mena de Diamante Aetérico", ChatColor.AQUA, Instrument.XYLOPHONE, 5, Material.DIAMOND),
    CELESTIAL_DEPTHSTONE("celestial_depthstone", "Piedra Abisal Celestial", ChatColor.GRAY, Instrument.PIANO, 11, Material.CALCITE),
    DRACONIC_SOIL("draconic_soil", "Tierra Dracónica", ChatColor.DARK_RED, Instrument.DIDGERIDOO, 6, Material.TERRACOTTA),
    DRACONIC_STONE("draconic_stone", "Piedra Dracónica", ChatColor.DARK_GRAY, Instrument.BASS_DRUM, 7, Material.BLACKSTONE),
    DRACONIC_CRYSTAL("draconic_crystal", "Cristal Dracónico", ChatColor.RED, Instrument.COW_BELL, 8, Material.MAGMA_CREAM),
    DRACONIC_GOLD_ORE("draconic_gold_ore", "Mena de Oro Dracónica", ChatColor.GOLD, Instrument.PLING, 9, Material.RAW_GOLD),
    DRACONIC_CORE_ORE("draconic_core_ore", "Mena del Núcleo Dracónico", ChatColor.RED, Instrument.IRON_XYLOPHONE, 10, Material.ANCIENT_DEBRIS),
    DRACONIC_DEPTHSTONE("draconic_depthstone", "Piedra Abisal Dracónica", ChatColor.DARK_RED, Instrument.GUITAR, 12, Material.NETHERRACK),
    DRACONIC_LANTERN("draconic_lantern", "Farol del Dragón Ancestral", ChatColor.GOLD, Instrument.SNARE_DRUM, 13, Material.BLAZE_ROD),
    DRACONIC_WALL_LAMP("draconic_wall_lamp", "Antorcha Cabeza de Dragón", ChatColor.RED, Instrument.STICKS, 14, Material.BLAZE_POWDER),
    DRACONIC_HEART_LAMP("draconic_heart_lamp", "Lámpara Corazón Dracónico", ChatColor.DARK_RED, Instrument.BIT, 15, Material.MAGMA_CREAM);

    private final String id;
    private final String displayName;
    private final ChatColor color;
    private final Instrument instrument;
    private final int note;
    private final Material drop;

    AetheriumBlockType(String id, String displayName, ChatColor color,
                       Instrument instrument, int note, Material drop) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.instrument = instrument;
        this.note = note;
        this.drop = drop;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public ChatColor color() { return color; }
    public Instrument instrument() { return instrument; }
    public int note() { return note; }
    /** Stable resource-pack model index for this custom block item. */
    public int itemModelData() { return 1001 + ordinal(); }
    public Material drop() { return drop; }
    public ItemStack vanillaDrop() { return new ItemStack(drop); }

    /** Canonical carrier state shared by generated terrain and placed block items. */
    public BlockData carrierData() {
        NoteBlock data = (NoteBlock) Bukkit.createBlockData(Material.NOTE_BLOCK);
        data.setInstrument(instrument);
        data.setNote(new org.bukkit.Note(note));
        data.setPowered(false);
        return data;
    }

    public static AetheriumBlockType fromCarrier(BlockData blockData) {
        if (!(blockData instanceof NoteBlock data)) return null;
        for (AetheriumBlockType type : values()) {
            if (type.instrument == data.getInstrument() && type.note == data.getNote().getId()) {
                return type;
            }
        }
        return null;
    }

    public static AetheriumBlockType byId(String id) {
        for (AetheriumBlockType type : values()) {
            if (type.id.equalsIgnoreCase(id)) return type;
        }
        return null;
    }

    public boolean isLamp() {
        return this == DRACONIC_LANTERN || this == DRACONIC_WALL_LAMP
                || this == DRACONIC_HEART_LAMP;
    }

    public boolean dropsResource() {
        return this == AETHER_COPPER_ORE || this == AETHER_DIAMOND_ORE
                || this == DRACONIC_GOLD_ORE || this == DRACONIC_CORE_ORE;
    }

    public boolean supportsFortune() {
        return this == AETHER_COPPER_ORE || this == AETHER_DIAMOND_ORE
                || this == DRACONIC_GOLD_ORE;
    }

    public boolean canHarvestWith(Material tool) {
        if (!dropsResource()) return true;
        int tier = switch (tool) {
            case WOODEN_PICKAXE, GOLDEN_PICKAXE -> 0;
            case STONE_PICKAXE -> 1;
            case IRON_PICKAXE -> 2;
            case DIAMOND_PICKAXE -> 3;
            case NETHERITE_PICKAXE -> 4;
            default -> -1;
        };
        int requiredTier = switch (this) {
            case AETHER_COPPER_ORE, DRACONIC_GOLD_ORE -> 1;
            case AETHER_DIAMOND_ORE -> 2;
            case DRACONIC_CORE_ORE -> 3;
            default -> 0;
        };
        return tier >= requiredTier;
    }
}
