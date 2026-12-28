package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.core.WildLife;
import io.github.lukvi.verdenworld.entity.VerdenCritterEntity;
import io.github.lukvi.verdenworld.event.WildLifeService;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

/** Registro das aves e borboletas. */
public final class LifeContent {
    public static final EntityType<VerdenCritterEntity> CRITTER = EntityType.Builder
            .create(VerdenCritterEntity::new, SpawnGroup.AMBIENT)
            .dimensions(0.35F, 0.35F).build("bichinho");

    /** Cores de cada ovo: casca e manchas, na ordem das variantes. */
    private static final int[][] EGG_COLORS = {
            {0x7E5C40, 0xE27A34}, {0x3464B2, 0x96BEE8}, {0xF0C434, 0x564222}, {0xEEF0F2, 0x282A34},
            {0xFAA422, 0x341C16}, {0x48A8F2, 0x141E4C}, {0xF686BC, 0x6E225C},
            {0x5C9E3E, 0xDED68C}, {0x806642, 0xCEB88E}, {0x2E8AC4, 0xEE963C},
            {0xE89426, 0xD65022}, {0x5C8096, 0xE88696}, {0xB02C34, 0xFAD678}};
    private static final Map<WildLife.Variant, SpawnEggItem> EGGS = new EnumMap<>(WildLife.Variant.class);

    private LifeContent() { }

    public static SpawnEggItem egg(WildLife.Variant variant) {
        return EGGS.get(variant);
    }

    public static Item[] eggs() {
        return EGGS.values().toArray(new Item[0]);
    }

    /** Um ovo por espécie, todos do mesmo tipo de entidade com a variante gravada. */
    private static void registerEggs() {
        for (WildLife.Variant variant : WildLife.Variant.values()) {
            NbtCompound data = new NbtCompound();
            data.putString("id", "verden_world:bichinho");
            data.putInt("variante", variant.ordinal());
            data.putBoolean("fixo", true);
            int[] colors = EGG_COLORS[variant.ordinal()];
            SpawnEggItem egg = new SpawnEggItem(CRITTER, colors[0], colors[1], new Item.Settings()
                    .component(DataComponentTypes.ENTITY_DATA, NbtComponent.of(data)));
            Registry.register(Registries.ITEM, VerdenWorldMod.id(variant.id + "_spawn_egg"), egg);
            EGGS.put(variant, egg);
        }
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, VerdenWorldMod.id("verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> EGGS.values().forEach(entries::add));
        }
    }

    public static void register() {
        Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id("bichinho"), CRITTER);
        FabricDefaultAttributeRegistry.register(CRITTER, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 2));
        registerEggs();
        WildLifeService.register();
    }
}
