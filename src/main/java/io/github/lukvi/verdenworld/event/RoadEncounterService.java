package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.RegionalReputationPolicy;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.Difficulty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RoadEncounterPolicy;
import io.github.lukvi.verdenworld.core.TravelerDeparturePolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import io.github.lukvi.verdenworld.world.RegionalRoadStructures;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

/**
 * Encontros ocasionais com viajantes em áreas afastadas de assentamentos.
 * O viajante é um figurante original de gameplay, não um NPC canônico
 * nem a afirmação de uma rota fixa nos livros.
 */
public final class RoadEncounterService {
    private static final int CHECK_INTERVAL_TICKS = 1200;
    private static final int SETTLEMENT_CLEARANCE = 72;
    private static final int ENCOUNTER_RADIUS = 112;
    private static final int[][] OFFSETS = {
            {28, 8}, {-31, 12}, {14, -34}, {-22, -29},
            {39, -18}, {-8, 42}, {45, 27}, {-43, -35}
    };

    /** Prefixo dos pedidos de compra à caravana: {@code caravana:<mercador>:<item>}. */
    public static final String PREFIX = "caravana:";
    private static final String CARAVAN = "verden_caravana", PLEA_BREAD = "verden_pede_pao",
            PLEA_POTION = "verden_pede_pocao", TEMPORARY = "verden_ate:";

    private RoadEncounterService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(RoadEncounterService::tick);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity server)
                    || !(entity instanceof VerdenResidentEntity resident)) return ActionResult.PASS;
            if (resident.getCommandTags().contains(CARAVAN)) {
                openCaravan(server, resident);
                return ActionResult.SUCCESS;
            }
            if (resident.getCommandTags().contains(PLEA_BREAD) || resident.getCommandTags().contains(PLEA_POTION)) {
                help(server, resident);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> {
            var encounter = CommandManager.literal("encontro").requires(source -> source.hasPermissionLevel(2));
            for (var entry : Map.of("viajante", RoadEncounterPolicy.Kind.TRAVELER, "pedido", RoadEncounterPolicy.Kind.PLEA,
                    "caravana", RoadEncounterPolicy.Kind.CARAVAN, "emboscada", RoadEncounterPolicy.Kind.AMBUSH).entrySet())
                encounter.then(CommandManager.literal(entry.getKey()).executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    ServerWorld world = player.getServerWorld();
                    BlockPos ahead = player.getBlockPos().offset(player.getHorizontalFacing(), 6);
                    BlockPos feet = new BlockPos(ahead.getX(), world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                            ahead.getX(), ahead.getZ()), ahead.getZ());
                    create(world, player, entry.getValue(), feet);
                    return 1;
                }));
            dispatcher.register(CommandManager.literal("verden").then(encounter));
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % CHECK_INTERVAL_TICKS != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        removeExpired(world);

        VerdenTerrain terrain = VerdenWorldMod.terrain();
        for (ServerPlayerEntity player : world.getPlayers()) {
            // Espectadores não devem materializar entidades; tempestades fortes
            // também suspendem novos encontros até o tempo melhorar.
            if (!RoadEncounterPolicy.shouldRoll(player.isSpectator(), world.isThundering())) continue;
            // Quem está numa viagem contratada tem os imprevistos dela.
            if (VoyageService.traveling(player.getUuid())) continue;
            int chanceDenominator = RoadEncounterPolicy.chanceDenominator(
                    hasActiveTravelEvent(world, terrain, player));
            if (world.random.nextInt(chanceDenominator) != 0) continue;
            if (!RoadEncounterPolicy.shouldSpawn(
                    hasNearbyTraveler(world, player), nearSettlement(terrain, player))) continue;
            RoadEncounterPolicy.Kind kind = RoadEncounterPolicy.pick(world.random.nextInt(100), world.isNight(),
                    world.getDifficulty() == Difficulty.PEACEFUL);
            if (kind == RoadEncounterPolicy.Kind.TRAVELER) {
                spawnTraveler(world, terrain, player);
                continue;
            }
            BlockPos spot = findSpot(world, terrain, player);
            if (spot != null) create(world, player, kind, spot);
        }
    }

    private static boolean hasActiveTravelEvent(ServerWorld world, VerdenTerrain terrain, ServerPlayerEntity player) {
        Location nearest = terrain.nearestLocation(player.getBlockX(), player.getBlockZ());
        if (nearest == null || nearest.region == null || nearest.region.isBlank()) return false;
        long day = VerdenCalendar.atWorldTicks(world.getTime()).dayOfWorld();
        return PlayerProgressState.get(world).worldEvents()
                .activeOn(day, nearest.region.toLowerCase(java.util.Locale.ROOT)).stream()
                .anyMatch(event -> event.category() == WorldEvent.Category.TRAVEL);
    }

    private static boolean hasNearbyTraveler(ServerWorld world, ServerPlayerEntity player) {
        Box area = player.getBoundingBox().expand(ENCOUNTER_RADIUS, 48.0, ENCOUNTER_RADIUS);
        return !world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                resident -> resident.isAlive() && ResidentProfile.TRAVELER.id().equals(resident.getProfileId())
                        && !CompanionService.isCompanion(resident)
                        && !PartyService.inParty(resident)).isEmpty();
    }

    private static boolean nearSettlement(VerdenTerrain terrain, ServerPlayerEntity player) {
        return nearSettlement(terrain, player.getX(), player.getZ());
    }

    private static boolean nearSettlement(VerdenTerrain terrain, double x, double z) {
        for (Location location : terrain.locations) {
            if (io.github.lukvi.verdenworld.core.SettlementClearancePolicy.blocksEncounterAt(
                    location.pending, location.isSettlement(), location.x, location.z,
                    x, z, SETTLEMENT_CLEARANCE)) return true;
        }
        return false;
    }

    /** Um ponto seguro no acostamento de uma estrada perto do jogador, ou {@code null}. */
    private static BlockPos findSpot(ServerWorld world, VerdenTerrain terrain, ServerPlayerEntity player) {
        int start = world.random.nextInt(OFFSETS.length);
        for (int attempt = 0; attempt < OFFSETS.length; attempt++) {
            int[] offset = OFFSETS[(start + attempt) % OFFSETS.length];
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            // Encontros acontecem no acostamento de uma estrada existente, não em qualquer clareira.
            double roadDistance = RegionalRoadStructures.distanceToRoad(terrain, x + 0.5, z + 0.5);
            if (roadDistance < 6.0D || roadDistance > 12.0D) continue;
            // O ponto escolhido pode cair dentro de uma cidade mesmo com o jogador longe dela.
            if (nearSettlement(terrain, x + 0.5, z + 0.5)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            if (!ResidentPopulationService.isSafeResidentGround(world, feet.down())) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;
            return feet;
        }
        return null;
    }

    private static void create(ServerWorld world, ServerPlayerEntity player, RoadEncounterPolicy.Kind kind,
                               BlockPos feet) {
        switch (kind) {
            case TRAVELER -> {
                if (traveler(world, feet, null) != null)
                    buildSmallRoadsideCamp(world, feet.getX(), feet.getY(), feet.getZ());
            }
            case PLEA -> {
                boolean potion = world.random.nextInt(3) == 0;
                VerdenResidentEntity wounded = traveler(world, feet, "Viajante em apuros");
                if (wounded == null) return;
                wounded.addCommandTag(potion ? PLEA_POTION : PLEA_BREAD);
                tell(player, potion ? "Alguém ferido chama da beira da estrada."
                        : "Um viajante faminto pede ajuda na beira da estrada.");
            }
            case CARAVAN -> caravan(world, player, feet);
            case AMBUSH -> ambush(world, player);
        }
    }

    private static VerdenResidentEntity traveler(ServerWorld world, BlockPos feet, String name) {
        VerdenResidentEntity traveler = VerdenWorldMod.RESIDENT.create(world);
        if (traveler == null) return null;
        traveler.assignProfile(ResidentProfile.TRAVELER);
        traveler.scheduleTravelerDeparture(world.getTime(), TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS);
        traveler.setCustomNameVisible(name != null);
        if (name != null) traveler.setCustomName(Text.literal(name));
        traveler.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                world.random.nextFloat() * 360.0F, 0.0F);
        // A checagem de pés/cabeça não cobre a largura e a altura reais da entidade.
        if (!world.isSpaceEmpty(traveler) || !world.spawnEntity(traveler)) {
            traveler.discard();
            return null;
        }
        return traveler;
    }

    private static int ground(ServerWorld world, int x, int z) {
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    // ------------------------------------------------------------------ caravana

    private static void caravan(ServerWorld world, ServerPlayerEntity player, BlockPos feet) {
        VerdenResidentEntity merchant = traveler(world, feet, "Mercador da caravana");
        if (merchant == null) return;
        merchant.addCommandTag(CARAVAN);
        VerdenResidentEntity guard = traveler(world,
                new BlockPos(feet.getX() + 2, ground(world, feet.getX() + 2, feet.getZ()), feet.getZ()),
                "Escolta da caravana");
        if (guard != null) guard.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        for (BlockPos at : new BlockPos[]{feet.west(3), feet.south(3)}) {
            LlamaEntity llama = EntityType.LLAMA.create(world);
            if (llama == null) continue;
            llama.refreshPositionAndAngles(at.getX() + 0.5, ground(world, at.getX(), at.getZ()), at.getZ() + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            llama.setTame(true);
            llama.setHasChest(true);
            llama.addCommandTag(expiring(world));
            if (world.isSpaceEmpty(llama)) world.spawnEntity(llama);
        }
        tell(player, "Uma caravana parou na estrada. Fale com o mercador.");
    }

    private record Ware(Item item, int count, int price) { }

    private static List<Ware> wares() {
        return List.of(new Ware(VerdenWorldMod.HEALING_POTION, 1, 12), new Ware(VerdenWorldMod.MILITARY_RATION, 3, 8),
                new Ware(VerdenWorldMod.TRAVEL_STEW, 2, 7), new Ware(Items.ARROW, 16, 6), new Ware(Items.SADDLE, 1, 30));
    }

    private static int price(ServerPlayerEntity player, Ware ware) {
        Location nearest = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
        return RegionalReputationPolicy.purchasePrice(ware.price(), nearest == null ? 0
                : PlayerProgressState.get(player.getServerWorld()).regionalReputation(player.getUuid(), nearest.region));
    }

    private static void openCaravan(ServerPlayerEntity player, VerdenResidentEntity merchant) {
        NbtCompound data = new NbtCompound();
        data.putString("screen", "caravana");
        data.putString("title", "Mercadorias da caravana");
        data.putString("subtitle", "Pagamento em Mønters");
        NbtList rows = new NbtList();
        List<Ware> wares = wares();
        for (int i = 0; i < wares.size(); i++) {
            Ware ware = wares.get(i);
            String name = ware.count() + " × " + ware.item().getName().getString();
            NbtCompound row = new NbtCompound();
            row.putString("text", name);
            row.putString("info", price(player, ware) + " Mønters");
            row.putString("detail", name);
            row.putString("request", PREFIX + merchant.getUuid() + ":" + i);
            row.putString("action", "Comprar");
            row.putInt("color", 0xFFF0EEE8);
            rows.add(row);
        }
        data.put("rows", rows);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    static void buy(ServerPlayerEntity player, String request) {
        String[] parts = request.substring(PREFIX.length()).split(":");
        if (parts.length != 2) return;
        UUID id;
        int index;
        try {
            id = UUID.fromString(parts[0]);
            index = Integer.parseInt(parts[1]);
        } catch (IllegalArgumentException invalid) {
            return;
        }
        Entity merchant = player.getServerWorld().getEntity(id);
        List<Ware> wares = wares();
        if (merchant == null || !merchant.getCommandTags().contains(CARAVAN) || index < 0 || index >= wares.size()
                || player.squaredDistanceTo(merchant) > 64) {
            tell(player, "A caravana já não está ao alcance.");
            return;
        }
        Ware ware = wares.get(index);
        int cost = player.isCreative() ? 0 : price(player, ware);
        if (FastTravelService.money(player) < cost) {
            tell(player, "Custa " + cost + " Mønters.");
            return;
        }
        if (cost > 0) FastTravelService.pay(player, cost);
        player.getInventory().offerOrDrop(new ItemStack(ware.item(), ware.count()));
    }

    // ------------------------------------------------------------------ pedido de ajuda

    private static void help(ServerPlayerEntity player, VerdenResidentEntity resident) {
        boolean potion = resident.getCommandTags().contains(PLEA_POTION);
        Item wanted = potion ? VerdenWorldMod.HEALING_POTION : Items.BREAD;
        int amount = potion ? 1 : 4;
        ItemStack held = player.getMainHandStack();
        if (!held.isOf(wanted) || held.getCount() < amount) {
            tell(player, potion ? "\"Estou ferido... preciso de uma poção de cura.\" (segure-a e fale comigo)"
                    : "\"Há dias não como. Me arranja 4 pães?\" (segure-os e fale comigo)");
            return;
        }
        held.decrement(amount);
        resident.removeCommandTag(PLEA_BREAD);
        resident.removeCommandTag(PLEA_POTION);
        resident.setCustomName(Text.literal("Viajante agradecido"));
        int monters = potion ? 20 : 10, experience = potion ? 80 : 40;
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, monters));
        progress.earnCharacterExperience(player.getUuid(), experience);
        Location nearest = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
        if (nearest != null) progress.earnRegionalReputation(player.getUuid(), nearest.region, 3);
        tell(player, "\"Que os deuses lhe paguem. Fique com isto.\" +" + monters + " Mønters, +" + experience + " XP.");
    }

    // ------------------------------------------------------------------ emboscada

    private static void ambush(ServerWorld world, ServerPlayerEntity player) {
        int spawned = 0;
        double start = world.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 6 && spawned < 3; i++) {
            double angle = start + i * Math.PI / 3;
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * 12);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * 12);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            BlockPos feet = new BlockPos(x, ground(world, x, z), z);
            if (!ResidentPopulationService.isSafeResidentGround(world, feet.down())) continue;
            var bandit = (spawned == 2 ? MedievalContent.BANDIT_ARCHER : MedievalContent.BANDIT).create(world);
            if (bandit == null) continue;
            bandit.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, 0.0F, 0.0F);
            if (!world.isSpaceEmpty(bandit)) continue;
            bandit.initialize(world, world.getLocalDifficulty(feet), SpawnReason.EVENT, null);
            bandit.addCommandTag(expiring(world));
            bandit.setTarget(player);
            if (world.spawnEntity(bandit)) spawned++;
        }
        if (spawned > 0) tell(player, "Emboscada! Bandidos cercam a estrada.");
    }

    private static String expiring(ServerWorld world) {
        return TEMPORARY + (world.getTime() + TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS);
    }

    /** Lhamas e bandidos de um encontro não ficam para sempre no mundo. */
    private static void removeExpired(ServerWorld world) {
        List<Entity> gone = new ArrayList<>();
        for (Entity entity : world.iterateEntities())
            for (String tag : entity.getCommandTags())
                if (tag.startsWith(TEMPORARY) && world.getTime() > Long.parseLong(tag.substring(TEMPORARY.length()))) {
                    gone.add(entity);
                    break;
                }
        gone.forEach(Entity::discard);
    }

    private static void tell(ServerPlayerEntity player, String message) {
        player.sendMessage(Text.literal(message), false);
    }

    private static void spawnTraveler(ServerWorld world, VerdenTerrain terrain, ServerPlayerEntity player) {
        int start = world.random.nextInt(OFFSETS.length);
        for (int attempt = 0; attempt < OFFSETS.length; attempt++) {
            int[] offset = OFFSETS[(start + attempt) % OFFSETS.length];
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            // Encontros acontecem no acostamento de uma estrada existente, não
            // em qualquer clareira aleatória. Mantemos espaço para o pequeno
            // acampamento sem ocupar a faixa de passagem.
            double roadDistance = RegionalRoadStructures.distanceToRoad(terrain, x + 0.5, z + 0.5);
            if (roadDistance < 6.0D || roadDistance > 12.0D) continue;
            // O jogador pode estar longe da cidade enquanto o offset escolhido cai
            // dentro dela; valide o local efetivo antes de criar entidade ou acampamento.
            if (nearSettlement(terrain, x + 0.5, z + 0.5)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            if (!ResidentPopulationService.isSafeResidentGround(world, floor)) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;

            VerdenResidentEntity traveler = VerdenWorldMod.RESIDENT.create(world);
            if (traveler == null) continue;
            traveler.assignProfile(ResidentProfile.TRAVELER);
            traveler.scheduleTravelerDeparture(world.getTime(), TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS);
            traveler.setCustomNameVisible(false);
            traveler.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            // A checagem de pés/cabeça não cobre a largura e a altura reais
            // da entidade; rejeita galhos, paredes e outros obstáculos no AABB.
            if (!world.isSpaceEmpty(traveler)) continue;
            if (!world.spawnEntity(traveler)) {
                traveler.discard();
                continue;
            }
            boolean campBuilt = buildSmallRoadsideCamp(world, x, y, z);
            VerdenWorldMod.LOG.debug("Encontro de estrada: viajante apareceu em ({}, {}, {}); acampamento={}",
                    x, y, z, campBuilt);
            return;
        }
    }

    /**
     * Pequeno abrigo improvisado, construído apenas em espaço vazio e em terreno
     * já sólido. É uma ambientação temporária de gameplay, não arquitetura canônica.
     */
    private static boolean allChunksLoaded(ServerWorld world, BlockPos[] positions) {
        for (BlockPos pos : positions) {
            if (!world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        }
        return true;
    }

    private static boolean buildSmallRoadsideCamp(ServerWorld world, int x, int y, int z) {
        boolean alongX = world.random.nextBoolean();
        int dx = alongX ? 1 : 0;
        int dz = alongX ? 0 : 1;
        BlockPos leftPost = new BlockPos(x - dx, y, z - dz);
        BlockPos rightPost = new BlockPos(x + dx, y, z + dz);
        BlockPos roof = new BlockPos(x, y + 2, z);
        BlockPos leftTop = leftPost.up();
        BlockPos rightTop = rightPost.up();
        BlockPos fire = new BlockPos(x + dz * 2, y, z + dx * 2);
        BlockPos supplies = new BlockPos(x - dz * 2, y, z - dx * 2);
        BlockPos[] airPositions = {leftPost, rightPost, roof, leftTop, rightTop, fire, supplies};
        BlockPos[] floorPositions = {leftPost.down(), rightPost.down(), fire.down(), supplies.down()};

        // A barraca pode atravessar uma borda de chunk mesmo quando o viajante
        // está num chunk carregado. Validar o conjunto inteiro evita leituras
        // que forcem chunks vizinhos a carregar durante um encontro aleatório.
        if (!allChunksLoaded(world, airPositions) || !allChunksLoaded(world, floorPositions)) return false;

        for (BlockPos pos : airPositions) {
            if (!world.getBlockState(pos).isAir() || !world.getFluidState(pos).isEmpty()) return false;
        }
        for (BlockPos pos : floorPositions) {
            if (!ResidentPopulationService.isSafeResidentGround(world, pos)) return false;
        }

        // Três paletas simples e duas orientações dão variedade sem ampliar
        // a área ocupada nem transformar o abrigo em arquitetura canônica.
        int style = world.random.nextInt(3);
        var log = switch (style) {
            case 1 -> Blocks.DARK_OAK_LOG.getDefaultState();
            case 2 -> Blocks.BIRCH_LOG.getDefaultState();
            default -> Blocks.SPRUCE_LOG.getDefaultState();
        };
        var fence = switch (style) {
            case 1 -> Blocks.DARK_OAK_FENCE.getDefaultState();
            case 2 -> Blocks.BIRCH_FENCE.getDefaultState();
            default -> Blocks.SPRUCE_FENCE.getDefaultState();
        };
        var cloth = switch (style) {
            case 1 -> Blocks.LIGHT_GRAY_WOOL.getDefaultState();
            case 2 -> Blocks.BROWN_WOOL.getDefaultState();
            default -> Blocks.WHITE_WOOL.getDefaultState();
        };
        world.setBlockState(leftPost, log);
        world.setBlockState(rightPost, log);
        world.setBlockState(leftTop, fence);
        world.setBlockState(rightTop, fence);
        world.setBlockState(roof, cloth);
        world.setBlockState(fire, Blocks.CAMPFIRE.getDefaultState());
        world.setBlockState(supplies, Blocks.BARREL.getDefaultState());
        if (world.getBlockEntity(supplies) instanceof BarrelBlockEntity barrel) {
            barrel.setStack(0, new ItemStack(Items.BREAD, 2 + world.random.nextInt(3)));
            barrel.setStack(1, new ItemStack(Items.TORCH, 4 + world.random.nextInt(3)));
            ItemStack extra = world.random.nextBoolean()
                    ? new ItemStack(Items.COOKED_COD)
                    : new ItemStack(Items.APPLE, 1 + world.random.nextInt(2));
            barrel.setStack(2, extra);
            barrel.markDirty();
        }
        return true;
    }
}
