package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenMarieEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.world.DungeonStructures.Site;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Marie nas florestas e o Asas de Ferro perto de Koold. Encontros e missão são homenagem de fã. */
public final class LegendService {
    public static final EntityType<VerdenMarieEntity> MARIE = Registry.register(Registries.ENTITY_TYPE,
            VerdenWorldMod.id("marie"),
            EntityType.Builder.<VerdenMarieEntity>create(VerdenMarieEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6F, 1.85F).maxTrackingRange(10).build("marie"));
    public static final EntityType<VerdenMentorEntity> DAN = Registry.register(Registries.ENTITY_TYPE,
            VerdenWorldMod.id("asas_de_ferro"),
            EntityType.Builder.<VerdenMentorEntity>create(VerdenMentorEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F).build("asas_de_ferro"));

    /** Depois de um duelo, Marie só volta a aparecer para o mesmo jogador após vinte minutos. */
    private static final Map<UUID, Long> REST = new HashMap<>();

    private LegendService() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(MARIE, HostileEntity.createHostileAttributes()
                .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH, 160.0D)
                .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0D)
                .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3D));
        FabricDefaultAttributeRegistry.register(DAN, net.minecraft.entity.mob.MobEntity.createMobAttributes());
        MentorService.egg("marie_spawn_egg", MARIE, 0xA01C28, 0x241C1C);
        MentorService.egg("asas_de_ferro_spawn_egg", DAN, 0x3C424C, 0xE6EAF0);
        ServerTickEvents.END_WORLD_TICK.register(LegendService::tick);
    }

    private static Text say(String key) {
        return Text.translatable("message.verden_world." + key);
    }

    public static void marieYielded(ServerWorld world, VerdenMarieEntity marie) {
        marie.dropStack(new ItemStack(MedievalContent.MARIE_PRESILHA));
        for (ServerPlayerEntity player : world.getPlayers())
            if (marie.squaredDistanceTo(player) < 48.0D * 48.0D) REST.put(player.getUuid(), world.getTime() + 24000L);
    }

    /** A missão: quem traz a garra do núcleo recebe as asas. */
    static void talk(ServerPlayerEntity player) {
        MentorState state = MentorState.get(player.server);
        if (state.hasWings(player.getUuid())) {
            player.sendMessage(say("dan.again").copy().formatted(Formatting.GRAY), false);
            return;
        }
        if (player.getInventory().count(MedievalContent.AMALGAM_CLAW) == 0) {
            player.sendMessage(say("dan.intro").copy().formatted(Formatting.GRAY), false);
            player.sendMessage(Text.translatable("message.verden_world.dan.quest", Site.AMALGAM.x, Site.AMALGAM.z)
                    .formatted(Formatting.GOLD), false);
            return;
        }
        state.giveWings(player.getUuid());
        player.getInventory().offerOrDrop(new ItemStack(MedievalContent.ASAS_DE_FERRO));
        MagicVfx.construct(player.getServerWorld(), player.getPos(), "pillar", "light", 1.2F, 40);
        player.sendMessage(say("dan.reward").copy().formatted(Formatting.GOLD), false);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        long time = world.getTime();
        // Planando (agachado no ar, de asas) não se acumula queda; o voo em si é feito no cliente.
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSneaking() && !player.isOnGround()
                    && player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(MedievalContent.ASAS_DE_FERRO))
                player.fallDistance = 0.0F;
        }
        if (time % 100L == 40L)
            MentorService.place(world, DAN, Site.AMALGAM.x + 10, Site.AMALGAM.z + 30, 0.0F);
        // Boatos sobre o Asas de Ferro, de tempos em tempos, para quem ainda não o encontrou.
        if (time % 12000L == 6000L) for (ServerPlayerEntity player : world.getPlayers()) {
            if (MentorState.get(player.server).hasWings(player.getUuid())) continue;
            player.sendMessage(Text.translatable("message.verden_world.dan.rumor." + (1 + world.random.nextInt(3)),
                    Site.AMALGAM.x + 10, Site.AMALGAM.z + 30).formatted(Formatting.GRAY, Formatting.ITALIC), false);
        }
        if (time % 600L != 300L || world.isDay() || world.getDifficulty() == Difficulty.PEACEFUL) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || world.random.nextInt(10) != 0 || REST.getOrDefault(player.getUuid(), 0L) > time
                    || !world.getEntitiesByClass(VerdenMarieEntity.class, player.getBoundingBox().expand(160.0D),
                    marie -> marie.isAlive()).isEmpty()) continue;
            appear(world, player);
        }
    }

    /** Só entre árvores: três folhagens em volta do ponto. */
    private static void appear(ServerWorld world, ServerPlayerEntity player) {
        double angle = world.random.nextDouble() * Math.PI * 2.0D;
        int x = player.getBlockX() + (int) (Math.cos(angle) * 18.0D);
        int z = player.getBlockZ() + (int) (Math.sin(angle) * 18.0D);
        if (!world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        int leaves = 0;
        for (int dx = -4; dx <= 4; dx += 4) for (int dz = -4; dz <= 4; dz += 4) {
            BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, new BlockPos(x + dx, 0, z + dz)).down();
            if (world.getBlockState(top).isIn(BlockTags.LEAVES)) leaves++;
        }
        BlockPos at = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        if (leaves < 3 || !MentorService.free(world, at) || !MentorService.free(world, at.up())
                || !world.getFluidState(at.down()).isEmpty()) return;
        VerdenMarieEntity marie = MARIE.create(world);
        if (marie == null) return;
        marie.refreshPositionAndAngles(at, 0.0F, 0.0F);
        marie.initialize(world, world.getLocalDifficulty(at), SpawnReason.EVENT, null);
        world.spawnEntity(marie);
        REST.put(player.getUuid(), world.getTime() + 6000L);
        MagicVfx.burst(world, marie.getPos().add(0, 1, 0), "blood", 60, 0.8D);
        player.sendMessage(say("marie.appear").copy().formatted(Formatting.DARK_RED), false);
    }
}
