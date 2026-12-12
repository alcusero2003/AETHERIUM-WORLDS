package com.aetherium.worlds.paper.blocks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Instrument;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.NoteBlock;

public enum AetheriumBlockType {
    CELESTIAL_SOIL("celestial_soil", "Tierra Celestial", ChatColor.AQUA, Instrument.FLUTE, 1, null),
    CELESTIAL_STONE("celestial_stone", "Piedra Celestial", ChatColor.WHITE, Instrument.CHIME, 2, null),
    CELESTIAL_CRYSTAL("celestial_crystal", "Cristal Celestial", ChatColor.LIGHT_PURPLE, Instrument.BELL, 3, null),
    AETHER_COPPER_ORE("aether_copper_ore", "Mena de Auralita", ChatColor.AQUA, Instrument.BANJO, 4, AetheriumMaterialType.AURALITA),
    AETHER_DIAMOND_ORE("aether_diamond_ore", "Mena de Nébularis", ChatColor.LIGHT_PURPLE, Instrument.XYLOPHONE, 5, AetheriumMaterialType.NEBULARIS),
    CELESTIAL_DEPTHSTONE("celestial_depthstone", "Piedra Abisal Celestial", ChatColor.GRAY, Instrument.PIANO, 11, null),
    DRACONIC_SOIL("draconic_soil", "Tierra Dracónica", ChatColor.DARK_RED, Instrument.DIDGERIDOO, 6, null),
    DRACONIC_STONE("draconic_stone", "Piedra Dracónica", ChatColor.DARK_GRAY, Instrument.BASS_DRUM, 7, null),
    DRACONIC_CRYSTAL("draconic_crystal", "Cristal Dracónico", ChatColor.RED, Instrument.COW_BELL, 8, null),
    DRACONIC_GOLD_ORE("draconic_gold_ore", "Mena de Vulkarita", ChatColor.GOLD, Instrument.PLING, 9, AetheriumMaterialType.VULKARITA),
    DRACONIC_CORE_ORE("draconic_core_ore", "Mena de Draconita", ChatColor.RED, Instrument.IRON_XYLOPHONE, 10, AetheriumMaterialType.DRACONITA),
    DRACONIC_DEPTHSTONE("draconic_depthstone", "Piedra Abisal Dracónica", ChatColor.DARK_RED, Instrument.GUITAR, 12, null),
    DRACONIC_LANTERN("draconic_lantern", "Farol del Dragón Ancestral", ChatColor.GOLD, Instrument.SNARE_DRUM, 13, null),
    DRACONIC_WALL_LAMP("draconic_wall_lamp", "Antorcha Cabeza de Dragón", ChatColor.RED, Instrument.STICKS, 14, null),
    DRACONIC_HEART_LAMP("draconic_heart_lamp", "Lámpara Corazón Dracónico", ChatColor.DARK_RED, Instrument.BIT, 15, null),
    CELESTIAL_MARBLE_BRICKS("celestial_marble_bricks", "Ladrillos de Mármol Celestial", ChatColor.AQUA, Instrument.PIANO, 16, null),
    CELESTIAL_RUNIC_PILLAR("celestial_runic_pillar", "Pilar Rúnico Celestial", ChatColor.AQUA, Instrument.GUITAR, 17, null),
    CELESTIAL_JADE_PEDESTAL("celestial_jade_pedestal", "Pedestal de Jade Celestial", ChatColor.AQUA, Instrument.BELL, 18, null),
    CELESTIAL_SKY_LANTERN("celestial_sky_lantern", "Farol de los Cielos", ChatColor.AQUA, Instrument.FLUTE, 19, null),
    DRACONIC_BASALT_BRICKS("draconic_basalt_bricks", "Ladrillos de Basalto Dracónico", ChatColor.GOLD, Instrument.DIDGERIDOO, 20, null),
    DRACONIC_OBSIDIAN_TILES("draconic_obsidian_tiles", "Losas de Obsidiana Dracónica", ChatColor.GOLD, Instrument.BASS_DRUM, 21, null),
    DRACONIC_SCALE_PILLAR("draconic_scale_pillar", "Pilar de Escamas Dracónicas", ChatColor.GOLD, Instrument.COW_BELL, 22, null),
    DRACONIC_EMBER_BRAZIER("draconic_ember_brazier", "Brasero de Brasas Dracónicas", ChatColor.GOLD, Instrument.PLING, 23, null),
    CELESTIAL_NIMBUS_LOG("celestial_nimbus_log", "Tronco del Árbol Nimbo", ChatColor.AQUA, Instrument.PIANO, 24, null),
    CELESTIAL_NIMBUS_LEAVES("celestial_nimbus_leaves", "Hojas del Árbol Nimbo", ChatColor.WHITE, Instrument.PIANO, 23, null),
    DRACONIC_EMBERWOOD_LOG("draconic_emberwood_log", "Tronco del Árbol Brasaférrea", ChatColor.DARK_RED, Instrument.BASS_DRUM, 24, null),
    DRACONIC_EMBERWOOD_LEAVES("draconic_emberwood_leaves", "Hojas del Árbol Brasaférrea", ChatColor.RED, Instrument.BASS_DRUM, 23, null);

    private final String id;
    private final String displayName;
    private final ChatColor color;
    private final Instrument instrument;
    private final int note;
    private final AetheriumMaterialType material;

    AetheriumBlockType(String id, String displayName, ChatColor color,
                       Instrument instrument, int note, AetheriumMaterialType material) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.instrument = instrument;
        this.note = note;
        this.material = material;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public ChatColor color() { return color; }
    public Instrument instrument() { return instrument; }
    public int note() { return note; }
    public int itemModelData() { return 1001 + ordinal(); }
    public AetheriumMaterialType material() { return material; }

    public BlockData carrierData() {
        return carrierData(false);
    }

    /**
     * The Note Block powered state is reserved as a visual orientation bit:
     * false = mounted on a floor; true = suspended from the block above.
     * The server still owns placement and block identity.
     */
    public BlockData carrierData(boolean hanging) {
        NoteBlock data = (NoteBlock) Bukkit.createBlockData(org.bukkit.Material.NOTE_BLOCK);
        data.setInstrument(instrument);
        data.setNote(new org.bukkit.Note(note));
        data.setPowered(hanging);
        return data;
    }

    public static AetheriumBlockType fromCarrier(BlockData blockData) {
        if (!(blockData instanceof NoteBlock data)) return null;
        for (AetheriumBlockType type : values()) {
            if (type.instrument == data.getInstrument() && type.note == data.getNote().getId()) return type;
        }
        return null;
    }

    public static AetheriumBlockType byId(String id) {
        for (AetheriumBlockType type : values()) {
            if (type.id.equalsIgnoreCase(id)) return type;
        }
        return null;
    }

    /** Existing dragon lamps retain their hanging-placement behavior. */
    public boolean isLamp() {
        return this == DRACONIC_LANTERN || this == DRACONIC_WALL_LAMP
                || this == DRACONIC_HEART_LAMP;
    }

    /** Decorative light sources also include the new celestial lantern and draconic brazier. */
    public boolean emitsLight() {
        return isLamp() || this == CELESTIAL_SKY_LANTERN || this == DRACONIC_EMBER_BRAZIER;
    }

    public boolean dropsResource() { return material != null; }
    public boolean supportsFortune() { return material != AetheriumMaterialType.DRACONITA && material != null; }

    /** Every AETHERIUM ore is an endgame deposit: netherite pickaxe is mandatory. */
    public boolean canHarvestWith(org.bukkit.Material tool) {
        return tool == org.bukkit.Material.NETHERITE_PICKAXE;
    }
}
