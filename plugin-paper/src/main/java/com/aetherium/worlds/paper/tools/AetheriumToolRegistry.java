package com.aetherium.worlds.paper.tools;

import com.aetherium.worlds.paper.blocks.AetheriumMaterialRegistry;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public final class AetheriumToolRegistry {
    private final Plugin plugin;
    private final NamespacedKey toolIdKey;
    private final AetheriumMaterialRegistry materials;

    public AetheriumToolRegistry(Plugin plugin, AetheriumMaterialRegistry materials) {
        this.plugin = plugin;
        this.materials = materials;
        this.toolIdKey = new NamespacedKey(plugin, "aetherium_tool_id");
    }

    public ItemStack createItem(AetheriumToolType type) {
        ItemStack item = new ItemStack(type.baseMaterial());
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(type.color() + "§l" + type.displayName());
        meta.setCustomModelData(type.modelData());
        List<String> lore = new ArrayList<>();
        lore.add("§7Herramienta de AETHERIUM");
        lore.add("§8Material: " + type.material().displayName());
        lore.add("§8Categoría: " + type.kind().displayName());
        if (type.efficiency() > 0) lore.add("§bEficiencia " + type.efficiency());
        if (type.unbreaking() > 0) lore.add("§aIrrompibilidad " + type.unbreaking());
        if (type.fortune() > 0) lore.add("§dFortuna " + type.fortune());
        if (type.sharpness() > 0) lore.add("§cFilo " + type.sharpness());
        if (type.fireAspect() > 0) lore.add("§6Aspecto ígneo " + type.fireAspect());
        lore.add("§8Fabricada con 4 lingotes de " + type.material().displayName());
        meta.setLore(lore);
        meta.getPersistentDataContainer().set(toolIdKey, PersistentDataType.STRING, type.id());
        addEnchant(meta, Enchantment.DURABILITY, type.unbreaking());
        addEnchant(meta, Enchantment.DIG_SPEED, type.efficiency());
        addEnchant(meta, Enchantment.LOOT_BONUS_BLOCKS, type.fortune());
        addEnchant(meta, Enchantment.DAMAGE_ALL, type.sharpness());
        addEnchant(meta, Enchantment.FIRE_ASPECT, type.fireAspect());
        item.setItemMeta(meta);
        return item;
    }

    private void addEnchant(ItemMeta meta, Enchantment enchantment, int level) {
        if (level > 0) meta.addEnchant(enchantment, level, true);
    }

    public AetheriumToolType typeFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer()
                .get(toolIdKey, PersistentDataType.STRING);
        return id == null ? null : AetheriumToolType.byId(id);
    }

    public void registerRecipes() {
        for (AetheriumToolType type : AetheriumToolType.values()) {
            NamespacedKey key = new NamespacedKey(plugin, "forge_" + type.id());
            ShapelessRecipe recipe = new ShapelessRecipe(key, createItem(type));
            recipe.addIngredient(type.baseMaterial());
            ItemStack ingot = materials.createIngot(type.material(), 1);
            for (int i = 0; i < 4; i++) recipe.addIngredient(new org.bukkit.inventory.RecipeChoice.ExactChoice(ingot));
            plugin.getServer().addRecipe(recipe);
        }
    }
}
