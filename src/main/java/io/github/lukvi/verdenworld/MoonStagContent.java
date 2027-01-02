package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.entity.MoonStagEntity;
import io.github.lukvi.verdenworld.event.MoonStagService;
import io.github.lukvi.verdenworld.item.MoonAntlerItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Rarity;

/** O Cervo de Luar e o galho que ele deixa. Criatura nova do mod, não vem dos livros. */
public final class MoonStagContent {
    private MoonStagContent() { }

    public static final EntityType<MoonStagEntity> MOON_STAG = Registry.register(Registries.ENTITY_TYPE,
            VerdenWorldMod.id("cervo_de_luar"), EntityType.Builder
                    .<MoonStagEntity>create(MoonStagEntity::new, SpawnGroup.MISC)
                    .dimensions(1.3F, 2.3F).build("cervo_de_luar"));

    public static final Item MOON_ANTLER = new MoonAntlerItem(
            new Item.Settings().maxCount(1).rarity(Rarity.EPIC));

    public static void register() {
        FabricDefaultAttributeRegistry.register(MOON_STAG, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.25));
        Registry.register(Registries.ITEM, VerdenWorldMod.id("galho_de_luar"), MOON_ANTLER);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(MOON_ANTLER));
        MoonStagService.register();
    }
}
