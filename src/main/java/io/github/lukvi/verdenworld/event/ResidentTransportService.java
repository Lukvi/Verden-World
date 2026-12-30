package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.TransportCatalog;
import io.github.lukvi.verdenworld.core.TransportItinerary;
import io.github.lukvi.verdenworld.core.SettlementRoutePlanner;
import io.github.lukvi.verdenworld.core.Location;
import net.minecraft.entity.Entity;
import io.github.lukvi.verdenworld.core.CargoSlotPlanner;
import io.github.lukvi.verdenworld.core.RegionalProduction;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.entity.SailingVesselEntity;
import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import io.github.lukvi.verdenworld.entity.VerdenMerchantShipEntity;
import io.github.lukvi.verdenworld.entity.VerdenPassengerCarriageEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenSailingBoatEntity;
import io.github.lukvi.verdenworld.player.RegionalEconomyState;
import io.github.lukvi.verdenworld.player.TransportJourneyState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Materializa veículos de moradores próximos aos jogadores.
 * Rotas locais são adaptações; a busca usa somente chunks carregados.
 */
public final class ResidentTransportService {
    private static final String HORSE_TAG = "verden_npc_vehicle_horse";
    private static final String CART_TAG = "verden_npc_caravan_cart";
    private static final String WATERCRAFT_TAG = "verden_npc_watercraft";
    private static final String ORIGIN_X_PREFIX = "verden_origin_x_";
    private static final String ORIGIN_Z_PREFIX = "verden_origin_z_";
    private static final int MAX_VEHICLES_NEAR_PLAYER = 3;
    private static final int[][] ROUTE = {{16, 0}, {0, 16}, {-16, 0}, {0, -16}};
    private static final Map<String, Entry> ENTRY_BY_ID = indexEntries();

    private ResidentTransportService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ResidentTransportService::tick);
    }

    private static Map<String, Entry> indexEntries() {
        Map<String, Entry> entries = new HashMap<>();
        for (Entry entry : ResidentPopulationCatalog.entries()) entries.put(entry.profile().id(), entry);
        return Map.copyOf(entries);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 80L != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        tickLoadedCaravans(world);
        tickLoadedWatercraft(world);
        tickPhysicalManifests(world);
        advanceJourneyLifecycle(world);

        for (ServerPlayerEntity player : world.getPlayers()) {
            Box activeArea = player.getBoundingBox().expand(128.0, 40.0, 128.0);
            int active = world.getEntitiesByType(EntityType.HORSE, activeArea,
                    horse -> horse.isAlive() && horse.getCommandTags().contains(HORSE_TAG)).size();
            active += world.getEntitiesByClass(VerdenSailingBoatEntity.class, activeArea, entity -> entity.isAlive()).size();
            active += world.getEntitiesByClass(VerdenMerchantShipEntity.class, activeArea, entity -> entity.isAlive()).size();
            active += world.getEntitiesByClass(VerdenPassengerCarriageEntity.class, activeArea, entity -> entity.isAlive()).size();
            if (active >= MAX_VEHICLES_NEAR_PLAYER) continue;

            Box residentArea = player.getBoundingBox().expand(40.0, 24.0, 40.0);
            List<VerdenResidentEntity> residents = world.getEntitiesByType(
                    VerdenWorldMod.RESIDENT, residentArea,
                    resident -> resident.isAlive() && !resident.hasVehicle() && !PartyService.inParty(resident));
            for (VerdenResidentEntity resident : residents) {
                if (active >= MAX_VEHICLES_NEAR_PLAYER) break;
                Entry entry = ENTRY_BY_ID.get(resident.getProfileId());
                if (entry == null) continue;
                TransportCatalog.Kind kind = TransportCatalog.forOccupation(
                        resident.getResidentProfile().occupation());
                if (kind == null || hasNearbyVehicle(world, resident)) continue;
                if (spawnVehicle(world, resident, kind, entry)) active++;
            }
        }
    }

    private static boolean hasNearbyVehicle(ServerWorld world, VerdenResidentEntity resident) {
        Box area = resident.getBoundingBox().expand(72.0, 24.0, 72.0);
        if (!world.getEntitiesByType(EntityType.HORSE, area,
                horse -> horse.isAlive() && horse.getCommandTags().contains(HORSE_TAG)).isEmpty()) return true;
        if (!world.getEntitiesByClass(VerdenPassengerCarriageEntity.class, area, entity -> entity.isAlive()).isEmpty())
            return true;
        if (!world.getEntitiesByClass(VerdenSailingBoatEntity.class, area, entity -> entity.isAlive()).isEmpty())
            return true;
        return !world.getEntitiesByClass(VerdenMerchantShipEntity.class, area, entity -> entity.isAlive()).isEmpty();
    }

    private static boolean spawnVehicle(ServerWorld world, VerdenResidentEntity driver,
                                        TransportCatalog.Kind kind, Entry entry) {
        if (kind == TransportCatalog.Kind.SMALL_SAILBOAT || kind == TransportCatalog.Kind.MERCHANT_SHIP)
            return spawnWatercraft(world, driver, kind, entry);

        BlockPos spawn = findSafeGround(world, driver.getBlockPos().getX() + 2,
                driver.getBlockPos().getZ() + 1, 5);
        if (spawn == null) return false;
        HorseEntity horse = EntityType.HORSE.create(world);
        if (horse == null) return false;
        horse.refreshPositionAndAngles(spawn.getX() + 0.5, spawn.getY(),
                spawn.getZ() + 0.5, driver.getYaw(), 0.0F);
        horse.setTame(true);
        horse.setPersistent();
        horse.addCommandTag(HORSE_TAG);
        horse.addCommandTag("verden_route_" + entry.settlementId());
        TransportItinerary.Itinerary itinerary = addItineraryTags(world, horse, entry, kind);
        horse.addCommandTag(ORIGIN_X_PREFIX + spawn.getX());
        horse.addCommandTag(ORIGIN_Z_PREFIX + spawn.getZ());
        horse.setCustomName(Text.literal("Montaria de viagem"));
        horse.setCustomNameVisible(false);
        if (!world.isSpaceEmpty(horse) || !world.spawnEntity(horse)) return false;

        ChestBoatEntity vehicle = null;
        if (kind == TransportCatalog.Kind.CARGO_CART) {
            VerdenCargoCartEntity cart = VerdenWorldMod.CARGO_CART_ENTITY.create(world);
            vehicle = cart;
            if (vehicle != null) {
                vehicle.addCommandTag("verden_cargo_cart");
                vehicle.addCommandTag(CART_TAG);
                vehicle.addCommandTag("verden_route_" + entry.settlementId());
                itinerary = addItineraryTags(world, vehicle, entry, kind);
                vehicle.setCustomName(Text.literal("Carroça de carga"));
            }
        } else if (kind == TransportCatalog.Kind.CARRIAGE) {
            VerdenPassengerCarriageEntity carriage = VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY.create(world);
            vehicle = carriage;
            if (vehicle != null) {
                vehicle.addCommandTag("verden_passenger_carriage");
                vehicle.addCommandTag(CART_TAG);
                vehicle.addCommandTag("verden_route_" + entry.settlementId());
                itinerary = addItineraryTags(world, vehicle, entry, kind);
                vehicle.setCustomName(Text.literal("Carruagem de passageiros"));
            }
        }
        if (vehicle != null) {
            vehicle.setPosition(horse.getX(), horse.getY(), horse.getZ() + 2.2);
            vehicle.setCustomNameVisible(false);
            if (!world.isSpaceEmpty(vehicle) || !world.spawnEntity(vehicle)) {
                horse.discard();
                return false;
            }
            vehicle.attachLeash(horse, true);
            loadPhysicalCargo(world, vehicle, entry, kind);
        }

        if (!driver.startRiding(horse, true)) {
            if (vehicle != null) vehicle.discard();
            horse.discard();
            return false;
        }

        if (vehicle instanceof VerdenPassengerCarriageEntity)
            attachNearbyPassenger(world, driver, vehicle, 18.0);
        long journeyId = scheduleJourney(world, vehicle == null ? horse : vehicle, entry, kind, itinerary, driver);
        if (journeyId > 0) {
            horse.addCommandTag("verden_journey_id_" + journeyId);
            horse.addCommandTag("verden_journey_origin_vehicle");
            if (vehicle instanceof VerdenPassengerCarriageEntity) {
                HorseEntity teamHorse = spawnCarriageTeamHorse(world, horse, spawn, entry);
                if (teamHorse != null) {
                    teamHorse.addCommandTag("verden_journey_id_" + journeyId);
                    teamHorse.addCommandTag("verden_journey_origin_vehicle");
                }
            }
        }
        return true;
    }

    private static HorseEntity spawnCarriageTeamHorse(ServerWorld world, HorseEntity lead,
                                                BlockPos origin, Entry entry) {
        HorseEntity team = EntityType.HORSE.create(world);
        if (team == null) return null;
        team.refreshPositionAndAngles(origin.getX() + 1.5, origin.getY(),
                origin.getZ() - 0.5, lead.getYaw(), 0.0F);
        team.setTame(true);
        team.setPersistent();
        team.addCommandTag("verden_carriage_team_horse");
        team.addCommandTag("verden_route_" + entry.settlementId());
        addItineraryTags(world, team, entry, TransportCatalog.Kind.MOUNT);
        team.setCustomName(Text.literal("Cavalo de parelha"));
        team.setCustomNameVisible(false);
        if (world.isSpaceEmpty(team) && world.spawnEntity(team)) {
            team.attachLeash(lead, true);
            return team;
        }
        return null;
    }

    private static boolean spawnWatercraft(ServerWorld world, VerdenResidentEntity captain,
                                           TransportCatalog.Kind kind, Entry entry) {
        BoatEntity boat = kind == TransportCatalog.Kind.SMALL_SAILBOAT
                ? VerdenWorldMod.SAILING_BOAT_ENTITY.create(world)
                : VerdenWorldMod.MERCHANT_SHIP_ENTITY.create(world);
        if (boat == null) return false;
        BlockPos water = findBerth(world, boat, captain.getBlockPos(), 28);
        if (water == null) return false;
        boat.refreshPositionAndAngles(water.getX() + 0.5, water.getY(), water.getZ() + 0.5,
                captain.getYaw(), 0.0F);
        boat.addCommandTag(WATERCRAFT_TAG);
        boat.addCommandTag("verden_route_" + entry.settlementId());
        TransportItinerary.Itinerary itinerary = addItineraryTags(world, boat, entry, kind);
        boat.addCommandTag(ORIGIN_X_PREFIX + water.getX());
        boat.addCommandTag(ORIGIN_Z_PREFIX + water.getZ());
        boat.setCustomName(Text.literal(kind == TransportCatalog.Kind.MERCHANT_SHIP
                ? "Navio mercante" : "Barco à vela"));
        boat.setCustomNameVisible(false);
        if (!world.isSpaceEmpty(boat) || !world.spawnEntity(boat)) return false;
        if (boat instanceof ChestBoatEntity chestBoat) loadPhysicalCargo(world, chestBoat, entry, kind);
        if (!captain.startRiding(boat, true)) {
            boat.discard();
            return false;
        }
        if (kind == TransportCatalog.Kind.MERCHANT_SHIP)
            attachNearbyPassenger(world, captain, boat, 20.0);
        scheduleJourney(world, boat, entry, kind, itinerary, captain);
        return true;
    }

    /**
     * Associa o veículo a um destino conectado pela rede real de localidades.
     * O trajeto distante é mantido como viagem simulada; a entidade não força chunks.
     */
    private static TransportItinerary.Itinerary addItineraryTags(ServerWorld world, Entity vehicle, Entry origin,
                                                                  TransportCatalog.Kind kind) {
        Map<String, SettlementRoutePlanner.Position> positions = new HashMap<>();
        for (Location location : VerdenWorldMod.terrain().locations) {
            positions.put(location.id, new SettlementRoutePlanner.Position(location.x, location.z));
        }
        TransportItinerary.Itinerary itinerary = TransportItinerary.plan(origin.settlementId(), kind, positions);
        if (itinerary == null) {
            vehicle.addCommandTag("verden_journey_no_route");
            return null;
        }
        vehicle.addCommandTag("verden_journey_origin_" + itinerary.origin());
        vehicle.addCommandTag("verden_journey_destination_" + itinerary.destination());
        vehicle.addCommandTag("verden_journey_next_stop_" + itinerary.nextStop());
        vehicle.addCommandTag("verden_journey_mode_" + itinerary.firstMode().name().toLowerCase(java.util.Locale.ROOT));
        vehicle.addCommandTag("verden_journey_days_" + itinerary.travelDays());
        vehicle.addCommandTag("verden_journey_distance_" + Math.round(itinerary.distance()));
        vehicle.addCommandTag("verden_journey_status_scheduled");
        return itinerary;
    }

    private static long scheduleJourney(ServerWorld world, Entity vehicle, Entry origin,
                                         TransportCatalog.Kind kind, TransportItinerary.Itinerary itinerary,
                                         VerdenResidentEntity passenger) {
        if (itinerary == null || vehicle.getCommandTags().contains("verden_journey_no_route")) return 0L;
        TransportJourneyState journeyState = TransportJourneyState.get(world);
        if (!journeyState.canSchedule()) return 0L;
        Map<String, Integer> cargo = new HashMap<>();
        if (vehicle instanceof ChestBoatEntity chestBoat) {
            for (int slot = 0; slot < chestBoat.size(); slot++) {
                ItemStack stack = chestBoat.getStack(slot);
                if (stack.isEmpty()) continue;
                cargo.merge(Registries.ITEM.getId(stack.getItem()).toString(), stack.getCount(), Integer::sum);
                chestBoat.setStack(slot, ItemStack.EMPTY);
            }
            chestBoat.addCommandTag("verden_manifest_loaded");
            chestBoat.addCommandTag("verden_manifest_from_" + origin.settlementId());
            chestBoat.markDirty();
        }
        long departureDay = Math.max(1L, world.getTime() / 24000L + 1L);
        long arrivalDay = departureDay + Math.max(1L, itinerary.travelDays());
        LinkedHashSet<String> passengerProfiles = new LinkedHashSet<>();
        if (passenger != null) passengerProfiles.add(passenger.getProfileId());
        for (Entity rider : vehicle.getPassengerList()) {
            if (rider instanceof VerdenResidentEntity resident) passengerProfiles.add(resident.getProfileId());
        }
        long id = journeyState.schedule(kind.name(), origin.settlementId(),
                itinerary.destination(), departureDay, arrivalDay,
                List.copyOf(passengerProfiles), cargo);
        if (id > 0) {
            vehicle.addCommandTag("verden_journey_id_" + id);
            vehicle.addCommandTag("verden_journey_origin_vehicle");
            if (passenger != null) {
                passenger.addCommandTag("verden_journey_id_" + id);
                passenger.addCommandTag("verden_journey_origin_passenger");
            }
            for (Entity rider : vehicle.getPassengerList()) {
                if (rider instanceof VerdenResidentEntity resident) {
                    resident.addCommandTag("verden_journey_id_" + id);
                    resident.addCommandTag("verden_journey_origin_passenger");
                }
            }
            setJourneyStatus(vehicle, "in_transit");
        }
        return id;
    }

    private static void advanceJourneyLifecycle(ServerWorld world) {
        TransportJourneyState journeys = TransportJourneyState.get(world);
        long day = Math.max(1L, world.getTime() / 24000L + 1L);
        journeys.advance(day);

        for (ServerPlayerEntity player : world.getPlayers()) {
            Box activeArea = player.getBoundingBox().expand(224.0, 64.0, 224.0);
            for (VerdenResidentEntity passenger : world.getEntitiesByType(VerdenWorldMod.RESIDENT, activeArea,
                    entity -> entity.isAlive() && entity.getCommandTags().contains("verden_journey_origin_passenger"))) {
                long id = tagLong(passenger.getCommandTags(), "verden_journey_id_", 0L);
                if (id > 0 && journeys.hasArrived(id)) passenger.discard();
            }
            for (HorseEntity horse : world.getEntitiesByType(EntityType.HORSE, activeArea,
                    entity -> entity.isAlive() && entity.getCommandTags().contains("verden_journey_origin_vehicle"))) {
                long id = tagLong(horse.getCommandTags(), "verden_journey_id_", 0L);
                if (id > 0 && journeys.hasArrived(id)) horse.discard();
            }
            for (VerdenCargoCartEntity cart : world.getEntitiesByClass(VerdenCargoCartEntity.class, activeArea,
                    entity -> entity.isAlive() && entity.getCommandTags().contains("verden_journey_origin_vehicle"))) {
                long id = tagLong(cart.getCommandTags(), "verden_journey_id_", 0L);
                if (id > 0 && journeys.hasArrived(id)) cart.discard();
            }
            for (VerdenPassengerCarriageEntity carriage : world.getEntitiesByClass(
                    VerdenPassengerCarriageEntity.class, activeArea,
                    entity -> entity.isAlive() && entity.getCommandTags().contains("verden_journey_origin_vehicle"))) {
                long id = tagLong(carriage.getCommandTags(), "verden_journey_id_", 0L);
                if (id > 0 && journeys.hasArrived(id)) carriage.discard();
            }
            for (VerdenSailingBoatEntity boat : world.getEntitiesByClass(VerdenSailingBoatEntity.class, activeArea,
                    entity -> entity.isAlive() && entity.getCommandTags().contains("verden_journey_origin_vehicle"))) {
                long id = tagLong(boat.getCommandTags(), "verden_journey_id_", 0L);
                if (id > 0 && journeys.hasArrived(id)) boat.discard();
            }
            for (VerdenMerchantShipEntity ship : world.getEntitiesByClass(VerdenMerchantShipEntity.class, activeArea,
                    entity -> entity.isAlive() && entity.getCommandTags().contains("verden_journey_origin_vehicle"))) {
                long id = tagLong(ship.getCommandTags(), "verden_journey_id_", 0L);
                if (id > 0 && journeys.hasArrived(id)) ship.discard();
            }

            for (TransportJourneyState.Journey journey : journeys.arrivals()) {
                Location destination = VerdenWorldMod.terrain().byId.get(journey.destination());
                if (destination == null) continue;
                double dx = destination.x + 0.5 - player.getX();
                double dz = destination.z + 0.5 - player.getZ();
                if (dx * dx + dz * dz > 224.0 * 224.0) continue;
                if (spawnJourneyArrival(world, journey, destination)) journeys.markMaterialized(journey.id());
            }
        }
    }

    private static boolean spawnJourneyArrival(ServerWorld world, TransportJourneyState.Journey journey,
                                               Location destination) {
        TransportCatalog.Kind kind;
        try { kind = TransportCatalog.Kind.valueOf(journey.kind()); }
        catch (IllegalArgumentException invalid) { return false; }
        String journeyTag = "verden_journey_id_" + journey.id();
        Box destinationArea = new Box(destination.x - 48, -64, destination.z - 48,
                destination.x + 48, 320, destination.z + 48);
        boolean passengerShouldRideHorse = kind == TransportCatalog.Kind.CARGO_CART
                || kind == TransportCatalog.Kind.CARRIAGE;
        Entity existingVehicle = world.getOtherEntities(null, destinationArea,
                entity -> entity.getCommandTags().contains(journeyTag)
                        && entity.getCommandTags().contains("verden_journey_materialized_vehicle")
                        && (!passengerShouldRideHorse || entity instanceof HorseEntity))
                .stream().findFirst().orElse(null);
        if (existingVehicle != null) {
            if (passengerShouldRideHorse && existingVehicle instanceof HorseEntity horse
                    && !ensureLandTrailer(world, journey, horse)) return false;
            return ensureJourneyPassengers(world, journey, existingVehicle, existingVehicle.getBlockPos());
        }

        boolean watercraft = kind == TransportCatalog.Kind.SMALL_SAILBOAT
                || kind == TransportCatalog.Kind.MERCHANT_SHIP;
        BlockPos spawn = watercraft
                ? findBerth(world, (kind == TransportCatalog.Kind.SMALL_SAILBOAT
                        ? VerdenWorldMod.SAILING_BOAT_ENTITY : VerdenWorldMod.MERCHANT_SHIP_ENTITY).create(world),
                        new BlockPos(destination.x, 63, destination.z), 32)
                : findSafeGround(world, destination.x, destination.z, 16);
        if (spawn == null) return false;

        if (kind == TransportCatalog.Kind.MOUNT) {
            HorseEntity horse = EntityType.HORSE.create(world);
            if (horse == null) return false;
            horse.refreshPositionAndAngles(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 0.0F, 0.0F);
            horse.setTame(true);
            horse.setPersistent();
            horse.addCommandTag(HORSE_TAG);
            horse.addCommandTag("verden_journey_materialized_vehicle");
            addMaterializedJourneyTags(horse, journey);
            horse.addCommandTag(ORIGIN_X_PREFIX + spawn.getX());
            horse.addCommandTag(ORIGIN_Z_PREFIX + spawn.getZ());
            horse.setCustomName(Text.literal("Montaria em chegada"));
            if (!world.isSpaceEmpty(horse) || !world.spawnEntity(horse)) return false;
            return ensureJourneyPassengers(world, journey, horse, spawn);
        }

        if (watercraft) {
            BoatEntity boat = kind == TransportCatalog.Kind.SMALL_SAILBOAT
                    ? VerdenWorldMod.SAILING_BOAT_ENTITY.create(world)
                    : VerdenWorldMod.MERCHANT_SHIP_ENTITY.create(world);
            if (boat == null) return false;
            boat.refreshPositionAndAngles(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 0.0F, 0.0F);
            boat.addCommandTag(WATERCRAFT_TAG);
            boat.addCommandTag("verden_journey_materialized_vehicle");
            addMaterializedJourneyTags(boat, journey);
            boat.addCommandTag(ORIGIN_X_PREFIX + spawn.getX());
            boat.addCommandTag(ORIGIN_Z_PREFIX + spawn.getZ());
            boat.setCustomName(Text.literal(kind == TransportCatalog.Kind.MERCHANT_SHIP
                    ? "Navio mercante em chegada" : "Barco à vela em chegada"));
            if (boat instanceof ChestBoatEntity chestBoat) restoreCargo(chestBoat, journey.cargo());
            if (!world.isSpaceEmpty(boat) || !world.spawnEntity(boat)) return false;
            return ensureJourneyPassengers(world, journey, boat, spawn);
        }

        HorseEntity horse = EntityType.HORSE.create(world);
        if (horse == null) return false;
        horse.refreshPositionAndAngles(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 0.0F, 0.0F);
        horse.setTame(true);
        horse.setPersistent();
        horse.addCommandTag(HORSE_TAG);
        horse.addCommandTag("verden_journey_materialized_vehicle");
        addMaterializedJourneyTags(horse, journey);
        horse.addCommandTag(ORIGIN_X_PREFIX + spawn.getX());
        horse.addCommandTag(ORIGIN_Z_PREFIX + spawn.getZ());
        if (!world.isSpaceEmpty(horse) || !world.spawnEntity(horse)) return false;

        ChestBoatEntity cart = kind == TransportCatalog.Kind.CARGO_CART
                ? VerdenWorldMod.CARGO_CART_ENTITY.create(world)
                : VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY.create(world);
        if (cart == null) { horse.discard(); return false; }
        cart.setPosition(horse.getX(), horse.getY(), horse.getZ() + 2.2);
        cart.addCommandTag(CART_TAG);
        cart.addCommandTag("verden_journey_materialized_vehicle");
        addMaterializedJourneyTags(cart, journey);
        cart.setCustomName(Text.literal(kind == TransportCatalog.Kind.CARGO_CART
                ? "Carroça de carga em chegada" : "Carruagem em chegada"));
        restoreCargo(cart, journey.cargo());
        if (!world.isSpaceEmpty(cart) || !world.spawnEntity(cart)) {
            horse.discard();
            return false;
        }
        cart.attachLeash(horse, true);
        return ensureJourneyPassengers(world, journey, horse, spawn);
    }

    private static boolean ensureLandTrailer(ServerWorld world, TransportJourneyState.Journey journey,
                                             HorseEntity horse) {
        Box area = horse.getBoundingBox().expand(12.0, 8.0, 12.0);
        ChestBoatEntity existing = world.getEntitiesByClass(ChestBoatEntity.class, area,
                entity -> entity.isAlive()
                        && entity.getCommandTags().contains("verden_journey_id_" + journey.id())
                        && entity.getCommandTags().contains("verden_journey_materialized_vehicle"))
                .stream().findFirst().orElse(null);
        if (existing != null) {
            existing.attachLeash(horse, true);
            return true;
        }
        TransportCatalog.Kind kind;
        try { kind = TransportCatalog.Kind.valueOf(journey.kind()); }
        catch (IllegalArgumentException invalid) { return false; }
        if (kind != TransportCatalog.Kind.CARGO_CART && kind != TransportCatalog.Kind.CARRIAGE) return true;
        ChestBoatEntity cart = kind == TransportCatalog.Kind.CARGO_CART
                ? VerdenWorldMod.CARGO_CART_ENTITY.create(world)
                : VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY.create(world);
        if (cart == null) return false;
        cart.setPosition(horse.getX(), horse.getY(), horse.getZ() + 2.2);
        cart.addCommandTag(CART_TAG);
        cart.addCommandTag("verden_journey_materialized_vehicle");
        addMaterializedJourneyTags(cart, journey);
        cart.setCustomName(Text.literal(kind == TransportCatalog.Kind.CARGO_CART
                ? "Carroça de carga em chegada" : "Carruagem em chegada"));
        restoreCargo(cart, journey.cargo());
        if (!world.isSpaceEmpty(cart) || !world.spawnEntity(cart)) return false;
        cart.attachLeash(horse, true);
        return true;
    }

    private static void addMaterializedJourneyTags(Entity entity, TransportJourneyState.Journey journey) {
        entity.addCommandTag("verden_journey_id_" + journey.id());
        entity.addCommandTag("verden_journey_origin_" + journey.origin());
        entity.addCommandTag("verden_journey_destination_" + journey.destination());
        entity.addCommandTag("verden_journey_status_arrived");
    }

    private static void restoreCargo(ChestBoatEntity vehicle, Map<String, Integer> cargo) {
        for (Map.Entry<String, Integer> entry : cargo.entrySet()) {
            Identifier id = Identifier.tryParse(entry.getKey());
            if (id == null) continue;
            Item item = Registries.ITEM.get(id);
            if (item == net.minecraft.item.Items.AIR) continue;
            int remaining = entry.getValue();
            for (int slot = 0; slot < vehicle.size() && remaining > 0; slot++) {
                if (!vehicle.getStack(slot).isEmpty()) continue;
                int amount = Math.min(item.getMaxCount(), remaining);
                vehicle.setStack(slot, new ItemStack(item, amount));
                remaining -= amount;
            }
        }
        vehicle.markDirty();
    }

    private static boolean ensureJourneyPassengers(ServerWorld world, TransportJourneyState.Journey journey,
                                                Entity primaryVehicle, BlockPos position) {
        List<String> profiles = journey.passengerProfileIds();
        if (profiles.isEmpty()) {
            attachLocalResident(world, primaryVehicle, position);
            return true;
        }

        TransportCatalog.Kind kind;
        try { kind = TransportCatalog.Kind.valueOf(journey.kind()); }
        catch (IllegalArgumentException invalid) { return false; }

        Entity secondaryVehicle = primaryVehicle;
        if (kind == TransportCatalog.Kind.CARRIAGE || kind == TransportCatalog.Kind.CARGO_CART) {
            Box area = primaryVehicle.getBoundingBox().expand(12.0, 8.0, 12.0);
            ChestBoatEntity trailer = world.getEntitiesByClass(ChestBoatEntity.class, area,
                    entity -> entity.isAlive()
                            && entity.getCommandTags().contains("verden_journey_id_" + journey.id())
                            && entity.getCommandTags().contains("verden_journey_materialized_vehicle"))
                    .stream().findFirst().orElse(null);
            if (trailer != null) secondaryVehicle = trailer;
        }

        String journeyTag = "verden_journey_id_" + journey.id();
        Box area = new Box(position).expand(32.0, 12.0, 32.0);
        for (int index = 0; index < profiles.size(); index++) {
            String profileId = profiles.get(index);
            String passengerTag = "verden_journey_passenger_" + index;
            Entity mount = index == 0 || secondaryVehicle == primaryVehicle ? primaryVehicle : secondaryVehicle;
            VerdenResidentEntity existing = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                    resident -> resident.isAlive() && resident.getCommandTags().contains(journeyTag)
                            && resident.getCommandTags().contains(passengerTag))
                    .stream().findFirst().orElse(null);
            if (existing != null) {
                if (!existing.hasVehicle() && !existing.startRiding(mount, true)) return false;
                continue;
            }

            VerdenResidentEntity passenger = VerdenWorldMod.RESIDENT.create(world);
            if (passenger == null) return false;
            passenger.assignProfile(ResidentProfile.byId(profileId));
            passenger.addCommandTag(journeyTag);
            passenger.addCommandTag("verden_journey_materialized_passenger");
            passenger.addCommandTag(passengerTag);
            passenger.refreshPositionAndAngles(position.getX() + 0.5, position.getY(),
                    position.getZ() + 0.5, 0.0F, 0.0F);
            if (!world.spawnEntity(passenger)) return false;
            if (!passenger.startRiding(mount, true)) {
                passenger.discard();
                return false;
            }
        }
        return true;
    }

    private static void attachLocalResident(ServerWorld world, Entity vehicle, BlockPos position) {
        Box area = new Box(position).expand(10.0, 6.0, 10.0);
        VerdenResidentEntity resident = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                        candidate -> candidate.isAlive() && !candidate.hasVehicle())
                .stream().min(java.util.Comparator.comparingDouble(vehicle::squaredDistanceTo))
                .orElse(null);
        if (resident != null) resident.startRiding(vehicle, true);
    }

    private static long tagLong(Set<String> tags, String prefix, long fallback) {
        for (String tag : tags) {
            if (!tag.startsWith(prefix)) continue;
            try { return Long.parseLong(tag.substring(prefix.length())); }
            catch (NumberFormatException ignored) { return fallback; }
        }
        return fallback;
    }

    /**
     * Carrega mercadorias reais no inventário persistente do veículo e debita o estoque local.
     * O jogador pode abrir o porão/baú e retirar ou reorganizar a carga.
     */
    private static void loadPhysicalCargo(ServerWorld world, ChestBoatEntity vehicle,
                                          Entry entry, TransportCatalog.Kind kind) {
        if (vehicle.getCommandTags().contains("verden_manifest_loaded")) return;
        RegionalEconomyState economy = RegionalEconomyState.get(world);
        List<String> preferred = switch (kind) {
            case CARGO_CART -> List.of(RegionalProduction.WHEAT, RegionalProduction.OAK_LOG,
                    RegionalProduction.BREAD, RegionalProduction.CARROT, RegionalProduction.LEATHER);
            case CARRIAGE -> List.of(RegionalProduction.BREAD, RegionalProduction.COOKED_CHICKEN,
                    RegionalProduction.TRAVEL_STEW, RegionalProduction.LEATHER);
            case SMALL_SAILBOAT -> List.of(RegionalProduction.COD, RegionalProduction.BREAD,
                    RegionalProduction.TRAVEL_STEW, RegionalProduction.OAK_LOG);
            case MERCHANT_SHIP -> RegionalProduction.TRADE_GOODS;
            default -> List.of();
        };
        boolean[] occupied = new boolean[vehicle.size()];
        Map<String, Integer> stock = new HashMap<>();
        for (int slot = 0; slot < vehicle.size(); slot++) {
            occupied[slot] = !vehicle.getStack(slot).isEmpty();
        }
        for (String itemId : preferred) stock.put(itemId, economy.stock(entry.settlementId(), itemId));

        int loaded = 0;
        for (CargoSlotPlanner.Allocation allocation
                : CargoSlotPlanner.plan(preferred, stock, occupied, 16)) {
            Identifier identifier = Identifier.tryParse(allocation.itemId());
            if (identifier == null) continue;
            Item item = Registries.ITEM.get(identifier);
            if (item == net.minecraft.item.Items.AIR) continue;
            if (!vehicle.getStack(allocation.slot()).isEmpty()) continue;
            vehicle.setStack(allocation.slot(), new ItemStack(item, allocation.quantity()));
            economy.apply(entry.settlementId(), allocation.itemId(), -allocation.quantity());
            loaded++;
        }
        if (loaded > 0) {
            vehicle.addCommandTag("verden_manifest_loaded");
            vehicle.addCommandTag("verden_manifest_from_" + entry.settlementId());
            vehicle.markDirty();
        }
    }

    /** Revisa veículos ativos e carrega seus porões quando a economia local acumula mercadorias. */
    private static void tickPhysicalManifests(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            Box area = player.getBoundingBox().expand(160.0, 48.0, 160.0);
            for (VerdenCargoCartEntity cart : world.getEntitiesByClass(
                    VerdenCargoCartEntity.class, area, entity -> entity.isAlive()))
                tryLoadManifest(world, cart, TransportCatalog.Kind.CARGO_CART);
            for (VerdenPassengerCarriageEntity carriage : world.getEntitiesByClass(
                    VerdenPassengerCarriageEntity.class, area, entity -> entity.isAlive()))
                tryLoadManifest(world, carriage, TransportCatalog.Kind.CARRIAGE);
            for (VerdenSailingBoatEntity boat : world.getEntitiesByClass(
                    VerdenSailingBoatEntity.class, area, entity -> entity.isAlive()))
                tryLoadManifest(world, boat, TransportCatalog.Kind.SMALL_SAILBOAT);
            for (VerdenMerchantShipEntity ship : world.getEntitiesByClass(
                    VerdenMerchantShipEntity.class, area, entity -> entity.isAlive()))
                tryLoadManifest(world, ship, TransportCatalog.Kind.MERCHANT_SHIP);
        }
    }

    private static void tryLoadManifest(ServerWorld world, ChestBoatEntity vehicle, TransportCatalog.Kind kind) {
        if (vehicle.getCommandTags().contains("verden_manifest_loaded")) return;
        String settlementId = null;
        for (String tag : vehicle.getCommandTags()) {
            if (tag.startsWith("verden_route_")) {
                settlementId = tag.substring("verden_route_".length());
                break;
            }
        }
        if (settlementId == null) return;
        Entry source = ResidentPopulationCatalog.inSettlement(settlementId).stream().findFirst().orElse(null);
        if (source != null) loadPhysicalCargo(world, vehicle, source, kind);
    }

    private static void attachNearbyPassenger(ServerWorld world, VerdenResidentEntity captain,
                                              BoatEntity vehicle, double radius) {
        Box area = captain.getBoundingBox().expand(radius, 12.0, radius);
        VerdenResidentEntity crew = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                        resident -> resident.isAlive() && resident != captain && !resident.hasVehicle())
                .stream().min(java.util.Comparator.comparingDouble(captain::squaredDistanceTo)).orElse(null);
        if (crew != null) crew.startRiding(vehicle, true);
    }

    private static void tickLoadedCaravans(ServerWorld world) {
        Set<UUID> visited = new HashSet<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            Box area = player.getBoundingBox().expand(160.0, 48.0, 160.0);
            for (HorseEntity horse : world.getEntitiesByType(EntityType.HORSE, area,
                    candidate -> candidate.isAlive() && candidate.getCommandTags().contains(HORSE_TAG))) {
                if (!visited.add(horse.getUuid()) || !horse.getNavigation().isIdle()) continue;
                int originX = tagInt(horse.getCommandTags(), ORIGIN_X_PREFIX, horse.getBlockPos().getX());
                int originZ = tagInt(horse.getCommandTags(), ORIGIN_Z_PREFIX, horse.getBlockPos().getZ());
                int step = (int) ((world.getTime() / 400L) % ROUTE.length);
                BlockPos target = findSafeGround(world, originX + ROUTE[step][0],
                        originZ + ROUTE[step][1], 5);
                if (target == null) continue;
                double distanceSquared = horse.squaredDistanceTo(target.getX() + 0.5,
                        target.getY(), target.getZ() + 0.5);
                if (distanceSquared <= 9.0) {
                    setJourneyStatus(horse, "at_local_stop");
                    Box stopArea = horse.getBoundingBox().expand(10.0, 6.0, 10.0);
                    for (VerdenPassengerCarriageEntity carriage : world.getEntitiesByClass(
                            VerdenPassengerCarriageEntity.class, stopArea, entity -> entity.isAlive())) {
                        servicePassengerStop(world, carriage, false, step);
                    }
                    continue;
                }
                setJourneyStatus(horse, "departed");
                horse.getNavigation().startMovingTo(target.getX() + 0.5,
                        target.getY(), target.getZ() + 0.5, 0.78);
            }
        }
    }

    /** Pequenos circuitos demonstrativos em água carregada; não representam rotas canônicas. */
    private static void tickLoadedWatercraft(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            Box area = player.getBoundingBox().expand(160.0, 48.0, 160.0);
            tickBoatsInArea(world, area, world.getEntitiesByClass(
                    VerdenSailingBoatEntity.class, area, boat -> boat.isAlive()));
            tickBoatsInArea(world, area, world.getEntitiesByClass(
                    VerdenMerchantShipEntity.class, area, boat -> boat.isAlive()));
        }
    }

    private static void tickBoatsInArea(ServerWorld world, Box area, List<? extends BoatEntity> boats) {
        for (BoatEntity boat : boats) {
            if (!boat.getCommandTags().contains(WATERCRAFT_TAG)) continue;
            int originX = tagInt(boat.getCommandTags(), ORIGIN_X_PREFIX, boat.getBlockPos().getX());
            int originZ = tagInt(boat.getCommandTags(), ORIGIN_Z_PREFIX, boat.getBlockPos().getZ());
            int step = (int) ((world.getTime() / 1200L) % ROUTE.length);
            BlockPos target = findWaterSurface(world,
                    new BlockPos(originX + ROUTE[step][0], boat.getBlockPos().getY(), originZ + ROUTE[step][1]), 8);
            if (target == null) continue;
            double dx = target.getX() + 0.5 - boat.getX();
            double dz = target.getZ() + 0.5 - boat.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance < 2.5) {
                setJourneyStatus(boat, "at_local_stop");
                if (boat instanceof SailingVesselEntity vessel) vessel.setCourse(null);
                servicePassengerStop(world, boat, true, step);
                continue;
            }
            setJourneyStatus(boat, "departed");
            if (boat instanceof SailingVesselEntity vessel)
                vessel.setCourse(new net.minecraft.util.math.Vec3d(
                        target.getX() + 0.5, target.getY(), target.getZ() + 0.5));
        }
    }

    /**
     * Faz embarque e desembarque em paradas locais. Em barcos, o primeiro passageiro
     * é o capitão e permanece no comando; carruagens liberam todos os passageiros.
     */
    private static void servicePassengerStop(ServerWorld world, Entity vehicle,
                                              boolean keepFirstPassenger, int stopIndex) {
        String stopTag = "verden_stop_serviced_" + stopIndex;
        if (vehicle.getCommandTags().contains(stopTag)) return;
        for (String tag : new HashSet<>(vehicle.getCommandTags())) {
            if (tag.startsWith("verden_stop_serviced_")) vehicle.removeCommandTag(tag);
        }
        vehicle.addCommandTag(stopTag);
        setJourneyStatus(vehicle, "at_local_stop");

        List<Entity> passengers = List.copyOf(vehicle.getPassengerList());
        Set<UUID> departed = new HashSet<>();
        int firstToLeave = keepFirstPassenger ? 1 : 0;
        for (int i = passengers.size() - 1; i >= firstToLeave; i--) {
            Entity passenger = passengers.get(i);
            departed.add(passenger.getUuid());
            passenger.stopRiding();
        }

        Box boardingArea = vehicle.getBoundingBox().expand(12.0, 7.0, 12.0);
        VerdenResidentEntity nextPassenger = world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                        boardingArea, resident -> resident.isAlive() && !resident.hasVehicle()
                                && !departed.contains(resident.getUuid()))
                .stream().min(java.util.Comparator.comparingDouble(vehicle::squaredDistanceTo))
                .orElse(null);
        if (nextPassenger != null) nextPassenger.startRiding(vehicle, true);
    }

    private static void setJourneyStatus(Entity vehicle, String status) {
        for (String tag : new HashSet<>(vehicle.getCommandTags())) {
            if (tag.startsWith("verden_journey_status_")) vehicle.removeCommandTag(tag);
        }
        vehicle.addCommandTag("verden_journey_status_" + status);
    }

    private static int tagInt(Set<String> tags, String prefix, int fallback) {
        for (String tag : tags) {
            if (!tag.startsWith(prefix)) continue;
            try { return Integer.parseInt(tag.substring(prefix.length())); }
            catch (NumberFormatException ignored) { return fallback; }
        }
        return fallback;
    }

    /**
     * Ponto de água mais próximo onde o casco inteiro cabe. A água colada ao capitão não serve:
     * ali o barco esbarra nele ou na margem e o veículo nunca aparecia.
     */
    private static BlockPos findBerth(ServerWorld world, Entity boat, BlockPos center, int radius) {
        if (boat == null) return null;
        int reach = (int) Math.ceil(boat.getWidth() / 2.0F);
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int x = center.getX() + dx, z = center.getZ() + dz;
                if (dx * dx + dz * dz > radius * radius || dx * dx + dz * dz >= bestDistance) continue;
                if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) continue;
                for (int dy = 8; dy >= -8; dy--) {
                    BlockPos pos = new BlockPos(x, center.getY() + dy, z);
                    if (!isOpenWater(world, pos) || !isOpenWater(world, pos.add(reach, 0, reach))
                            || !isOpenWater(world, pos.add(-reach, 0, reach))
                            || !isOpenWater(world, pos.add(reach, 0, -reach))
                            || !isOpenWater(world, pos.add(-reach, 0, -reach))) continue;
                    boat.setPosition(x + 0.5, pos.getY(), z + 0.5);
                    if (!world.isSpaceEmpty(boat)) continue;
                    best = pos;
                    bestDistance = dx * dx + dz * dz;
                    break;
                }
            }
        }
        return best;
    }

    private static boolean isOpenWater(ServerWorld world, BlockPos pos) {
        return world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4, false) != null
                && world.getFluidState(pos).isIn(FluidTags.WATER) && world.getFluidState(pos.up()).isEmpty();
    }

    /** Busca água somente em chunks carregados; a embarcação não força geração de terreno. */
    private static BlockPos findWaterSurface(ServerWorld world, BlockPos center, int radius) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;
                int x = center.getX() + dx, z = center.getZ() + dz;
                if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) continue;
                for (int dy = -8; dy <= 8; dy++) {
                    BlockPos pos = new BlockPos(x, center.getY() + dy, z);
                    if (!world.getFluidState(pos).isIn(FluidTags.WATER)
                            || !world.getFluidState(pos.up()).isEmpty()) continue;
                    double distance = dx * dx + dz * dz + dy * dy * 2.0;
                    if (distance < bestDistance) {
                        best = pos;
                        bestDistance = distance;
                    }
                }
            }
        }
        return best;
    }

    /** Busca apenas em chunks carregados; nunca força geração ou carregamento. */
    private static BlockPos findSafeGround(ServerWorld world, int centerX, int centerZ, int radius) {
        for (int distance = 0; distance <= radius; distance++) {
            for (int dx = -distance; dx <= distance; dx++) {
                for (int dz = -distance; dz <= distance; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) continue;
                    int x = centerX + dx, z = centerZ + dz;
                    if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) continue;
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                    if (y <= world.getBottomY()) continue;
                    BlockPos feet = new BlockPos(x, y, z);
                    if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.up()).isAir()
                            || !world.getBlockState(feet.down()).isSolidBlock(world, feet.down())) continue;
                    return feet;
                }
            }
        }
        return null;
    }
}
