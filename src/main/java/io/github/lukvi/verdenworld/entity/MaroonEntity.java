package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.event.MaarizBoss;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Maroon, o governante das sombras. Todo golpe é anunciado antes de acertar: há tempo de sair, mas quem erra
 * a leitura paga caro. Bater sem parar quebra a postura dele. Fogo e explosões são a fraqueza.
 */
public final class MaroonEntity extends PathAwareEntity {
    public static final int CAPTAIN = 0;
    public static final int SPIDER = 1;
    public static final int SINKING = 2;
    public static final int FUSED = 3;

    public static final int NONE = 0;
    public static final int COMBO = 1;
    public static final int LEAP = 2;
    public static final int SPIKES = 3;
    public static final int MAGNET = 4;
    public static final int RAIN = 5;
    public static final int TIDE = 6;
    public static final int STAGGER = 7;
    /** Duração de cada ação, em ticks, na ordem das constantes acima. */
    public static final int[] DURATION = {0, 52, 46, 50, 48, 70, 60, 70};

    private static final TrackedData<Integer> STAGE =
            DataTracker.registerData(MaroonEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> ACTION =
            DataTracker.registerData(MaroonEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final ServerBossBar bar =
            new ServerBossBar(Text.literal("Maroon, o Governante das Sombras"), BossBar.Color.WHITE, BossBar.Style.PROGRESS);
    private final List<Vec3d> marks = new ArrayList<>();
    private int actionTick;
    private int clientActionStart;
    private int cooldown;
    private float poise;
    private int timer;
    private int alone;
    private int last;
    private Vec3d home;
    private Vec3d aim = Vec3d.ZERO;

    public MaroonEntity(EntityType<? extends MaroonEntity> type, World world) {
        super(type, world);
        setPathfindingPenalty(PathNodeType.WATER, -1.0F);
        experiencePoints = 500;
    }

    public int stage() {
        return dataTracker.get(STAGE);
    }

    public int action() {
        return dataTracker.get(ACTION);
    }

    /** Quanto da ação atual já passou, de 0 a 1 (para a animação). */
    public float actionProgress(float time) {
        int action = action();
        return action == NONE ? 0 : Math.min(1.0F, Math.max(0, time - clientActionStart) / DURATION[action]);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (ACTION.equals(data)) clientActionStart = age;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(STAGE, CAPTAIN);
        builder.add(ACTION, NONE);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
    }

    private void setStage(int stage) {
        dataTracker.set(STAGE, stage);
        setAction(NONE);
        timer = 0;
        poise = 0;
    }

    private void setAction(int action) {
        dataTracker.set(ACTION, action);
        actionTick = 0;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        ItemStack held = player.getStackInHand(hand);
        if (stage() == FUSED && (held.isOf(Items.FLINT_AND_STEEL) || held.isOf(Items.FIRE_CHARGE))) {
            if (!getWorld().isClient) {
                setOnFireFor(6);
                if (held.isOf(Items.FIRE_CHARGE)) held.decrementUnlessCreative(1, player);
            }
            return ActionResult.success(getWorld().isClient);
        }
        if (stage() != CAPTAIN) return ActionResult.PASS;
        if (!(getWorld() instanceof ServerWorld world)) return ActionResult.SUCCESS;
        if (MaarizBoss.clues(player) < 3) {
            player.sendMessage(Text.literal("Capitão: \"Procurando alguém? A cidade já tem governante: a estátua.\""), false);
            return ActionResult.SUCCESS;
        }
        player.sendMessage(Text.literal("Maroon: \"Três pedaços de papel e você acha que me conhece. Então conheça o metal.\""), false);
        setStage(SPIDER);
        setTarget(player);
        cooldown = 60;
        world.setWeather(0, 12000, true, true);
        title(world, "MAROON", "O Governante das Sombras");
        playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0F, 0.6F);
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isSourceCreativePlayer()) {
            return super.damage(source, amount);
        }
        int stage = stage();
        if (stage == CAPTAIN || stage == SINKING) return false;
        boolean weak = source.isIn(DamageTypeTags.IS_FIRE) || source.isIn(DamageTypeTags.IS_EXPLOSION);
        boolean staggered = action() == STAGGER;
        if (stage == FUSED) {
            // Fundido, só fogo e explosão ferem; caído de joelhos, o metal se abre e o aço volta a cortar.
            if (!weak && !staggered) {
                poise += amount * 0.5F;
                if (source.getAttacker() instanceof PlayerEntity player) {
                    player.sendMessage(Text.literal("O metal absorve o golpe. Fogo, explosões... ou quebre a postura dele."), true);
                    playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.6F, 1.6F);
                }
                return false;
            }
            float scale = staggered ? 1.5F : source.isIn(DamageTypeTags.IS_FIRE) ? 4 : 1.5F;
            if (weak) poise += amount;
            return super.damage(source, Math.min(amount * scale, 40));
        }
        float dealt = weak ? amount * 2 : staggered ? amount * 1.5F : amount;
        poise += dealt;
        // Na primeira forma ele não morre: abaixo de um terço, é preciso jogá-lo ao mar.
        float floor = getMaxHealth() * 0.35F;
        if (getHealth() - floor < 1.0F) {
            if (source.getAttacker() instanceof LivingEntity attacker) {
                takeKnockback(1.4, attacker.getX() - getX(), attacker.getZ() - getZ());
                velocityModified = true;
                if (attacker instanceof PlayerEntity player) {
                    player.sendMessage(Text.literal("O metal pesa dentro dele. Jogue-o no mar!"), true);
                }
            }
            return false;
        }
        return super.damage(source, Math.min(dealt, Math.min(40, getHealth() - floor)));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (home == null) home = getPos();
        int stage = stage();
        bar.setVisible(stage != CAPTAIN);
        bar.setPercent(getHealth() / getMaxHealth());
        bar.setDragonMusic(stage != CAPTAIN);
        bar.setDarkenSky(stage == FUSED);
        bar.setThickenFog(stage == FUSED);
        if (stage == CAPTAIN) return;
        if (age % 20 == 0 && stage != SINKING) {
            PlayerEntity near = world.getClosestPlayer(this, 40.0);
            if (near != null && !near.isCreative() && !near.isSpectator() && near.isAlive()) {
                setTarget(near);
                alone = 0;
            } else if (++alone > 8) {
                reset(world);
                return;
            }
        }
        if (stage == SPIDER && isTouchingWater() && getY() < VerdenTerrain.SEA + 0.6) {
            setStage(SINKING);
            marks.clear();
            getNavigation().stop();
            setTarget(null);
            setInvulnerable(true);
            say(world, "Maroon afunda como uma âncora...");
            return;
        }
        if (stage == SINKING) {
            sink(world);
            return;
        }
        if (stage == FUSED && age % 20 == 0) devour(world);
        fight(world, stage == FUSED);
    }

    /** Escolhe, anuncia e executa um golpe de cada vez. */
    private void fight(ServerWorld world, boolean fused) {
        int action = action();
        if (action != STAGGER && poise >= (fused ? 70 : 55)) {
            poise = 0;
            marks.clear();
            setAction(STAGGER);
            getNavigation().stop();
            say(world, "A postura de Maroon se quebra!");
            playSound(SoundEvents.ITEM_SHIELD_BREAK, 2.0F, 0.5F);
            return;
        }
        if (age % 30 == 0) poise = Math.max(0, poise - 4);
        LivingEntity target = getTarget();
        if (action == NONE) {
            if (target == null) return;
            getLookControl().lookAt(target, 30, 30);
            if (squaredDistanceTo(target) > 9 && age % 8 == 0) getNavigation().startMovingTo(target, fused ? 1.25 : 1.0);
            if (--cooldown > 0) return;
            start(world, choose(squaredDistanceTo(target), fused), target);
            return;
        }
        actionTick++;
        switch (action) {
            case COMBO -> {
                // Dois golpes rápidos e um terceiro atrasado, para punir quem esquiva cedo.
                if (actionTick == 16 || actionTick == 25 || actionTick == 44) {
                    if (target != null) {
                        face(target.getPos());
                        Vec3d step = target.getPos().subtract(getPos()).multiply(1, 0, 1);
                        if (step.lengthSquared() > 4) {
                            step = step.normalize().multiply(0.7);
                            setVelocity(step.x, 0.1, step.z);
                            velocityModified = true;
                        }
                    }
                    cone(world, fused ? 5.0 : 4.0, actionTick == 44 ? (fused ? 16 : 11) : (fused ? 10 : 7));
                }
            }
            case LEAP -> {
                ring(world, aim, 3.2, actionTick < 30 ? ParticleTypes.SMOKE : ParticleTypes.CRIT);
                if (actionTick == 16) {
                    Vec3d jump = aim.subtract(getPos()).multiply(1.0 / 13, 0, 1.0 / 13);
                    setVelocity(jump.x, 0.9, jump.z);
                    velocityModified = true;
                }
                if (actionTick == 32) {
                    strike(world, aim, 3.4, fused ? 18 : 12);
                    world.spawnParticles(ParticleTypes.EXPLOSION, aim.x, aim.y + 0.5, aim.z, 8, 1.6, 0.2, 1.6, 0);
                    world.playSound(null, aim.x, aim.y, aim.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 2.0F, 0.5F);
                }
            }
            case SPIKES -> {
                // Espinhos em fila: a trilha de faíscas mostra por onde vêm.
                Vec3d dir = aim.subtract(getPos()).multiply(1, 0, 1).normalize();
                for (int i = 2; i <= 16; i++) {
                    Vec3d p = getPos().add(dir.multiply(i));
                    int hit = 22 + i;
                    if (actionTick < hit) {
                        if (actionTick % 4 == 0) world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.1, p.z, 2, 0.3, 0, 0.3, 0);
                    } else if (actionTick == hit) {
                        world.spawnParticles(ParticleTypes.CRIT, p.x, p.y + 1, p.z, 16, 0.2, 0.8, 0.2, 0.05);
                        world.playSound(null, p.x, p.y, p.z, SoundEvents.ITEM_TRIDENT_HIT_GROUND, SoundCategory.HOSTILE, 1.0F, 0.6F);
                        strike(world, p, 1.4, fused ? 14 : 9);
                    }
                }
            }
            case MAGNET -> {
                ring(world, getPos(), 4.5, ParticleTypes.PORTAL);
                if (actionTick < 30) {
                    for (ServerPlayerEntity player : fighters(world, 16)) {
                        Vec3d pull = getPos().subtract(player.getPos()).normalize().multiply(0.05 + player.getArmor() * 0.004);
                        player.addVelocity(pull.x, 0, pull.z);
                        player.velocityModified = true;
                    }
                }
                if (actionTick == 40) {
                    strike(world, getPos(), 4.5, fused ? 17 : 11);
                    world.spawnParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 1, getZ(), 24, 2.5, 0.4, 2.5, 0);
                    playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 2.0F, 0.5F);
                }
            }
            case RAIN -> {
                if (actionTick % 8 == 1 && actionTick < 50 && target != null) marks.add(target.getPos());
                for (int i = 0; i < marks.size(); i++) {
                    Vec3d mark = marks.get(i);
                    int hit = 1 + i * 8 + 20;
                    if (actionTick < hit) {
                        world.spawnParticles(ParticleTypes.CRIT, mark.x, mark.y + (hit - actionTick) * 0.35, mark.z, 5, 0.15, 0.4, 0.15, 0);
                    } else if (actionTick == hit) {
                        strike(world, mark, 1.8, 12);
                        world.playSound(null, mark.x, mark.y, mark.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 0.8F, 1.3F);
                        world.spawnParticles(ParticleTypes.EXPLOSION, mark.x, mark.y + 0.3, mark.z, 2, 0.4, 0, 0.4, 0);
                    }
                }
            }
            case TIDE -> {
                // Anel de metal que se abre pelo chão: pule por cima.
                if (actionTick > 20) {
                    double radius = (actionTick - 20) * 0.45;
                    ring(world, getPos(), radius, ParticleTypes.SPLASH);
                    ring(world, getPos(), radius, ParticleTypes.CRIT);
                    for (ServerPlayerEntity player : fighters(world, 24)) {
                        double d = Math.hypot(player.getX() - getX(), player.getZ() - getZ());
                        if (Math.abs(d - radius) < 0.5 && player.getY() < getY() + 0.6) {
                            player.damage(getDamageSources().mobAttack(this), 10);
                        }
                    }
                }
            }
            default -> {
                if (actionTick % 10 == 0) world.spawnParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY() + 2, getZ(), 12, 0.5, 0.2, 0.5, 0.1);
            }
        }
        if (actionTick >= DURATION[action]) {
            marks.clear();
            setAction(NONE);
            cooldown = action == STAGGER ? 20 : fused ? 8 + random.nextInt(14) : 18 + random.nextInt(20);
        }
    }

    private int choose(double distance, boolean fused) {
        int[] near = fused ? new int[]{COMBO, COMBO, MAGNET, TIDE, LEAP, RAIN} : new int[]{COMBO, COMBO, MAGNET, LEAP};
        int[] far = fused ? new int[]{LEAP, SPIKES, RAIN, TIDE} : new int[]{LEAP, SPIKES, SPIKES};
        int[] options = distance < 25 ? near : far;
        int choice = options[random.nextInt(options.length)];
        if (choice == last) choice = options[random.nextInt(options.length)];
        last = choice;
        return choice;
    }

    private void start(ServerWorld world, int action, LivingEntity target) {
        getNavigation().stop();
        aim = target.getPos();
        face(aim);
        setAction(action);
        // Cada golpe tem o seu som de aviso.
        SoundEvent warning = switch (action) {
            case LEAP -> SoundEvents.ENTITY_IRON_GOLEM_HURT;
            case SPIKES -> SoundEvents.BLOCK_ANVIL_HIT;
            case MAGNET -> SoundEvents.BLOCK_BEACON_ACTIVATE;
            case RAIN -> SoundEvents.BLOCK_BELL_USE;
            case TIDE -> SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT;
            default -> SoundEvents.BLOCK_CHAIN_BREAK;
        };
        world.playSound(null, getBlockPos(), warning, SoundCategory.HOSTILE, 2.0F, 0.6F);
    }

    private void face(Vec3d point) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(point.x - getX()), point.z - getZ()));
        setYaw(yaw);
        setBodyYaw(yaw);
        setHeadYaw(yaw);
    }

    private List<ServerPlayerEntity> fighters(ServerWorld world, double reach) {
        return world.getPlayers(p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                && squaredDistanceTo(p) < reach * reach);
    }

    private void strike(ServerWorld world, Vec3d center, double radius, float damage) {
        for (ServerPlayerEntity player : fighters(world, 40)) {
            double dx = player.getX() - center.x;
            double dz = player.getZ() - center.z;
            if (dx * dx + dz * dz < radius * radius && Math.abs(player.getY() - center.y) < 2.5) {
                player.damage(getDamageSources().mobAttack(this), damage);
            }
        }
    }

    /** Golpe de lâmina: só acerta o que está à frente. */
    private void cone(ServerWorld world, double reach, float damage) {
        Vec3d look = Vec3d.fromPolar(0, getYaw());
        for (ServerPlayerEntity player : fighters(world, reach)) {
            if (player.getPos().subtract(getPos()).multiply(1, 0, 1).normalize().dotProduct(look) > 0.3) {
                player.damage(getDamageSources().mobAttack(this), damage);
                player.takeKnockback(0.5, getX() - player.getX(), getZ() - player.getZ());
                player.velocityModified = true;
            }
        }
        Vec3d front = getPos().add(look.multiply(2.2));
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y + 1.1, front.z, 4, 0.8, 0.2, 0.8, 0);
        playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
    }

    private static void ring(ServerWorld world, Vec3d center, double radius, net.minecraft.particle.ParticleEffect particle) {
        int points = (int) Math.max(12, radius * 6);
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2 / points;
            world.spawnParticles(particle, center.x + Math.cos(a) * radius, center.y + 0.15, center.z + Math.sin(a) * radius,
                    1, 0, 0, 0, 0);
        }
    }

    /** Fundido, devora o metal largado por perto e se recupera. */
    private void devour(ServerWorld world) {
        for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, getBoundingBox().expand(10), e -> true)) {
            ItemStack stack = item.getStack();
            if (stack.isOf(Items.IRON_INGOT) || stack.isOf(Items.GOLD_INGOT) || stack.isOf(Items.COPPER_INGOT)
                    || stack.isOf(Items.IRON_NUGGET) || stack.isOf(Items.GOLD_NUGGET)) {
                heal(Math.min(20, stack.getCount()));
                item.discard();
            }
        }
    }

    private void sink(ServerWorld world) {
        timer++;
        setVelocity(0, -0.08, 0);
        world.spawnParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX(), getY() + 1, getZ(), 12, 0.6, 0.6, 0.6, 0.1);
        if (timer == 60) {
            say(world, "No fundo, o metal dos tesouros naufragados corre para ele.");
            setInvisible(true);
        }
        if (timer % 20 == 0) playSound(SoundEvents.BLOCK_ANVIL_HIT, 1.5F, 0.5F);
        if (timer < 160) return;
        setInvisible(false);
        setInvulnerable(false);
        getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(1.35);
        setStage(FUSED);
        setHealth(getMaxHealth());
        cooldown = 60;
        refreshPositionAndAngles(home.x, home.y + 1, home.z, getYaw(), 0);
        setVelocity(0, 1.1, 0);
        velocityModified = true;
        bar.setName(Text.literal("Maroon, um só com Oon"));
        bar.setColor(BossBar.Color.PURPLE);
        title(world, "O MAR ME OBEDECE", "Maroon, um só com Oon");
        say(world, "Maroon: \"TENTAR ME AFOGAR? NOS MARES QUE EU GOVERNO?\"");
        world.spawnParticles(ParticleTypes.SPLASH, home.x, home.y, home.z, 200, 2, 0.5, 2, 0.5);
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, home.x, home.y + 1, home.z, 1, 0, 0, 0, 0);
        playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0F, 0.5F);
    }

    private void title(ServerWorld world, String big, String small) {
        for (ServerPlayerEntity player : world.getPlayers(p -> squaredDistanceTo(p) < 2500)) {
            player.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(small).formatted(Formatting.GRAY)));
            player.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(big).formatted(Formatting.WHITE)));
        }
    }

    private void say(ServerWorld world, String line) {
        for (PlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) < 2500) player.sendMessage(Text.literal(line), false);
        }
    }

    /** Todos fugiram ou caíram: volta a ser um capitão à espera na ruína. */
    private void reset(ServerWorld world) {
        setStage(CAPTAIN);
        setInvisible(false);
        setInvulnerable(false);
        getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(1.0);
        setHealth(getMaxHealth());
        bar.setName(Text.literal("Maroon, o Governante das Sombras"));
        bar.setColor(BossBar.Color.WHITE);
        bar.setVisible(false);
        bar.setDragonMusic(false);
        setTarget(null);
        marks.clear();
        alone = 0;
        world.setWeather(12000, 0, false, false);
        refreshPositionAndAngles(home.x, home.y, home.z, 180, 0);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!(getWorld() instanceof ServerWorld world)) return;
        title(world, "GOVERNANTE DERRUBADO", "O metal volta ao mar");
        say(world, "O metal escorre pelas frestas da ruína. Maariz não tem mais quem a mova nas sombras.");
        for (PlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) < 2500) player.addCommandTag(MaarizBoss.DEFEATED_TAG);
        }
        world.setWeather(12000, 0, false, false);
        dropStack(new ItemStack(VerdenWorldMod.MONTER, 64));
        dropStack(new ItemStack(VerdenWorldMod.MONTER, 36));
        dropStack(new ItemStack(Items.NETHERITE_INGOT, 2));
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bar.removePlayer(player);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_IRON_GOLEM_HURT;
    }

    @Override
    public boolean handleFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    /** Não é salvo: reaparece na ruína para quem tiver as pistas. */
    @Override
    public boolean shouldSave() {
        return false;
    }
}
