package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/** Pavão, o símbolo de Veroogh: passeia e de tempos em tempos para e abre a cauda. */
public final class PeacockEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> DISPLAYING =
            DataTracker.registerData(PeacockEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** Os que o mod solta na cidade não são salvos; os de ovo ou comando ficam no mundo. */
    private boolean wild;

    public PeacockEntity(EntityType<? extends PeacockEntity> type, World world) {
        super(type, world);
    }

    public void setWild() {
        wild = true;
    }

    public boolean isWild() {
        return wild;
    }

    public boolean isDisplaying() {
        return dataTracker.get(DISPLAYING);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(DISPLAYING, false);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new WanderAroundFarGoal(this, 0.7));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        boolean show = (age + getId() * 97) % 600 < 160;
        if (show != isDisplaying()) dataTracker.set(DISPLAYING, show);
        if (show) getNavigation().stop();
        // Vapor da respiração no ar frio.
        if (age % 50 == 0) {
            world.spawnParticles(ParticleTypes.CLOUD, getX(), getEyeY() + 0.2, getZ(), 1, 0.05, 0.02, 0.05, 0.005);
        }
    }

    @Override
    public boolean shouldSave() {
        return !wild;
    }
}
