package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * As caçadas têm lugar: um campo fora do povoado, marcado no mapa, onde as presas aparecem
 * quando o jogador chega. Assim o encargo não depende de topar com elas por acaso.
 */
public final class HuntService {
    private static final String TAG = "verden_caca:";
    /** Distância do centro do campo a partir da qual as presas aparecem. */
    private static final int NEAR = 56;
    private static final Map<String, BlockPos> GROUNDS = new ConcurrentHashMap<>();

    private HuntService() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) tick(player);
        });
    }

    /** O campo de caça deste encargo, sempre o mesmo; a altura não importa. */
    static BlockPos ground(Location home, UUID giver) {
        return GROUNDS.computeIfAbsent(home.id + ":" + giver, key -> find(VerdenWorldMod.terrain(), home, key.hashCode()));
    }

    /** Fora do povoado, em terra firme e sem grande desnível. */
    private static BlockPos find(VerdenTerrain terrain, Location home, int seed) {
        int reach = PopulationPolicy.extent(home.isCapital(), home.kind);
        for (int ring = 0; ring < 4; ring++)
            for (int turn = 0; turn < 16; turn++) {
                double angle = (Math.floorMod(seed, 360) + turn * 67.5 / 3) * Math.PI / 180;
                int radius = reach + 70 + ring * 60;
                int x = home.x + (int) (Math.cos(angle) * radius), z = home.z + (int) (Math.sin(angle) * radius);
                if (open(terrain, x, z)) return new BlockPos(x, 0, z);
            }
        return new BlockPos(home.x + reach + 70, 0, home.z);
    }

    private static boolean open(VerdenTerrain terrain, int x, int z) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int dx = -16; dx <= 16; dx += 16)
            for (int dz = -16; dz <= 16; dz += 16) {
                var column = terrain.sample(x + dx, z + dz);
                if (column.sea || column.hasWater()) return false;
                low = Math.min(low, column.surface);
                high = Math.max(high, column.surface);
            }
        return high - low <= 8;
    }

    private static void tick(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        if (player.isSpectator() || world != world.getServer().getOverworld()
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ErrandState.Active errand : ErrandState.get(world).active(player.getUuid())) {
            if (!QuestPolicy.HUNT.equals(errand.kind()) || errand.progress() >= errand.amount()) continue;
            Location home = VerdenWorldMod.terrain().byId.get(errand.settlement());
            if (home == null) continue;
            BlockPos ground = ground(home, errand.giver());
            if (Math.hypot(player.getX() - ground.getX(), player.getZ() - ground.getZ()) > NEAR) continue;
            if (world.getDifficulty() == Difficulty.PEACEFUL) {
                player.sendMessage(Text.literal("No modo pacífico não há o que caçar."), true);
                return;
            }
            stock(world, player, errand, ground);
            return; // um campo por vez
        }
    }

    private static void stock(ServerWorld world, ServerPlayerEntity player, ErrandState.Active errand, BlockPos ground) {
        String tag = TAG + player.getUuid() + ":" + errand.giver();
        Box box = new Box(ground.getX() - 80, world.getBottomY(), ground.getZ() - 80,
                ground.getX() + 80, world.getTopY(), ground.getZ() + 80);
        int alive = world.getEntitiesByClass(MobEntity.class, box,
                mob -> mob.isAlive() && mob.getCommandTags().contains(tag)).size();
        int wanted = Math.min(3, errand.amount() - errand.progress());
        if (alive >= wanted) return;
        EntityType<?> type = Registries.ENTITY_TYPE.get(Identifier.of(errand.target()));
        var random = world.getRandom();
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2, radius = 8 + random.nextDouble() * 16;
            int x = ground.getX() + (int) (Math.cos(angle) * radius), z = ground.getZ() + (int) (Math.sin(angle) * radius);
            BlockPos at = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            // Longe o bastante para não surgir em cima do jogador, sobre chão seco.
            if (!world.isChunkLoaded(at) || player.squaredDistanceTo(at.toCenterPos()) < 100
                    || !world.getFluidState(at.down()).isEmpty()) continue;
            if (!(type.create(world) instanceof MobEntity mob)) return;
            mob.refreshPositionAndAngles(x + 0.5, at.getY(), z + 0.5, random.nextFloat() * 360, 0);
            if (!world.isSpaceEmpty(mob)) continue;
            mob.initialize(world, world.getLocalDifficulty(at), SpawnReason.EVENT, null);
            // Mortos-vivos queimariam ao sol antes de o caçador chegar.
            if (errand.target().startsWith("minecraft:") && mob.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) {
                mob.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
                mob.setEquipmentDropChance(EquipmentSlot.HEAD, 0);
            }
            mob.addCommandTag(tag);
            if (world.spawnEntity(mob)) {
                player.sendMessage(Text.literal("Área de caça: há " + QuestPolicy.preyName(errand.target())
                        + " por perto."), true);
                return; // uma presa a cada dois segundos
            }
        }
    }
}
