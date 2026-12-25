package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.CommunityEventCalendar;
import io.github.lukvi.verdenworld.core.CommunityActivityCatalog;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.ResidentWorkCatalog;
import io.github.lukvi.verdenworld.core.HouseholdActivityCatalog;
import io.github.lukvi.verdenworld.entity.ResidentHouseholdCatalog;
import io.github.lukvi.verdenworld.core.ResidentWorkCatalog.WorkActivity;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Rotinas dos residentes distribuídos; preserva a agenda original de Amália, Tomás e Ivo em Flerin. */
public final class ResidentRoutineService {
    private static final Map<String, Entry> ENTRY_BY_ID = indexPopulation();
    private record WorkstationCache(int phase, long expiresAt, BlockPos approach) { }
    private static final Map<String, WorkstationCache> WORKSTATION_CACHE = new HashMap<>();
    private static final DailyRoutine AMALIA = new DailyRoutine(List.of(
            segment(0,300,DailyRoutine.Activity.HOME,"home"), segment(300,840,DailyRoutine.Activity.WORK,"bakery"),
            segment(840,1020,DailyRoutine.Activity.SOCIAL,"square"), segment(1020,1440,DailyRoutine.Activity.HOME,"home")));
    private static final DailyRoutine TOMAS = new DailyRoutine(List.of(
            segment(0,360,DailyRoutine.Activity.HOME,"home"), segment(360,720,DailyRoutine.Activity.WORK,"fields"),
            segment(720,900,DailyRoutine.Activity.REST,"home"), segment(900,1140,DailyRoutine.Activity.SOCIAL,"square"),
            segment(1140,1440,DailyRoutine.Activity.HOME,"home")));
    private static final DailyRoutine IVO = new DailyRoutine(List.of(
            segment(0,420,DailyRoutine.Activity.HOME,"home"), segment(420,960,DailyRoutine.Activity.WORK,"workshop"),
            segment(960,1140,DailyRoutine.Activity.SOCIAL,"square"), segment(1140,1440,DailyRoutine.Activity.HOME,"home")));

    private ResidentRoutineService() { }
    private static DailyRoutine.Segment segment(int start,int end,DailyRoutine.Activity activity,String dest) {
        return new DailyRoutine.Segment(start,end,activity,dest);
    }
    public static void register() { ServerTickEvents.END_WORLD_TICK.register(ResidentRoutineService::tick); }

    private static Map<String,Entry> indexPopulation() {
        Map<String,Entry> map=new HashMap<>();
        for (Entry e:ResidentPopulationCatalog.entries())
            map.put(e.profile().id(),e);
        return Map.copyOf(map);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime()%100L!=0L || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        long day = Math.max(0L, world.getTime() / 24_000L);
        long dayTick = Math.floorMod(world.getTimeOfDay(), 24_000L);
        int minute=(int)(dayTick*1440L/24_000L);
        tickDistributedResidents(world, minute, day, dayTick);
        tickFlerinDemoResidents(world, minute);
    }

    private static void tickDistributedResidents(ServerWorld world,int minute,long day,long dayTick) {
        int phase=minute<360?0:minute<720?1:minute<900?2:minute<1140?3:4;
        for (String id:ResidentPopulationCatalog.activeSettlementIds()) {
            Location town=VerdenWorldMod.terrain().byId.get(id);
            if (town==null || town.pending) continue;
            CommunityEventCalendar.Event communityEvent = CommunityEventCalendar.forDay(id, day);
            boolean eventActive = communityEvent.activeAt(dayTick);
            if (communityEvent.startsAt(dayTick)) announceEvent(world, town, id, communityEvent);
            int radius=ResidentPopulationCatalog.settlementRadius(id)+48;
            Box area=new Box(town.x-radius,world.getBottomY(),town.z-radius,town.x+radius,world.getTopY(),town.z+radius);
            for (VerdenResidentEntity resident:world.getEntitiesByType(VerdenWorldMod.RESIDENT,area,VerdenResidentEntity::isAlive)) {
                if (resident.hasVehicle()) continue; // Motoristas montados seguem a rota do transporte.
                Entry entry=ENTRY_BY_ID.get(resident.getProfileId());
                if (entry==null || !entry.settlementId().equals(id)) continue;
                WorkActivity activity=ResidentWorkCatalog.activityFor(resident.getResidentProfile().occupation(),phase);
                if (eventActive) {
                    WorkActivity gathering = new WorkActivity(resident.getResidentProfile().occupation(), phase,
                            communityEvent.activity(), communityEvent.destination(), 0, 0, true);
                    moveToActivity(world,resident,entry,town,gathering);
                } else if (phase == 2) {
                    CommunityActivityCatalog.Activity daily = CommunityActivityCatalog.forResident(
                            resident.getProfileId(), resident.getResidentProfile().occupation(), day);
                    int spreadX = Math.floorMod(daily.rotationIndex(), 7) - 3;
                    int spreadZ = Math.floorMod(daily.rotationIndex() / 7, 7) - 3;
                    WorkActivity community = new WorkActivity(resident.getResidentProfile().occupation(), phase,
                            daily.description(), daily.destination(), spreadX, spreadZ, true);
                    moveToActivity(world,resident,entry,town,community);
                } else if (phase == 4) {
                    moveToHousehold(world, resident, town, day);
                } else if (activity!=null) moveToActivity(world,resident,entry,town,activity);
            }
        }
    }

    private static void announceEvent(ServerWorld world, Location town, String settlementId,
                                      CommunityEventCalendar.Event event) {
        int radius = Math.max(96, ResidentPopulationCatalog.settlementRadius(settlementId) + 48);
        double radiusSquared = (double) radius * radius;
        Text announcement = Text.literal("§6[" + town.name + "] " + event.title() + "§r: "
                + event.description());
        for (var player : world.getPlayers()) {
            if (player.squaredDistanceTo(town.x + 0.5, player.getY(), town.z + 0.5) <= radiusSquared) {
                player.sendMessage(announcement, false);
            }
        }
    }

    private static void moveToHousehold(ServerWorld world, VerdenResidentEntity resident, Location town, long day) {
        ResidentHouseholdCatalog.Household home = ResidentHouseholdCatalog.forResident(resident.getProfileId());
        if (home == null) return;
        int memberIndex = home.members().stream().filter(member -> member.residentId().equals(resident.getProfileId()))
                .mapToInt(ResidentHouseholdCatalog.Member::memberIndex).findFirst().orElse(0);
        HouseholdActivityCatalog.Activity chore = HouseholdActivityCatalog.forResident(
                resident.getResidentProfile().occupation(), day, memberIndex);
        int[][] offsets = {{-1,-1},{1,-1},{-1,1},{1,1}};
        int[] offset = offsets[Math.floorMod(memberIndex, offsets.length)];
        int x = town.x + home.centerX() + offset[0], z = town.z + home.centerZ() + offset[1];
        if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) return;

        // La casa deixa de ser apenas um ponto abstrato: quando há uma cama construída
        // perto do endereço familiar, o morador procura uma posição livre ao lado dela.
        BlockPos bedApproach = findBedApproach(world, x, z, resident.getBlockPos());
        if (bedApproach != null) {
            x = bedApproach.getX();
            z = bedApproach.getZ();
        }
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= world.getBottomY()) return;
        BlockPos pos = bedApproach == null ? new BlockPos(x, y, z) : bedApproach;
        if (!world.getBlockState(pos).isAir() || !world.getBlockState(pos.up()).isAir()
                || !world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) return;
        if (resident.squaredDistanceTo(x + 0.5, pos.getY(), z + 0.5) <= 4.0) {
            resident.getNavigation().stop();
            if (chore != null && world.getTime() % 200L == 0L) resident.swingHand(Hand.MAIN_HAND);
        } else if (resident.getNavigation().isIdle()) resident.getNavigation().startMovingTo(x + 0.5, pos.getY(), z + 0.5, 0.65);
    }

    /**
     * Procura camas já geradas/construídas próximas ao endereço do lar. A busca nunca
     * carrega chunks e só escolhe uma casa que tenha espaço de circulação ao lado da cama.
     */
    private static BlockPos findBedApproach(ServerWorld world, int homeX, int homeZ, BlockPos residentPos) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
            int bx = homeX + dx, bz = homeZ + dz;
            if (world.getChunkManager().getWorldChunk(bx >> 4, bz >> 4, false) == null) continue;
            int surface = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            for (int dy = -1; dy <= 6; dy++) {
                BlockPos bed = new BlockPos(bx, surface + dy, bz);
                if (!world.getBlockState(bed).isIn(BlockTags.BEDS)) continue;
                for (int[] side : sides) {
                    BlockPos approach = bed.add(side[0], 0, side[1]);
                    if (world.getChunkManager().getWorldChunk(approach.getX() >> 4, approach.getZ() >> 4, false) == null) continue;
                    if (!world.getBlockState(approach).isAir() || !world.getBlockState(approach.up()).isAir()
                            || !world.getBlockState(approach.down()).isSolidBlock(world, approach.down())) continue;
                    double homeDistance = dx * dx + dz * dz;
                    double residentDistance = residentPos.getSquaredDistance(approach);
                    double score = homeDistance * 2.0 + residentDistance * 0.15;
                    if (score < bestScore) {
                        bestScore = score;
                        best = approach.toImmutable();
                    }
                }
            }
        }
        return best;
    }

    private static void moveToActivity(ServerWorld world,VerdenResidentEntity resident,Entry entry,
                                       Location town,WorkActivity activity) {
        int x,z;
        switch(activity.destination()) {
            case "home" -> { x=town.x+entry.offsetX(); z=town.z+entry.offsetZ(); }
            case "market" -> { int h=resident.getProfileId().hashCode(); x=town.x+Math.floorMod(h,17)-8; z=town.z+8+Math.floorMod(h/7,13); }
            case "square" -> { int h=resident.getProfileId().hashCode(); x=town.x+Math.floorMod(h,13)-6; z=town.z+Math.floorMod(h/11,11)-5; }
            case "patrol" -> {
                int d=Math.floorMod(resident.getProfileId().hashCode(),4), step=18+Math.floorMod((int)(world.getTime()/100L),4)*8;
                x=town.x+(d==0?step:d==1?-step:0); z=town.z+(d==2?step:d==3?-step:0);
            }
            case "workshop", "stable", "farm", "kitchen", "warehouse", "clinic", "school",
                    "library", "archive", "observatory", "museum", "temple", "garden", "greenhouse",
                    "river", "road", "trail", "cave", "camp", "overlook", "ruins", "mountain_pass",
                    "training_yard", "wall", "gate", "armory", "arena", "outpost", "bridge",
                    "archery_range", "arcane_hall", "training_circle", "map_room", "scribe",
                    "caravan", "port", "guard_post" -> {
                int anchor = activity.destination().hashCode();
                x = town.x + Math.floorMod(anchor, 49) - 24 + activity.offsetX();
                z = town.z + Math.floorMod(anchor / 31, 49) - 24 + activity.offsetZ();
            }
            default -> { x=town.x+entry.offsetX()+activity.offsetX(); z=town.z+entry.offsetZ()+activity.offsetZ(); }
        }
        // Profissionais procuram estações de trabalho reais quando há uma por perto.
        // O destino genérico continua como fallback para estruturas ainda sem mobiliário.
        if (activity.animate()) {
            BlockPos workstation = workstationFor(world, resident, activity, x, z);
            if (workstation != null) {
                x = workstation.getX();
                z = workstation.getZ();
            }
        }
        // Não carrega chunks à força: só navega para destinos já carregados.
        if(world.getChunkManager().getWorldChunk(x>>4,z>>4,false)==null) return;
        int y=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
        if(y<=world.getBottomY()) return;
        BlockPos pos=new BlockPos(x,y,z);
        if(!world.getBlockState(pos).isAir() || !world.getBlockState(pos.up()).isAir()
                || !world.getBlockState(pos.down()).isSolidBlock(world,pos.down())) return;
        if(resident.squaredDistanceTo(x+0.5,y,z+0.5)<=4.0) {
            resident.getNavigation().stop();
            if(activity.animate() && world.getTime()%200L==0L) resident.swingHand(Hand.MAIN_HAND);
        } else if(resident.getNavigation().isIdle()) resident.getNavigation().startMovingTo(x+0.5,y,z+0.5,0.65);
    }

    private static BlockPos workstationFor(ServerWorld world, VerdenResidentEntity resident,
                                                WorkActivity activity, int centerX, int centerZ) {
        String id = resident.getProfileId();
        WorkstationCache cached = WORKSTATION_CACHE.get(id);
        if (cached != null && cached.phase() == activity.phase() && cached.expiresAt() > world.getTime()) {
            BlockPos target = cached.approach();
            if (target == null || world.getChunkManager().getWorldChunk(
                    target.getX() >> 4, target.getZ() >> 4, false) != null) return target;
            return null;
        }
        BlockPos found = findWorkstation(world, centerX, centerZ,
                resident.getResidentProfile().occupation(), resident.getBlockPos());
        WORKSTATION_CACHE.put(id, new WorkstationCache(activity.phase(), world.getTime() + 600L, found));
        return found;
    }

    /**
     * Localiza uma estação compatível com o ofício em um raio curto do setor de trabalho.
     * A busca só consulta chunks carregados e exige uma posição livre ao lado do bloco.
     */
    private static BlockPos findWorkstation(ServerWorld world, int centerX, int centerZ,
                                             String occupation, BlockPos residentPos) {
        String role = occupation == null ? "" : occupation.toLowerCase(java.util.Locale.ROOT);
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int dx = -12; dx <= 12; dx++) for (int dz = -12; dz <= 12; dz++) {
            int bx = centerX + dx, bz = centerZ + dz;
            if (world.getChunkManager().getWorldChunk(bx >> 4, bz >> 4, false) == null) continue;
            int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            if (top <= world.getBottomY()) continue;
            BlockPos station = new BlockPos(bx, top - 1, bz);
            if (!isWorkstation(world.getBlockState(station).getBlock(), role)) continue;
            for (int[] side : sides) {
                BlockPos approach = station.add(side[0], 1, side[1]);
                if (world.getChunkManager().getWorldChunk(approach.getX() >> 4, approach.getZ() >> 4, false) == null) continue;
                if (!world.getBlockState(approach).isAir() || !world.getBlockState(approach.up()).isAir()
                        || !world.getBlockState(approach.down()).isSolidBlock(world, approach.down())) continue;
                double score = residentPos.getSquaredDistance(approach) + (dx * dx + dz * dz) * 0.35;
                if (score < bestScore) {
                    bestScore = score;
                    best = approach.toImmutable();
                }
            }
        }
        return best;
    }

    private static boolean isWorkstation(Block block, String role) {
        return switch (role) {
            case "ferreiro", "armeiro", "joalheiro" ->
                    block == Blocks.ANVIL || block == Blocks.SMITHING_TABLE || block == Blocks.BLAST_FURNACE;
            case "alfaiate" -> block == Blocks.LOOM;
            case "carpinteiro" -> block == Blocks.CRAFTING_TABLE || block == Blocks.STONECUTTER;
            case "pedreiro" -> block == Blocks.STONECUTTER;
            case "padeiro", "cozinheiro", "estalajadeiro" ->
                    block == Blocks.FURNACE || block == Blocks.SMOKER || block == Blocks.CRAFTING_TABLE;
            case "agricultor" -> block == Blocks.COMPOSTER || block == Blocks.FARMLAND;
            case "criador de animais" -> block == Blocks.HAY_BLOCK || block == Blocks.COMPOSTER;
            case "pescador", "mercador", "curtidor" -> block == Blocks.BARREL || block == Blocks.CAULDRON;
            case "escriba", "bibliotecário" -> block == Blocks.LECTERN || block == Blocks.BOOKSHELF;
            case "guarda" -> block == Blocks.GRINDSTONE || block == Blocks.IRON_BARS;
            case "médico", "herbalista" -> block == Blocks.BREWING_STAND || block == Blocks.CAULDRON;
            case "mensageiro" -> block == Blocks.BARREL || block == Blocks.LECTERN;
            default -> false;
        };
    }

    /** Agenda legada preservada sem alterar a população ou a geração de Flerin. */
    private static void tickFlerinDemoResidents(ServerWorld world,int minute) {
        Location flerin=VerdenWorldMod.terrain().byId.get("flerin");
        if(flerin==null) return;
        Box area=new Box(flerin.x-420,world.getBottomY(),flerin.z-360,flerin.x+420,world.getTopY(),flerin.z+360);
        for(VerdenResidentEntity resident:world.getEntitiesByType(VerdenWorldMod.RESIDENT,area,VerdenResidentEntity::isAlive)) {
            if (resident.hasVehicle()) continue;
            DailyRoutine routine=switch(resident.getProfileId()) { case "amalia"->AMALIA; case "tomas"->TOMAS; case "ivo"->IVO; default->null; };
            if(routine==null) continue;
            String destination=routine.destinationAt(minute);
            if(destination==null) continue;
            int[] offset=destinationOffset(resident.getProfileId(),destination);
            int x=flerin.x+offset[0],z=flerin.z+offset[1];
            world.getChunk(x>>4,z>>4);
            int y=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            double distance=resident.squaredDistanceTo(x+0.5,y,z+0.5);
            if(distance<=4.0) resident.getNavigation().stop();
            else if(resident.getNavigation().isIdle()) resident.getNavigation().startMovingTo(x+0.5,y,z+0.5,0.65);
        }
    }
    private static int[] destinationOffset(String profile,String destination) {
        if("home".equals(destination)) return switch(profile) {
            case "amalia"->new int[]{-12,-7}; case "tomas"->new int[]{13,-4}; default->new int[]{2,14}; };
        return switch(destination) { case "bakery"->new int[]{52,-128}; case "fields"->new int[]{260,190};
            case "workshop"->new int[]{-235,12}; case "square"->new int[]{8,12}; default->new int[]{8,12}; };
    }
}