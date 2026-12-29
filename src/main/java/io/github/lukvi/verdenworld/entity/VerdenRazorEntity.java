package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.BossPolicy;
import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Razor: primeiro o eco, depois ele mesmo. O confronto é uma homenagem de fã, não um acontecimento
 * dos livros.
 */
public class VerdenRazorEntity extends VerdenBossEntity {
    private static final TrackedData<Boolean> AWAKE =
            DataTracker.registerData(VerdenRazorEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public VerdenRazorEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(AWAKE, false);
    }

    public boolean awake() {
        return dataTracker.get(AWAKE);
    }

    @Override
    protected int computePhase() {
        if (awake()) return 3;
        return BossPolicy.razorAwakens(getHealth() / getMaxHealth()) ? 3 : 1;
    }

    @Override
    protected String weakness() {
        return "light";
    }

    @Override
    protected String barKey(boolean shielded) {
        String form = awake() ? "true" : "echo";
        return "bossbar.verden_world.razor." + form + (shielded ? "" : ".broken");
    }

    @Override
    protected String loot() {
        return "razor";
    }

    @Override
    protected int cooldown() {
        return awake() ? 45 : 90;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // O eco não pode morrer: antes disso o verdadeiro aparece.
        if (!awake() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY))
            amount = Math.min(amount, Math.max(0.0F, getHealth() - 1.0F));
        return super.damage(source, amount);
    }

    @Override
    protected void onPhase(ServerWorld world) {
        dataTracker.set(AWAKE, true);
        setHealth(getMaxHealth());
        MagicVfx.construct(world, getPos(), "pillar", "shadow", 2.4F, 60);
        speak(world, "message.verden_world.razor.awaken");
    }

    @Override
    protected void onReset() {
        dataTracker.set(AWAKE, false);
    }

    @Override
    protected void attack(ServerWorld world, LivingEntity target, double squaredDistance) {
        int move = random.nextInt(awake() ? 7 : 4);
        if (move == 5) hallucinate(world);
        else if (move == 6) volley(world, target);
        else if (move == 0) blink(world, target);
        else if (move == 1 && squaredDistance > 9.0D) orb(world, target);
        else if (move == 2) possessed(world);
        else if (move == 4) nova(world, "shadow", 20.0F);
        else spikes(world, target, "shadow", awake() ? 15.0F : 9.0F);
    }

    /** A marca de Razor: a vista escurece, o chão gira e vozes chamam pelas costas. */
    private void hallucinate(ServerWorld world) {
        speak(world, "message.verden_world.razor.whisper." + (1 + random.nextInt(3)));
        for (var player : world.getPlayers()) {
            if (squaredDistanceTo(player) > 24.0D * 24.0D || player.isCreative() || player.isSpectator()) continue;
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
            MagicVfx.sound(world, player.getPos(), "shadow", 0.5F);
        }
    }

    /** Três esferas seguidas: não basta desviar da primeira. */
    private void volley(ServerWorld world, LivingEntity target) {
        MagicVfx.cast(this, "shadow");
        MagicVfx.during(31, tick -> {
            if (tick % 10 != 0 || tick == 0 || !isAlive() || !target.isAlive() || !canSee(target)) return;
            MagicVfx.travel(world, getEyePos(), target.getPos().add(0.0D, target.getHeight() * 0.5D, 0.0D), "shadow",
                    () -> target.damage(getDamageSources().indirectMagic(this, this), 7.0F));
        });
    }

    /** Some nas sombras e surge atrás do alvo. */
    private void blink(ServerWorld world, LivingEntity target) {
        Vec3d behind = target.getPos().subtract(Vec3d.fromPolar(0.0F, target.getYaw()).multiply(2.0D));
        MagicVfx.burst(world, getPos().add(0, 1, 0), "shadow", 30, 0.5D);
        if (world.isSpaceEmpty(this, getBoundingBox().offset(behind.subtract(getPos())))) {
            requestTeleport(behind.x, behind.y, behind.z);
            MagicVfx.burst(world, behind.add(0, 1, 0), "shadow", 30, 0.5D);
            MagicVfx.sound(world, behind, "shadow", 0.7F);
        }
    }

    /** Esfera de energia negra, com aviso antes do disparo. */
    private void orb(ServerWorld world, LivingEntity target) {
        MagicVfx.cast(this, "shadow");
        MagicVfx.during(16, tick -> {
            if (tick != 15 || !isAlive() || !target.isAlive() || !canSee(target)) return;
            MagicVfx.travel(world, getEyePos(), target.getPos().add(0.0D, target.getHeight() * 0.5D, 0.0D), "shadow", () -> {
                if (target.damage(getDamageSources().indirectMagic(this, this), awake() ? 16.0F : 9.0F))
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, awake() ? 1 : 0));
            });
        });
    }

    /** Marinheiros de olhos negros atendem ao chamado. */
    private void possessed(ServerWorld world) {
        if (world.getEntitiesByClass(VerdenRaiderEntity.class, getBoundingBox().expand(32.0D),
                raider -> raider.isAlive()).size() >= 2) return;
        BlockPos at = getBlockPos().add(random.nextBoolean() ? 3 : -3, 0, 0);
        VerdenRaiderEntity sailor = MedievalContent.BANDIT.create(world);
        if (sailor == null) return;
        sailor.refreshPositionAndAngles(at, 0.0F, 0.0F);
        if (!world.isSpaceEmpty(sailor)) return;
        sailor.initialize(world, world.getLocalDifficulty(at), SpawnReason.MOB_SUMMONED, null);
        sailor.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 600));
        world.spawnEntity(sailor);
        MagicVfx.construct(world, Vec3d.ofBottomCenter(at), "pillar", "shadow", 0.9F, 30);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("razor_awake", awake());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(AWAKE, nbt.getBoolean("razor_awake"));
    }
}
