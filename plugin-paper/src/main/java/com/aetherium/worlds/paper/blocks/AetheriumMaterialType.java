package com.aetherium.worlds.paper.blocks;

import org.bukkit.ChatColor;

/** Four original AETHERIUM alloys, each tied to one world and one ore vein. */
public enum AetheriumMaterialType {
    AURALITA("auralita", "Auralita", "Auralita en bruto", "Lingote de Auralita",
            ChatColor.AQUA, AetheriumBlockType.AETHER_COPPER_ORE, 2001),
    NEBULARIS("nebularis", "Nébularis", "Nébularis en bruto", "Lingote de Nébularis",
            ChatColor.LIGHT_PURPLE, AetheriumBlockType.AETHER_DIAMOND_ORE, 2003),
    VULKARITA("vulkarita", "Vulkarita", "Vulkarita en bruto", "Lingote de Vulkarita",
            ChatColor.GOLD, AetheriumBlockType.DRACONIC_GOLD_ORE, 2005),
    DRACONITA("draconita", "Draconita", "Draconita en bruto", "Lingote de Draconita",
            ChatColor.DARK_RED, AetheriumBlockType.DRACONIC_CORE_ORE, 2007);

    private final String id;
    private final String name;
    private final String rawName;
    private final String ingotName;
    private final ChatColor color;
    private final AetheriumBlockType ore;
    private final int modelBase;

    AetheriumMaterialType(String id, String name, String rawName, String ingotName,
                          ChatColor color, AetheriumBlockType ore, int modelBase) {
        this.id = id;
        this.name = name;
        this.rawName = rawName;
        this.ingotName = ingotName;
        this.color = color;
        this.ore = ore;
        this.modelBase = modelBase;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String rawName() { return rawName; }
    public String ingotName() { return ingotName; }
    public ChatColor color() { return color; }
    public AetheriumBlockType ore() { return ore; }
    public int rawModelData() { return modelBase; }
    public int ingotModelData() { return modelBase + 1; }

    public static AetheriumMaterialType byId(String id) {
        for (AetheriumMaterialType type : values()) {
            if (type.id.equalsIgnoreCase(id)) return type;
        }
        return null;
    }
}
