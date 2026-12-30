package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CrimePolicy;
import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PrisonPolicy;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.core.WaterRouter;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.CrimeState;
import io.github.lukvi.verdenworld.player.PrisonState;
import io.github.lukvi.verdenworld.world.CastleStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A prisão: o calabouço do Castelo do Crepúsculo, com rotina, trabalho e fuga, e Motry para quem é pego
 * fugindo. Grades, camas e pedreira são postas com o jogo rodando, sem alterar a construção do castelo.
 */
public final class PrisonService {
    public static final String WARDER = "verden_carcereiro", INMATE = "verden_detento";
    private static final String OLD = "verden_velho", STAGED = "verden_cena";
    private static final int FREE = 0, JAIL = 1, ESCAPING = 2, MOTRY = 3, STEP = 10;
    private static final int[] PLAYER_CELLS = {2, 3, 4, 1, 5};
    private static final String[] GOSSIP = {
            "O guarda da escada vira a cabeça de um lado para o outro. Conte o tempo.",
            "Agachado, ninguém te ouve. Quase ninguém.",
            "Quem foge e é pego não volta para cá. Vai para Motry.",
            "O velho ali sabe coisas sobre fechaduras. Pergunte com pão na mão.",
            "Pedra quebrada é tempo de pena que vai embora."};

    private static final class Live {
        final ServerBossBar bar = new ServerBossBar(Text.empty(), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);
        int alert, curfew, strikes, inspection;
        long lastHit;
    }

    private static final Map<UUID, Live> LIVE = new HashMap<>();

    private PrisonService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(PrisonService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> LIVE.clear());
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayerEntity player = handler.player;
            Live live = LIVE.remove(player.getUuid());
            if (live != null) live.bar.clearPlayers();
            flagReturn(player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player) flagReturn(player);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity server && entity instanceof VerdenResidentEntity
                    && jailed(server)) {
                if (status(server) == ESCAPING) toMotry(server);
                else if (status(server) == JAIL) punish(server, "Briga na prisão: a pena aumentou.");
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!(player instanceof ServerPlayerEntity server) || !jailed(server)) return ActionResult.PASS;
            return useBlock(server, hand, hit.getBlockPos());
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(player instanceof ServerPlayerEntity server) || !(entity instanceof VerdenResidentEntity resident)
                    || !jailed(server)) return ActionResult.PASS;
            if (hand == Hand.MAIN_HAND) talk(server, resident);
            return ActionResult.SUCCESS;
        });
    }

    // ---- estado ----

    private static PrisonState state(ServerPlayerEntity player) {
        return PrisonState.get(player.getServerWorld());
    }

    private static NbtCompound sheet(ServerPlayerEntity player) {
        return state(player).of(player.getUuid());
    }

    private static void save(ServerPlayerEntity player, NbtCompound sheet) {
        state(player).save(player.getUuid(), sheet);
    }

    private static int status(ServerPlayerEntity player) {
        return sheet(player).getInt("status");
    }

    static boolean jailed(ServerPlayerEntity player) {
        return status(player) != FREE;
    }

    static boolean fugitive(ServerPlayerEntity player) {
        return sheet(player).getBoolean("fugitive");
    }

    static boolean hasStored(ServerPlayerEntity player) {
        return !sheet(player).getList("items", NbtElement.COMPOUND_TYPE).isEmpty();
    }

    private static void flagReturn(ServerPlayerEntity player) {
        NbtCompound sheet = sheet(player);
        if (sheet.getInt("status") == FREE) return;
        sheet.putBoolean("return", true);
        save(player, sheet);
    }

    private static Live live(ServerPlayerEntity player) {
        return LIVE.computeIfAbsent(player.getUuid(), id -> new Live());
    }

    private static long day(ServerWorld world) {
        return world.getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    private static PrisonPolicy.Phase phase(ServerWorld world) {
        return PrisonPolicy.phase(world.getServer().getOverworld().getTimeOfDay());
    }

    // ---- lugares ----

    /** O calabouço do Castelo do Crepúsculo, em coordenadas do mundo. */
    private record Dungeon(int cx, int floor, int cz, CastleStructures.Site site) {
        BlockPos at(int dx, int dy, int dz) {
            return new BlockPos(cx + dx, floor + dy, cz + dz);
        }

        static int side(int cell) { return cell < 7 ? -1 : 1; }

        static int start(int cell) { return -28 + cell % 7 * 7; }

        Vec3d spawn(int cell) {
            return new Vec3d(cx + side(cell) * 12 + 0.5, floor, cz + start(cell) + 3.5);
        }

        boolean inCell(Vec3d pos, int cell) {
            double dx = (pos.x - cx - 0.5) * side(cell), dz = pos.z - cz - start(cell);
            return dx > 8.4 && dx < 15.0 && dz >= 1.0 && dz < 7.0;
        }

        boolean inside(Vec3d pos) {
            return Math.abs(pos.x - cx) <= 34 && Math.abs(pos.z - cz) <= 36 && pos.y >= floor - 2 && pos.y < floor + 4;
        }

        boolean onStairs(Vec3d pos) {
            return Math.abs(pos.x - cx - 30) <= 3 && Math.abs(pos.z - cz - 28) <= 7 && pos.y >= floor;
        }

        boolean leftCastle(Vec3d pos) {
            return Math.abs(pos.x - cx) > site.halfX() || Math.abs(pos.z - cz) > site.halfZ();
        }
    }

    private static Dungeon dungeon() {
        for (CastleStructures.Site site : CastleStructures.SITES) {
            if (!site.location().equals("jord")) continue;
            Location at = VerdenWorldMod.terrain().byId.get("jord");
            if (at == null) return null;
            int cx = at.x + site.dx(), cz = at.z + site.dz();
            return new Dungeon(cx, VerdenWorldMod.terrain().sample(cx, cz).surface + 1 + 4, cz, site);
        }
        return null;
    }

    /** As celas de Motry usadas pelo mod: a fileira ao norte da primeira galeria. */
    private static BlockPos motryCorner(int cell) {
        Location motry = VerdenWorldMod.terrain().byId.get("motry");
        return motry == null ? null : new BlockPos(motry.x - 28 + Math.floorMod(cell, 4) * 5, motry.targetY() + 1,
                motry.z + 4);
    }

    private static void teleport(ServerPlayerEntity player, Vec3d pos, float yaw) {
        ServerWorld world = player.getServer().getOverworld();
        world.getChunk(BlockPos.ofFloored(pos));
        player.stopRiding();
        player.teleport(world, pos.x, pos.y, pos.z, yaw, 0.0F);
        player.fallDistance = 0.0F;
    }

    private static void toCell(ServerPlayerEntity player) {
        NbtCompound sheet = sheet(player);
        int cell = sheet.getInt("cell");
        if (sheet.getInt("status") == MOTRY) {
            BlockPos corner = motryCorner(cell);
            if (corner != null) teleport(player, new Vec3d(corner.getX() + 1.5, corner.getY(), corner.getZ() + 1.5), 0.0F);
        } else {
            Dungeon dungeon = dungeon();
            if (dungeon != null) {
                furnish(player.getServer().getOverworld(), dungeon, cell);
                teleport(player, dungeon.spawn(cell), Dungeon.side(cell) < 0 ? -90.0F : 90.0F);
            }
        }
    }

    // ---- cenário ----

    private static BlockState bars(Block block) {
        return block.getDefaultState().with(PaneBlock.NORTH, true).with(PaneBlock.SOUTH, true);
    }

    private static void place(ServerWorld world, BlockPos pos, BlockState state) {
        if (world.getBlockState(pos).getBlock() != state.getBlock()) world.setBlockState(pos, state, Block.NOTIFY_ALL);
    }

    /** Divisória, feno, rancho, depósito e pedreira: o que o calabouço precisa para virar cadeia. */
    private static void furnish(ServerWorld world, Dungeon dungeon, int playerCell) {
        for (int cell : new int[]{playerCell, 9, 10, 11, 12}) {
            int side = Dungeon.side(cell), z = Dungeon.start(cell);
            for (int dz = 1; dz <= 6; dz++)
                for (int dy = 0; dy <= 4; dy++) place(world, dungeon.at(side * 15, dy, z + dz), bars(Blocks.IRON_BARS));
            place(world, dungeon.at(side * 14, 0, z + 2), Blocks.HAY_BLOCK.getDefaultState());
        }
        place(world, dungeon.at(0, 0, -32), Blocks.BARREL.getDefaultState());
        place(world, dungeon.at(24, 0, 31), Blocks.BARREL.getDefaultState());
        for (int dx = -6; dx <= 6; dx += 3) place(world, dungeon.at(dx, 0, 30), Blocks.COBBLESTONE.getDefaultState());
    }

    private static void gate(ServerWorld world, Dungeon dungeon, int cell, boolean closed) {
        BlockState state = closed ? bars(Blocks.IRON_BARS) : Blocks.AIR.getDefaultState();
        for (int dy = 0; dy <= 3; dy++)
            place(world, dungeon.at(Dungeon.side(cell) * 8, dy, Dungeon.start(cell) + 3), state);
    }

    private static boolean isGate(Dungeon dungeon, int cell, BlockPos pos) {
        return pos.getX() == dungeon.cx() + Dungeon.side(cell) * 8
                && pos.getZ() == dungeon.cz() + Dungeon.start(cell) + 3
                && pos.getY() >= dungeon.floor() && pos.getY() <= dungeon.floor() + 3;
    }

    // ---- carcereiros e detentos ----

    private static List<? extends VerdenResidentEntity> tagged(ServerWorld world, BlockPos around, String tag) {
        return world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(around).expand(72.0, 16.0, 72.0),
                r -> r.isAlive() && r.getCommandTags().contains(tag));
    }

    private static VerdenResidentEntity spawn(ServerWorld world, String profile, Vec3d pos, float yaw, String... tags) {
        VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
        if (resident == null) return null;
        resident.assignProfile(ResidentProfile.byId(profile));
        resident.assignIdentity("jord");
        resident.setInvulnerable(true);
        resident.equipStack(EquipmentSlot.MAINHAND, profile.startsWith("guard_")
                ? new ItemStack(VerdenWorldMod.GUARD_SPEAR) : ItemStack.EMPTY);
        for (String tag : tags) resident.addCommandTag(tag);
        resident.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0.0F);
        resident.setHeadYaw(yaw);
        resident.setBodyYaw(yaw);
        world.spawnEntity(resident);
        return resident;
    }

    private static Vec3d feet(Dungeon dungeon, double dx, double dz) {
        return new Vec3d(dungeon.cx() + dx + 0.5, dungeon.floor(), dungeon.cz() + dz + 0.5);
    }

    private static void staff(ServerWorld world, Dungeon dungeon, PrisonPolicy.Phase phase) {
        BlockPos middle = dungeon.at(0, 0, 0);
        if (!world.shouldTickEntity(middle)) return;
        var warders = tagged(world, middle, WARDER);
        if (warders.size() != 2) {
            warders.forEach(VerdenResidentEntity::discard);
            spawn(world, "guard_jord", feet(dungeon, 0, -20), 0.0F, WARDER, "verden_ronda");
            VerdenResidentEntity stairs = spawn(world, "guard_jord", feet(dungeon, 26, 22), 90.0F, WARDER, "verden_escada");
            if (stairs != null) stairs.setAiDisabled(true);
            return;
        }
        for (VerdenResidentEntity warder : warders) {
            if (warder.getCommandTags().contains("verden_ronda")) {
                // Ronda pelo corredor, de uma ponta à outra.
                boolean south = warder.getCommandTags().contains("verden_sul");
                BlockPos goal = dungeon.at(0, 0, south ? 22 : -24);
                if (warder.squaredDistanceTo(Vec3d.ofBottomCenter(goal)) < 6.0) {
                    if (south) warder.removeCommandTag("verden_sul");
                    else warder.addCommandTag("verden_sul");
                } else ShopLifeService.walk(warder, goal.getX(), goal.getY(), goal.getZ(), 0.45);
            } else {
                // O da escada olha de um lado para o outro: há um momento para passar.
                float yaw = 90.0F + 80.0F * (float) Math.sin(world.getTime() / 45.0);
                warder.setHeadYaw(yaw);
                warder.setBodyYaw(yaw);
                warder.setYaw(yaw);
            }
        }

        var inmates = tagged(world, middle, INMATE);
        if (inmates.size() != 4) {
            inmates.forEach(VerdenResidentEntity::discard);
            String[] profiles = {"local_cautious", "local_brief", "local_curious", "local_warm"};
            for (int i = 0; i < 4; i++) {
                VerdenResidentEntity inmate = spawn(world, profiles[i], inmateSpot(dungeon, i, phase), 90.0F, INMATE,
                        i == 0 ? OLD : "verden_preso_" + i);
                if (inmate != null) {
                    inmate.setAiDisabled(true);
                    inmate.setCustomName(Text.literal(i == 0 ? "O Velho Ferrolho" : "Detento"));
                }
            }
            return;
        }
        for (VerdenResidentEntity inmate : inmates) {
            int i = inmate.getCommandTags().contains(OLD) ? 0
                    : inmate.getCommandTags().contains("verden_preso_1") ? 1
                    : inmate.getCommandTags().contains("verden_preso_2") ? 2 : 3;
            Vec3d spot = inmateSpot(dungeon, i, phase);
            if (inmate.squaredDistanceTo(spot) > 1.0)
                inmate.refreshPositionAndAngles(spot.x, spot.y, spot.z, inmate.getYaw(), 0.0F);
        }
    }

    /** De dia os detentos saem para o corredor; trancados, cada um na sua cela. */
    private static Vec3d inmateSpot(Dungeon dungeon, int index, PrisonPolicy.Phase phase) {
        if (!phase.open) return dungeon.spawn(9 + index);
        return switch (phase) {
            case CAFE, JANTA -> feet(dungeon, index % 2 == 0 ? -3 : 3, -30 + index);
            case TRABALHO -> feet(dungeon, -5 + index * 3, 28);
            default -> feet(dungeon, index % 2 == 0 ? -3 : 3, -12 + index * 7);
        };
    }

    private static void clearDungeon(ServerWorld world, Dungeon dungeon) {
        BlockPos middle = dungeon.at(0, 0, 0);
        tagged(world, middle, WARDER).forEach(VerdenResidentEntity::discard);
        tagged(world, middle, INMATE).forEach(VerdenResidentEntity::discard);
    }

    // ---- pertences ----

    private static void confiscate(ServerPlayerEntity player) {
        player.closeHandledScreen();
        NbtCompound sheet = sheet(player);
        NbtList stored = sheet.getList("items", NbtElement.COMPOUND_TYPE);
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isEmpty()) stored.add(stack.encode(player.getRegistryManager()));
        }
        player.getInventory().clear();
        sheet.put("items", stored);
        save(player, sheet);
    }

    static void restore(ServerPlayerEntity player) {
        NbtCompound sheet = sheet(player);
        for (NbtElement element : sheet.getList("items", NbtElement.COMPOUND_TYPE))
            ItemStack.fromNbt(player.getRegistryManager(), element)
                    .ifPresent(stack -> player.getInventory().offerOrDrop(stack));
        sheet.remove("items");
        save(player, sheet);
    }

    private static void restoreMode(ServerPlayerEntity player, NbtCompound sheet) {
        if (player.interactionManager.getGameMode() == GameMode.ADVENTURE)
            player.changeGameMode(GameMode.byId(sheet.getInt("mode")));
    }

    // ---- prender, soltar, fugir ----

    private static void lockUp(ServerPlayerEntity player, int status, int sentence) {
        NbtCompound sheet = sheet(player);
        if (sheet.getInt("status") == FREE) sheet.putInt("mode", player.interactionManager.getGameMode().getId());
        sheet.putInt("status", status);
        sheet.putInt("left", sentence);
        sheet.putInt("total", sentence);
        int taken = 0;
        for (ServerPlayerEntity other : player.getServer().getPlayerManager().getPlayerList())
            if (other != player && jailed(other)) taken++;
        sheet.putInt("cell", status == MOTRY ? taken : PLAYER_CELLS[Math.min(taken, PLAYER_CELLS.length - 1)]);
        sheet.putBoolean("fugitive", false);
        sheet.putBoolean("pick", false);
        sheet.putBoolean("hidden", false);
        sheet.putInt("solitary", 0);
        sheet.putInt("tries", 0);
        sheet.putBoolean("return", true);
        save(player, sheet);
        confiscate(player);
        CrimeState.get(player.getServerWorld()).clear(player.getUuid());
        player.changeGameMode(GameMode.ADVENTURE);
    }

    static void imprison(ServerPlayerEntity player, int points) {
        Dungeon dungeon = dungeon();
        if (dungeon == null) return;
        int stars = Math.max(1, CrimePolicy.stars(points));
        lockUp(player, JAIL, PrisonPolicy.sentence(stars));
        List<CutsceneDirector.Act> acts = new ArrayList<>();
        acts.add(arrested(player, "PRESO", List.of("“Acabou. Mãos onde a gente possa ver.”",
                "Suas coisas vão para o depósito do castelo.")));
        acts.add(cart(player, dungeon, "A CAMINHO DO CASTELO",
                List.of("A carroça sobe a estrada do Castelo do Crepúsculo.",
                        "Pena: " + PrisonPolicy.clock(PrisonPolicy.sentence(stars)) + " no calabouço de Jord.")));
        acts.add(cellDoor(player, dungeon));
        CutsceneDirector.play(player, acts, () -> endScene(player));
    }

    static void toMotry(ServerPlayerEntity player) {
        Dungeon dungeon = dungeon();
        BlockPos corner = motryCorner(0);
        if (dungeon == null || corner == null) return;
        CutsceneDirector.Act caught = arrested(player, "PEGO", List.of("“Fugiu uma vez. Não foge a segunda.”",
                "Para este há uma ilha no Mar Venstre."));
        lockUp(player, MOTRY, PrisonPolicy.motrySentence(CrimePolicy.MAX_STARS));
        Location motry = VerdenWorldMod.terrain().byId.get("motry");
        List<CutsceneDirector.Act> acts = new ArrayList<>();
        acts.add(caught);
        acts.add(cart(player, dungeon, "SEM VOLTA", List.of("A carroça não para no castelo desta vez.",
                "Ela segue para o cais.")));
        acts.add(sail(player, motry, 170, 75, "O MAR VENSTRE",
                List.of("O barco corta a névoa salgada.", "À frente, uma fortaleza talhada na rocha.")));
        acts.add(new CutsceneDirector.Act("MOTRY", List.of("Muralhas altas, torres e ondas.",
                "Dizem que ninguém sai daqui."),
                new CutscenePath.Shot(false, motry.x + 0.5, motry.targetY() + 22, motry.z + 0.5,
                        45, 135, 68, 58, 16, 26, 4, 130), () -> VoyageService.end(player.getUuid(), null)));
        BlockPos mine = motryCorner(sheet(player).getInt("cell"));
        acts.add(new CutsceneDirector.Act("A CELA", List.of("Pedra fria, ferro e o barulho do mar.",
                "Pena: " + PrisonPolicy.clock(PrisonPolicy.motrySentence(CrimePolicy.MAX_STARS))
                        + ". Quebre a pedra da cela para abater."),
                new CutscenePath.Shot(false, mine.getX() + 1.5, mine.getY(), mine.getZ() + 1.5,
                        70, 110, 6, 4.6F, 1.6F, 1.2F, 0.9F, 130), () -> toCell(player)));
        CutsceneDirector.play(player, acts, () -> endScene(player));
    }

    private static void release(ServerPlayerEntity player) {
        NbtCompound sheet = sheet(player);
        boolean motry = sheet.getInt("status") == MOTRY;
        sheet.putInt("status", FREE);
        sheet.putBoolean("return", false);
        save(player, sheet);
        Live live = LIVE.remove(player.getUuid());
        if (live != null) live.bar.clearPlayers();
        restoreMode(player, sheet);
        CrimeState.get(player.getServerWorld()).clear(player.getUuid());
        Location jord = VerdenWorldMod.terrain().byId.get("jord");
        BlockPos out = CrimeService.release(player.getServerWorld(), jord);
        List<CutsceneDirector.Act> acts = new ArrayList<>();
        if (motry) acts.add(sail(player, VerdenWorldMod.terrain().byId.get("motry"), 75, 140, "A VOLTA",
                List.of("Motry vai ficando para trás.")));
        acts.add(new CutsceneDirector.Act("LIBERDADE", List.of("Pena cumprida. Devolveram as suas coisas.",
                "Ande na linha."), new CutscenePath.Shot(true, 0, 0, 0, 60, 120, 4, 8, 1.6F, 3.5F, 1.1F, 120),
                () -> {
                    VoyageService.end(player.getUuid(), null);
                    teleport(player, Vec3d.ofBottomCenter(out), 0.0F);
                }));
        CutsceneDirector.play(player, acts, () -> {
            VoyageService.end(player.getUuid(), null);
            teleport(player, Vec3d.ofBottomCenter(out), 0.0F);
            restore(player);
        });
    }

    private static void escaped(ServerPlayerEntity player, Live live) {
        NbtCompound sheet = sheet(player);
        sheet.putInt("status", FREE);
        sheet.putBoolean("fugitive", true);
        sheet.putLong("fugitiveDay", day(player.getServerWorld()));
        sheet.putBoolean("return", false);
        save(player, sheet);
        live.bar.clearPlayers();
        LIVE.remove(player.getUuid());
        restoreMode(player, sheet);
        CrimeState.get(player.getServerWorld()).hunted(player.getUuid(), "jord");
        CutsceneDirector.play(player, List.of(new CutsceneDirector.Act("FUGA", List.of("Você está do lado de fora.",
                "A guarda vai atrás. Se pegarem, é Motry.",
                hasStored(player) ? "Suas coisas ficaram no depósito." : "Suas coisas vieram junto."),
                new CutscenePath.Shot(true, 0, 0, 0, 40, 130, 5, 18, 2, 14, 1, 140), () -> { })), () -> { });
    }

    /** Chamado ao fim de uma cena: deixa o preso na cela, esteja a cena vista ou pulada. */
    private static void endScene(ServerPlayerEntity player) {
        VoyageService.end(player.getUuid(), null);
        for (ServerWorld world : player.getServer().getWorlds())
            world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(96.0),
                    r -> r.getCommandTags().contains(STAGED)).forEach(VerdenResidentEntity::discard);
        if (!jailed(player)) return;
        toCell(player);
        NbtCompound sheet = sheet(player);
        sheet.putBoolean("return", false);
        save(player, sheet);
        if (sheet.getInt("status") == JAIL) {
            Dungeon dungeon = dungeon();
            if (dungeon != null && !phase(player.getServerWorld()).open)
                gate(player.getServerWorld(), dungeon, sheet.getInt("cell"), true);
        }
    }

    // ---- cenas ----

    private static CutsceneDirector.Act arrested(ServerPlayerEntity player, String title, List<String> lines) {
        ServerWorld world = player.getServerWorld();
        Vec3d here = player.getPos();
        return new CutsceneDirector.Act(title, lines,
                new CutscenePath.Shot(false, here.x, here.y, here.z, 20, 130, 5.5F, 4.2F, 1.4F, 2.4F, 1.1F, 110),
                () -> {
                    for (int side : new int[]{-1, 1}) {
                        Vec3d spot = here.add(side * 1.6, 0, 0.4);
                        spawn(world, "guard_jord", spot, side < 0 ? -90.0F : 90.0F, STAGED);
                    }
                });
    }

    /** A carroça de verdade pela estrada ao sul do castelo, filmada de lado. */
    private static CutsceneDirector.Act cart(ServerPlayerEntity player, Dungeon dungeon, String title,
                                             List<String> lines) {
        double x = dungeon.cx() + 0.5, south = dungeon.cz() + dungeon.site().halfZ();
        return new CutsceneDirector.Act(title, lines,
                new CutscenePath.Shot(true, 0, 0, 0, 10, 60, 9, 7, 2.5F, 4, 0.8F, 140), () -> {
                    for (ServerWorld world : player.getServer().getWorlds())
                        world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(96.0),
                                r -> r.getCommandTags().contains(STAGED)).forEach(VerdenResidentEntity::discard);
                    ServerWorld world = player.getServer().getOverworld();
                    Vec3d start = new Vec3d(x, player.getY(), south + 66);
                    teleport(player, start, 180.0F);
                    VoyageService.start(world, player, new VoyagePath(List.of(
                            new VoyagePath.Point(x, south + 66), new VoyagePath.Point(x, south + 8))), false,
                            "o castelo");
                });
    }

    /** O barco na água em frente a Motry; sem água navegável, a câmera só sobrevoa o lugar. */
    private static CutsceneDirector.Act sail(ServerPlayerEntity player, Location motry, int from, int to,
                                             String title, List<String> lines) {
        return new CutsceneDirector.Act(title, lines,
                new CutscenePath.Shot(true, 0, 0, 0, from > to ? 60 : 240, from > to ? 105 : 285, 11, 14, 4, 7, 1.5F, 150),
                () -> {
                    VoyageService.end(player.getUuid(), null);
                    WaterRouter.Water water = (x, z) -> VerdenWorldMod.terrain().sample(x, z).hasWater();
                    VoyagePath.Point a = WaterRouter.harbor(water, motry.x, motry.z + from);
                    VoyagePath.Point b = WaterRouter.harbor(water, motry.x, motry.z + to);
                    List<VoyagePath.Point> route = a == null || b == null ? null : WaterRouter.route(water, a, b);
                    if (route != null && route.size() >= 2) {
                        teleport(player, new Vec3d(a.x(), 63, a.z()), 180.0F);
                        VoyageService.start(player.getServer().getOverworld(), player, new VoyagePath(route), true,
                                "Motry");
                    } else {
                        teleport(player, new Vec3d(motry.x + 0.5, motry.targetY() + 20, motry.z + from), 180.0F);
                    }
                });
    }

    /** Dentro do calabouço: a grade desce diante do preso. */
    private static CutsceneDirector.Act cellDoor(ServerPlayerEntity player, Dungeon dungeon) {
        int cell = sheet(player).getInt("cell"), side = Dungeon.side(cell);
        ServerWorld world = player.getServer().getOverworld();
        Vec3d inside = dungeon.spawn(cell);
        float angle = side < 0 ? 0 : 180;
        return new CutsceneDirector.Act("O CALABOUÇO", List.of("A grade bate atrás de você.",
                "Chamada ao amanhecer, ração, pedreira e pátio.",
                "Trabalhar encurta a pena. Fugir é por sua conta."),
                new CutscenePath.Shot(false, inside.x, inside.y, inside.z, angle - 30, angle + 12, 8, 6.2F,
                        1.9F, 1.3F, 1.0F, 140),
                () -> {
                    VoyageService.end(player.getUuid(), null);
                    toCell(player);
                    gate(world, dungeon, cell, false);
                    staff(world, dungeon, phase(world));
                }, age -> {
                    if (age >= 36 && age <= 51 && age % 5 == 1) {
                        int dy = 3 - (age - 36) / 5;
                        place(world, dungeon.at(side * 8, dy, Dungeon.start(cell) + 3), bars(Blocks.IRON_BARS));
                        sound(player, SoundEvents.BLOCK_CHAIN_PLACE, 0.7F);
                        if (dy == 0) sound(player, SoundEvents.BLOCK_IRON_DOOR_CLOSE, 0.6F);
                    }
                });
    }

    private static void sound(ServerPlayerEntity player, SoundEvent sound, float pitch) {
        player.getServerWorld().playSound(null, player.getBlockPos(), sound, SoundCategory.BLOCKS, 1.0F, pitch);
    }

    // ---- o dia a dia ----

    private static void tick(ServerWorld world) {
        if (world.getTime() % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Dungeon dungeon = dungeon();
        if (dungeon == null) return;
        boolean prisoners = false;
        for (ServerPlayerEntity player : List.copyOf(world.getServer().getPlayerManager().getPlayerList())) {
            NbtCompound sheet = sheet(player);
            int status = sheet.getInt("status");
            if (sheet.getBoolean("fugitive")
                    && day(world) - sheet.getLong("fugitiveDay") >= PrisonPolicy.FUGITIVE_DAYS) {
                sheet.putBoolean("fugitive", false);
                save(player, sheet);
                CrimeState.get(world).clear(player.getUuid());
                player.sendMessage(Text.literal("§aA guarda desistiu de procurar você."), false);
            }
            if (status == FREE) continue;
            prisoners |= status != MOTRY;
            if (CutsceneDirector.busy(player.getUuid()) || player.isDead()) continue;
            // Quem vai para o criativo sai da cadeia e recebe tudo de volta.
            if (player.isCreative() || player.isSpectator()) {
                sheet.putInt("status", FREE);
                save(player, sheet);
                Live gone = LIVE.remove(player.getUuid());
                if (gone != null) gone.bar.clearPlayers();
                restore(player);
                continue;
            }
            if (sheet.getBoolean("return") || player.getServerWorld() != world) {
                toCell(player);
                sheet = sheet(player);
                sheet.putBoolean("return", false);
                save(player, sheet);
                continue;
            }
            if (player.interactionManager.getGameMode() != GameMode.ADVENTURE)
                player.changeGameMode(GameMode.ADVENTURE);
            if (status == ESCAPING) flee(world, dungeon, player);
            else serve(world, dungeon, player);
        }
        if (!prisoners && world.getTime() % 100 == 0 && world.shouldTickEntity(dungeon.at(0, 0, 0)))
            clearDungeon(world, dungeon);
    }

    private static void serve(ServerWorld world, Dungeon dungeon, ServerPlayerEntity player) {
        NbtCompound sheet = sheet(player);
        boolean motry = sheet.getInt("status") == MOTRY;
        int cell = sheet.getInt("cell"), left = sheet.getInt("left") - STEP;
        sheet.putInt("left", left);
        save(player, sheet);
        if (left <= 0) {
            release(player);
            return;
        }
        Live live = live(player);
        PrisonPolicy.Phase phase = phase(world);
        world.getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(40.0, 6.0, 40.0), e -> true)
                .forEach(HostileEntity::discard);
        String order;
        if (motry) {
            BlockPos corner = motryCorner(cell);
            if (corner == null) return;
            Vec3d pos = player.getPos();
            if (pos.x < corner.getX() - 0.5 || pos.x > corner.getX() + 4.5 || pos.z < corner.getZ() - 0.5
                    || pos.z > corner.getZ() + 4.5 || Math.abs(pos.y - corner.getY()) > 3) toCell(player);
            place(world, corner.add(3, 0, 0), Blocks.COBBLESTONE.getDefaultState());
            meal(world, player, phase, true);
            order = "Motry · quebre a pedra da cela para abater a pena";
        } else {
            furnish(world, dungeon, cell);
            staff(world, dungeon, phase);
            Vec3d pos = player.getPos();
            boolean inCell = dungeon.inCell(pos, cell);
            if (!dungeon.inside(pos)) {
                if (dungeon.onStairs(pos)) {
                    startEscape(player, "Você subiu a escada: agora é fuga!");
                    return;
                }
                toCell(player);
                return;
            }
            if (sheet.getInt("solitary") > 0) {
                solitary(world, dungeon, player, cell, inCell, live, left);
                return;
            }
            inspect(world, dungeon, player, live);
            if (sheet(player).getInt("solitary") > 0) return;
            // O portão só fecha com o preso dentro; quem está fora tem um tempo para voltar.
            gate(world, dungeon, cell, !phase.open && inCell);
            if (!phase.open && !inCell) {
                live.curfew += STEP;
                player.sendMessage(Text.literal("§cVolte para a cela! "
                        + Math.max(0, PrisonPolicy.CURFEW_TICKS - live.curfew) / 20 + " s"), true);
                if (live.curfew >= PrisonPolicy.CURFEW_TICKS) {
                    live.curfew = 0;
                    punish(player, "Fora da cela no recolher: a pena aumentou.");
                }
            } else live.curfew = 0;
            order = phase.label + " · " + phase.order;
        }
        live.bar.setColor(BossBar.Color.YELLOW);
        live.bar.setName(Text.literal("Pena " + PrisonPolicy.clock(left) + "  ·  " + order));
        live.bar.setPercent(Math.max(0.0F, Math.min(1.0F, (float) left / Math.max(1, sheet.getInt("total")))));
        live.bar.addPlayer(player);
    }

    /** Uma revista por dia, sem hora marcada: a colher precisa estar escondida no feno. */
    private static void inspect(ServerWorld world, Dungeon dungeon, ServerPlayerEntity player, Live live) {
        NbtCompound sheet = sheet(player);
        if (live.inspection == 0) {
            if (sheet.getLong("inspected") == day(world) + 1 || world.getRandom().nextInt(300) != 0) return;
            sheet.putLong("inspected", day(world) + 1);
            save(player, sheet);
            live.inspection = PrisonPolicy.INSPECTION_TICKS;
            player.sendMessage(Text.literal("§cRevista de cela! §7Esconda o que não devia ter (clique no feno)."),
                    false);
            tagged(world, dungeon.at(0, 0, 0), WARDER).forEach(w -> w.say("Revista! Todos quietos!", 80));
            sound(player, SoundEvents.BLOCK_BELL_USE, 0.8F);
            return;
        }
        live.inspection -= STEP;
        if (live.inspection > 0) {
            player.sendMessage(Text.literal("§cOs guardas chegam em " + live.inspection / 20 + " s"), true);
        } else if (sheet.getBoolean("pick") && !sheet.getBoolean("hidden")) {
            sheet.putBoolean("pick", false);
            sheet.putInt("tries", 0);
            sheet.putInt("solitary", PrisonPolicy.SOLITARY_TICKS);
            save(player, sheet);
            punish(player, "Acharam a colher. Solitária, e a pena aumentou.");
            sound(player, SoundEvents.BLOCK_IRON_DOOR_CLOSE, 0.5F);
        } else {
            player.sendMessage(Text.literal("§aOs guardas reviram a cela e não acham nada."), false);
        }
    }

    /** Trancado no escuro, sem rotina, até o castigo passar. */
    private static void solitary(ServerWorld world, Dungeon dungeon, ServerPlayerEntity player, int cell,
                                 boolean inCell, Live live, int left) {
        NbtCompound sheet = sheet(player);
        int rest = sheet.getInt("solitary") - STEP;
        sheet.putInt("solitary", Math.max(0, rest));
        save(player, sheet);
        if (!inCell) {
            toCell(player);
            return;
        }
        gate(world, dungeon, cell, true);
        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.DARKNESS, 60, 0, false, false));
        live.bar.setColor(BossBar.Color.PURPLE);
        live.bar.setName(Text.literal("Solitária " + PrisonPolicy.clock(rest) + "  ·  pena "
                + PrisonPolicy.clock(left)));
        live.bar.setPercent(Math.max(0.0F, Math.min(1.0F, (float) rest / PrisonPolicy.SOLITARY_TICKS)));
        live.bar.addPlayer(player);
    }

    /** Em Motry a bandeja chega pela porta, sem sair da cela. */
    private static void meal(ServerWorld world, ServerPlayerEntity player, PrisonPolicy.Phase phase, boolean tray) {
        if (phase != PrisonPolicy.Phase.CAFE && phase != PrisonPolicy.Phase.JANTA) return;
        NbtCompound sheet = sheet(player);
        long turn = day(world) * 10 + phase.ordinal() + 1;
        if (sheet.getLong("meal") == turn) {
            if (!tray) player.sendMessage(Text.literal("Você já pegou a sua ração."), true);
            return;
        }
        sheet.putLong("meal", turn);
        save(player, sheet);
        player.getInventory().offerOrDrop(new ItemStack(Items.BREAD, tray ? 1 : 2));
        player.sendMessage(Text.literal(tray ? "Uma bandeja passa pela porta." : "Ração: dois pães."), true);
    }

    private static void punish(ServerPlayerEntity player, String why) {
        NbtCompound sheet = sheet(player);
        sheet.putInt("left", sheet.getInt("left") + PrisonPolicy.BROKE_RULE);
        sheet.putInt("total", Math.max(sheet.getInt("total"), sheet.getInt("left")));
        sheet.putBoolean("return", true);
        save(player, sheet);
        player.sendMessage(Text.literal("§c" + why), false);
    }

    private static void startEscape(ServerPlayerEntity player, String message) {
        NbtCompound sheet = sheet(player);
        sheet.putInt("status", ESCAPING);
        save(player, sheet);
        live(player).alert = 0;
        live(player).inspection = 0;
        player.sendMessage(Text.literal("§c" + message + " §7Agache e evite o olhar dos guardas."), false);
    }

    private static void flee(ServerWorld world, Dungeon dungeon, ServerPlayerEntity player) {
        NbtCompound sheet = sheet(player);
        int cell = sheet.getInt("cell");
        Live live = live(player);
        Vec3d pos = player.getPos();
        if (dungeon.leftCastle(pos)) {
            escaped(player, live);
            return;
        }
        if (dungeon.inside(pos)) staff(world, dungeon, phase(world));
        boolean seen = false;
        if (!player.isInvisible())
            for (VerdenResidentEntity guard : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                    player.getBoundingBox().expand(16.0, 5.0, 16.0),
                    r -> r.isAlive() && r.getProfileId().startsWith("guard_"))) {
                double dx = player.getX() - guard.getX(), dz = player.getZ() - guard.getZ();
                double distance = Math.hypot(dx, dz);
                double yaw = Math.toRadians(guard.getHeadYaw());
                double facing = distance < 0.01 ? 1 : (-Math.sin(yaw) * dx + Math.cos(yaw) * dz) / distance;
                if (PrisonPolicy.sees(distance, facing, player.isSneaking()) && guard.canSee(player)) {
                    seen = true;
                    if (live.alert == 0) guard.say("Quem está aí?", 50);
                    break;
                }
            }
        live.alert = seen ? live.alert + STEP : Math.max(0, live.alert - STEP / 2);
        if (live.alert >= PrisonPolicy.ALERT_FULL) {
            toMotry(player);
            return;
        }
        // Voltar para a cela sem ser visto desfaz a fuga.
        if (!seen && dungeon.inCell(pos, cell)) {
            sheet.putInt("status", JAIL);
            sheet.putInt("tries", 0);
            save(player, sheet);
            player.sendMessage(Text.literal("§7Você voltou para a cela sem ninguém notar."), false);
            return;
        }
        live.bar.setColor(BossBar.Color.RED);
        live.bar.setName(Text.literal(seen ? "VISTO! Saia da vista do guarda" : "Fuga · saia do castelo sem ser visto"));
        live.bar.setPercent(Math.min(1.0F, (float) live.alert / PrisonPolicy.ALERT_FULL));
        live.bar.addPlayer(player);
    }

    // ---- ações do preso ----

    private static ActionResult useBlock(ServerPlayerEntity player, Hand hand, BlockPos pos) {
        ServerWorld world = player.getServerWorld();
        NbtCompound sheet = sheet(player);
        Dungeon dungeon = dungeon();
        int status = sheet.getInt("status"), cell = sheet.getInt("cell");
        BlockState state = world.getBlockState(pos);
        boolean main = hand == Hand.MAIN_HAND;
        if (status == MOTRY) {
            if (state.isOf(Blocks.COBBLESTONE)) {
                if (main) work(player, pos);
                return ActionResult.SUCCESS;
            }
            return state.getBlock() instanceof LeverBlock || state.getBlock() instanceof DoorBlock
                    || world.getBlockEntity(pos) instanceof Inventory ? ActionResult.FAIL : ActionResult.PASS;
        }
        if (dungeon == null) return ActionResult.PASS;
        PrisonPolicy.Phase phase = phase(world);
        if (pos.equals(dungeon.at(0, 0, -32))) {
            if (main) {
                if (phase == PrisonPolicy.Phase.CAFE || phase == PrisonPolicy.Phase.JANTA)
                    meal(world, player, phase, false);
                else player.sendMessage(Text.literal("O rancho só abre no café e na janta."), true);
            }
            return ActionResult.SUCCESS;
        }
        if (pos.equals(dungeon.at(24, 0, 31))) {
            if (main) {
                if (status == ESCAPING && hasStored(player)) {
                    restore(player);
                    player.sendMessage(Text.literal("§aVocê recuperou as suas coisas."), true);
                } else player.sendMessage(Text.literal("O depósito está trancado."), true);
            }
            return ActionResult.SUCCESS;
        }
        if (state.isOf(Blocks.COBBLESTONE) && pos.getY() == dungeon.floor() && pos.getZ() == dungeon.cz() + 30) {
            if (main) {
                if (status == JAIL && phase == PrisonPolicy.Phase.TRABALHO) work(player, pos);
                else player.sendMessage(Text.literal("A pedreira só funciona na hora do trabalho."), true);
            }
            return ActionResult.SUCCESS;
        }
        if (state.isOf(Blocks.HAY_BLOCK) && dungeon.inCell(player.getPos(), cell)) {
            if (main) {
                Live live = live(player);
                if (sheet.getBoolean("pick") && (live.inspection > 0 || phase != PrisonPolicy.Phase.RECOLHER
                        || sheet.getBoolean("hidden"))) {
                    boolean hide = !sheet.getBoolean("hidden");
                    sheet.putBoolean("hidden", hide);
                    save(player, sheet);
                    player.sendMessage(Text.literal(hide ? "Você enfia a colher no fundo do feno."
                            : "Você pega a colher de volta."), true);
                } else sleep(player, phase);
            }
            return ActionResult.SUCCESS;
        }
        if (isGate(dungeon, cell, pos) && state.isOf(Blocks.IRON_BARS)) {
            if (main) pickLock(player, dungeon, cell, phase);
            return ActionResult.SUCCESS;
        }
        return world.getBlockEntity(pos) instanceof Inventory ? ActionResult.FAIL : ActionResult.PASS;
    }

    private static void work(ServerPlayerEntity player, BlockPos stone) {
        ServerWorld world = player.getServerWorld();
        Live live = live(player);
        if (world.getTime() - live.lastHit < 8) return;
        live.lastHit = world.getTime();
        world.playSound(null, stone, SoundEvents.BLOCK_STONE_HIT, SoundCategory.BLOCKS, 1.0F, 0.8F);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.CRIT, stone.getX() + 0.5, stone.getY() + 1.0,
                stone.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.0);
        NbtCompound sheet = sheet(player);
        if (sheet.getLong("loadsDay") != day(world)) {
            sheet.putLong("loadsDay", day(world));
            sheet.putInt("loads", 0);
        }
        if (sheet.getInt("loads") >= PrisonPolicy.LOADS_PER_DAY) {
            player.sendMessage(Text.literal("Cota do dia cumprida."), true);
        } else if (++live.strikes >= PrisonPolicy.STRIKES_PER_LOAD) {
            live.strikes = 0;
            sheet.putInt("loads", sheet.getInt("loads") + 1);
            sheet.putInt("left", sheet.getInt("left") - PrisonPolicy.LOAD_CREDIT);
            world.playSound(null, stone, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
            player.sendMessage(Text.literal("§aCarga entregue (" + sheet.getInt("loads") + "/"
                    + PrisonPolicy.LOADS_PER_DAY + "): pena menor."), true);
        } else {
            player.sendMessage(Text.literal("Quebrando pedra... " + live.strikes + "/"
                    + PrisonPolicy.STRIKES_PER_LOAD), true);
        }
        save(player, sheet);
    }

    private static void sleep(ServerPlayerEntity player, PrisonPolicy.Phase phase) {
        ServerWorld world = player.getServerWorld();
        if (phase != PrisonPolicy.Phase.RECOLHER) {
            player.sendMessage(Text.literal("Ainda não é hora de dormir."), true);
        } else if (player.getServer().getPlayerManager().getPlayerList().size() > 1) {
            player.sendMessage(Text.literal("Há gente acordada no mundo; a noite não passa."), true);
        } else {
            world.setTimeOfDay((world.getTimeOfDay() / 24000L) * 24000L + 23500L);
            NbtCompound sheet = sheet(player);
            sheet.putInt("left", sheet.getInt("left") - PrisonPolicy.SLEEP_CREDIT);
            save(player, sheet);
            player.sendMessage(Text.literal("§7Você apaga no feno e acorda com a chamada."), false);
        }
    }

    private static void pickLock(ServerPlayerEntity player, Dungeon dungeon, int cell, PrisonPolicy.Phase phase) {
        NbtCompound sheet = sheet(player);
        Live live = live(player);
        if (!sheet.getBoolean("pick") || sheet.getBoolean("hidden")) {
            player.sendMessage(Text.literal("Sem ferramenta, a fechadura nem se mexe."), true);
            return;
        }
        if (player.getServerWorld().getTime() - live.lastHit < 15) return;
        live.lastHit = player.getServerWorld().getTime();
        sound(player, SoundEvents.BLOCK_CHAIN_HIT, 1.4F);
        // Com o guarda por perto, o barulho entrega.
        for (VerdenResidentEntity warder : tagged(player.getServerWorld(), player.getBlockPos(), WARDER))
            if (warder.squaredDistanceTo(player) < 100.0 && warder.canSee(player)) {
                warder.say("Que barulho é esse?!", 60);
                sheet.putBoolean("pick", false);
                sheet.putInt("tries", 0);
                save(player, sheet);
                punish(player, "Pego na fechadura: a colher foi tomada e a pena aumentou.");
                return;
            }
        int tries = sheet.getInt("tries") + 1;
        sheet.putInt("tries", tries);
        save(player, sheet);
        if (tries < PrisonPolicy.PICK_TRIES) {
            player.sendMessage(Text.literal("Mexendo na fechadura... " + tries + "/" + PrisonPolicy.PICK_TRIES), true);
            return;
        }
        gate(player.getServerWorld(), dungeon, cell, false);
        sound(player, SoundEvents.BLOCK_IRON_DOOR_OPEN, 1.2F);
        startEscape(player, "A grade cedeu!");
    }

    private static void talk(ServerPlayerEntity player, VerdenResidentEntity resident) {
        NbtCompound sheet = sheet(player);
        if (resident.getCommandTags().contains(OLD)) {
            int bread = ShopTradeService.count(player, Items.BREAD);
            if (sheet.getBoolean("pick")) {
                resident.say("Espere o recolher. Mexa na grade, sem guarda por perto.", 90);
            } else if (bread < PrisonPolicy.PICK_PRICE) {
                resident.say("Três rações e eu te arrumo uma colher que abre grade.", 90);
            } else {
                ShopTradeService.remove(player, Items.BREAD, PrisonPolicy.PICK_PRICE);
                sheet.putBoolean("pick", true);
                sheet.putBoolean("hidden", false);
                sheet.putInt("tries", 0);
                save(player, sheet);
                resident.say("Toma. Se pegarem você, nunca me viu.", 90);
                player.sendMessage(Text.literal("§eVocê guardou a colher afiada."), true);
            }
        } else if (resident.getCommandTags().contains(WARDER)) {
            resident.say(phase(player.getServerWorld()).order, 70);
        } else if (resident.getCommandTags().contains(INMATE)) {
            resident.say(GOSSIP[player.getServerWorld().getRandom().nextInt(GOSSIP.length)], 100);
        }
    }
}
