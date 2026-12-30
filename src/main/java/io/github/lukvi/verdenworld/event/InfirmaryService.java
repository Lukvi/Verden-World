package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.World;

import java.util.List;

/**
 * Enfermos e enfermeiros do Salão da Alvorada. Os livros falam de curandeiros que curam com um brilho
 * dourado nas mãos; nenhum destes aqui tem nome, para não inventar personagens.
 */
public final class InfirmaryService {
    private static final String TAG = "verden_enfermaria", PATIENT = "verden_enfermo_", NURSE = "verden_enfermeiro_";

    /** Leitos ocupados: {dx da cabeceira, dz}, relativos ao centro de Montainezz. */
    private static final int[][] BEDS = {{46, -171}, {66, -171}, {46, -161}, {66, -166},
            {46, -156}, {66, -156}, {66, -151}};
    /** Cada enfermeiro percorre um lado do salão: {dx do caminho, dx da cabeceira}. */
    private static final int[][] ROUNDS = {{50, 46}, {62, 66}};
    private static final int FIRST_Z = -171, LAST_Z = -151;
    /** Ticks parado junto a um leito e andando até o próximo. */
    private static final int HEAL = 100, WALK = 60;

    private InfirmaryService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(InfirmaryService::tick);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!entity.getCommandTags().contains(TAG)) return ActionResult.PASS;
            if (!world.isClient && hand == Hand.MAIN_HAND) {
                boolean nurse = entity.getCommandTags().stream().anyMatch(t -> t.startsWith(NURSE));
                int line = 1 + world.random.nextInt(3);
                player.sendMessage(Text.empty().append(entity.getName()).append(": ").append(Text.translatable(
                        "message.verden_world.infirmary." + (nurse ? "nurse." : "patient.") + line))
                        .formatted(nurse ? Formatting.GOLD : Formatting.GRAY), false);
            }
            return ActionResult.success(world.isClient);
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location city = VerdenWorldMod.terrain().byId.get("montainezz");
        if (city == null) return;
        int x = city.x + 56, z = city.z - 161;
        if (world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX() - x) < 48 && Math.abs(p.getZ() - z) < 48)
                || !world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        // Primeiro bloco livre sobre o piso do salão.
        int y = VerdenWorldMod.terrain().sample(x, z).surface + 2;
        List<? extends VillagerEntity> found = world.getEntitiesByType(EntityType.VILLAGER,
                new Box(x - 24, y - 4, z - 24, x + 24, y + 8, z + 24),
                v -> v.isAlive() && v.getCommandTags().contains(TAG));
        if (world.getTime() % 100L == 20L) populate(world, city, y, found);
        for (VillagerEntity villager : found)
            for (int side = 0; side < ROUNDS.length; side++)
                if (villager.getCommandTags().contains(NURSE + side)) rounds(world, city, y, villager, side);
    }

    private static void populate(ServerWorld world, Location city, int y, List<? extends VillagerEntity> found) {
        for (int i = 0; i < BEDS.length; i++) {
            BlockPos head = new BlockPos(city.x + BEDS[i][0], y, city.z + BEDS[i][1]);
            VillagerEntity patient = keep(world, found, PATIENT + i, head, "entity.verden_world.infirmary.patient");
            // Quem acordou (leito quebrado e refeito, mundo recarregado) volta a deitar.
            if (patient != null && !patient.isSleeping() && world.getBlockState(head).isIn(net.minecraft.registry.tag.BlockTags.BEDS))
                patient.sleep(head);
        }
        for (int side = 0; side < ROUNDS.length; side++) {
            BlockPos at = new BlockPos(city.x + ROUNDS[side][0], y, city.z + FIRST_Z);
            keep(world, found, NURSE + side, at, "entity.verden_world.infirmary.nurse");
        }
    }

    /** Devolve a pessoa com a marca pedida, desfazendo repetidas e criando quem faltar. */
    private static VillagerEntity keep(ServerWorld world, List<? extends VillagerEntity> found, String mark,
                                       BlockPos at, String nameKey) {
        var same = found.stream().filter(v -> v.getCommandTags().contains(mark)).toList();
        for (int extra = 1; extra < same.size(); extra++) same.get(extra).discard();
        if (!same.isEmpty()) return same.get(0);
        if (!world.shouldTickEntity(at)) return null;
        VillagerEntity villager = EntityType.VILLAGER.create(world);
        if (villager == null) return null;
        villager.refreshPositionAndAngles(at, 0.0F, 0.0F);
        boolean nurse = mark.startsWith(NURSE);
        // Aldeões sem ofício não abrem tela de troca; a conversa é a do mod.
        villager.setVillagerData(villager.getVillagerData()
                .withProfession(nurse ? VillagerProfession.CLERIC : VillagerProfession.NITWIT));
        villager.setCustomName(Text.translatable(nameKey));
        villager.setAiDisabled(true);
        villager.setSilent(true);
        villager.setInvulnerable(true);
        villager.setPersistent();
        villager.addCommandTag(TAG);
        villager.addCommandTag(mark);
        world.spawnEntity(villager);
        return villager;
    }

    /** Anda de leito em leito e, parado, cura com um brilho dourado. Sem IA: o passo é dado aqui. */
    private static void rounds(ServerWorld world, Location city, int y, VillagerEntity nurse, int side) {
        int beds = (LAST_Z - FIRST_Z) / 5 + 1, cycle = 2 * (beds - 1);
        long time = world.getTime() + side * 70L;
        int step = (int) Math.floorMod(time / (HEAL + WALK), (long) cycle);
        int phase = (int) Math.floorMod(time, (long) (HEAL + WALK));
        int here = step < beds ? step : cycle - step, after = (step + 1) % cycle;
        int next = after < beds ? after : cycle - after;
        double walking = phase < HEAL ? 0.0D : (phase - HEAL) / (double) WALK;
        double px = city.x + ROUNDS[side][0] + 0.5D;
        double pz = city.z + FIRST_Z + 5 * (here + (next - here) * walking) + 0.5D;
        float toBed = ROUNDS[side][1] < ROUNDS[side][0] ? 90.0F : -90.0F;
        float yaw = phase < HEAL ? toBed : next > here ? 0.0F : 180.0F;
        nurse.refreshPositionAndAngles(px, y, pz, yaw, phase < HEAL ? 20.0F : 0.0F);
        nurse.setHeadYaw(yaw);
        nurse.setBodyYaw(yaw);
        if (phase > 20 && phase < HEAL && phase % 10 == 0)
            world.spawnParticles(ParticleTypes.WAX_ON, city.x + (ROUNDS[side][0] + ROUNDS[side][1]) / 2.0D + 0.5D,
                    y + 1.1D, pz, 6, 1.0D, 0.25D, 0.25D, 0.0D);
    }
}
