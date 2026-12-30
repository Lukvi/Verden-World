package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.VerdenScholarEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/** Alunos e professores no pátio da Academia do Norte. Só Yann e Glarcus são dos livros. */
public final class AcademyService {
    /** Posição relativa ao centro de Montainezz; lição nula para os alunos. */
    public record Person(String id, int dx, int dz, RegistryEntry<StatusEffect> lesson) { }

    public static final List<Person> PEOPLE = List.of(
            new Person("yann", 0, -170, StatusEffects.REGENERATION),
            new Person("glarcus", -22, -168, StatusEffects.RESISTANCE),
            new Person("ylva", 22, -168, StatusEffects.SPEED),
            new Person("borin", -20, -140, StatusEffects.STRENGTH),
            new Person("tomas_aluno", -6, -150, null),
            new Person("nia", 6, -146, null),
            new Person("elian", -18, -152, null),
            new Person("dora", 18, -156, null),
            new Person("bao", 2, -160, null),
            new Person("kael", 20, -140, null),
            new Person("mirela", -4, -138, null),
            new Person("ravi", 10, -164, null));

    public static final EntityType<VerdenScholarEntity> SCHOLAR = Registry.register(Registries.ENTITY_TYPE,
            VerdenWorldMod.id("scholar"),
            EntityType.Builder.<VerdenScholarEntity>create(VerdenScholarEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.9F).build("scholar"));

    private AcademyService() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(SCHOLAR, MobEntity.createMobAttributes()
                .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3D));
        MentorService.egg("scholar_spawn_egg", SCHOLAR, 0x3A4C7A, 0xD8D2C4);
        ServerTickEvents.END_WORLD_TICK.register(AcademyService::tick);
    }

    public static void talk(ServerPlayerEntity player, VerdenScholarEntity scholar) {
        Person person = PEOPLE.get(scholar.variant());
        String key = "message.verden_world.academy." + person.id();
        Text name = Text.translatable("entity.verden_world.scholar." + person.id());
        if (person.lesson() == null) {
            int line = 1 + scholar.getRandom().nextInt(2);
            player.sendMessage(Text.empty().append(name).append(": ").append(Text.translatable(key + "." + line)), false);
            return;
        }
        player.sendMessage(Text.empty().append(name).append(": ").append(Text.translatable(key))
                .formatted(Formatting.AQUA), false);
        // Uma aula por dia do jogo, com qualquer um dos mestres.
        MentorState state = MentorState.get(player.server);
        long today = player.getServerWorld().getTimeOfDay() / 24000L + 1L;
        if (state.lessonDay(player.getUuid()) == today) {
            player.sendMessage(Text.translatable("message.verden_world.academy.tomorrow").formatted(Formatting.GRAY), false);
            return;
        }
        state.setLessonDay(player.getUuid(), today);
        player.addStatusEffect(new StatusEffectInstance(person.lesson(), 6000, 0));
        MagicVfx.burst(player.getServerWorld(), player.getPos().add(0.0D, 1.0D, 0.0D), "light", 24, 0.4D);
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP,
                SoundCategory.PLAYERS, 0.7F, 1.3F);
        player.sendMessage(Text.translatable("message.verden_world.academy.lesson").formatted(Formatting.GREEN), false);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100L != 80L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location city = VerdenWorldMod.terrain().byId.get("montainezz");
        if (city == null) return;
        int x = city.x, z = city.z - 154;
        if (world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX() - x) < 56 && Math.abs(p.getZ() - z) < 56)
                || !world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        populate(world, city);
    }

    /** Traz quem estiver faltando no pátio e desfaz repetidos. */
    static void populate(ServerWorld world, Location city) {
        int x = city.x, z = city.z - 154;
        List<? extends VerdenScholarEntity> found = world.getEntitiesByType(SCHOLAR,
                new Box(x - 64, world.getBottomY(), z - 64, x + 64, world.getTopY(), z + 64),
                entity -> entity.isAlive() && !entity.getCommandTags().contains("verden_egg"));
        // Todos pisam no nível do pátio, decidido pelo terreno em (0, -150).
        int floor = VerdenWorldMod.terrain().sample(city.x, city.z - 150).surface + 1;
        for (int i = 0; i < PEOPLE.size(); i++) {
            int variant = i;
            var same = found.stream().filter(entity -> entity.variant() == variant).toList();
            if (!same.isEmpty()) {
                for (int extra = 1; extra < same.size(); extra++) same.get(extra).discard();
                continue;
            }
            Person person = PEOPLE.get(i);
            BlockPos at = new BlockPos(city.x + person.dx(), floor, city.z + person.dz());
            if (!world.shouldTickEntity(at) || !MentorService.free(world, at) || !MentorService.free(world, at.up())) continue;
            VerdenScholarEntity scholar = SCHOLAR.create(world);
            if (scholar == null) return;
            scholar.refreshPositionAndAngles(at, world.random.nextFloat() * 360.0F, 0.0F);
            scholar.setVariant(i);
            scholar.stayNear(at);
            world.spawnEntity(scholar);
        }
    }
}
