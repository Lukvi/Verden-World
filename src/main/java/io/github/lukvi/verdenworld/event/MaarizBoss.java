package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.ClueEntity;
import io.github.lukvi.verdenworld.entity.MaroonEntity;
import io.github.lukvi.verdenworld.entity.PowderKegEntity;
import io.github.lukvi.verdenworld.world.MaarizStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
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

/** A investigação sobre quem move Oon e o confronto com Maroon no Golfo de Davy. */
public final class MaarizBoss {
    public static final String CLUE_TAG = "verden_pista_";
    public static final String DEFEATED_TAG = "verden_maroon_derrotado";
    private static final String OWN = "verden_boss";
    public static final EntityType<MaroonEntity> MAROON = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "maroon"),
            EntityType.Builder.<MaroonEntity>create(MaroonEntity::new, SpawnGroup.MISC)
                    .dimensions(0.7F, 2.0F).maxTrackingRange(8).build("maroon"));
    public static final EntityType<ClueEntity> LETTER = clue("clue_letter");
    public static final EntityType<ClueEntity> SHAVINGS = clue("clue_shavings");
    public static final EntityType<ClueEntity> LOGBOOK = clue("clue_logbook");

    public static final EntityType<PowderKegEntity> KEG = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "powder_keg"),
            EntityType.Builder.<PowderKegEntity>create(PowderKegEntity::new, SpawnGroup.MISC)
                    .dimensions(0.8F, 1.0F).build("powder_keg"));
    /** Centro da arena, ao sul do ancoradouro. */
    public static final int ARENA_DZ = 78;

    private MaarizBoss() { }

    private static EntityType<ClueEntity> clue(String id) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<ClueEntity>create(ClueEntity::new, SpawnGroup.MISC)
                        .dimensions(0.7F, 0.5F).build(id));
    }

    public static int clues(PlayerEntity player) {
        int found = 0;
        for (int i = 1; i <= 3; i++) if (player.getCommandTags().contains(CLUE_TAG + i)) found++;
        return found;
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(MAROON, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 400.0)
                .add(EntityAttributes.GENERIC_ARMOR, 8.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0));
        for (var type : List.of(LETTER, SHAVINGS, LOGBOOK)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes());
        }
        FabricDefaultAttributeRegistry.register(KEG, MobEntity.createMobAttributes());
        egg(KEG, "powder_keg_spawn_egg", 0x8C5E34, 0xAA241E);
        egg(MAROON, "maroon_spawn_egg", 0x263246, 0xB0AEA8);
        egg(LETTER, "clue_letter_spawn_egg", 0xE8DCB4, 0x7C1E28);
        egg(SHAVINGS, "clue_shavings_spawn_egg", 0x747066, 0xB2AEA6);
        egg(LOGBOOK, "clue_logbook_spawn_egg", 0x5A3A22, 0xDAAE46);
        ServerTickEvents.END_WORLD_TICK.register(MaarizBoss::tick);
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
        if (world.getTime() % 100 != 45 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location capital = VerdenWorldMod.terrain().byId.get("maariz");
        Location tortuga = VerdenWorldMod.terrain().byId.get("tortuga");
        Location golfo = VerdenWorldMod.terrain().byId.get("golfo_davy");
        if (capital == null || tortuga == null || golfo == null) return;
        // Carta no palácio, limalha na fábrica, diário no ancoradouro.
        place(world, LETTER, capital.x + MaarizStructures.PALACE_DX + 6, capital.z + MaarizStructures.PALACE_DZ - 2);
        place(world, SHAVINGS, tortuga.x + MaarizStructures.FACTORY_DX + 6, tortuga.z + MaarizStructures.FACTORY_DZ - 6);
        place(world, LOGBOOK, golfo.x + 1, golfo.z + 24);
        // Maroon espera no meio da ruína, cercada de mar.
        int x = golfo.x;
        int z = golfo.z + ARENA_DZ;
        boolean hunter = world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < 48
                && Math.abs(p.getZ() - z) < 48 && !p.getCommandTags().contains(DEFEATED_TAG));
        if (!hunter || !world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        boolean fighting = !world.getEntitiesByType(MAROON, e -> e.stage() != MaroonEntity.CAPTAIN).isEmpty();
        // Os barris só voltam entre uma luta e outra: durante o combate, cada um conta.
        if (!fighting) {
            for (int[] k : new int[][]{{-11, -3}, {11, -3}, {-7, 9}, {7, 9}}) keg(world, x + k[0], z + k[1]);
        }
        if (world.getEntitiesByType(MAROON, new Box(x - 64, world.getBottomY(), z - 64, x + 64, world.getTopY(), z + 64),
                e -> e.getCommandTags().contains(OWN)).isEmpty()) {
            MaroonEntity maroon = MAROON.create(world);
            if (maroon == null) return;
            // O tablado fica um bloco acima do nível do mar.
            maroon.refreshPositionAndAngles(x + 0.5, VerdenTerrain.SEA + 2, z + 0.5, 180, 0);
            maroon.addCommandTag(OWN);
            world.spawnEntity(maroon);
        }
    }

    private static void keg(ServerWorld world, int x, int z) {
        if (!world.getEntitiesByType(KEG, new Box(x - 1, VerdenTerrain.SEA - 4, z - 1, x + 2, VerdenTerrain.SEA + 6, z + 2),
                e -> true).isEmpty()) return;
        PowderKegEntity keg = KEG.create(world);
        if (keg == null) return;
        keg.refreshPositionAndAngles(x + 0.5, VerdenTerrain.SEA + 2, z + 0.5, 0, 0);
        keg.setAiDisabled(true);
        world.spawnEntity(keg);
    }

    private static void place(ServerWorld world, EntityType<ClueEntity> type, int x, int z) {
        if (world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX() - x) < 40 && Math.abs(p.getZ() - z) < 40)
                || !world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        if (!world.getEntitiesByType(type, new Box(x - 2, world.getBottomY(), z - 2, x + 3, world.getTopY(), z + 3),
                e -> e.getCommandTags().contains(OWN)).isEmpty()) return;
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (world.getBlockState(pos.down()).isAir() || !world.isAir(pos) || !world.isAir(pos.up())) continue;
            ClueEntity clue = type.create(world);
            if (clue == null) return;
            clue.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 0, 0);
            clue.addCommandTag(OWN);
            clue.setAiDisabled(true);
            world.spawnEntity(clue);
            return;
        }
    }
}
