package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.Comparator;

/**
 * Aba do criativo com tudo o que o mod registra, em ordem de categoria.
 * A lista é montada quando a tela abre, então itens novos entram sozinhos.
 */
public final class CreativeCatalog {
    private CreativeCatalog() { }

    public static void register() {
        MentorService.egg("habitante_spawn_egg", VerdenWorldMod.RESIDENT, 0x8a6a48, 0xd8b48c);
        Registry.register(Registries.ITEM_GROUP, VerdenWorldMod.id("tudo"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.verden_world.tudo"))
                .icon(() -> new ItemStack(Registries.ITEM.get(VerdenWorldMod.id("habitante_spawn_egg"))))
                .entries((context, entries) -> Registries.ITEM.stream()
                        .filter(item -> Registries.ITEM.getId(item).getNamespace().equals("verden_world"))
                        .sorted(Comparator.<Item>comparingInt(CreativeCatalog::category)
                                .thenComparing(item -> Registries.ITEM.getId(item).getPath()))
                        .forEach(entries::add))
                .build());
    }

    /** Armas, ferramentas, armaduras, comida, outros, blocos e por último os ovos. */
    private static int category(Item item) {
        if (item instanceof SwordItem || item instanceof RangedWeaponItem || item instanceof TridentItem) return 0;
        if (item instanceof ToolItem) return 1;
        if (item instanceof ArmorItem) return 2;
        if (item.getComponents().contains(DataComponentTypes.FOOD)) return 3;
        if (item instanceof SpawnEggItem) return 6;
        if (item instanceof BlockItem) return 5;
        return 4;
    }
}
