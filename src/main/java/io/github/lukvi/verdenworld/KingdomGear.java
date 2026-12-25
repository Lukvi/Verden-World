package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.item.VerdenBladeItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;

import java.util.List;
import java.util.Map;

/**
 * Armas e armaduras dos reinos. As cores seguem os livros (armadura dourada em Flerin, escura em Jord,
 * esverdeada em Nagdaar, espadas cruzadas na Legião); os valores são adaptações de gameplay.
 * As armas nomeadas não têm receita nem aparecem em baús, como Lumina e A Virtuosa.
 */
public final class KingdomGear {
    public static final Item OHIRUME = blade("ohirume", ToolMaterials.NETHERITE, 4, -2.7F, VerdenBladeItem.Power.FLASH, true);
    public static final Item DAGNUS = blade("dagnus", ToolMaterials.DIAMOND, 1, -1.4F, VerdenBladeItem.Power.RETURNING, true);
    public static final Item LEGION_SWORD = blade("legion_sword", ToolMaterials.IRON, 4, -2.5F, VerdenBladeItem.Power.NONE, false);
    public static final Item JORD_GREATSWORD = MedievalContent.item("jord_greatsword", new SwordItem(ToolMaterials.IRON,
            new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 6, -3.1F))));

    static {
        set("flerin", material("flerin", 2, 6, 5, 2, 18, 1.0F));
        set("jord", material("jord", 2, 7, 5, 2, 10, 1.5F));
        set("nagdaar", material("nagdaar", 2, 6, 4, 2, 7, 0.5F));
        RegistryEntry<ArmorMaterial> legion = material("legion", 3, 7, 6, 2, 10, 2.0F);
        piece("legion_chestplate", legion, ArmorItem.Type.CHESTPLATE);
        piece("legion_boots", legion, ArmorItem.Type.BOOTS);
    }

    private KingdomGear() { }

    /** Força o registro dos campos estáticos. */
    public static void register() { }

    private static Item blade(String path, ToolMaterial material, int damage, float speed,
                              VerdenBladeItem.Power power, boolean unique) {
        Item.Settings settings = new Item.Settings()
                .attributeModifiers(SwordItem.createAttributeModifiers(material, damage, speed));
        if (unique) settings.fireproof();
        return MedievalContent.item(path, new VerdenBladeItem(material, settings, power));
    }

    private static RegistryEntry<ArmorMaterial> material(String name, int head, int chest, int legs, int feet,
                                                         int enchantability, float toughness) {
        return Registry.registerReference(Registries.ARMOR_MATERIAL, VerdenWorldMod.id(name), new ArmorMaterial(
                Map.of(ArmorItem.Type.HELMET, head, ArmorItem.Type.CHESTPLATE, chest,
                        ArmorItem.Type.LEGGINGS, legs, ArmorItem.Type.BOOTS, feet),
                enchantability, SoundEvents.ITEM_ARMOR_EQUIP_IRON, () -> Ingredient.ofItems(Items.IRON_INGOT),
                List.of(new ArmorMaterial.Layer(VerdenWorldMod.id(name))), toughness, 0.0F));
    }

    private static void set(String name, RegistryEntry<ArmorMaterial> material) {
        piece(name + "_helmet", material, ArmorItem.Type.HELMET);
        piece(name + "_chestplate", material, ArmorItem.Type.CHESTPLATE);
        piece(name + "_leggings", material, ArmorItem.Type.LEGGINGS);
        piece(name + "_boots", material, ArmorItem.Type.BOOTS);
    }

    private static void piece(String path, RegistryEntry<ArmorMaterial> material, ArmorItem.Type type) {
        MedievalContent.item(path, new ArmorItem(material, type, new Item.Settings().maxDamage(type.getMaxDamage(22))));
    }
}
