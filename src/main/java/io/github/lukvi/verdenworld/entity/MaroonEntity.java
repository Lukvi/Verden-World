package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.event.MaarizBoss;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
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
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Maroon, o governante das sombras. Fases: capitão disfarçado; aranha de metal; afundando; fundido a Oon.
 * Fogo e explosões são a fraqueza. Jogado ao mar, volta fundido e só eles o ferem.
 */
public final class MaroonEntity extends PathAwareEntity {
    public static final int CAPTAIN = 0;
    public static final int SPIDER = 1;
    public static final int SINKING = 2;
    public static final int FUSED = 3;
    private static final TrackedData<Integer> STAGE =
            DataTracker.registerData(MaroonEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private final ServerBossBar bar =
            new ServerBossBar(Text.literal("Maroon"), BossBar.Color.WHITE, BossBar.Style.NOTCHED_10);
    private int timer;
    private int alone;
    private Vec3d home;
    private Vec3d mark;
    private int markTimer;

    public MaroonEntity(EntityType<? extends MaroonEntity> type, World world) {
        super(type, world);
        setPathfindingPenalty(PathNodeType.WATER, -1.0F);
        experiencePoints = 200;
    }

    public int stage() {
        return dataTracker.get(STAGE);
    }

    private void setStage(int stage) {
        dataTracker.set(STAGE, stage);
        timer = 0;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(STAGE, CAPTAIN);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canStart() {
                return (stage() == SPIDER || stage() == FUSED) && super.canStart();
            }
        });
    }

    @Override
    public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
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
        if (getWorld().isClient) return ActionResult.SUCCESS;
        if (MaarizBoss.clues(player) < 3) {
            player.sendMessage(Text.literal("Capitão: \"Procurando alguém? A cidade já tem governante: a estátua.\""), false);
        } else {
            player.sendMessage(Text.literal("Maroon: \"Três pedaços de papel e você acha que me conhece. Então conheça o metal.\""), false);
            setStage(SPIDER);
            setTarget(player);
            playSound(SoundEvents.ENTITY_IRON_GOLEM_HURT, 2.0F, 0.5F);
        }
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
        if (stage == FUSED) {
            if (!weak) {
                if (source.getAttacker() instanceof PlayerEntity player) {
                    player.sendMessage(Text.literal("O metal absorve o golpe. Só fogo e explosões o ferem!"), true);
                    playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.6F, 1.6F);
                }
                return false;
            }
            return super.damage(source, amount * (source.isIn(DamageTypeTags.IS_FIRE) ? 4 : 2));
        }
        // Na primeira fase ele não morre: abaixo de um terço, é preciso jogá-lo ao mar.
        float floor = getMaxHealth() * 0.35F;
        float dealt = Math.min(weak ? amount * 2 : amount, getHealth() - floor);
        if (getHealth() - floor < 1.0F) {
            if (source.getAttacker() instanceof LivingEntity attacker) {
                takeKnockback(1.1, attacker.getX() - getX(), attacker.getZ() - getZ());
                velocityModified = true;
                if (attacker instanceof PlayerEntity player) {
                    player.sendMessage(Text.literal("O metal pesa dentro dele. Jogue-o no mar!"), true);
                }
            }
            return false;
        }
        return super.damage(source, dealt);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (home == null) home = getPos();
        int stage = stage();
        bar.setVisible(stage != CAPTAIN);
        bar.setPercent(getHealth() / getMaxHealth());
        if (stage == CAPTAIN) return;
        if (age % 20 == 0 && stage != SINKING) {
            PlayerEntity near = world.getClosestPlayer(this, 40.0);
            if (near != null && !near.isCreative() && !near.isSpectator()) {
                setTarget(near);
                alone = 0;
            } else if (++alone > 30) {
                reset();
                return;
            }
        }
        if (stage == SPIDER && isTouchingWater() && getY() < VerdenTerrain.SEA + 0.6) {
            setStage(SINKING);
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
        attacks(world, stage);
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
        getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(12.0);
        setStage(FUSED);
        setHealth(getMaxHealth());
        refreshPositionAndAngles(home.x, home.y + 1, home.z, getYaw(), 0);
        setVelocity(0, 1.1, 0);
        velocityModified = true;
        bar.setName(Text.literal("Maroon, um só com Oon"));
        bar.setColor(BossBar.Color.PURPLE);
        say(world, "Maroon: \"TENTAR ME AFOGAR? NOS MARES QUE EU GOVERNO?\"");
        world.spawnParticles(ParticleTypes.SPLASH, home.x, home.y, home.z, 200, 2, 0.5, 2, 0.5);
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, home.x, home.y + 1, home.z, 1, 0, 0, 0, 0);
        playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0F, 0.7F);
    }

    private void attacks(ServerWorld world, int stage) {
        LivingEntity target = getTarget();
        boolean fused = stage == FUSED;
        // Esmagar: um bloco de metal se forma sobre o ponto marcado; há um segundo para sair de baixo.
        if (mark != null) {
            world.spawnParticles(ParticleTypes.CRIT, mark.x, mark.y + 3.0 - markTimer * 0.12, mark.z, 20, 0.7, 0.2, 0.7, 0.02);
            if (++markTimer >= 24) {
                for (PlayerEntity player : world.getPlayers()) {
                    if (player.squaredDistanceTo(mark) < 6.5) player.damage(getDamageSources().mobAttack(this), fused ? 14 : 9);
                }
                world.playSound(null, mark.x, mark.y, mark.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 1.5F, 0.6F);
                world.spawnParticles(ParticleTypes.EXPLOSION, mark.x, mark.y + 0.3, mark.z, 3, 0.6, 0.1, 0.6, 0);
                mark = null;
            }
        }
        if (target == null) return;
        if (mark == null && age % (fused ? 90 : 140) == 0) {
            mark = target.getPos();
            markTimer = 0;
        }
        // Magnetismo: arrasta quem está perto; quem veste armadura, mais.
        if (age % (fused ? 160 : 220) == 100) {
            say(world, "O ar vibra: Maroon puxa o metal!");
            for (PlayerEntity player : world.getPlayers()) {
                if (player.isCreative() || player.isSpectator() || squaredDistanceTo(player) > 256) continue;
                Vec3d pull = getPos().subtract(player.getPos()).normalize().multiply(0.8 + player.getArmor() * 0.05);
                player.addVelocity(pull.x, 0.25, pull.z);
                player.velocityModified = true;
            }
        }
        // Lâminas de metal à distância.
        double distance = squaredDistanceTo(target);
        if (age % (fused ? 50 : 80) == 40 && distance > 16 && distance < 400 && canSee(target)) {
            Vec3d from = getEyePos();
            Vec3d to = target.getPos().add(0, 1, 0);
            for (int i = 1; i <= 12; i++) {
                Vec3d p = from.lerp(to, i / 12.0);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
            }
            target.damage(getDamageSources().mobAttack(this), fused ? 8 : 5);
            playSound(SoundEvents.ITEM_TRIDENT_THROW.value(), 1.2F, 0.7F);
        }
        // Fundido, devora o metal largado por perto e se recupera.
        if (fused && age % 20 == 0) {
            for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, getBoundingBox().expand(10), e -> true)) {
                ItemStack stack = item.getStack();
                if (stack.isOf(Items.IRON_INGOT) || stack.isOf(Items.GOLD_INGOT) || stack.isOf(Items.COPPER_INGOT)
                        || stack.isOf(Items.IRON_NUGGET) || stack.isOf(Items.GOLD_NUGGET)) {
                    heal(Math.min(20, stack.getCount()));
                    item.discard();
                }
            }
        }
    }

    private void say(ServerWorld world, String line) {
        for (PlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) < 2500) player.sendMessage(Text.literal(line), false);
        }
    }

    /** Todos fugiram ou caíram: volta a ser um capitão no trapiche. */
    private void reset() {
        setStage(CAPTAIN);
        setInvisible(false);
        setInvulnerable(false);
        getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(1.0);
        getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(8.0);
        setHealth(getMaxHealth());
        bar.setName(Text.literal("Maroon"));
        bar.setColor(BossBar.Color.WHITE);
        setTarget(null);
        mark = null;
        alone = 0;
        refreshPositionAndAngles(home.x, home.y, home.z, 0, 0);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!(getWorld() instanceof ServerWorld world)) return;
        say(world, "O metal escorre pelas frestas do trapiche. Maariz não tem mais quem a mova nas sombras.");
        for (PlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) < 2500) player.addCommandTag(MaarizBoss.DEFEATED_TAG);
        }
        dropStack(new ItemStack(VerdenWorldMod.MONTER, 64));
        dropStack(new ItemStack(VerdenWorldMod.MONTER, 36));
        dropStack(new ItemStack(Items.NETHERITE_INGOT));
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

    /** Não é salvo: reaparece no trapiche para quem tiver as pistas. */
    @Override
    public boolean shouldSave() {
        return false;
    }
}
