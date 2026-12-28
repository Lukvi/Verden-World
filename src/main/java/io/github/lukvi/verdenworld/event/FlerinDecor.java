package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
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

/** Enfeites animados das ruas de Flerin. */
public final class FlerinDecor {
    public static final EntityType<FlerinDecorEntity> LANTERN_POST = type("lantern_post", 1.1F, 2.2F);
    public static final EntityType<FlerinDecorEntity> CLOTH_LINE = type("cloth_line", 2.8F, 2.2F);
    private static final String OWN = "verden_decor";
    private static int readyChecks;

    private FlerinDecor() { }

    private static EntityType<FlerinDecorEntity> type(String id, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<FlerinDecorEntity>create(FlerinDecorEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(id));
    }

    public static void register() {
        add(LANTERN_POST, "lantern_post_spawn_egg", 0x70482A, 0xFFD068);
        add(CLOTH_LINE, "cloth_line_spawn_egg", 0x922E3E, 0x2E7670);
        ServerTickEvents.END_WORLD_TICK.register(FlerinDecor::tick);
    }

    private static void add(EntityType<FlerinDecorEntity> type, String path, int primary, int secondary) {
        FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes());
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 75 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        if (flerin == null) return;
        boolean near = world.getPlayers().stream()
                .anyMatch(p -> Math.abs(p.getX() - flerin.x) < 48 && Math.abs(p.getZ() - flerin.z) < 48);
        if (!near || !world.shouldTickEntity(new BlockPos(flerin.x, 64, flerin.z))) {
            readyChecks = 0;
            return;
        }
        // Espera as entidades salvas carregarem antes de criar outras.
        if (++readyChecks < 3) return;
        ensure(world, LANTERN_POST, flerin.x + 2, flerin.z + 12);
        ensure(world, LANTERN_POST, flerin.x + 12, flerin.z + 2);
        ensure(world, CLOTH_LINE, flerin.x - 12, flerin.z - 4);
    }

    private static void ensure(ServerWorld world, EntityType<FlerinDecorEntity> type, int x, int z) {
        if (!world.getEntitiesByType(type, new Box(x - 3, world.getBottomY(), z - 3, x + 4, world.getTopY(), z + 4),
                entity -> entity.getCommandTags().contains(OWN)).isEmpty()) return;
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (world.getBlockState(pos.down()).isAir() || !world.isAir(pos) || !world.isAir(pos.up())) continue;
            FlerinDecorEntity entity = type.create(world);
            if (entity == null) return;
            entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 180.0F, 0);
            entity.setBodyYaw(180.0F);
            entity.addCommandTag(OWN);
            entity.setAiDisabled(true);
            world.spawnEntity(entity);
            return;
        }
    }
}
