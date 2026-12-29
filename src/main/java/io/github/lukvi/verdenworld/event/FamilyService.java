package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.FamilyPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.TradeLifePolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.FamilyState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Famílias que dividem a casa e moradores que trabalham no próprio ofício. */
public final class FamilyService {
    private static final String KID = "verden_filho";
    private static final String TOOL = "verden_ferramenta";
    /** Onde cada um está trabalhando; refeito quando o bloco some. */
    private static final Map<UUID, BlockPos> STATIONS = new HashMap<>();

    private FamilyService() { }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> STATIONS.clear());
        ServerTickEvents.END_WORLD_TICK.register(FamilyService::tick);
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % 40 != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Set<VerdenResidentEntity> near = new LinkedHashSet<>();
        for (ServerPlayerEntity player : world.getPlayers())
            if (!player.isSpectator())
                near.addAll(world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                        player.getBoundingBox().expand(40.0, 12.0, 40.0),
                        r -> r.isAlive() && !r.isIntroductionCrowd()));
        if (near.isEmpty()) return;
        FamilyState state = FamilyState.get(world);
        if (now % 200 == 0) {
            for (VerdenResidentEntity resident : near) settle(state, resident);
            // Uma criança por vez, para não nascer um bando no mesmo instante.
            for (FamilyState.Family family : state.families()) if (child(world, state, family)) break;
        }
        int minute = DailyRoutine.minuteOfDay(world.getTimeOfDay());
        boolean working = TradeLifePolicy.working(minute);
        for (VerdenResidentEntity resident : near) {
            if (resident.getCommandTags().contains(KID)) {
                kid(world, state, resident, minute);
                continue;
            }
            if (!common(resident)) continue;
            boolean busy = working && ShopLifeService.free(resident, now) && !resident.hasVehicle();
            tool(resident, busy);
            if (busy) work(world, resident);
            else if (minute >= 18 * 60 && minute < 21 * 60) evening(world, state, resident, near);
        }
    }

    /** Morador comum: nem personagem, nem viajante, nem gente do comércio. */
    static boolean common(VerdenResidentEntity resident) {
        return resident.getProfileId().startsWith("local") && !resident.isBaby() && !resident.isAiDisabled()
                && !PartyService.inParty(resident)
                && resident.getCommandTags().stream().noneMatch(tag -> tag.startsWith(ShopTradeService.ROLE)
                        || tag.startsWith(ShopLifeService.KEEPER));
    }

    static TradeLifePolicy.Job job(VerdenResidentEntity resident) {
        Location town = ResidentDialogueService.location(resident);
        return TradeLifePolicy.job(resident.getUuid(), town == null ? "" : town.id,
                town == null ? "" : town.region);
    }

    // ----- famílias -----

    private static void settle(FamilyState state, VerdenResidentEntity resident) {
        BlockPos home = resident.getHomeAnchor();
        if (home == null || !common(resident) || state.of(resident.getUuid()) != null) return;
        for (FamilyState.Family family : state.families()) {
            BlockPos house = family.house;
            if (family.adults() < FamilyPolicy.MAX_ADULTS && FamilyPolicy.sameHouse(home.getX() - house.getX(),
                    home.getY() - house.getY(), home.getZ() - house.getZ())) {
                add(state, family, resident);
                return;
            }
        }
        // Funda a casa; quem dormir por perto entra depois. Sobrenome de quem chegou primeiro.
        FamilyState.Family family = state.found(home, FamilyPolicy.surname(resident.getGivenName()));
        add(state, family, resident);
    }

    private static void add(FamilyState state, FamilyState.Family family, VerdenResidentEntity resident) {
        String name = resident.getGivenName();
        // Quem ainda não se apresentou ganha o sobrenome da casa; nome já conhecido não muda.
        if (!family.surname.isEmpty() && resident.getCustomName() != null && resident.getCustomName().getString()
                .equals(resident.getResidentProfile().displayName())) {
            name = FamilyPolicy.first(name) + " " + family.surname;
            resident.setGivenName(name);
        }
        state.join(family, new FamilyState.Kin(resident.getUuid(), name,
                FamilyPolicy.role((int) family.adults(), family.house.hashCode())));
    }

    private static boolean child(ServerWorld world, FamilyState state, FamilyState.Family family) {
        BlockPos house = family.house;
        if (family.adults() < 2 || family.members.size() > family.adults()
                || !FamilyPolicy.hasChild(house.hashCode()) || !world.isChunkLoaded(house)
                || world.getPlayers().stream().noneMatch(p -> p.getBlockPos().isWithinDistance(house, 40))) return false;
        for (BlockPos pos : BlockPos.iterateOutwards(house, 2, 1, 2)) {
            if (!ShopLifeService.standable(world, pos) || world.getBlockState(pos.down()).isIn(BlockTags.BEDS)) continue;
            VerdenResidentEntity child = VerdenWorldMod.RESIDENT.create(world);
            if (child == null) return false;
            child.assignProfile(ResidentProfile.ambientLocal("familia", Math.floorMod(house.hashCode(), 1000)));
            child.setBreedingAge(-24000000);
            child.setInvulnerable(true);
            child.addCommandTag(KID);
            child.setCustomNameVisible(false);
            child.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
            if (!world.spawnEntity(child)) return false;
            String name = FamilyPolicy.first(child.getGivenName())
                    + (family.surname.isEmpty() ? "" : " " + family.surname);
            child.setGivenName(name);
            state.join(family, new FamilyState.Kin(child.getUuid(), name, FamilyPolicy.Role.CHILD));
            return true;
        }
        return false;
    }

    /** De dia a criança anda atrás de um adulto da casa; à noite volta para perto da cama. */
    private static void kid(ServerWorld world, FamilyState state, VerdenResidentEntity child, int minute) {
        FamilyState.Family family = state.of(child.getUuid());
        if (family == null) return;
        BlockPos to = family.house;
        if (minute >= 7 * 60 && minute < 19 * 60) {
            for (FamilyState.Kin kin : family.members)
                if (kin.role() != FamilyPolicy.Role.CHILD
                        && world.getEntity(kin.id()) instanceof VerdenResidentEntity adult && adult.isAlive()) {
                    to = adult.getBlockPos();
                    break;
                }
        }
        if (!child.getBlockPos().isWithinDistance(to, 4))
            ShopLifeService.walk(child, to.getX(), to.getY(), to.getZ(), 0.7);
        else if (child.getSpeech().isEmpty() && world.getRandom().nextInt(30) == 0)
            child.say(FamilyPolicy.childLine(world.getRandom().nextInt(1000)), 60);
    }

    private static void evening(ServerWorld world, FamilyState state, VerdenResidentEntity resident,
                                Set<VerdenResidentEntity> near) {
        FamilyState.Family family = state.of(resident.getUuid());
        if (family == null || !resident.getSpeech().isEmpty() || world.getRandom().nextInt(16) != 0) return;
        for (VerdenResidentEntity other : near) {
            if (other == resident || other.isBaby() || !other.getSpeech().isEmpty()
                    || state.of(other.getUuid()) != family || other.squaredDistanceTo(resident) > 4 * 4) continue;
            List<String> lines = FamilyPolicy.evening(world.getRandom().nextInt(1000));
            resident.getLookControl().lookAt(other, 30.0F, 30.0F);
            other.getLookControl().lookAt(resident, 30.0F, 30.0F);
            resident.say(lines.get(0), 60);
            // A resposta aparece junto: os balões são curtos e ficam lado a lado.
            other.say(lines.get(1), 80);
            world.spawnParticles(ParticleTypes.HEART, resident.getX(), resident.getY() + 2.1, resident.getZ(),
                    2, 0.2, 0.1, 0.2, 0.0);
            return;
        }
    }

    // ----- ofícios -----

    /** Ferramenta na mão só durante o expediente; quem já anda armado continua como está. */
    private static void tool(VerdenResidentEntity resident, boolean busy) {
        boolean holding = resident.getCommandTags().contains(TOOL);
        if (busy && !holding && resident.getMainHandStack().isEmpty()) {
            Registries.ITEM.getOrEmpty(Identifier.of(job(resident).tool)).ifPresent(item -> {
                resident.equipStack(EquipmentSlot.MAINHAND, new ItemStack(item));
                resident.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
                resident.addCommandTag(TOOL);
            });
        } else if (!busy && holding) {
            resident.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            resident.removeCommandTag(TOOL);
        }
    }

    private static boolean station(TradeLifePolicy.Job job, BlockState state) {
        return switch (job) {
            case FARMER -> state.isIn(BlockTags.CROPS) || state.isOf(Blocks.FARMLAND) || state.isOf(Blocks.HAY_BLOCK);
            case FISHER -> state.isOf(Blocks.WATER) || state.isOf(Blocks.BARREL);
            case SMITH -> state.isIn(BlockTags.ANVIL) || state.isOf(Blocks.BLAST_FURNACE)
                    || state.isOf(Blocks.SMITHING_TABLE) || state.isOf(Blocks.GRINDSTONE);
            case CARPENTER -> state.isOf(Blocks.CRAFTING_TABLE) || state.isIn(BlockTags.LOGS)
                    || state.isOf(Blocks.STONECUTTER);
            case MINER -> state.isOf(Blocks.STONE) || state.isOf(Blocks.COBBLESTONE) || state.isOf(Blocks.ANDESITE);
            case BAKER -> state.isOf(Blocks.FURNACE) || state.isOf(Blocks.SMOKER);
            case HEALER -> state.isIn(BlockTags.FLOWERS);
            case SCRIBE -> state.isOf(Blocks.LECTERN) || state.isOf(Blocks.BOOKSHELF)
                    || state.isOf(Blocks.CARTOGRAPHY_TABLE);
            case WEAVER -> state.isOf(Blocks.LOOM) || state.isIn(BlockTags.WOOL);
            case COOK -> state.isIn(BlockTags.CAMPFIRES) || state.isOf(Blocks.CAULDRON)
                    || state.isOf(Blocks.SMOKER);
        };
    }

    private static SoundEvent sound(TradeLifePolicy.Job job) {
        return switch (job) {
            case FARMER -> SoundEvents.ITEM_HOE_TILL;
            case FISHER -> SoundEvents.ENTITY_FISHING_BOBBER_SPLASH;
            case SMITH -> SoundEvents.BLOCK_ANVIL_USE;
            case CARPENTER -> SoundEvents.ITEM_AXE_STRIP;
            case MINER -> SoundEvents.BLOCK_STONE_HIT;
            case BAKER, COOK -> SoundEvents.BLOCK_FIRE_AMBIENT;
            case HEALER -> SoundEvents.BLOCK_GRASS_BREAK;
            case SCRIBE -> SoundEvents.ITEM_BOOK_PAGE_TURN;
            case WEAVER -> SoundEvents.BLOCK_WOOL_PLACE;
        };
    }

    /** Vai até algo do ofício por perto e trabalha ali; sem nada por perto, só leva a ferramenta. */
    private static void work(ServerWorld world, VerdenResidentEntity resident) {
        TradeLifePolicy.Job job = job(resident);
        BlockPos at = STATIONS.get(resident.getUuid());
        if (at != null && (!world.isChunkLoaded(at) || !station(job, world.getBlockState(at))
                || !at.isWithinDistance(resident.getPos(), 16))) at = null;
        if (at == null) {
            // A procura é cara: um morador de cada vez, em média a cada dez segundos.
            if (world.getRandom().nextInt(5) != 0) return;
            for (BlockPos pos : BlockPos.iterateOutwards(resident.getBlockPos(), 8, 2, 8)) {
                if (!world.isChunkLoaded(pos) || !station(job, world.getBlockState(pos))) continue;
                at = pos.toImmutable();
                break;
            }
            if (at == null) return;
            STATIONS.put(resident.getUuid(), at);
        }
        if (resident.squaredDistanceTo(at.toCenterPos()) > 2.6 * 2.6) {
            ShopLifeService.walk(resident, at.getX(), at.getY(), at.getZ(), 0.5);
            return;
        }
        if (world.getRandom().nextInt(3) != 0) return;
        resident.getNavigation().stop();
        resident.getLookControl().lookAt(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);
        resident.swingHand(Hand.MAIN_HAND);
        BlockState state = world.getBlockState(at);
        world.spawnParticles(state.isOf(Blocks.WATER) ? ParticleTypes.SPLASH
                        : new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
                at.getX() + 0.5, at.getY() + 1.05, at.getZ() + 0.5, 8, 0.25, 0.1, 0.25, 0.02);
        world.playSound(null, at, sound(job), SoundCategory.NEUTRAL, 0.35F, 1.0F);
        if (resident.getSpeech().isEmpty() && world.getRandom().nextInt(5) == 0)
            resident.say(job.lines.get(world.getRandom().nextInt(job.lines.size())), 60);
    }

    // ----- conversa -----

    /** A linha de ofício e casa que aparece em "Sobre você". */
    static String describe(VerdenResidentEntity resident) {
        List<String> parts = new ArrayList<>();
        if (resident.getProfileId().startsWith("local") && !resident.isBaby())
            parts.add("⚒ " + job(resident).title);
        FamilyState.Family family = FamilyState.get((ServerWorld) resident.getWorld()).of(resident.getUuid());
        if (family != null) {
            FamilyPolicy.Role self = FamilyPolicy.Role.RELATIVE;
            List<FamilyPolicy.Member> others = new ArrayList<>();
            for (FamilyState.Kin kin : family.members) {
                if (kin.id().equals(resident.getUuid())) self = kin.role();
                else others.add(new FamilyPolicy.Member(FamilyPolicy.first(kin.name()), kin.role()));
            }
            String home = FamilyPolicy.household(self, others);
            if (!home.isEmpty()) parts.add("⌂ " + home);
        }
        return String.join("  ", parts);
    }
}
