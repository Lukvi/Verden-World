package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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

    /** Falas curtas no balão sobre a cabeça; a conversa completa é a mesma dos outros habitantes. */
    private static final String[] NURSE_LINES = {"Fique em silêncio. Eles precisam descansar.",
            "A luz fecha o corte; o descanso faz o resto.", "Só mais um instante... pronto."};
    private static final String[] PATIENT_LINES = {"...só mais um pouco de sono.",
            "A febre baixou um pouco, eu acho.", "Quanto tempo faz que estou aqui?"};

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(InfirmaryService::tick);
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
        Box hall = new Box(x - 24, y - 4, z - 24, x + 24, y + 8, z + 24);
        List<? extends VerdenResidentEntity> found = world.getEntitiesByType(VerdenWorldMod.RESIDENT, hall,
                r -> r.isAlive() && r.getCommandTags().contains(TAG));
        if (world.getTime() % 100L == 20L) {
            // Mundos gerados antes usavam aldeões comuns no lugar dos habitantes.
            world.getEntitiesByType(EntityType.VILLAGER, hall, v -> v.getCommandTags().contains(TAG))
                    .forEach(VillagerEntity::discard);
            populate(world, city, y, found);
        }
        for (VerdenResidentEntity resident : found) {
            // Quem o jogador levou para o grupo deixa o salão e volta a ter vontade própria.
            if (PartyService.inParty(resident)) {
                resident.removeCommandTag(TAG);
                resident.setAiDisabled(false);
                resident.setInvulnerable(false);
                resident.wakeUp();
                continue;
            }
            for (int side = 0; side < ROUNDS.length; side++)
                if (resident.getCommandTags().contains(NURSE + side)) rounds(world, city, y, resident, side);
        }
    }

    private static void populate(ServerWorld world, Location city, int y, List<? extends VerdenResidentEntity> found) {
        for (int i = 0; i < BEDS.length; i++) {
            BlockPos head = new BlockPos(city.x + BEDS[i][0], y, city.z + BEDS[i][1]);
            VerdenResidentEntity patient = keep(world, found, PATIENT + i, head, "entity.verden_world.infirmary.patient", i);
            // Quem acordou (leito quebrado e refeito, mundo recarregado) volta a deitar.
            if (patient != null && !patient.isSleeping() && world.getBlockState(head).isIn(net.minecraft.registry.tag.BlockTags.BEDS))
                patient.sleep(head);
            if (patient != null) chatter(world, patient, PATIENT_LINES, 12);
        }
        for (int side = 0; side < ROUNDS.length; side++) {
            BlockPos at = new BlockPos(city.x + ROUNDS[side][0], y, city.z + FIRST_Z);
            VerdenResidentEntity nurse = keep(world, found, NURSE + side, at,
                    "entity.verden_world.infirmary.nurse", BEDS.length + side);
            if (nurse != null) chatter(world, nurse, NURSE_LINES, 5);
        }
    }

    /** De vez em quando, uma fala no balão: uma chance em {@code odds} a cada cinco segundos. */
    private static void chatter(ServerWorld world, VerdenResidentEntity who, String[] lines, int odds) {
        if (world.random.nextInt(odds) == 0) who.say(lines[world.random.nextInt(lines.length)], 70);
    }

    /** Devolve o habitante com a marca pedida, desfazendo repetidos e criando quem faltar. */
    private static VerdenResidentEntity keep(ServerWorld world, List<? extends VerdenResidentEntity> found,
                                             String mark, BlockPos at, String nameKey, int index) {
        var same = found.stream().filter(r -> r.getCommandTags().contains(mark)).toList();
        for (int extra = 1; extra < same.size(); extra++) same.get(extra).discard();
        if (!same.isEmpty()) return same.get(0);
        if (!world.shouldTickEntity(at)) return null;
        VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
        if (resident == null) return null;
        resident.refreshPositionAndAngles(at, 0.0F, 0.0F);
        resident.assignProfile(ResidentProfile.ambientLocal("montainezz", index));
        resident.assignIdentity("montainezz");
        resident.setCustomName(Text.translatable(nameKey));
        resident.setAiDisabled(true);
        resident.setInvulnerable(true);
        resident.setPersistent();
        resident.addCommandTag(TAG);
        resident.addCommandTag(mark);
        world.spawnEntity(resident);
        return resident;
    }

    /** Anda de leito em leito e, parado, cura com um brilho dourado. Sem IA: o passo é dado aqui. */
    private static void rounds(ServerWorld world, Location city, int y, VerdenResidentEntity nurse, int side) {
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
