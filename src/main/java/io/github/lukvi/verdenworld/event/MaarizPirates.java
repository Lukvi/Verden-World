package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.entity.PirateEntity;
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

/** O lado pirata de Maariz: tripulantes nas ruas, bandeiras negras, canhões e tesouros. */
public final class MaarizPirates {
    public static final EntityType<PirateEntity> CAPTAIN = pirate("pirate_captain");
    public static final EntityType<PirateEntity> SAILOR = pirate("pirate_sailor");
    public static final EntityType<FlerinDecorEntity> FLAG = decor("pirate_flag", 0.6F, 3.0F);
    public static final EntityType<FlerinDecorEntity> CANNON = decor("pirate_cannon", 1.3F, 1.0F);
    public static final EntityType<FlerinDecorEntity> TREASURE = decor("pirate_treasure", 1.2F, 0.9F);
    private static final String OWN = "verden_pirates";
    private static final String[] TOWNS = {"maariz", "tortuga", "sancarib", "ilhabela", "golfo_davy"};

    private MaarizPirates() { }

    private static EntityType<PirateEntity> pirate(String id) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<PirateEntity>create(PirateEntity::new, SpawnGroup.MISC)
                        .dimensions(0.6F, 1.95F).build(id));
    }

    private static EntityType<FlerinDecorEntity> decor(String id, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<FlerinDecorEntity>create(FlerinDecorEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(id));
    }

    public static void register() {
        for (var type : List.of(CAPTAIN, SAILOR)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes()
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23));
        }
        for (var type : List.of(FLAG, CANNON, TREASURE)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes());
        }
        egg(CAPTAIN, "pirate_captain_spawn_egg", 0x761E24, 0xE4B63E);
        egg(SAILOR, "pirate_sailor_spawn_egg", 0x9E2824, 0xE8E2D0);
        egg(FLAG, "pirate_flag_spawn_egg", 0x1E1C20, 0xE8E2D0);
        egg(CANNON, "pirate_cannon_spawn_egg", 0x34343A, 0x6C4828);
        egg(TREASURE, "pirate_treasure_spawn_egg", 0x6C4828, 0xE4B63E);
        ServerTickEvents.END_WORLD_TICK.register(MaarizPirates::tick);
    }

    private static void egg(EntityType<? extends MobEntity> type, String path, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 70 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (String id : TOWNS) {
            Location town = VerdenWorldMod.terrain().byId.get(id);
            if (town == null) continue;
            boolean near = world.getPlayers().stream()
                    .anyMatch(p -> Math.abs(p.getX() - town.x) < 48 && Math.abs(p.getZ() - town.z) < 48);
            if (near && world.shouldTickEntity(new BlockPos(town.x, 64, town.z))) populate(world, town);
        }
    }

    private static void populate(ServerWorld world, Location town) {
        ensure(world, FLAG, town.x + 3, town.z + 3);
        ensure(world, CANNON, town.x - 6, town.z + 4);
        ensure(world, CANNON, town.x - 9, town.z + 4);
        ensure(world, TREASURE, town.x + 7, town.z + 2);
        Box area = new Box(town.x - 40, world.getBottomY(), town.z - 40, town.x + 40, world.getTopY(), town.z + 40);
        int crew = world.getEntitiesByClass(PirateEntity.class, area, PirateEntity::isWild).size();
        for (int i = crew; i < 5; i++) {
            BlockPos pos = ground(world, town.x - 8 + world.random.nextInt(17), town.z + 6 + world.random.nextInt(9));
            PirateEntity pirate = pos == null ? null : (i % 2 == 0 ? CAPTAIN : SAILOR).create(world);
            if (pirate == null) continue;
            pirate.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, world.random.nextFloat() * 360, 0);
            pirate.setWild();
            world.spawnEntity(pirate);
        }
    }

    private static BlockPos ground(ServerWorld world, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (!world.getBlockState(pos.down()).isAir() && world.getFluidState(pos.down()).isEmpty()
                    && world.isAir(pos) && world.isAir(pos.up())) return pos.toImmutable();
        }
        return null;
    }

    private static void ensure(ServerWorld world, EntityType<FlerinDecorEntity> type, int x, int z) {
        if (!world.getEntitiesByType(type, new Box(x - 1, world.getBottomY(), z - 1, x + 2, world.getTopY(), z + 2),
                entity -> entity.getCommandTags().contains(OWN)).isEmpty()) return;
        BlockPos pos = ground(world, x, z);
        FlerinDecorEntity entity = pos == null ? null : type.create(world);
        if (entity == null) return;
        entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 0.0F, 0);
        entity.setBodyYaw(0.0F);
        entity.setHeadYaw(0.0F);
        entity.addCommandTag(OWN);
        entity.setAiDisabled(true);
        world.spawnEntity(entity);
    }
}
