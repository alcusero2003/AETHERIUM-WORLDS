package com.aetherium.worlds.paper.tools;

import com.aetherium.worlds.paper.blocks.AetheriumMaterialType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

/** Server-side definitions for the four AETHERIUM tool families. */
public enum AetheriumToolType {
    AURALITA_PICKAXE("auralita", AetheriumMaterialType.AURALITA, ToolKind.PICKAXE, 3001, 7, 5, 3, 0, 0),
    AURALITA_AXE("auralita", AetheriumMaterialType.AURALITA, ToolKind.AXE, 3002, 6, 5, 0, 0, 0),
    AURALITA_SHOVEL("auralita", AetheriumMaterialType.AURALITA, ToolKind.SHOVEL, 3003, 7, 5, 0, 0, 0),
    AURALITA_HOE("auralita", AetheriumMaterialType.AURALITA, ToolKind.HOE, 3004, 7, 5, 0, 0, 0),
    AURALITA_SWORD("auralita", AetheriumMaterialType.AURALITA, ToolKind.SWORD, 3005, 0, 5, 0, 6, 0),

    NEBULARIS_PICKAXE("nebularis", AetheriumMaterialType.NEBULARIS, ToolKind.PICKAXE, 3006, 6, 8, 2, 0, 0),
    NEBULARIS_AXE("nebularis", AetheriumMaterialType.NEBULARIS, ToolKind.AXE, 3007, 6, 8, 0, 0, 0),
    NEBULARIS_SHOVEL("nebularis", AetheriumMaterialType.NEBULARIS, ToolKind.SHOVEL, 3008, 6, 8, 0, 0, 0),
    NEBULARIS_HOE("nebularis", AetheriumMaterialType.NEBULARIS, ToolKind.HOE, 3009, 6, 8, 0, 0, 0),
    NEBULARIS_SWORD("nebularis", AetheriumMaterialType.NEBULARIS, ToolKind.SWORD, 3010, 0, 8, 0, 7, 0),

    VULKARITA_PICKAXE("vulkarita", AetheriumMaterialType.VULKARITA, ToolKind.PICKAXE, 3011, 6, 6, 1, 0, 0),
    VULKARITA_AXE("vulkarita", AetheriumMaterialType.VULKARITA, ToolKind.AXE, 3012, 6, 6, 0, 7, 2),
    VULKARITA_SHOVEL("vulkarita", AetheriumMaterialType.VULKARITA, ToolKind.SHOVEL, 3013, 6, 6, 0, 0, 0),
    VULKARITA_HOE("vulkarita", AetheriumMaterialType.VULKARITA, ToolKind.HOE, 3014, 6, 6, 0, 0, 0),
    VULKARITA_SWORD("vulkarita", AetheriumMaterialType.VULKARITA, ToolKind.SWORD, 3015, 0, 6, 0, 8, 2),

    DRACONITA_PICKAXE("draconita", AetheriumMaterialType.DRACONITA, ToolKind.PICKAXE, 3016, 8, 9, 3, 0, 0),
    DRACONITA_AXE("draconita", AetheriumMaterialType.DRACONITA, ToolKind.AXE, 3017, 7, 9, 0, 9, 2),
    DRACONITA_SHOVEL("draconita", AetheriumMaterialType.DRACONITA, ToolKind.SHOVEL, 3018, 8, 9, 0, 0, 0),
    DRACONITA_HOE("draconita", AetheriumMaterialType.DRACONITA, ToolKind.HOE, 3019, 8, 9, 0, 0, 0),
    DRACONITA_SWORD("draconita", AetheriumMaterialType.DRACONITA, ToolKind.SWORD, 3020, 0, 9, 0, 10, 2);

    public enum ToolKind {
        PICKAXE("pico", "Pico"), AXE("hacha", "Hacha"), SHOVEL("pala", "Pala"),
        HOE("azada", "Azada"), SWORD("espada", "Espada");
        private final String id;
        private final String displayName;
        ToolKind(String id, String displayName) { this.id = id; this.displayName = displayName; }
        public String id() { return id; }
        public String displayName() { return displayName; }
        public Material baseMaterial() {
            return switch (this) {
                case PICKAXE -> Material.NETHERITE_PICKAXE;
                case AXE -> Material.NETHERITE_AXE;
                case SHOVEL -> Material.NETHERITE_SHOVEL;
                case HOE -> Material.NETHERITE_HOE;
                case SWORD -> Material.NETHERITE_SWORD;
            };
        }
        public static ToolKind byId(String id) {
            for (ToolKind kind : values()) if (kind.id.equalsIgnoreCase(id)) return kind;
            return null;
        }
    }

    private final String materialId;
    private final AetheriumMaterialType material;
    private final ToolKind kind;
    private final int modelData;
    private final int efficiency;
    private final int unbreaking;
    private final int fortune;
    private final int sharpness;
    private final int fireAspect;

    AetheriumToolType(String materialId, AetheriumMaterialType material, ToolKind kind,
                      int modelData, int efficiency, int unbreaking, int fortune,
                      int sharpness, int fireAspect) {
        this.materialId = materialId;
        this.material = material;
        this.kind = kind;
        this.modelData = modelData;
        this.efficiency = efficiency;
        this.unbreaking = unbreaking;
        this.fortune = fortune;
        this.sharpness = sharpness;
        this.fireAspect = fireAspect;
    }

    public String id() { return materialId + "_" + kind.id(); }
    public String materialId() { return materialId; }
    public AetheriumMaterialType material() { return material; }
    public ToolKind kind() { return kind; }
    public int modelData() { return modelData; }
    public int efficiency() { return efficiency; }
    public int unbreaking() { return unbreaking; }
    public int fortune() { return fortune; }
    public int sharpness() { return sharpness; }
    public int fireAspect() { return fireAspect; }
    public ChatColor color() { return material.color(); }
    public String displayName() { return kind.displayName() + " de " + material.displayName(); }
    public Material baseMaterial() { return kind.baseMaterial(); }

    public static AetheriumToolType byId(String id) {
        for (AetheriumToolType type : values()) if (type.id().equalsIgnoreCase(id)) return type;
        return null;
    }
}
