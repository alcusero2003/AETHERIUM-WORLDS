package com.aetherium.worlds.paper.generation;

import org.bukkit.Material;
import org.bukkit.block.Biome;

public enum WorldTheme {
    CELESTIAL(
            "celestial",
            "Islas Celestiales",
            Biome.PLAINS,
            Material.GRASS_BLOCK,
            Material.DIRT,
            Material.STONE,
            Material.CALCITE,
            Material.AMETHYST_BLOCK,
            Material.COPPER_ORE,
            Material.DIAMOND_ORE,
            Material.GLOWSTONE,
            Material.WATER
    ),
    DRACONIC(
            "draconic",
            "Islas Dracónicas",
            Biome.BADLANDS,
            Material.COARSE_DIRT,
            Material.TERRACOTTA,
            Material.BLACKSTONE,
            Material.NETHERRACK,
            Material.MAGMA_BLOCK,
            Material.GOLD_ORE,
            Material.ANCIENT_DEBRIS,
            Material.SHROOMLIGHT,
            Material.LAVA
    );

    private final String id;
    private final String displayName;
    private final Biome biome;
    private final Material surface;
    private final Material soil;
    private final Material stone;
    private final Material deepStone;
    private final Material crystal;
    private final Material commonOre;
    private final Material rareOre;
    private final Material luminous;
    private final Material fluid;

    WorldTheme(String id, String displayName, Biome biome, Material surface, Material soil,
               Material stone, Material deepStone, Material crystal, Material commonOre,
               Material rareOre, Material luminous, Material fluid) {
        this.id = id;
        this.displayName = displayName;
        this.biome = biome;
        this.surface = surface;
        this.soil = soil;
        this.stone = stone;
        this.deepStone = deepStone;
        this.crystal = crystal;
        this.commonOre = commonOre;
        this.rareOre = rareOre;
        this.luminous = luminous;
        this.fluid = fluid;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public Biome biome() { return biome; }
    public Material surface() { return surface; }
    public Material soil() { return soil; }
    public Material stone() { return stone; }
    public Material deepStone() { return deepStone; }
    public Material crystal() { return crystal; }
    public Material commonOre() { return commonOre; }
    public Material rareOre() { return rareOre; }
    public Material luminous() { return luminous; }
    public Material fluid() { return fluid; }

    public static WorldTheme fromId(String id) {
        for (WorldTheme theme : values()) {
            if (theme.id.equalsIgnoreCase(id)) return theme;
        }
        return null;
    }
}
