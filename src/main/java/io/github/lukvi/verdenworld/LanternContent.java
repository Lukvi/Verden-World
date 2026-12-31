package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.item.SkyLanternItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

/** Registro da lanterna celeste. */
public final class LanternContent {
    public static final Item SKY_LANTERN = new SkyLanternItem(new Item.Settings().maxCount(16));

    private LanternContent() { }

    public static void register() {
        Registry.register(Registries.ITEM, VerdenWorldMod.id("lanterna_celeste"), SKY_LANTERN);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(SKY_LANTERN));
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, VerdenWorldMod.id("verden")))
                .register(entries -> entries.add(SKY_LANTERN));
    }
}
