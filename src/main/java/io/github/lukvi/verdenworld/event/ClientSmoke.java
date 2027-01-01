package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Só no ramo de teste: encena o conteúdo para um cliente de verdade renderizar. */
public final class ClientSmoke {
    private static final ArrayDeque<Object[]> STEPS = new ArrayDeque<>();
    private static final List<Entity> SPAWNED = new ArrayList<>();
    private static int wait = -1;

    private static void step(int after, Runnable action) {
        STEPS.add(new Object[] {after, action});
    }

    public static void register() {
        if (System.getenv("VERDEN_SMOKE") == null) return;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getPlayerManager().getPlayerList().isEmpty()) return;
            ServerPlayerEntity player = server.getPlayerManager().getPlayerList().get(0);
            if (wait < 0) {
                script(server);
                wait = 200;
            }
            if (wait-- > 0 || STEPS.isEmpty()) return;
            Object[] next = STEPS.poll();
            try {
                ((Runnable) next[1]).run();
            } catch (Throwable t) {
                VerdenWorldMod.LOG.error("SMOKE FALHA passo", t);
            }
            wait = (Integer) next[0];
        });
    }

    private static ServerPlayerEntity player(MinecraftServer server) {
        return server.getPlayerManager().getPlayerList().get(0);
    }

    private static void command(MinecraftServer server, String line) {
        server.getCommandManager().executeWithPrefix(server.getCommandSource().withSilent(), line);
    }

    private static void tell(MinecraftServer server, String text) {
        VerdenWorldMod.LOG.info("SMOKE {}", text);
        player(server).sendMessage(Text.literal("SMOKE:" + text));
    }

    private static Entity spawn(ServerWorld world, EntityType<?> type, double x, double y, double z, boolean ai) {
        Entity entity = type.create(world);
        if (entity == null) return null;
        entity.refreshPositionAndAngles(x, y, z, 180.0F, 0.0F);
        if (entity instanceof MobEntity mob) {
            mob.initialize(world, world.getLocalDifficulty(BlockPos.ofFloored(x, y, z)), SpawnReason.COMMAND, null);
            mob.setAiDisabled(!ai);
            mob.setPersistent();
            mob.setHeadYaw(180.0F);
            mob.setBodyYaw(180.0F);
        }
        world.spawnEntity(entity);
        SPAWNED.add(entity);
        return entity;
    }

    private static void clear() {
        SPAWNED.forEach(Entity::discard);
        SPAWNED.clear();
    }

    private static void script(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        step(100, () -> {
            tell(server, "shot:chegada");
        });
        step(60, () -> {
            var intro = player(server);
            IntroductionCameraDirector.clear(intro);
            IntroductionCitySceneBuilder.clear(intro);
            IntroductionSceneBuilder.finish(intro);
            io.github.lukvi.verdenworld.player.IntroductionProgressState.get(world).set(intro.getUuid(), 99, -1);
            intro.setInvulnerable(false);
            command(server, "time set noon");
            command(server, "weather clear 100000");
            command(server, "gamerule doDaylightCycle false");
            command(server, "gamerule doMobSpawning false");
            player(server).changeGameMode(GameMode.CREATIVE);
            for (int x = -30; x <= 30; x++) for (int z = -30; z <= 40; z++)
                world.setBlockState(new BlockPos(x, 219, z), Blocks.SMOOTH_STONE.getDefaultState(), 2);
            player(server).teleport(world, 0.5, 220, 0.5, 0.0F, 8.0F);
            tell(server, "close");
        });
        step(20, () -> shopStart(server));
        step(100, () -> diagnose(server));
        step(5, () -> probe(server));
        step(100, () -> census(server));
        step(600, () -> census(server));
        for (int i = 0; i < 14; i++) step(30, () -> shopAccept(server));
        step(20, () -> { report(server, "aceito"); tell(server, "first"); });
        step(20, () -> { holdParcel(server); });
        step(30, () -> tell(server, "shot:pacote"));
        step(20, () -> tell(server, "map:3"));
        step(60, () -> tell(server, "shot:mapa_missoes"));
        step(20, () -> tell(server, "close"));
        step(20, () -> goDestination(server));
        step(100, () -> { tell(server, "shot:destino"); shopDeliver(server); });
        step(30, () -> { report(server, "entregue"); tell(server, "shot:entregue"); });
        step(20, () -> tell(server, "close"));
        step(20, () -> tavern(server));
        step(100, () -> tavernKeeper(server));
        step(20, () -> readBook(server));
        step(60, () -> tell(server, "shot:caderneta"));
        step(20, () -> tell(server, "close"));
        step(20, () -> huntStart(server));
        for (int i = 0; i < 12; i++) step(40, () -> huntStep(server));
        step(20, () -> tell(server, "map:3"));
        step(60, () -> tell(server, "shot:mapa_cacada"));
        step(20, () -> tell(server, "close"));
        step(20, () -> camp(server));
        step(60, () -> tell(server, "shot:acampamento"));
        step(20, () -> wear(server, 0));
        step(40, () -> tell(server, "shot:armadura_viajante"));
        step(10, () -> wear(server, 1));
        step(40, () -> tell(server, "shot:armadura_guarda"));
        step(10, () -> wear(server, 2));
        step(40, () -> tell(server, "shot:armadura_placas"));
        step(10, () -> wear(server, 3));
        step(40, () -> tell(server, "shot:asas_frente"));
        step(10, () -> tell(server, "third"));
        step(40, () -> tell(server, "shot:asas_costas"));
        step(40, () -> mailSetup(server));
        step(60, () -> mailReport(server, "andando"));
        step(20, () -> tell(server, "shot:mensageiro"));
        step(300, () -> mailReport(server, "entregue"));
        step(20, () -> readLetter(server));
        step(60, () -> tell(server, "shot:carta"));
        step(100, () -> tell(server, "stop"));
    }

    private static final java.util.Set<java.util.UUID> TRIED = new java.util.HashSet<>();

    private static void log(String text) { VerdenWorldMod.LOG.info("SMOKE {}", text); }

    private static void diagnose(MinecraftServer server) {
        var player = player(server);
        var world = server.getOverworld();
        log("jogador " + player.getPos() + " modo=" + player.interactionManager.getGameMode() + " hora=" + world.getTimeOfDay());
        var residents = world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(120), r -> true);
        log("moradores perto " + residents.size() + " etiquetas "
                + residents.stream().limit(4).map(r -> r.getCommandTags().toString()).toList());
        for (var shop : io.github.lukvi.verdenworld.world.ShopSpots.of(VerdenWorldMod.terrain(), "flerin")) {
            BlockPos c = new BlockPos(shop.attendant().x(), shop.attendant().y(), shop.attendant().z());
            if (!c.isWithinDistance(player.getPos(), 48)) continue;
            log("balcao " + shop.use() + " " + c.toShortString() + " carregado=" + world.isChunkLoaded(c)
                    + " livre=" + ShopLifeService.standable(world, c) + " chao=" + world.getBlockState(c.down())
                    + " pes=" + world.getBlockState(c) + " cabeca=" + world.getBlockState(c.up()));
        }
    }

    private static Entity probed;

    private static void probe(MinecraftServer server) {
        var world = server.getOverworld();
        var resident = VerdenWorldMod.RESIDENT.create(world);
        resident.assignProfile(io.github.lukvi.verdenworld.entity.ResidentProfile.MARKET_VENDOR);
        resident.addCommandTag("verden_sonda");
        var at = player(server).getPos();
        resident.refreshPositionAndAngles(at.x + 2, at.y, at.z, 0, 0);
        log("sonda spawn=" + world.spawnEntity(resident) + " removido=" + resident.getRemovalReason());
        probed = resident;
    }

    private static void census(MinecraftServer server) {
        var world = server.getOverworld();
        java.util.Map<String, Integer> count = new java.util.TreeMap<>();
        for (Entity e : world.iterateEntities())
            count.merge(Registries.ENTITY_TYPE.getId(e.getType()).getPath(), 1, Integer::sum);
        log("censo " + count + " sonda_removida=" + (probed == null ? null : probed.getRemovalReason())
                + " sonda_pos=" + (probed == null ? null : probed.getPos())
                + " tick_entidades=" + world.shouldTickEntity(player(server).getBlockPos())
                + " jogadores=" + world.getPlayers().size() + " jogador=" + player(server).getPos()
                + " tickando=" + world.getTickManager().shouldTick());
        for (Entity e : world.iterateEntities())
            if (e instanceof io.github.lukvi.verdenworld.entity.VerdenResidentEntity r)
                log("gente " + r.getBlockPos().toShortString() + " " + r.getProfileId() + " " + r.getCommandTags());
        BlockPos tavern = new BlockPos(68422, 80, 10414);
        var resident = VerdenWorldMod.RESIDENT.create(world);
        resident.refreshPositionAndAngles(tavern.getX() + 0.5, tavern.getY(), tavern.getZ() + 0.5, 0, 0);
        log("taverna livre=" + ShopLifeService.standable(world, tavern) + " aberta="
                + io.github.lukvi.verdenworld.core.ShopPolicy.open("TAVERN",
                        io.github.lukvi.verdenworld.core.DailyRoutine.minuteOfDay(world.getTimeOfDay()))
                + " distancia=" + Math.sqrt(tavern.getSquaredDistance(player(server).getPos()))
                + " gerador=" + world.getChunkManager().getChunkGenerator().getClass().getSimpleName()
                + " tempo=" + world.getTime());
    }

    private static void tavern(MinecraftServer server) {
        player(server).teleport(server.getOverworld(), 68422.5, 80, 10417.5, 180, 0);
    }

    private static void tavernKeeper(MinecraftServer server) {
        var keeper = keepers(server, 20).stream().filter(r -> r.getCommandTags().contains("verden_oficio:TAVERN"))
                .findFirst().orElse(null);
        if (keeper == null) { log("FALHA sem taverneiro"); return; }
        ShopTradeService.open(player(server), keeper, "");
        var player = player(server);
        log("carimbos=" + io.github.lukvi.verdenworld.player.StampState.get(server.getOverworld()).of(player.getUuid())
                + " cadernetas=" + player.getInventory().count(StampService.BOOK));
    }

    private static void readBook(MinecraftServer server) {
        var player = player(server);
        tell(server, "close");
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(StampService.BOOK));
        StampService.BOOK.use(server.getOverworld(), player, Hand.MAIN_HAND);
        log("livro=" + player.getMainHandStack().get(net.minecraft.component.DataComponentTypes.WRITTEN_BOOK_CONTENT));
    }

    private static void mailSetup(MinecraftServer server) {
        var player = player(server);
        var world = server.getOverworld();
        tell(server, "first");
        command(server, "time add 24000");
        for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++)
            world.setBlockState(new BlockPos(x, 219, z), Blocks.SMOOTH_STONE.getDefaultState(), 2);
        player.changeGameMode(GameMode.SURVIVAL);
        player.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
        player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        player.teleport(world, 0.5, 220, 0.5, 0, 10);
        log("cartas=" + io.github.lukvi.verdenworld.player.MailState.get(world).of(player.getUuid()).waiting);
    }

    private static void mailReport(MinecraftServer server, String when) {
        var player = player(server);
        var world = server.getOverworld();
        var couriers = world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(40),
                r -> r.getCommandTags().contains(MailService.COURIER));
        log("correio " + when + " mensageiros=" + couriers.stream().map(c -> c.getBlockPos().toShortString()
                + " a " + Math.round(c.distanceTo(player))).toList()
                + " cartas_no_inventario=" + player.getInventory().count(MailService.LETTER));
        if (!couriers.isEmpty()) {
            var c = couriers.get(0);
            float yaw = (float) Math.toDegrees(Math.atan2(-(c.getX() - player.getX()), c.getZ() - player.getZ()));
            player.teleport(world, player.getX(), player.getY(), player.getZ(), yaw, 5);
        }
        if (when.equals("entregue") && player.getInventory().count(MailService.LETTER) == 0) log("FALHA sem carta");
    }

    private static void readLetter(MinecraftServer server) {
        var player = player(server);
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size(); slot++)
            if (inventory.getStack(slot).isOf(MailService.LETTER)) {
                ItemStack letter = inventory.getStack(slot).copy();
                inventory.setStack(slot, ItemStack.EMPTY);
                player.setStackInHand(Hand.MAIN_HAND, letter);
                player.playerScreenHandler.sendContentUpdates();
                MailService.LETTER.use(server.getOverworld(), player, Hand.MAIN_HAND);
                log("carta=" + letter.get(net.minecraft.component.DataComponentTypes.WRITTEN_BOOK_CONTENT));
                return;
            }
    }

    private static void shopStart(MinecraftServer server) {
        var terrain = VerdenWorldMod.terrain();
        var shop = io.github.lukvi.verdenworld.world.ShopSpots.of(terrain, "flerin").stream()
                .filter(s -> !s.sign().isEmpty() && !s.queue().isEmpty()).findFirst().orElse(null);
        if (shop == null) { log("FALHA sem loja em flerin"); return; }
        var at = shop.queue().get(shop.queue().size() - 1);
        player(server).teleport(server.getOverworld(), at.x() + 0.5, at.y() + 1, at.z() + 0.5, 0, 0);
        log("loja " + shop.sign() + " " + at);
    }

    private static List<io.github.lukvi.verdenworld.entity.VerdenResidentEntity> keepers(MinecraftServer server, double radius) {
        var player = player(server);
        return server.getOverworld().getEntitiesByType(VerdenWorldMod.RESIDENT,
                player.getBoundingBox().expand(radius), r -> r.getCommandTags().stream().anyMatch(t -> t.startsWith("verden_loja:")));
    }

    private static io.github.lukvi.verdenworld.player.ShopJobState.Worker worker(MinecraftServer server) {
        return io.github.lukvi.verdenworld.player.ShopJobState.get(server.getOverworld()).of(player(server).getUuid());
    }

    private static void ask(MinecraftServer server, net.minecraft.entity.Entity keeper, String action) {
        var player = player(server);
        player.teleport(server.getOverworld(), keeper.getX(), keeper.getY(), keeper.getZ() + 1.0, 180, 0);
        ShopTradeService.handle(player, ShopTradeService.PREFIX + action + ":" + keeper.getUuid() + ":0");
    }

    private static void shopAccept(MinecraftServer server) {
        var worker = worker(server);
        if (worker.job != null && worker.job.delivery()) return;
        for (var keeper : keepers(server, 120)) {
            if (!TRIED.add(keeper.getUuid())) continue;
            ask(server, keeper, "aceitar");
            log("balcao " + keeper.getCommandTags() + " -> " + worker.job);
            if (worker.job == null) continue;
            if (worker.job.delivery()) return;
            ask(server, keeper, "desistir");
            worker.today = 0;
        }
        log("balconistas testados " + TRIED.size());
    }

    private static void report(MinecraftServer server, String when) {
        var player = player(server);
        var worker = worker(server);
        int parcels = player.getInventory().count(ParcelService.PARCEL);
        log(when + " job=" + worker.job + " pacotes=" + parcels + " monters=" + player.getInventory().count(VerdenWorldMod.MONTER)
                + " gorjeta_ticks=" + ShopTradeService.expressLeft(player, worker));
        log(when + " objetivos=" + ParcelService.goals(player));
        if (worker.job == null && when.equals("aceito")) log("FALHA nenhuma entrega aceita");
        if (parcels != 1 && when.equals("aceito")) log("FALHA sem pacote");
        if ((worker.job != null || parcels != 0) && when.equals("entregue")) log("FALHA entrega nao concluiu");
    }

    private static void holdParcel(MinecraftServer server) {
        var inventory = player(server).getInventory();
        for (int slot = 0; slot < inventory.size(); slot++)
            if (inventory.getStack(slot).isOf(ParcelService.PARCEL)) {
                ItemStack parcel = inventory.getStack(slot).copy();
                inventory.setStack(slot, ItemStack.EMPTY);
                player(server).setStackInHand(Hand.MAIN_HAND, parcel);
                return;
            }
    }

    private static void goDestination(MinecraftServer server) {
        var worker = worker(server);
        if (worker.job == null) return;
        BlockPos counter = BlockPos.fromLong(worker.job.destination());
        player(server).teleport(server.getOverworld(), counter.getX() + 0.5, counter.getY() + 1, counter.getZ() + 2.5, 180, 10);
    }

    private static void shopDeliver(MinecraftServer server) {
        var worker = worker(server);
        if (worker.job == null) return;
        String tag = "verden_loja:" + worker.job.destination();
        var keeper = keepers(server, 40).stream().filter(r -> r.getCommandTags().contains(tag)).findFirst().orElse(null);
        if (keeper == null) { log("FALHA sem balconista no destino, perto: " + keepers(server, 40).size()); return; }
        ask(server, keeper, "entregar");
    }

    private static io.github.lukvi.verdenworld.player.ErrandState.Active hunt;

    private static void huntStart(MinecraftServer server) {
        var player = player(server);
        var town = VerdenWorldMod.terrain().byId.get("flerin");
        hunt = new io.github.lukvi.verdenworld.player.ErrandState.Active(java.util.UUID.randomUUID(), "flerin",
                io.github.lukvi.verdenworld.core.QuestPolicy.HUNT, "", "minecraft:zombie", 5, 0, 10, 5);
        io.github.lukvi.verdenworld.player.ErrandState.get(server.getOverworld()).accept(player.getUuid(), hunt);
        BlockPos ground = HuntService.ground(town, hunt.giver());
        int y = VerdenWorldMod.terrain().sample(ground.getX(), ground.getZ()).surface + 3;
        player.changeGameMode(GameMode.SURVIVAL);
        command(server, "effect give @a resistance infinite 4");
        command(server, "effect give @a regeneration infinite 4");
        player.teleport(server.getOverworld(), ground.getX() + 0.5, y, ground.getZ() + 0.5, 0, 15);
        log("campo de caca " + ground + " y=" + y);
    }

    private static void huntStep(MinecraftServer server) {
        var player = player(server);
        var list = server.getOverworld().getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(80),
                m -> m.isAlive() && m.getCommandTags().stream().anyMatch(t -> t.startsWith("verden_caca:")));
        var state = io.github.lukvi.verdenworld.player.ErrandState.get(server.getOverworld()).active(player.getUuid());
        log("caca presas=" + list.size() + " " + list.stream().map(m -> m.getBlockPos().toShortString()).toList()
                + " estado=" + state);
        tell(server, "shot:caca");
        if (!list.isEmpty()) list.get(0).damage(server.getOverworld().getDamageSources().playerAttack(player), 1000);
    }

    private static void camp(MinecraftServer server) {
        var player = player(server);
        ServerWorld world = server.getOverworld();
        player.changeGameMode(GameMode.CREATIVE);
        command(server, "kill @e[type=minecraft:zombie]");
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            world.setBlockState(new BlockPos(x, 219, z), Blocks.SMOOTH_STONE.getDefaultState(), 2);
            for (int y = 220; y < 226; y++) world.setBlockState(new BlockPos(x, y, z), Blocks.AIR.getDefaultState(), 2);
        }
        var fire = Registries.BLOCK.get(VerdenWorldMod.id("fogueira_viajante"));
        var mark = Registries.BLOCK.get(VerdenWorldMod.id("marco_trilha"));
        var rope = Registries.BLOCK.get(VerdenWorldMod.id("corda_escalada"));
        world.setBlockState(new BlockPos(-2, 220, 4), fire.getDefaultState(), 3);
        world.setBlockState(new BlockPos(0, 220, 4), mark.getDefaultState(), 3);
        for (int y = 220; y < 223; y++) {
            world.setBlockState(new BlockPos(2, y, 5), Blocks.OAK_PLANKS.getDefaultState(), 3);
            world.setBlockState(new BlockPos(2, y, 4), rope.getDefaultState().with(
                    net.minecraft.block.LadderBlock.FACING, net.minecraft.util.math.Direction.NORTH), 3);
        }
        log("fogueira be=" + world.getBlockEntity(new BlockPos(-2, 220, 4)));
        player.teleport(world, 0.5, 220, 0.5, 0, 20);
    }

    private static void wear(MinecraftServer server, int set) {
        var player = player(server);
        String[][] sets = {{"traveler_hood", "traveler_tunic", "traveler_trousers", "traveler_boots"},
                {"guard_coif", "guard_hauberk", "guard_chausses", "guard_greaves"},
                {"knight_helm", "knight_cuirass", "knight_greaves", "knight_sabatons"}};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        for (int i = 0; i < 4; i++) player.equipStack(slots[i], set < 3
                ? new ItemStack(Registries.ITEM.get(VerdenWorldMod.id(sets[set][i]))) : ItemStack.EMPTY);
        if (set == 3) player.equipStack(EquipmentSlot.CHEST, new ItemStack(MedievalContent.ASAS_DE_FERRO));
        player.teleport(server.getOverworld(), 0.5, 220, -3.5, 0, 0);
        tell(server, "front");
    }
}
