package com.aetherium.worlds.paper.blocks;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

public final class AetheriumMaterialRegistry {
    private final NamespacedKey materialIdKey;
    private final NamespacedKey materialFormKey;
    private final Plugin plugin;

    public AetheriumMaterialRegistry(Plugin plugin) {
        this.plugin = plugin;
        this.materialIdKey = new NamespacedKey(plugin, "aetherium_material_id");
        this.materialFormKey = new NamespacedKey(plugin, "aetherium_material_form");
    }

    public ItemStack createRaw(AetheriumMaterialType type, int amount) {
        return create(type, "raw", type.rawName(), type.rawModelData(), amount);
    }

    public ItemStack createIngot(AetheriumMaterialType type, int amount) {
        return create(type, "ingot", type.ingotName(), type.ingotModelData(), amount);
    }

    private ItemStack create(AetheriumMaterialType type, String form, String name,
                             int modelData, int amount) {
        ItemStack item = new ItemStack(Material.PAPER, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(type.color() + name);
        meta.setCustomModelData(modelData);
        meta.setLore(List.of("§7Material exclusivo de AETHERIUM",
                "§8Familia: " + type.displayName(), "§8Forma: " + form));
        meta.getPersistentDataContainer().set(materialIdKey, PersistentDataType.STRING, type.id());
        meta.getPersistentDataContainer().set(materialFormKey, PersistentDataType.STRING, form);
        item.setItemMeta(meta);
        return item;
    }

    public void registerSmeltingRecipes() {
        for (AetheriumMaterialType type : AetheriumMaterialType.values()) {
            ItemStack raw = createRaw(type, 1);
            ItemStack ingot = createIngot(type, 1);
            NamespacedKey furnaceKey = new NamespacedKey(plugin, "smelt_" + type.id());
            NamespacedKey blastKey = new NamespacedKey(plugin, "blast_" + type.id());

            plugin.getServer().addRecipe(new FurnaceRecipe(furnaceKey, ingot,
                    new RecipeChoice.ExactChoice(raw), 1.0f, 200));
            plugin.getServer().addRecipe(new BlastingRecipe(blastKey, ingot,
                    new RecipeChoice.ExactChoice(raw), 1.0f, 100));
        }
    }

    public AetheriumMaterialType typeFromItem(ItemStack item, String requiredForm) {
        if (item == null || !item.hasItemMeta()) return null;
        var data = item.getItemMeta().getPersistentDataContainer();
        String id = data.get(materialIdKey, PersistentDataType.STRING);
        String form = data.get(materialFormKey, PersistentDataType.STRING);
        if (id == null || form == null || !form.equals(requiredForm)) return null;
        return AetheriumMaterialType.byId(id);
    }
}
