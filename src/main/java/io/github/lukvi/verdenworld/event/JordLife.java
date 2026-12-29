package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.entity.FlerinLizardEntity;
import io.github.lukvi.verdenworld.entity.JordCatEntity;
import io.github.lukvi.verdenworld.entity.JordPatrolEntity;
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

/** Vida em Jord, a cidade que trocou a noite pelo dia. */
public final class JordLife {
    public static final EntityType<FlerinDecorEntity> GARGOYLE = decor("jord_gargoyle", 0.9F, 1.6F);
    public static final EntityType<FlerinDecorEntity> LAMP = decor("jord_lamp", 0.5F, 2.2F);
    public static final EntityType<FlerinDecorEntity> STALL = decor("jord_stall", 2.2F, 2.4F);
    public static final EntityType<JordPatrolEntity> PATROL = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "jord_patrol"),
            EntityType.Builder.<JordPatrolEntity>create(JordPatrolEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F).build("jord_patrol"));
    public static final EntityType<FlerinLizardEntity> RAT = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "jord_rat"),
            EntityType.Builder.<FlerinLizardEntity>create(FlerinLizardEntity::new, SpawnGroup.MISC)
                    .dimensions(0.4F, 0.25F).build("jord_rat"));
    public static final EntityType<FlerinDecorEntity> BELL = decor("jord_bell", 1.9F, 2.8F);
    public static final EntityType<FlerinDecorEntity> MUSICIAN = decor("jord_musician", 0.9F, 1.8F);
    public static final EntityType<JordCatEntity> CAT = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "jord_cat"),
            EntityType.Builder.<JordCatEntity>create(JordCatEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5F, 0.6F).build("jord_cat"));
    private static final String OWN = "verden_jord";
    private static int readyChecks;

    private JordLife() { }

    private static EntityType<FlerinDecorEntity> decor(String id, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<FlerinDecorEntity>create(FlerinDecorEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(id));
    }

    /** A noite de Jord, quando a cidade acorda. */
    public static boolean isNight(World world) {
        long time = world.getTimeOfDay() % 24000;
        return time > 12500 && time < 23500;
    }

    public static void register() {
        for (var type : List.of(GARGOYLE, LAMP, STALL, BELL, MUSICIAN)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes());
        }
        FabricDefaultAttributeRegistry.register(PATROL, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22));
        FabricDefaultAttributeRegistry.register(RAT, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 3.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28));
        egg(GARGOYLE, "jord_gargoyle_spawn_egg", 0x5C5E68, 0xFFC43C);
        egg(LAMP, "jord_lamp_spawn_egg", 0x2C2C34, 0xFFBE56);
        egg(STALL, "jord_stall_spawn_egg", 0x22345C, 0xD6AC4C);
        egg(PATROL, "jord_patrol_spawn_egg", 0x22345C, 0xBCC4D2);
        egg(RAT, "jord_rat_spawn_egg", 0x544A46, 0xBE8A80);
        FabricDefaultAttributeRegistry.register(CAT, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25));
        egg(BELL, "jord_bell_spawn_egg", 0x5C5E68, 0xBA863E);
        egg(MUSICIAN, "jord_musician_spawn_egg", 0x702838, 0xB0743C);
        egg(CAT, "jord_cat_spawn_egg", 0x221E26, 0x96E65A);
        ServerTickEvents.END_WORLD_TICK.register(JordLife::tick);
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
        if (world.getTime() % 100 != 90 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        List<? extends JordPatrolEntity> patrols = world.getEntitiesByType(PATROL, JordPatrolEntity::isWild);
        if (!isNight(world)) patrols.forEach(JordPatrolEntity::discard);
        Location city = VerdenWorldMod.terrain().byId.get("jord");
        if (city == null) return;
        boolean near = world.getPlayers().stream()
                .anyMatch(p -> Math.abs(p.getX() - city.x) < 48 && Math.abs(p.getZ() - city.z) < 48);
        if (!near || !world.shouldTickEntity(new BlockPos(city.x, 64, city.z))) {
            readyChecks = 0;
            return;
        }
        // Espera as entidades salvas carregarem antes de criar outras.
        if (++readyChecks < 3) return;
        ensure(world, GARGOYLE, city.x - 7, city.z + 7);
        ensure(world, GARGOYLE, city.x + 7, city.z + 7);
        ensure(world, LAMP, city.x - 4, city.z + 11);
        ensure(world, LAMP, city.x + 4, city.z + 11);
        ensure(world, STALL, city.x + 11, city.z + 3);
        ensure(world, BELL, city.x, city.z - 12);
        ensure(world, MUSICIAN, city.x - 11, city.z + 3);
        if (world.getEntitiesByType(CAT, JordCatEntity::isWild).isEmpty()) {
            BlockPos spot = ground(world, city.x - 9, city.z + 5);
            JordCatEntity cat = spot == null ? null : CAT.create(world);
            if (cat != null) {
                cat.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 140, 0);
                cat.setWild();
                world.spawnEntity(cat);
            }
        }
        int rats = world.getEntitiesByType(RAT, FlerinLizardEntity::isWild).size();
        for (int i = rats; i < 3; i++) {
            int x = city.x - 14 + world.random.nextInt(8);
            int z = city.z + 8 + world.random.nextInt(8);
            BlockPos pos = ground(world, x, z);
            FlerinLizardEntity rat = pos == null ? null : RAT.create(world);
            if (rat == null) continue;
            rat.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, world.random.nextFloat() * 360, 0);
            rat.setWild();
            world.spawnEntity(rat);
        }
        if (!isNight(world)) return;
        for (int i = patrols.size(); i < 2; i++) {
            int x = city.x - 3 + i * 6;
            int z = city.z + 15;
            BlockPos pos = ground(world, x, z);
            JordPatrolEntity patrol = pos == null ? null : PATROL.create(world);
            if (patrol == null) continue;
            patrol.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 180, 0);
            patrol.setWild();
            world.spawnEntity(patrol);
        }
    }

    private static BlockPos ground(ServerWorld world, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (!world.getBlockState(pos.down()).isAir() && world.isAir(pos) && world.isAir(pos.up())) return pos;
        }
        return null;
    }

    private static void ensure(ServerWorld world, EntityType<FlerinDecorEntity> type, int x, int z) {
        if (!world.getEntitiesByType(type, new Box(x - 1, world.getBottomY(), z - 1, x + 2, world.getTopY(), z + 2),
                entity -> entity.getCommandTags().contains(OWN)).isEmpty()) return;
        BlockPos pos = ground(world, x, z);
        FlerinDecorEntity entity = pos == null ? null : type.create(world);
        if (entity == null) return;
        entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 180.0F, 0);
        entity.setBodyYaw(180.0F);
        entity.setHeadYaw(180.0F);
        entity.addCommandTag(OWN);
        entity.setAiDisabled(true);
        world.spawnEntity(entity);
    }
}
