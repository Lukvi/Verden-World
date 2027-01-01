package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.entity.FlerinLizardEntity;
import io.github.lukvi.verdenworld.entity.MaarizChildEntity;
import io.github.lukvi.verdenworld.world.MaarizStructures;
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

/** Vida no litoral de Maariz. */
public final class MaarizLife {
    public static final EntityType<FlerinDecorEntity> NETS = decor("maariz_nets", 2.4F, 2.2F);
    public static final EntityType<FlerinDecorEntity> SMOKEHOUSE = decor("maariz_smokehouse", 1.2F, 2.0F);
    public static final EntityType<FlerinDecorEntity> FISHER = decor("maariz_fisher", 0.9F, 1.7F);
    public static final EntityType<MaarizChildEntity> CHILD = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "maariz_child"),
            EntityType.Builder.<MaarizChildEntity>create(MaarizChildEntity::new, SpawnGroup.MISC)
                    .dimensions(0.45F, 1.25F).build("maariz_child"));
    public static final EntityType<FlerinLizardEntity> CRAB = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "maariz_crab"),
            EntityType.Builder.<FlerinLizardEntity>create(FlerinLizardEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 0.3F).build("maariz_crab"));
    public static final EntityType<FlerinDecorEntity> GOVERNOR = decor("maariz_governor", 1.0F, 2.7F);
    private static final String OWN = "verden_maariz";
    private static int readyChecks;

    private MaarizLife() { }

    private static EntityType<FlerinDecorEntity> decor(String id, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<FlerinDecorEntity>create(FlerinDecorEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(id));
    }

    public static void register() {
        for (var type : List.of(NETS, SMOKEHOUSE, FISHER, GOVERNOR)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes());
        }
        FabricDefaultAttributeRegistry.register(CHILD, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27));
        FabricDefaultAttributeRegistry.register(CRAB, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 4.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2));
        egg(NETS, "maariz_nets_spawn_egg", 0x785C3E, 0xA89268);
        egg(SMOKEHOUSE, "maariz_smokehouse_spawn_egg", 0x787470, 0xF08228);
        egg(FISHER, "maariz_fisher_spawn_egg", 0x2C3A46, 0x70282C);
        egg(CHILD, "maariz_child_spawn_egg", 0x2C6074, 0xD6C4A0);
        egg(CRAB, "maariz_crab_spawn_egg", 0xC0482C, 0xD66034);
        egg(GOVERNOR, "maariz_governor_spawn_egg", 0x7C1E28, 0xDAAE46);
        ServerTickEvents.END_WORLD_TICK.register(MaarizLife::tick);
        ServerTickEvents.END_WORLD_TICK.register(MaarizLife::palace);
    }

    private static void egg(EntityType<? extends MobEntity> type, String path, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
    }

    /** O governante fica diante do trono, no palácio fora da muralha. */
    private static void palace(ServerWorld world) {
        if (world.getTime() % 100 != 40 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location city = VerdenWorldMod.terrain().byId.get("maariz");
        if (city == null) return;
        int x = city.x + MaarizStructures.PALACE_DX;
        int z = city.z + MaarizStructures.PALACE_DZ - 6;
        boolean near = world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < 40 && Math.abs(p.getZ() - z) < 40);
        if (near && world.shouldTickEntity(new BlockPos(x, 64, z))) ensure(world, GOVERNOR, x, z, 0.0F);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 10 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location city = VerdenWorldMod.terrain().byId.get("ilhabela");
        if (city == null) return;
        boolean near = world.getPlayers().stream()
                .anyMatch(p -> Math.abs(p.getX() - city.x) < 48 && Math.abs(p.getZ() - city.z) < 48);
        if (!near || !world.shouldTickEntity(new BlockPos(city.x, 64, city.z))) {
            readyChecks = 0;
            return;
        }
        // Espera as entidades salvas carregarem antes de criar outras.
        if (++readyChecks < 3) return;
        ensure(world, NETS, city.x - 9, city.z + 9);
        ensure(world, NETS, city.x - 14, city.z + 3);
        ensure(world, FISHER, city.x - 9, city.z + 5);
        ensure(world, SMOKEHOUSE, city.x + 10, city.z + 7);
        int children = world.getEntitiesByType(CHILD, MaarizChildEntity::isWild).size();
        for (int i = children; i < 3; i++) {
            BlockPos pos = ground(world, city.x - 2 + i * 2, city.z + 13);
            MaarizChildEntity child = pos == null ? null : CHILD.create(world);
            if (child == null) continue;
            child.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 180, 0);
            child.setWild();
            world.spawnEntity(child);
        }
        int crabs = world.getEntitiesByType(CRAB, FlerinLizardEntity::isWild).size();
        for (int i = crabs; i < 4; i++) {
            BlockPos pos = ground(world, city.x + 8 + world.random.nextInt(9), city.z + 14 + world.random.nextInt(9));
            FlerinLizardEntity crab = pos == null ? null : CRAB.create(world);
            if (crab == null) continue;
            crab.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, world.random.nextFloat() * 360, 0);
            crab.setWild();
            world.spawnEntity(crab);
        }
    }

    /** Primeiro espaço seco e livre acima do chão; nunca dentro d'água. */
    private static BlockPos ground(ServerWorld world, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (!world.getBlockState(pos.down()).isAir() && world.getFluidState(pos.down()).isEmpty()
                    && world.isAir(pos) && world.isAir(pos.up())) return pos.toImmutable();
        }
        return null;
    }

    private static void ensure(ServerWorld world, EntityType<FlerinDecorEntity> type, int x, int z) {
        ensure(world, type, x, z, 180.0F);
    }

    private static void ensure(ServerWorld world, EntityType<FlerinDecorEntity> type, int x, int z, float yaw) {
        if (!world.getEntitiesByType(type, new Box(x - 1, world.getBottomY(), z - 1, x + 2, world.getTopY(), z + 2),
                entity -> entity.getCommandTags().contains(OWN)).isEmpty()) return;
        BlockPos pos = ground(world, x, z);
        FlerinDecorEntity entity = pos == null ? null : type.create(world);
        if (entity == null) return;
        entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, yaw, 0);
        entity.setBodyYaw(yaw);
        entity.setHeadYaw(yaw);
        entity.addCommandTag(OWN);
        entity.setAiDisabled(true);
        world.spawnEntity(entity);
    }
}
