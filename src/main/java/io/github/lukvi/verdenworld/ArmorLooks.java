package io.github.lukvi.verdenworld;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.List;
import java.util.Map;

/**
 * Armaduras de viajante, guarda e placas com textura própria quando vestidas. Proteção, encantabilidade
 * e conserto são os do couro, da malha e do ferro, como antes.
 */
final class ArmorLooks {
    static final RegistryEntry<ArmorMaterial> TRAVELER = material("traveler", 1, 3, 2, 1, 15,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, Items.LEATHER);
    static final RegistryEntry<ArmorMaterial> GUARD = material("guard", 2, 5, 4, 1, 12,
            SoundEvents.ITEM_ARMOR_EQUIP_CHAIN, Items.IRON_INGOT);
    static final RegistryEntry<ArmorMaterial> PLATE = material("plate", 2, 6, 5, 2, 9,
            SoundEvents.ITEM_ARMOR_EQUIP_IRON, Items.IRON_INGOT);

    private ArmorLooks() { }

    static Item piece(RegistryEntry<ArmorMaterial> material, ArmorItem.Type type) {
        return new ArmorItem(material, type, new Item.Settings());
    }

    private static RegistryEntry<ArmorMaterial> material(String name, int head, int chest, int legs, int feet,
                                                         int enchantability, RegistryEntry<SoundEvent> sound, Item repair) {
        return Registry.registerReference(Registries.ARMOR_MATERIAL, VerdenWorldMod.id(name), new ArmorMaterial(
                Map.of(ArmorItem.Type.HELMET, head, ArmorItem.Type.CHESTPLATE, chest,
                        ArmorItem.Type.LEGGINGS, legs, ArmorItem.Type.BOOTS, feet),
                enchantability, sound, () -> Ingredient.ofItems(repair),
                List.of(new ArmorMaterial.Layer(VerdenWorldMod.id(name))), 0.0F, 0.0F));
    }
}
