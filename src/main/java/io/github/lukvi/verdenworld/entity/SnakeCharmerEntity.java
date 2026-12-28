package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** O encantador de cobras do mercado de Flerin: fica sentado e toca flauta para quem chega perto. */
public final class SnakeCharmerEntity extends PathAwareEntity {
    /** Semitons da melodia; -99 é pausa. A melodia é original do mod. */
    private static final int[] TUNE = {0, 1, 4, 5, 7, 5, 4, -99, 4, 5, 8, 7, 5, 4, 1, 0, -99, -99};

    public SnakeCharmerEntity(EntityType<? extends SnakeCharmerEntity> type, World world) {
        super(type, world);
    }

    /** Marca os criados com ovo, para a praça não os tratar como cópias do seu encantador. */
    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason reason,
                                 EntityData data) {
        addCommandTag("verden_egg");
        return super.initialize(world, difficulty, reason, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world) || age % 7 != 0) return;
        if (world.getClosestPlayer(this, 16.0) == null) return;
        int note = TUNE[(age / 7) % TUNE.length];
        if (note == -99) return;
        world.playSound(null, getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_FLUTE.value(), SoundCategory.RECORDS,
                0.6F, (float) Math.pow(2.0, (note - 3) / 12.0));
        if (age % 21 == 0) world.spawnParticles(ParticleTypes.NOTE, getX(), getY() + 1.6, getZ(), 1, 0.2, 0.1, 0.2, 0.0);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
