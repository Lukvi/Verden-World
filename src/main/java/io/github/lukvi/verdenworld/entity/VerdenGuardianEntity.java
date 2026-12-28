package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.GuardianPolicy;
import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Chefe da Ruína do Selo: escudo elemental que muda a cada fase e golpes com aviso. */
public class VerdenGuardianEntity extends HostileEntity {
    private final ServerBossBar bar = new ServerBossBar(Text.translatable("entity.verden_world.sealed_guardian"),
            BossBar.Color.RED, BossBar.Style.NOTCHED_6);
    private BlockPos home;
    private int broken;
    private int meleeHits;
    private int attackCooldown = 80;
    private int phase = 1;
    private int alone;

    public VerdenGuardianEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 80;
    }

    /** Onde fica o altar; o baú aparece ali quando ele cai. */
    public void setHome(BlockPos pos) {
        home = pos;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    private boolean shielded() {
        return broken == 0;
    }

    /** Chamado antes do dano de uma magia ou da Lâmina do Selo. */
    public void elementHit(String element) {
        if (shielded() && element.equals(GuardianPolicy.weakness(phase))) breakShield();
    }

    private void breakShield() {
        if (!(getWorld() instanceof ServerWorld world)) return;
        broken = GuardianPolicy.BROKEN_TICKS;
        meleeHits = 0;
        addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 6));
        playSound(SoundEvents.ITEM_SHIELD_BREAK, 2.0F, 0.6F);
        MagicVfx.shockwave(world, getPos(), school(), 5.0D);
    }

    private String school() {
        String element = GuardianPolicy.weakness(phase);
        return element.equals("ice") ? "frost" : element;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (shielded() && source.getAttacker() instanceof PlayerEntity && source.getSource() == source.getAttacker()
                    && timeUntilRegen <= 10 && ++meleeHits >= GuardianPolicy.MELEE_HITS_TO_BREAK) breakShield();
            amount *= GuardianPolicy.damageScale(shielded());
        }
        return super.damage(source, amount);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (broken > 0) broken--;
        else if (age % 15 == 0) MagicVfx.aura(world, this, school());
        updatePhase(world);
        updateBar();
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            // Sem ninguém por dez segundos, ele se recompõe.
            if (++alone == 200) {
                setHealth(getMaxHealth());
                broken = 0;
                meleeHits = 0;
                phase = 1;
            }
            return;
        }
        alone = 0;
        if (--attackCooldown > 0) return;
        attackCooldown = GuardianPolicy.attackCooldown(phase);
        double distance = squaredDistanceTo(target);
        if (phase == 3 && random.nextInt(3) == 0) nova(world);
        else if (distance < 20.0D) slam(world);
        else spikes(world, target);
    }

    private void updatePhase(ServerWorld world) {
        int now = GuardianPolicy.phase(getHealth() / getMaxHealth());
        if (now <= phase) return;
        phase = now;
        broken = 0;
        meleeHits = 0;
        playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0F, 0.6F);
        MagicVfx.shockwave(world, getPos(), school(), 7.0D);
        var player = world.getClosestPlayer(this, 40.0D);
        if (player != null) player.sendMessage(Text.translatable("message.verden_world.guardian.phase." + phase)
                .formatted(Formatting.GOLD), false);
    }

    private void updateBar() {
        bar.setPercent(getHealth() / getMaxHealth());
        bar.setColor(!shielded() ? BossBar.Color.WHITE : phase == 1 ? BossBar.Color.RED
                : phase == 2 ? BossBar.Color.BLUE : BossBar.Color.PURPLE);
        bar.setName(Text.translatable(shielded() ? "bossbar.verden_world.guardian." + phase
                : "bossbar.verden_world.guardian.broken"));
    }

    /** Pancada em volta: o aviso dá tempo de recuar. */
    private void slam(ServerWorld world) {
        Vec3d at = getPos();
        MagicVfx.construct(world, at.add(0, 0.05, 0), "circle", "earth", 4.0F, 20);
        playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 2.0F, 0.5F);
        MagicVfx.during(20, tick -> {
            if (tick != 19 || !isAlive()) return;
            MagicVfx.shockwave(world, at, "earth", 4.0D);
            hurtAround(world, at, 4.0D, 9.0F);
        });
    }

    /** Espinhos brotam onde o alvo estava. */
    private void spikes(ServerWorld world, LivingEntity target) {
        Vec3d at = target.getPos();
        String school = school();
        MagicVfx.cast(this, school);
        MagicVfx.construct(world, at.add(0, 0.05, 0), "circle", school, 2.0F, 24);
        MagicVfx.during(24, tick -> {
            if (tick != 23 || !isAlive()) return;
            MagicVfx.construct(world, at, "spikes", school, 1.6F, 25);
            MagicVfx.sound(world, at, school, 0.8F);
            hurtAround(world, at, 2.0D, 8.0F);
        });
    }

    /** Explosão grande da última fase: os pilares do salão protegem. */
    private void nova(ServerWorld world) {
        MagicVfx.construct(world, getPos().add(0, 0.05, 0), "circle", "storm", 11.0F, 45);
        playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 2.0F, 0.6F);
        MagicVfx.during(45, tick -> {
            if (tick != 44 || !isAlive()) return;
            MagicVfx.shockwave(world, getPos(), "storm", 11.0D);
            for (PlayerEntity player : world.getPlayers()) {
                if (squaredDistanceTo(player) < 121.0D && canSee(player))
                    player.damage(getDamageSources().indirectMagic(this, this), 12.0F);
            }
        });
    }

    private void hurtAround(ServerWorld world, Vec3d at, double radius, float damage) {
        for (PlayerEntity player : world.getPlayers()) {
            if (player.getPos().squaredDistanceTo(at) <= radius * radius
                    && player.damage(getDamageSources().mobAttack(this), damage)) {
                player.takeKnockback(0.8D, at.x - player.getX(), at.z - player.getZ());
                player.velocityModified = true;
            }
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!(getWorld() instanceof ServerWorld world) || home == null
                || !world.getBlockState(home).isOf(Blocks.LODESTONE)) return;
        world.setBlockState(home, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(home) instanceof ChestBlockEntity chest) {
            RegistryKey<LootTable> loot = RegistryKey.of(RegistryKeys.LOOT_TABLE,
                    Identifier.of("verden_world", "chests/guardian"));
            chest.setLootTable(loot, world.random.nextLong());
        }
        MagicVfx.construct(world, Vec3d.ofBottomCenter(home), "pillar", "light", 1.6F, 80);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.getBlockPos().isWithinDistance(home, 48.0D))
                player.sendMessage(Text.translatable("message.verden_world.guardian.defeated")
                        .formatted(Formatting.GOLD), false);
        }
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
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean handleFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (home != null) nbt.putLong("seal_home", home.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("seal_home")) home = BlockPos.fromLong(nbt.getLong("seal_home"));
        phase = GuardianPolicy.phase(getHealth() / getMaxHealth());
    }
}
