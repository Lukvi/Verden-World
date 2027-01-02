package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.OonEchoEntity;
import io.github.lukvi.verdenworld.entity.SoulsPropEntity;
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
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/** O caminho até o chefe, à moda Souls: fogueira, mensagens no chão e emboscadas. */
public final class MaarizSouls {
    public static final EntityType<SoulsPropEntity> REST = prop("hunter_bonfire", 0.9F, 0.8F);
    public static final EntityType<SoulsPropEntity> MESSAGE = prop("soapstone_message", 0.8F, 0.3F);
    public static final EntityType<OonEchoEntity> ECHO = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "oon_echo"),
            EntityType.Builder.<OonEchoEntity>create(OonEchoEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.5F).build("oon_echo"));
    private static final String OWN = "verden_souls";

    private MaarizSouls() { }

    private static EntityType<SoulsPropEntity> prop(String id, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<SoulsPropEntity>create(SoulsPropEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(id));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(REST, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(MESSAGE, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(ECHO, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28));
        egg(REST, "hunter_bonfire_spawn_egg", 0x68442A, 0xF0C040);
        egg(MESSAGE, "soapstone_message_spawn_egg", 0xE8B030, 0xFFF0C0);
        egg(ECHO, "oon_echo_spawn_egg", 0x58565C, 0xF4F8FF);
        ServerTickEvents.END_WORLD_TICK.register(MaarizSouls::tick);
    }

    private static void egg(EntityType<? extends MobEntity> type, String path, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
    }

    /** Ler uma pista nova acorda o metal: dois ecos se erguem ao redor e o próximo objetivo é dito. */
    public static void onClue(ServerWorld world, PlayerEntity player, int clue) {
        String next = !player.getCommandTags().contains(MaarizBoss.CLUE_TAG + 1) ? "o salão do palácio, em Barba D'Ouro"
                : !player.getCommandTags().contains(MaarizBoss.CLUE_TAG + 2) ? "as bancadas da fábrica, em Tortuga"
                : !player.getCommandTags().contains(MaarizBoss.CLUE_TAG + 3) ? "o trapiche do Golfo de Davy"
                : "o homem de casaco azul, além do trapiche";
        player.sendMessage(Text.literal("Objetivo: " + next + ".").formatted(Formatting.GRAY), false);
        if (player.isCreative()) return;
        player.sendMessage(Text.literal("O metal percebeu você.").formatted(Formatting.DARK_RED), false);
        for (int side = -1; side <= 1; side += 2) {
            BlockPos.Mutable pos = player.getBlockPos().add(side * 4, -3, side * 2).mutableCopy();
            for (int up = 0; up < 8; up++, pos.move(0, 1, 0)) {
                if (world.getBlockState(pos.down()).isAir() || !world.isAir(pos) || !world.isAir(pos.up())) continue;
                OonEchoEntity echo = ECHO.create(world);
                if (echo != null) {
                    echo.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                    echo.setTarget(player);
                    world.spawnEntity(echo);
                }
                break;
            }
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 55 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location golfo = VerdenWorldMod.terrain().byId.get("golfo_davy");
        if (golfo == null) return;
        // A fogueira fica no começo do trapiche; as mensagens, no caminho até a ruína.
        place(world, REST, golfo.x + 1, golfo.z + 56);
        for (int[] m : new int[][]{{-1, 14}, {1, 30}, {0, 44}, {-1, 62}}) place(world, MESSAGE, golfo.x + m[0], golfo.z + m[1]);
        for (int[] m : new int[][]{{-6, 70}, {6, 70}, {-10, 82}, {10, 82}}) place(world, MESSAGE, golfo.x + m[0], golfo.z + m[1]);
    }

    private static void place(ServerWorld world, EntityType<SoulsPropEntity> type, int x, int z) {
        if (world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX() - x) < 40 && Math.abs(p.getZ() - z) < 40)
                || !world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        if (!world.getEntitiesByType(type, new Box(x, VerdenTerrain.SEA - 4, z, x + 1, VerdenTerrain.SEA + 12, z + 1),
                e -> e.getCommandTags().contains(OWN)).isEmpty()) return;
        SoulsPropEntity prop = type.create(world);
        if (prop == null) return;
        prop.refreshPositionAndAngles(x + 0.5, VerdenTerrain.SEA + 2, z + 0.5, 0, 0);
        prop.addCommandTag(OWN);
        prop.setAiDisabled(true);
        world.spawnEntity(prop);
    }
}
