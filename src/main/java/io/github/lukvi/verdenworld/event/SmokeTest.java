package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenBossEntity;
import io.github.lukvi.verdenworld.entity.VerdenMarieEntity;
import io.github.lukvi.verdenworld.entity.VerdenRazorEntity;
import io.github.lukvi.verdenworld.world.DungeonStructures;
import io.github.lukvi.verdenworld.MedievalContent;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** Só no ramo de teste: liga o servidor e exercita o conteúdo. */
public final class SmokeTest {
    private static int tick = -1;
    private static final List<Entity> SPAWNED = new ArrayList<>();
    private static final List<VerdenBossEntity> BOSSES = new ArrayList<>();
    private static final List<DungeonStructures.Site> SITES = new ArrayList<>();

    private static void log(String text) {
        VerdenWorldMod.LOG.info("SMOKE {}", text);
    }

    private static void step(String name, Runnable action) {
        try {
            action.run();
            log("ok " + name);
        } catch (Throwable t) {
            VerdenWorldMod.LOG.error("SMOKE FALHA " + name, t);
        }
    }

    private static java.lang.reflect.Method PLACE_USE;

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> tick = 0);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (tick < 0) return;
            try {
                run(server, tick++);
            } catch (Throwable t) {
                VerdenWorldMod.LOG.error("SMOKE FALHA geral", t);
                server.stop(false);
            }
        });
    }

    private static BlockPos ground(ServerWorld world, int x, int z) {
        world.getChunk(x >> 4, z >> 4);
        return new BlockPos(x, VerdenWorldMod.terrain().sample(x, z).surface + 1, z);
    }

    private static void force(ServerWorld world, int x, int z, int radius) {
        for (int cx = (x >> 4) - radius; cx <= (x >> 4) + radius; cx++)
            for (int cz = (z >> 4) - radius; cz <= (z >> 4) + radius; cz++) world.setChunkForced(cx, cz, true);
    }

    private static void describe(ServerWorld world, String name, BlockPos at) {
        world.getChunk(at.getX() >> 4, at.getZ() >> 4);
        StringBuilder out = new StringBuilder(name + " " + at.toShortString() + ":");
        for (int dy = -2; dy <= 2; dy++)
            out.append(' ').append(Registries.BLOCK.getId(world.getBlockState(at.up(dy)).getBlock()).getPath());
        log(out.toString());
    }

    private static void run(MinecraftServer server, int now) {
        ServerWorld world = server.getOverworld();
        FakePlayer player = FakePlayer.get(world);
        if (now == 1) {
            log("gerador=" + world.getChunkManager().getChunkGenerator().getClass().getSimpleName()
                    + " dificuldade=" + world.getDifficulty());
            force(world, 0, 0, 2);
            for (int x = -30; x <= 30; x++) for (int z = -30; z <= 30; z++)
                world.setBlockState(new BlockPos(x, 250, z), Blocks.STONE.getDefaultState(), 2);
            int i = 0;
            for (EntityType<?> type : Registries.ENTITY_TYPE) {
                if (!Registries.ENTITY_TYPE.getId(type).getNamespace().equals("verden_world")) continue;
                int slot = i++;
                String name = Registries.ENTITY_TYPE.getId(type).getPath();
                step("criar " + name, () -> {
                    Entity entity = type.create(world);
                    if (entity == null) {
                        log("nulo " + name);
                        return;
                    }
                    BlockPos at = new BlockPos(-24 + (slot % 9) * 6, 251, -24 + (slot / 9) * 6);
                    entity.refreshPositionAndAngles(at, 0, 0);
                    if (entity instanceof MobEntity mob)
                        mob.initialize(world, world.getLocalDifficulty(at), SpawnReason.SPAWN_EGG, null);
                    world.spawnEntity(entity);
                    SPAWNED.add(entity);
                });
            }
        }
        if (now == 200) {
            for (Entity entity : SPAWNED) {
                step("salvar " + Registries.ENTITY_TYPE.getId(entity.getType()).getPath() + " vivo=" + entity.isAlive(),
                        () -> {
                            net.minecraft.nbt.NbtCompound nbt = new net.minecraft.nbt.NbtCompound();
                            entity.writeNbt(nbt);
                            Entity copy = entity.getType().create(world);
                            if (copy != null) copy.readNbt(nbt);
                        });
                entity.discard();
            }
            SPAWNED.clear();
        }
        if (now == 210) {
            for (DungeonStructures.Site site : DungeonStructures.Site.values()) {
                step("gerar " + site.id, () -> {
                    force(world, site.x, site.z, 3);
                    BlockPos door = new BlockPos(site.x, site.floor(), site.z + DungeonStructures.DOOR_Z);
                    BlockPos altar = new BlockPos(site.x, site.floor(), site.z + DungeonStructures.ALTAR_Z);
                    world.getChunk(door);
                    world.getChunk(altar);
                    describe(world, site.id + " porta", door);
                    describe(world, site.id + " altar", altar);
                    for (DungeonStructures.Seal seal : site.seals)
                        describe(world, site.id + " selo " + seal.element(),
                                new BlockPos(site.x + seal.dx(), site.floor() + 1, site.z + seal.dz()));
                    describe(world, site.id + " entrada", new BlockPos(site.x, site.ground, site.z + 25));
                });
                SITES.add(site);
            }
        }
        if (now == 300) {
            for (DungeonStructures.Site site : SITES) step("chefe " + site.id, () -> {
                BlockPos altar = new BlockPos(site.x, site.floor(), site.z + DungeonStructures.ALTAR_Z);
                EntityType<? extends VerdenBossEntity> type = switch (site) {
                    case RUIN -> MedievalContent.SEALED_GUARDIAN;
                    case AMALGAM -> MedievalContent.AMALGAM;
                    case RAZOR -> MedievalContent.RAZOR;
                    case CASTHIEL -> MedievalContent.SEAL_SENTINEL;
                };
                VerdenBossEntity boss = type.create(world);
                boss.refreshPositionAndAngles(altar.up(), 0, 0);
                boss.initialize(world, world.getLocalDifficulty(altar), SpawnReason.EVENT, null);
                boss.setHome(altar);
                world.spawnEntity(boss);
                player.refreshPositionAndAngles(altar.up().south(5), 0, 0);
                boss.setTarget(player);
                BOSSES.add(boss);
            });
        }
        // Metade, um quarto e um décimo da vida, com tempo para os golpes de cada fase.
        if (now == 320 || now == 700 || now == 1100) {
            float ratio = now == 320 ? 0.9F : now == 700 ? 0.45F : 0.2F;
            for (VerdenBossEntity boss : BOSSES) step("fase " + ratio + " " + boss.getType().getUntranslatedName(), () -> {
                if (!(boss instanceof VerdenRazorEntity razor) || !razor.awake() || now == 1100)
                    boss.setHealth(boss.getMaxHealth() * ratio);
                for (String element : new String[]{"fire", "ice", "storm", "light"}) boss.elementHit(element);
            });
        }
        if (now > 320 && now < 1500 && now % 20 == 0) for (VerdenBossEntity boss : BOSSES) {
            boss.setTarget(player);
            player.setHealth(20);
        }
        if (now == 1500) for (VerdenBossEntity boss : BOSSES) step("matar " + boss.getType().getUntranslatedName()
                + " vida=" + boss.getHealth() + " vivo=" + boss.isAlive(), () -> boss.kill());
        if (now == 1600) for (DungeonStructures.Site site : SITES) step("bau " + site.id, () -> {
            BlockPos altar = new BlockPos(site.x, site.floor(), site.z + DungeonStructures.ALTAR_Z);
            if (!(world.getBlockEntity(altar) instanceof LootableContainerBlockEntity chest)) {
                log("SEM BAU " + site.id);
                return;
            }
            chest.generateLoot(null);
            StringBuilder items = new StringBuilder();
            for (int i = 0; i < chest.size(); i++) if (!chest.getStack(i).isEmpty())
                items.append(Registries.ITEM.getId(chest.getStack(i).getItem()).getPath()).append(' ');
            log("bau " + site.id + " = " + items);
        });
        if (now == 1610) {
            var city = VerdenWorldMod.terrain().byId.get("montainezz");
            var flerin = VerdenWorldMod.terrain().byId.get("flerin");
            step("lugar yonjii", () -> describe(world, "yonjii", ground(world, city.x - 375, city.z - 30)));
            step("lugar marcador", () -> describe(world, "marcador", ground(world, flerin.x - 8, flerin.z + 8)));
            step("lugar dan", () -> describe(world, "dan", ground(world, DungeonStructures.Site.AMALGAM.x + 10,
                    DungeonStructures.Site.AMALGAM.z + 30)));
            int floor = VerdenWorldMod.terrain().sample(city.x, city.z - 150).surface + 1;
            for (var person : AcademyService.PEOPLE) step("lugar " + person.id(), () -> {
                BlockPos at = new BlockPos(city.x + person.dx(), floor, city.z + person.dz());
                world.getChunk(at);
                describe(world, person.id(), at);
            });
        }
        if (now == 1620) {
            player.refreshPositionAndAngles(0.5, 251, 0.5, 0, 0);
            step("conversas", () -> {
                var yonjii = MentorService.YONJII.create(world);
                yonjii.refreshPositionAndAngles(2.5, 251, 0.5, 0, 0);
                world.spawnEntity(yonjii);
                MentorService.talk(player, yonjii);
                var marker = MentorService.MARKER.create(world);
                marker.refreshPositionAndAngles(-2.5, 251, 0.5, 0, 0);
                world.spawnEntity(marker);
                MentorService.talk(player, marker);
                var dan = LegendService.DAN.create(world);
                dan.refreshPositionAndAngles(0.5, 251, 3.5, 0, 0);
                world.spawnEntity(dan);
                MentorService.talk(player, dan);
                player.getInventory().insertStack(new ItemStack(MedievalContent.AMALGAM_CLAW));
                MentorService.talk(player, dan);
                log("tem asas=" + player.getInventory().count(MedievalContent.ASAS_DE_FERRO));
                var scholar = AcademyService.SCHOLAR.create(world);
                scholar.setVariant(0);
                AcademyService.talk(player, scholar);
                log("efeitos=" + player.getStatusEffects().size());
            });
            step("marca", () -> {
                player.getInventory().insertStack(new ItemStack(Items.EMERALD, 10));
                server.getCommandManager().executeWithPrefix(player.getCommandSource(), "/verdenmarca vigor");
                log("esmeraldas=" + player.getInventory().count(Items.EMERALD) + " vida max=" + player.getMaxHealth());
            });
            step("marie", () -> {
                VerdenMarieEntity marie = LegendService.MARIE.create(world);
                marie.refreshPositionAndAngles(3.5, 251, 3.5, 0, 0);
                world.spawnEntity(marie);
                for (int i = 0; i < 20 && marie.isAlive(); i++) {
                    marie.timeUntilRegen = 0;
                    marie.damage(world.getDamageSources().playerAttack(player), 100.0F);
                }
                log("marie viva=" + marie.isAlive() + " removida=" + marie.getRemovalReason());
            });
        }
        if (now == 1640) {
            step("abas do criativo", () -> {
                var context = new net.minecraft.item.ItemGroup.DisplayContext(
                        world.getEnabledFeatures(), true, world.getRegistryManager());
                for (var group : Registries.ITEM_GROUP) {
                    if (group.getType() != net.minecraft.item.ItemGroup.Type.CATEGORY) continue;
                    group.updateEntries(context);
                    String id = String.valueOf(Registries.ITEM_GROUP.getId(group));
                    if (id.startsWith("verden")) log("aba " + id + " itens=" + group.getDisplayStacks().size());
                }
            });
            step("monstros na cidade", () -> {
                var city = VerdenWorldMod.terrain().byId.get("montainezz");
                var generator = world.getChunkManager().getChunkGenerator();
                for (int dx : new int[] {0, 2000}) {
                    BlockPos at = new BlockPos(city.x + dx, 100, city.z);
                    log("monstros dx=" + dx + " -> " + generator.getEntitySpawnList(world.getBiome(at),
                            world.getStructureAccessor(), net.minecraft.entity.SpawnGroup.MONSTER, at).getEntries().size());
                }
            });
            step("habitante do ovo", () -> {
                var resident = VerdenWorldMod.RESIDENT.spawn(world, new BlockPos(5, 251, 5), SpawnReason.SPAWN_EGG);
                log("habitante=" + (resident == null ? "nulo" : resident.getName().getString()));
            });
            step("item no chao", () -> {
                player.refreshPositionAndAngles(0.5, 251, 0.5, 0, 60);
                player.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(MedievalContent.ASAS_DE_FERRO));
                try {
                    var use = PlacedItemService.class.getDeclaredMethod("use", net.minecraft.server.network.ServerPlayerEntity.class);
                    use.setAccessible(true);
                    use.invoke(null, player);
                    log("mao apos colocar=" + player.getMainHandStack());
                    PLACE_USE = use;
                } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            });
        }
        if (now == 1650) {
            step("recolher", () -> {
                try {
                    log("exibidos=" + world.getEntitiesByClass(net.minecraft.entity.decoration.DisplayEntity.ItemDisplayEntity.class,
                            new net.minecraft.util.math.Box(-4, 249, -4, 6, 254, 6), e -> true).size());
                    PLACE_USE.invoke(null, player);
                    log("mao apos recolher=" + player.getMainHandStack() + " asas="
                            + player.getInventory().count(MedievalContent.ASAS_DE_FERRO));
                } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            });
            for (EntityType<?> type : List.of(VerdenWorldMod.id("amalgam"), VerdenWorldMod.id("razor"),
                    VerdenWorldMod.id("marie")).stream().map(Registries.ENTITY_TYPE::get).toList()) {
                step("golpes " + Registries.ENTITY_TYPE.getId(type).getPath(), () -> {
                    var boss = (io.github.lukvi.verdenworld.entity.VerdenBossEntity) type.create(world);
                    boss.refreshPositionAndAngles(8.5, 251, 8.5, 0, 0);
                    world.spawnEntity(boss);
                    var victim = EntityType.IRON_GOLEM.create(world);
                    victim.refreshPositionAndAngles(12.5, 251, 8.5, 0, 0);
                    world.spawnEntity(victim);
                    log(Registries.ENTITY_TYPE.getId(type).getPath() + " vida=" + boss.getMaxHealth()
                            + " altura=" + boss.getHeight());
                    for (Class<?> c = boss.getClass(); c != null; c = c.getSuperclass()) {
                        boolean found = false;
                        for (var method : c.getDeclaredMethods()) {
                            if (!method.getName().equals("attack") || method.getParameterCount() != 3) continue;
                            try {
                                method.setAccessible(true);
                                for (int i = 0; i < 90; i++) { boss.setHealth(boss.getMaxHealth() * new float[] {0.9F, 0.45F, 0.2F}[i % 3]); method.invoke(boss, world, victim, i % 2 == 0 ? 4.0D : 400.0D); }
                                found = true;
                            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
                        }
                        if (found) { log("golpes executados"); break; }
                    }
                });
            }
            step("defensores", () -> {
                var zombie = EntityType.ZOMBIE.create(world);
                zombie.refreshPositionAndAngles(-6.5, 251, -6.5, 0, 0);
                world.spawnEntity(zombie);
                var dan = LegendService.DAN.create(world);
                dan.refreshPositionAndAngles(-8.5, 251, -6.5, 0, 0);
                world.spawnEntity(dan);
                var scholar = AcademyService.SCHOLAR.create(world);
                scholar.setVariant(0);
                scholar.refreshPositionAndAngles(-10.5, 251, -6.5, 0, 0);
                world.spawnEntity(scholar);
                try {
                    for (var method : DefenderService.class.getDeclaredMethods()) {
                        if (!List.of("wings", "staff", "spell").contains(method.getName())) continue;
                        method.setAccessible(true);
                        for (int i = 0; i < 6; i++) {
                            if (method.getName().equals("spell")) method.invoke(null, world, scholar, zombie);
                            else method.invoke(null, world, dan, zombie, List.of(zombie));
                        }
                        log("defensor " + method.getName() + " ok");
                    }
                } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            });
        }
        if (now == 1660) {
            var city = VerdenWorldMod.terrain().byId.get("montainezz");
            force(world, city.x, city.z - 154, 3);
            force(world, city.x - 375, city.z - 27, 1);
        }
        if (now == 1800) {
            step("povoar academia", () -> {
                var city = VerdenWorldMod.terrain().byId.get("montainezz");
                AcademyService.populate(world, city);
                var there = world.getEntitiesByType(AcademyService.SCHOLAR,
                        new net.minecraft.util.math.Box(city.x - 64, -64, city.z - 218, city.x + 64, 320, city.z - 90), e -> true);
                log("academia=" + there.size() + " de " + AcademyService.PEOPLE.size()
                        + (there.isEmpty() ? "" : " y=" + there.get(0).getY()));
            });
            step("nascer yonjii", () -> {
                var city = VerdenWorldMod.terrain().byId.get("montainezz");
                MentorService.spawnAt(world, MentorService.YONJII, city.x - 375, city.z - 27, 0);
                for (var found : world.getEntitiesByType(MentorService.YONJII,
                        new net.minecraft.util.math.Box(city.x - 385, -64, city.z - 37, city.x - 365, 320, city.z - 17), e -> true))
                    log("yonjii em " + found.getBlockPos().toShortString());
            });
        }
        if (now == 1810) {
            log("fim");
            server.stop(false);
        }
    }
}
