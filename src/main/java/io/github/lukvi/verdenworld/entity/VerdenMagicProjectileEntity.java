package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

/**
 * Projétil mágico com trajetória física e colisão real.
 * Os dados de dano e elemento são definidos e resolvidos exclusivamente no servidor.
 */
public final class VerdenMagicProjectileEntity extends ThrownItemEntity {
    private String element = "light_ray";
    private int damage = 1;

    public VerdenMagicProjectileEntity(EntityType<? extends ThrownItemEntity> type, World world) {
        super(type, world);
    }

    public void configure(LivingEntity owner, String element, int damage) {
        setOwner(owner);
        this.element = element;
        this.damage = Math.max(1, damage);
        setItem(new ItemStack(VerdenWorldMod.ARCANE_SHARD));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("VerdenElement", element);
        nbt.putInt("VerdenDamage", damage);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        String savedElement = nbt.getString("VerdenElement");
        this.element = switch (savedElement) {
            case "fireball", "dark_fire", "elemental_lightning" -> savedElement;
            default -> "light_ray";
        };
        this.damage = Math.max(1, Math.min(64, nbt.getInt("VerdenDamage")));
    }

    @Override
    protected Item getDefaultItem() {
        return VerdenWorldMod.ARCANE_SHARD;
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (hit.getEntity() instanceof LivingEntity target && target != getOwner() && target.isAlive()) {
            boolean damaged = target.damage(world.getDamageSources().thrown(this, getOwner()), damage);
            if (!damaged) { discard(); return; }
            switch (element) {
                case "fireball" -> {
                    target.setOnFireFor(4);
                    world.spawnParticles(ParticleTypes.FLAME, target.getX(), target.getBodyY(0.5),
                            target.getZ(), 24, 0.35, 0.35, 0.35, 0.025);
                    world.spawnParticles(ParticleTypes.EXPLOSION, target.getX(), target.getBodyY(0.5),
                            target.getZ(), 1, 0, 0, 0, 0);
                }
                case "dark_fire" -> {
                    target.setOnFireFor(3);
                    world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getBodyY(0.5),
                            target.getZ(), 26, 0.35, 0.35, 0.35, 0.025);
                    world.spawnParticles(ParticleTypes.SOUL, target.getX(), target.getBodyY(0.5),
                            target.getZ(), 10, 0.25, 0.25, 0.25, 0.02);
                }
                case "elemental_lightning" -> {
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.5),
                            target.getZ(), 28, 0.35, 0.4, 0.35, 0.06);
                    target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                            net.minecraft.entity.effect.StatusEffects.SLOWNESS, 30, 0));
                }
                default -> world.spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 18, 0.3, 0.35, 0.3, 0.025);
            }
        }
        discard();
    }

    @Override
    protected void onBlockHit(BlockHitResult hit) {
        super.onBlockHit(hit);
        if (getWorld() instanceof ServerWorld world) {
            switch (element) {
                case "fireball" -> world.spawnParticles(ParticleTypes.FLAME, getX(), getY(), getZ(),
                        16, 0.2, 0.2, 0.2, 0.025);
                case "dark_fire" -> world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(),
                        18, 0.2, 0.2, 0.2, 0.025);
                case "elemental_lightning" -> world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                        getX(), getY(), getZ(), 18, 0.2, 0.2, 0.2, 0.04);
                default -> world.spawnParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                        12, 0.2, 0.2, 0.2, 0.02);
            }
        }
        discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld() instanceof ServerWorld world && age % 2 == 0) {
            switch (element) {
                case "fireball" -> world.spawnParticles(ParticleTypes.FLAME, getX(), getY(), getZ(),
                        2, 0.035, 0.035, 0.035, 0.005);
                case "dark_fire" -> world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(),
                        2, 0.035, 0.035, 0.035, 0.005);
                case "elemental_lightning" -> world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                        getX(), getY(), getZ(), 2, 0.035, 0.035, 0.035, 0.015);
                default -> world.spawnParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                        1, 0.025, 0.025, 0.025, 0.005);
            }
        }
        if (age > 80) discard();
    }
}
