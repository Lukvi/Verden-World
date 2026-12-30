package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Clothing {
    private static final List<ClothingItem> SIMPLE = new ArrayList<>(), FINE = new ArrayList<>();

    private Clothing() { }

    static List<ClothingItem> pieces(boolean fine) { return fine ? FINE : SIMPLE; }

    public static void register() {
        String[] regions = {"flerin", "jord", "veroogh", "nagdaar"};
        int[] warmth = {-1, 1, 2, 1};
        for (int i = 0; i < regions.length; i++) {
            suit(regions[i] + "_simples", warmth[i], SIMPLE);
            suit(regions[i] + "_fina", warmth[i] < 0 ? -2 : warmth[i] + 1, FINE);
        }
        for (String name : new String[] {"cantil", "garrafa_termica"})
            Registry.register(Registries.ITEM, VerdenWorldMod.id(name),
                    new FlaskItem(new Item.Settings().maxDamage(7), name.equals("garrafa_termica")));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            SIMPLE.forEach(entries::add);
            FINE.forEach(entries::add);
            entries.add(Registries.ITEM.get(VerdenWorldMod.id("cantil")));
            entries.add(Registries.ITEM.get(VerdenWorldMod.id("garrafa_termica")));
        });
        Registry.register(Registries.ITEM, VerdenWorldMod.id("cha_druida"), new TeaItem(new Item.Settings().maxCount(16)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK)
                .register(entries -> entries.add(Registries.ITEM.get(VerdenWorldMod.id("cha_druida"))));
        ClimateService.register();
    }

    private static void suit(String name, int warmth, List<ClothingItem> list) {
        // Sob medida: dura o triplo e protege um pouco mais.
        boolean fine = list == FINE;
        int durability = fine ? 30 : 10, extra = fine ? 1 : 0;
        RegistryEntry<ArmorMaterial> material = Registry.registerReference(Registries.ARMOR_MATERIAL,
                VerdenWorldMod.id("roupa_" + name), new ArmorMaterial(
                Map.of(ArmorItem.Type.HELMET, extra, ArmorItem.Type.CHESTPLATE, 1 + extra,
                        ArmorItem.Type.LEGGINGS, 1 + extra, ArmorItem.Type.BOOTS, extra),
                10, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, () -> Ingredient.ofItems(Items.WHITE_WOOL),
                fine ? List.of(new ArmorMaterial.Layer(VerdenWorldMod.id("roupa_" + name)),
                        new ArmorMaterial.Layer(VerdenWorldMod.id("roupa_cor"), "", true))
                        : List.of(new ArmorMaterial.Layer(VerdenWorldMod.id("roupa_" + name))), 0.0F, 0.0F));
        for (ArmorItem.Type type : new ArmorItem.Type[] {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
                ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) {
            ClothingItem item = new ClothingItem(material, type,
                    fine ? new Item.Settings().maxDamage(type.getMaxDamage(durability))
                            .component(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xE2B446, false))
                            : new Item.Settings().maxDamage(type.getMaxDamage(durability)), warmth);
            Registry.register(Registries.ITEM, VerdenWorldMod.id("roupa_" + name + "_" + type.getName()), item);
            list.add(item);
        }
    }
}
