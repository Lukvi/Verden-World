package io.github.lukvi.verdenworld.entity;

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

/** Base dos chefes de masmorra: barra, escudo elemental, fases, golpes com aviso e baú no altar. */
public abstract class VerdenBossEntity extends HostileEntity {
    protected static final float SHIELDED = 0.25F, EXPOSED = 1.25F;
    private static final int BROKEN_TICKS = 160, MELEE_HITS_TO_BREAK = 8;

    private final ServerBossBar bar;
    private BlockPos home;
    private int broken;
    private int meleeHits;
    private int attackCooldown = 80;
    private int alone;
    protected int phase = 1;

    protected VerdenBossEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 80;
        bar = new ServerBossBar(Text.translatable(type.getTranslationKey()), BossBar.Color.RED, BossBar.Style.NOTCHED_6);
    }

    /** Fase conforme a vida e o estado do chefe. */
    protected abstract int computePhase();

    /** Elemento (no sentido de SpellCombos) que quebra o escudo agora. */
    protected abstract String weakness();

    protected abstract String barKey(boolean shielded);

    protected abstract void attack(ServerWorld world, LivingEntity target, double squaredDistance);

    /** Nome da tabela de saque do baú deixado no altar. */
    protected abstract String loot();

    protected int cooldown() {
        return 85 - (phase - 1) * 20;
    }

    protected float damageScale() {
        return shielded() ? SHIELDED : EXPOSED;
    }

    protected void onPhase(ServerWorld world) { }

    protected void onReset() { }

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

    protected boolean shielded() {
        return broken == 0;
    }

    /** Chamado antes do dano de uma magia ou da Lâmina do Selo. */
    public void elementHit(String element) {
        if (shielded() && element.equals(weakness())) breakShield();
    }

    private void breakShield() {
        if (!(getWorld() instanceof ServerWorld world)) return;
        broken = BROKEN_TICKS;
        meleeHits = 0;
        addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 6));
        playSound(SoundEvents.ITEM_SHIELD_BREAK, 2.0F, 0.6F);
        MagicVfx.shockwave(world, getPos(), school(), 5.0D);
    }

    /** Escola visual correspondente à fraqueza. */
    protected String school() {
        String element = weakness();
        return element.equals("ice") ? "frost" : element;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (shielded() && source.getAttacker() instanceof PlayerEntity && source.getSource() == source.getAttacker()
                    && timeUntilRegen <= 10 && ++meleeHits >= MELEE_HITS_TO_BREAK) breakShield();
            amount *= damageScale();
        }
        return super.damage(source, amount);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (broken > 0) broken--;
        else if (age % 15 == 0) MagicVfx.aura(world, this, school());
        int now = computePhase();
        if (now > phase) {
            phase = now;
            broken = 0;
            meleeHits = 0;
            playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0F, 0.6F);
            MagicVfx.shockwave(world, getPos(), school(), 7.0D);
            onPhase(world);
        }
        bar.setPercent(getHealth() / getMaxHealth());
        bar.setColor(!shielded() ? BossBar.Color.WHITE : phase == 1 ? BossBar.Color.RED
                : phase == 2 ? BossBar.Color.BLUE : BossBar.Color.PURPLE);
        bar.setName(Text.translatable(barKey(shielded())));
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            // Sem ninguém por dez segundos, ele se recompõe.
            if (++alone == 200) {
                setHealth(getMaxHealth());
                broken = 0;
                meleeHits = 0;
                phase = 1;
                onReset();
            }
            return;
        }
        alone = 0;
        if (--attackCooldown > 0) return;
        attackCooldown = cooldown();
        attack(world, target, squaredDistanceTo(target));
    }

    /** Fala para quem está por perto. */
    protected void speak(ServerWorld world, String key) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) < 48.0D * 48.0D)
                player.sendMessage(Text.translatable(key).formatted(Formatting.GOLD), false);
        }
    }

    /** Pancada em volta: o aviso dá tempo de recuar. */
    protected void slam(ServerWorld world, String school, double radius, float damage) {
        Vec3d at = getPos();
        MagicVfx.construct(world, at.add(0, 0.05, 0), "circle", school, (float) radius, 20);
        playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 2.0F, 0.5F);
        MagicVfx.during(20, tick -> {
            if (tick != 19 || !isAlive()) return;
            MagicVfx.shockwave(world, at, school, radius);
            hurtAround(world, at, radius, damage);
        });
    }

    /** Algo brota onde o alvo estava. */
    protected void spikes(ServerWorld world, LivingEntity target, String school, float damage) {
        Vec3d at = target.getPos();
        MagicVfx.cast(this, school);
        MagicVfx.construct(world, at.add(0, 0.05, 0), "circle", school, 2.0F, 24);
        MagicVfx.during(24, tick -> {
            if (tick != 23 || !isAlive()) return;
            MagicVfx.construct(world, at, "spikes", school, 1.6F, 25);
            MagicVfx.sound(world, at, school, 0.8F);
            hurtAround(world, at, 2.0D, damage);
        });
    }

    /** Explosão grande: os pilares do salão protegem. */
    protected void nova(ServerWorld world, String school, float damage) {
        MagicVfx.construct(world, getPos().add(0, 0.05, 0), "circle", school, 11.0F, 45);
        playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 2.0F, 0.6F);
        MagicVfx.during(45, tick -> {
            if (tick != 44 || !isAlive()) return;
            MagicVfx.shockwave(world, getPos(), school, 11.0D);
            for (PlayerEntity player : world.getPlayers()) {
                if (squaredDistanceTo(player) < 121.0D && canSee(player))
                    player.damage(getDamageSources().indirectMagic(this, this), damage);
            }
        });
    }

    /** Salta sobre quem tenta lutar de longe e esmaga o chão ao cair. */
    protected void leap(ServerWorld world, LivingEntity target, String school, float damage) {
        Vec3d way = target.getPos().subtract(getPos()).multiply(0.11D, 0.0D, 0.11D);
        setVelocity(way.x, 0.55D, way.z);
        velocityModified = true;
        playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.5F, 0.8F);
        MagicVfx.during(20, tick -> {
            if (tick != 19 || !isAlive()) return;
            MagicVfx.shockwave(world, getPos(), school, 5.0D);
            hurtAround(world, getPos(), 4.5D + getWidth() / 2.0D, damage);
        });
    }

    /** Arrasta até si quem estiver no alcance. */
    protected void drag(ServerWorld world, String school, double radius) {
        playSound(SoundEvents.ENTITY_WARDEN_TENDRIL_CLICKS, 3.0F, 0.5F);
        for (PlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) > radius * radius || player.isCreative() || player.isSpectator()
                    || !canSee(player)) continue;
            Vec3d pull = getPos().subtract(player.getPos()).normalize().multiply(1.3D);
            player.setVelocity(pull.x, 0.35D, pull.z);
            player.velocityModified = true;
            MagicVfx.travel(world, getPos().add(0, getHeight() * 0.6D, 0),
                    player.getPos().add(0, 1, 0), school, () -> { });
        }
    }

    protected void hurtAround(ServerWorld world, Vec3d at, double radius, float damage) {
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
            RegistryKey<LootTable> table = RegistryKey.of(RegistryKeys.LOOT_TABLE,
                    Identifier.of("verden_world", "chests/" + loot()));
            chest.setLootTable(table, world.random.nextLong());
        }
        MagicVfx.construct(world, Vec3d.ofBottomCenter(home), "pillar", "light", 1.6F, 80);
        speak(world, "message.verden_world.boss.defeated." + loot());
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
        nbt.putInt("boss_phase", phase);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("seal_home")) home = BlockPos.fromLong(nbt.getLong("seal_home"));
        if (nbt.contains("boss_phase")) phase = nbt.getInt("boss_phase");
    }
}
