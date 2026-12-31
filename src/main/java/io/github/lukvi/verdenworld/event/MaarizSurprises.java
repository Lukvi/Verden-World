package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FighterEntity;
import io.github.lukvi.verdenworld.entity.TreasureMarkEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/** Surpresas de Maariz: tesouros enterrados nas ilhotas e lutas com aposta em Sodom. */
public final class MaarizSurprises {
    public static final EntityType<TreasureMarkEntity> MARK = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "treasure_mark"),
            EntityType.Builder.<TreasureMarkEntity>create(TreasureMarkEntity::new, SpawnGroup.MISC)
                    .dimensions(1.2F, 0.6F).build("treasure_mark"));
    public static final EntityType<FighterEntity> RED = fighter("fighter_red");
    public static final EntityType<FighterEntity> BLACK = fighter("fighter_black");
    private static final String OWN = "verden_surprise";
    /** Onde há um X: povoado e deslocamento. */
    private static final Object[][] SPOTS = {{"norona", 12, 6}, {"ilhabela", -30, 8}, {"golfo_davy", -16, -16}};

    private MaarizSurprises() { }

    private static EntityType<FighterEntity> fighter(String id) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<FighterEntity>create(FighterEntity::new, SpawnGroup.MISC)
                        .dimensions(0.6F, 1.95F).build(id));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(MARK, MobEntity.createMobAttributes());
        for (var type : List.of(RED, BLACK)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes()
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                    .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.3));
        }
        egg(MARK, "treasure_mark_spawn_egg", 0xD6C08C, 0xA82822);
        egg(RED, "fighter_red_spawn_egg", 0xA46C4C, 0xAA2822);
        egg(BLACK, "fighter_black_spawn_egg", 0xA46C4C, 0x242026);
        ServerTickEvents.END_WORLD_TICK.register(MaarizSurprises::tick);
    }

    private static void egg(EntityType<? extends MobEntity> type, String path, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
    }

    private static boolean near(ServerWorld world, int x, int z) {
        return world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < 48 && Math.abs(p.getZ() - z) < 48)
                && world.shouldTickEntity(new BlockPos(x, 64, z));
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 35 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (Object[] spot : SPOTS) {
            Location town = VerdenWorldMod.terrain().byId.get((String) spot[0]);
            if (town == null) continue;
            int x = town.x + (Integer) spot[1];
            int z = town.z + (Integer) spot[2];
            if (!near(world, x, z) || present(world, MARK, x, z, 4)) continue;
            BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
            for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
                if (world.getBlockState(pos.down()).isAir() || !world.getFluidState(pos.down()).isEmpty() || !world.isAir(pos)) continue;
                spawn(world, MARK, x, pos.getY(), z);
                break;
            }
        }
        // O ringue fica rebaixado, ao norte da praça de Sodom.
        Location sodom = VerdenWorldMod.terrain().byId.get("sodom");
        if (sodom == null || !near(world, sodom.x, sodom.z - 34)) return;
        int floor = VerdenWorldMod.terrain().sample(sodom.x, sodom.z - 34).surface - 3;
        if (!present(world, RED, sodom.x, sodom.z - 34, 10)) spawn(world, RED, sodom.x - 3, floor, sodom.z - 34);
        if (!present(world, BLACK, sodom.x, sodom.z - 34, 10)) spawn(world, BLACK, sodom.x + 3, floor, sodom.z - 34);
    }

    private static boolean present(ServerWorld world, EntityType<? extends MobEntity> type, int x, int z, int reach) {
        return !world.getEntitiesByType(type, new Box(x - reach, world.getBottomY(), z - reach,
                x + reach + 1, world.getTopY(), z + reach + 1), entity -> entity.getCommandTags().contains(OWN)).isEmpty();
    }

    private static void spawn(ServerWorld world, EntityType<? extends MobEntity> type, int x, int y, int z) {
        MobEntity entity = type.create(world);
        if (entity == null) return;
        entity.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 0.0F, 0);
        entity.addCommandTag(OWN);
        if (type == MARK) entity.setAiDisabled(true);
        world.spawnEntity(entity);
    }
}
