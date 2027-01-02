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
        step(600, () -> tavernBuy(server));
        step(100, () -> tavernOpen(server));
        step(200, () -> gardenStart(server));
        step(100, () -> gardenHarvest(server));
        step(100, () -> gardenLook(server));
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

    private static io.github.lukvi.verdenworld.world.ShopSpots.Shop pub;

    private static void arrive(MinecraftServer server, String town) {
        var spots = io.github.lukvi.verdenworld.world.ShopSpots.of(VerdenWorldMod.terrain(), town);
        pub = spots.stream().filter(s -> s.use().name().equals("TAVERN") || s.use().name().equals("INN"))
                .findFirst().orElse(null);
        if (pub == null) { log("FALHA " + town + " sem taverna na planta"); return; }
        var at = pub.queue().isEmpty() ? pub.attendant() : pub.queue().get(pub.queue().size() - 1);
        player(server).teleport(server.getOverworld(), at.x() + 0.5, at.y(), at.z() + 0.5, pub.yaw() + 180, 10);
        log("CHEGOU " + town + " " + at + " tps_ms=" + server.getAverageTickTime());
    }

    private static void look(MinecraftServer server, String town) {
        if (pub == null) return;
        var player = player(server);
        var world = server.getOverworld();
        var near = world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(64), r -> true);
        int spotsNear = 0, hired = 0;
        StringBuilder missing = new StringBuilder();
        int minute = io.github.lukvi.verdenworld.core.DailyRoutine.minuteOfDay(world.getTimeOfDay());
        for (var shop : io.github.lukvi.verdenworld.world.ShopSpots.of(VerdenWorldMod.terrain(), town)) {
            BlockPos c = new BlockPos(shop.attendant().x(), shop.attendant().y(), shop.attendant().z());
            if (!c.isWithinDistance(player.getPos(), 40)
                    || !io.github.lukvi.verdenworld.core.ShopPolicy.open(shop.use().name(), minute)) continue;
            spotsNear++;
            if (near.stream().anyMatch(r -> r.getCommandTags().contains("verden_loja:" + c.asLong()))) hired++;
            else missing.append(" [").append(shop.use()).append(' ').append(c.toShortString())
                    .append(" livre=").append(ShopLifeService.standable(world, c))
                    .append(" chao=").append(world.getBlockState(c.down()).getBlock())
                    .append(" pes=").append(world.getBlockState(c).getBlock())
                    .append(" tick=").append(world.shouldTickEntity(c))
                    .append(" aqui=").append(world.getOtherEntities(null, new net.minecraft.util.math.Box(c).expand(3))
                            .stream().map(e -> e.getType().getUntranslatedName() + e.getCommandTags()).toList()).append(']');
        }
        var hostiles = world.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,
                player.getBoundingBox().expand(64), e -> true);
        var stuck = near.stream().filter(r -> r.isInsideWall()).map(r -> r.getBlockPos().toShortString()).limit(4).toList();
        log("RONDA " + town + " moradores=" + near.size() + " balcoes=" + hired + "/" + spotsNear
                + " monstros=" + hostiles.stream().map(e -> e.getType().getUntranslatedName()).toList()
                + " na_parede=" + stuck + " jogador=" + player.getBlockPos().toShortString()
                + " ceu=" + world.isSkyVisible(player.getBlockPos().up()) + " sem=" + missing);
        String counter = "verden_loja:" + BlockPos.asLong(pub.attendant().x(), pub.attendant().y(), pub.attendant().z());
        var keeper = near.stream().filter(r -> r.getCommandTags().contains(counter)).findFirst().orElse(null);
        if (keeper == null) log("FALHA " + town + " taverneiro ausente");
        else {
            log("TAGS " + town + " " + keeper.getCommandTags() + " " + keeper.getProfileId());
            ShopTradeService.open(player, keeper, "");
            tell(server, "close");
        }
        var book = io.github.lukvi.verdenworld.player.StampState.get(world).of(player.getUuid());
        log("SELOS " + town + " " + book.size() + " monters=" + player.getInventory().count(VerdenWorldMod.MONTER)
                + " cha=" + player.getInventory().count(VerdenWorldMod.TRAVELERS_TEA));
        var mail = io.github.lukvi.verdenworld.player.MailState.get(world);
        var box = mail.of(player.getUuid());
        box.waiting.clear();
        box.lastDay = -1;
        box.waiting.add(new io.github.lukvi.verdenworld.player.MailState.Letter(0, "Ronda " + town, "oi", "monter", 1));
        mail.markDirty();
    }

    private static void mailCheck(MinecraftServer server, String town) {
        var player = player(server);
        var world = server.getOverworld();
        int letters = player.getInventory().count(MailService.LETTER);
        var couriers = world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(64),
                r -> r.getCommandTags().contains(MailService.COURIER));
        log("CORREIO " + town + " entregue=" + (letters > 0) + " mensageiro=" + couriers.stream()
                .map(c -> c.getBlockPos().toShortString() + " a " + Math.round(c.distanceTo(player))).toList());
        for (int slot = 0; slot < player.getInventory().size(); slot++)
            if (player.getInventory().getStack(slot).isOf(MailService.LETTER))
                player.getInventory().setStack(slot, ItemStack.EMPTY);
    }

    private static void tourEnd(MinecraftServer server) {
        var player = player(server);
        log("FIM selos=" + io.github.lukvi.verdenworld.player.StampState.get(server.getOverworld())
                .of(player.getUuid()).keySet());
    }

    private static io.github.lukvi.verdenworld.world.RealEstate.Offer house;

    private static void questGo(MinecraftServer server) {
        var player = player(server);
        var shop = io.github.lukvi.verdenworld.world.ShopSpots.of(VerdenWorldMod.terrain(), "flerin").stream()
                .filter(sp -> sp.use().name().equals("TAVERN")).findFirst().orElse(null);
        var at = shop.attendant();
        player.teleport(server.getOverworld(), at.x() + 0.5, at.y(), at.z() + 2.5, 180, 10);
    }

    private static void questAccept(MinecraftServer server) {
        var player = player(server);
        var keeper = server.getOverworld().getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(12),
                r -> r.getCommandTags().contains(ShopTradeService.TAVERN)
                        && r.getCommandTags().stream().anyMatch(t -> t.startsWith(ShopTradeService.SHOP)))
                .stream().findFirst().orElse(null);
        if (keeper == null) { log("FALHA sem taverneiro " + server.getOverworld().getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(30), r -> true).stream().map(r -> r.getCommandTags().toString()).toList()); return; }
        player.teleport(server.getOverworld(), keeper.getX() + 1.5, keeper.getY(), keeper.getZ() + 1.5, 135, 10);
        ShopTradeService.open(player, keeper, "");
        ShopTradeService.handle(player, "loja:ver:" + keeper.getUuid() + ":propria");
        ShopTradeService.handle(player, "loja:abrir@propria:" + keeper.getUuid() + ":0");
        quest(server, "aceita");
    }

    private static void quest(MinecraftServer server, String when) {
        var player = player(server);
        var t = io.github.lukvi.verdenworld.player.OwnTavernState.get(server.getOverworld()).of(player.getUuid());
        log("MISSAO " + when + " estado=" + t.quest + " passo=" + t.told + " servidos=" + t.served + " meta="
                + OwnTavernService.goal(player) + " tabuleta="
                + player.getInventory().contains(new ItemStack(OwnTavernService.SIGN))
                + " monters=" + player.getInventory().count(VerdenWorldMod.MONTER));
    }

    private static void lifeStart(MinecraftServer server) {
        var player = player(server);
        var state = io.github.lukvi.verdenworld.player.OwnTavernState.get(server.getOverworld());
        state.of(player.getUuid()).served = 12;
        server.getOverworld().setTimeOfDay(13500);
        log("VIDA inicio");
    }

    private static void lifeLook(MinecraftServer server) {
        var player = player(server);
        var t = io.github.lukvi.verdenworld.player.OwnTavernState.get(server.getOverworld()).of(player.getUuid());
        var cats = server.getOverworld().getEntitiesByType(net.minecraft.entity.EntityType.CAT,
                player.getBoundingBox().expand(30), c -> c.getCustomName() != null);
        log("VIDA gato=" + cats.stream().map(c -> c.getBlockPos().toShortString() + " sentado=" + c.isSitting()).toList()
                + " flag=" + t.cat + " musico=" + t.bardDay + " livro=" + t.book + " servidos=" + t.served);
        tavernLook(server);
    }

    private static void otherBook(MinecraftServer server, String kind) {
        var player = player(server);
        ItemStack stack = kind.equals("carta") ? MailService.stack(new io.github.lukvi.verdenworld.player.MailState.Letter(
                0, "Teste", "Para você,\n\nUma carta de teste.", "pao_rustico", 1))
                : new ItemStack(net.minecraft.registry.Registries.ITEM.get(VerdenWorldMod.id("caderneta")));
        player.setStackInHand(Hand.MAIN_HAND, stack);
        stack.getItem().use(server.getOverworld(), player, Hand.MAIN_HAND);
    }

    private static void recipeStart(MinecraftServer server) {
        var player = player(server);
        var book = io.github.lukvi.verdenworld.player.StampState.get(server.getOverworld()).of(player.getUuid());
        for (String town : io.github.lukvi.verdenworld.core.StampPolicy.TOWNS)
            book.put(town, new io.github.lukvi.verdenworld.player.StampState.Stamp("teste", 1));
        for (var recipe : io.github.lukvi.verdenworld.core.OwnTavernPolicy.RECIPES) {
            var item = net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of(recipe.dish().item()));
            log("RECEITA " + recipe.town() + " " + recipe.dish().item() + " existe=" + (item != net.minecraft.item.Items.AIR));
        }
        server.getOverworld().setTimeOfDay(8000);
    }

    private static net.minecraft.util.math.BlockPos garden;

    private static void gardenStart(MinecraftServer server) {
        var world = server.getOverworld();
        var player = player(server);
        garden = player.getBlockPos().up(12);
        for (int dx = -2; dx <= 6; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                world.setBlockState(garden.add(dx, -1, dz), net.minecraft.block.Blocks.FARMLAND.getDefaultState());
                for (int dy = 0; dy < 3; dy++) world.setBlockState(garden.add(dx, dy, dz), net.minecraft.block.Blocks.AIR.getDefaultState());
            }
        player.teleport(world, garden.getX() + 0.5, garden.getY(), garden.getZ() + 2.5, 180, 30);
        int x = 0;
        for (var id : io.github.lukvi.verdenworld.core.CropPolicy.ALL) {
            var stack = new net.minecraft.item.ItemStack(io.github.lukvi.verdenworld.farm.Gardens.ITEMS.get(id.id()), 4);
            var at = garden.add(x++, -1, 0);
            var hit = new net.minecraft.util.hit.BlockHitResult(net.minecraft.util.math.Vec3d.ofCenter(at).add(0, 0.5, 0),
                    net.minecraft.util.math.Direction.UP, at, false);
            var result = stack.useOnBlock(new net.minecraft.item.ItemUsageContext(world, player,
                    net.minecraft.util.Hand.MAIN_HAND, stack, hit));
            log("HORTA plantou " + id.id() + "=" + result + " bloco=" + world.getBlockState(at.up()));
        }
    }

    private static void gardenHarvest(MinecraftServer server) {
        var world = server.getOverworld();
        var player = player(server);
        for (int x = 0; x < 5; x++) log("HORTA ficou " + world.getBlockState(garden.add(x, 0, 0)));
        player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var block = io.github.lukvi.verdenworld.farm.Gardens.BLOCKS.get("nabo");
        for (int i = 0; i < 80; i++) {
            world.setBlockState(garden, block.withAge(7));
            player.interactionManager.tryBreakBlock(garden);
        }
        for (int i = 0; i < 80; i++) {
            world.setBlockState(garden.add(0, -1, 1), net.minecraft.block.Blocks.GRASS_BLOCK.getDefaultState());
            world.setBlockState(garden.add(0, 0, 1), net.minecraft.block.Blocks.SHORT_GRASS.getDefaultState());
            player.interactionManager.tryBreakBlock(garden.add(0, 0, 1));
        }
    }

    private static void gardenLook(MinecraftServer server) {
        var count = new java.util.TreeMap<String, Integer>();
        for (var e : server.getOverworld().getEntitiesByClass(net.minecraft.entity.ItemEntity.class,
                new net.minecraft.util.math.Box(garden).expand(12), x -> true))
            count.merge(e.getStack().getName().getString(), e.getStack().getCount(), Integer::sum);
        var inv = player(server).getInventory();
        for (int i = 0; i < inv.size(); i++)
            if (!inv.getStack(i).isEmpty())
                count.merge("inv:" + inv.getStack(i).getName().getString(), inv.getStack(i).getCount(), Integer::sum);
        log("HORTA colhido " + count + " gamemode=" + player(server).interactionManager.getGameMode());
    }

    private static net.minecraft.util.math.BlockPos fishWater;

    private static void fishStart(MinecraftServer server) {
        var world = server.getOverworld();
        var player = player(server);
        var terrain = io.github.lukvi.verdenworld.VerdenWorldMod.terrain();
        int px = player.getBlockX(), pz = player.getBlockZ();
        for (int r = 4; r < 6000 && fishWater == null; r += 4)
            for (int i = 0; i < 64 && fishWater == null; i++) {
                int x = px + (int) (Math.cos(i * Math.PI / 32) * r), z = pz + (int) (Math.sin(i * Math.PI / 32) * r);
                var c = terrain.sample(x, z);
                if (c.hasWater() && c.water - c.surface >= 2) fishWater = new net.minecraft.util.math.BlockPos(x, c.water, z);
            }
        world.getChunk(fishWater.getX() >> 4, fishWater.getZ() >> 4);
        player.teleport(world, fishWater.getX() + 0.5, fishWater.getY() + 2, fishWater.getZ() + 0.5, 0, 90);
        player.getAbilities().flying = true;
        player.getAbilities().allowFlying = true;
        player.sendAbilitiesUpdate();
        player.getInventory().selectedSlot = 0;
        player.getInventory().setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.FISHING_ROD));
        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(0));
        var c = terrain.sample(fishWater.getX(), fishWater.getZ());
        log("PESCA agua=" + fishWater + " classe=" + c.biomeClass + " bioma=" + c.mcBiome + " rio=" + c.river + " lago=" + c.lake + " mar=" + c.sea);
    }

    private static void fishBite(MinecraftServer server) {
        var world = server.getOverworld();
        var player = player(server);
        var rod = player.getMainHandStack();
        var bobber = new net.minecraft.entity.projectile.FishingBobberEntity(player, world, 0, 0);
        bobber.refreshPositionAndAngles(fishWater.getX() + 0.5, fishWater.getY() + 0.5, fishWater.getZ() + 0.5, 0, 0);
        world.spawnEntity(bobber);
        try {
            var field = net.minecraft.entity.projectile.FishingBobberEntity.class.getDeclaredField("hookCountdown");
            field.setAccessible(true);
            field.setInt(bobber, 20);
        } catch (ReflectiveOperationException e) {
            log("PESCA sem campo " + e);
        }
        log("PESCA recolheu=" + bobber.use(rod) + " mao=" + rod.getItem());
    }

    private static void fishLook(MinecraftServer server) {
        var player = player(server);
        var book = io.github.lukvi.verdenworld.player.FishState.get(server.getOverworld()).of(player.getUuid());
        log("PESCA caderno=" + book + " itens=" + player.getInventory().count(FishingService.BOOK));
    }

    private static void fishBook(MinecraftServer server) {
        var player = player(server);
        for (int i = 0; i < 36; i++)
            if (player.getInventory().getStack(i).isOf(FishingService.BOOK)) {
                var book = player.getInventory().getStack(i);
                player.getInventory().setStack(i, player.getInventory().getStack(0));
                player.getInventory().setStack(0, book);
                player.playerScreenHandler.sendContentUpdates();
                book.getItem().use(server.getOverworld(), player, net.minecraft.util.Hand.MAIN_HAND);
                log("PESCA abriu o caderno");
                return;
            }
        log("PESCA sem caderno");
    }

    private static void regularStart(MinecraftServer server) {
        var player = player(server);
        var t = io.github.lukvi.verdenworld.player.OwnTavernState.get(server.getOverworld()).of(player.getUuid());
        t.served = 40;
        for (var who : io.github.lukvi.verdenworld.core.RegularPolicy.ALL) t.chapters.put(who.id(), 4);
        t.chapters.put("cartografa", 3);
        server.getOverworld().setTimeOfDay(24000 * 3 + 5000);
    }

    private static void regularNextDay(MinecraftServer server) {
        server.getOverworld().setTimeOfDay(24000 * 5 + 4000);
        var spawn = server.getOverworld().getSpawnPos();
        var player = player(server);
        server.getOverworld().getChunk(spawn.getX() >> 4, spawn.getZ() >> 4);
        int top = server.getOverworld().getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, spawn.getX(), spawn.getZ());
        player.teleport(server.getOverworld(), spawn.getX() + 0.5, top, spawn.getZ() + 0.5, 0, 0);
    }

    private static void regularLook(MinecraftServer server, String when) {
        var player = player(server);
        var t = io.github.lukvi.verdenworld.player.OwnTavernState.get(server.getOverworld()).of(player.getUuid());
        log("FIXO " + when + " ceu=" + server.getOverworld().isSkyVisible(player.getBlockPos().up()) + " chao=" + player.isOnGround() + " capitulos=" + t.chapters + " caixa=" + io.github.lukvi.verdenworld.player.MailState
                .get(server.getOverworld()).of(player.getUuid()).waiting.stream().map(l -> l.from() + "/" + l.due()).toList()
                + " luneta=" + player.getInventory().count(net.minecraft.item.Items.SPYGLASS)
                + " carta=" + player.getInventory().count(MailService.LETTER));
    }

    private static void lifeHold(MinecraftServer server) {
        var player = player(server);
        log("VIDA slot servidor=" + player.getInventory().selectedSlot);
        player.getInventory().selectedSlot = 0;
        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(0));
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(OwnTavernService.SIGN));
    }

    private static void lifeBook(MinecraftServer server) {
        var player = player(server);
        log("VIDA mao=" + player.getMainHandStack() + " aberta=" + io.github.lukvi.verdenworld.player.OwnTavernState
                .get(server.getOverworld()).of(player.getUuid()).open);
        OwnTavernService.SIGN.use(server.getOverworld(), player, Hand.MAIN_HAND);
    }

    private static void tavernBuy(MinecraftServer server) {
        var player = player(server);
        var flerin = VerdenWorldMod.terrain().byId.get("flerin");
        house = io.github.lukvi.verdenworld.world.RealEstate.offers(VerdenWorldMod.terrain(), flerin).stream()
                .filter(o -> o.kind() != io.github.lukvi.verdenworld.core.PropertyPolicy.Kind.LOT).findFirst().orElse(null);
        if (house == null) { log("FALHA sem casa a venda"); return; }
        player.teleport(server.getOverworld(), house.doorX() + 0.5, house.base() + 1, house.doorZ() + 0.5, 0, 10);
        log("casa " + house);
        PropertyService.buy(player, house.id());
    }

    private static void tavernOpen(MinecraftServer server) {
        var player = player(server);
        var world = server.getOverworld();
        var home = io.github.lukvi.verdenworld.player.PropertyState.get(world).byId(house.id());
        if (home == null) { log("FALHA casa nao comprada"); return; }
        int cx = (home.minX() + home.maxX()) / 2, cz = (home.minZ() + home.maxZ()) / 2;
        BlockPos best = null;
        for (int x = home.minX(); x <= home.maxX(); x++)
            for (int z = home.minZ(); z <= home.maxZ(); z++)
                for (int y = house.base(); y <= house.base() + 2; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (ShopLifeService.standable(world, p) && (best == null || p.getSquaredDistance(cx, house.base() + 1, cz)
                            < best.getSquaredDistance(cx, house.base() + 1, cz))) best = p;
                }
        log("balcao em " + best + " porta=" + home.doorX() + "," + home.doorY() + "," + home.doorZ());
        if (best == null) return;
        player.teleport(world, best.getX() + 0.5, best.getY(), best.getZ() + 0.5, 0, 10);
        OwnTavernService.place(player, best);
    }

    private static java.util.List<io.github.lukvi.verdenworld.entity.VerdenResidentEntity> guests(MinecraftServer server) {
        var player = player(server);
        return new java.util.ArrayList<>(server.getOverworld().getEntitiesByType(VerdenWorldMod.RESIDENT,
                player.getBoundingBox().expand(40), r -> r.getCommandTags().contains(OwnTavernService.GUEST)));
    }

    private static void tavernLook(MinecraftServer server) {
        log("FREGUESES " + guests(server).stream().map(g -> g.getName().getString() + " @" + g.getBlockPos().toShortString()
                + " ia=" + !g.isAiDisabled() + " parede=" + g.isInsideWall()).toList()
                + " jogador=" + player(server).getBlockPos().toShortString()
                + " monters=" + player(server).getInventory().count(VerdenWorldMod.MONTER));
    }

    private static void tavernServe(MinecraftServer server) {
        var player = player(server);
        for (var guest : guests(server)) {
            String name = guest.getName().getString();
            for (var dish : io.github.lukvi.verdenworld.core.OwnTavernPolicy.menu(
                    io.github.lukvi.verdenworld.core.StampPolicy.TOWNS.stream().collect(java.util.stream.Collectors.toSet())))
                if (name.endsWith(dish.name())) {
                    player.getInventory().selectedSlot = 8;
                    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(net.minecraft.registry.Registries.ITEM
                            .get(net.minecraft.util.Identifier.of(dish.item()))));
                    OwnTavernService.serve(player, guest);
                    log("SERVIU " + dish.item() + " monters=" + player.getInventory().count(VerdenWorldMod.MONTER));
                }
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
