package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.BossPolicy;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

/** Sentinela do Templo do Selo: a mesma mente do Guardião, com outra ordem de fraquezas. */
public class VerdenSentinelEntity extends VerdenGuardianEntity {
    public VerdenSentinelEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected String weakness() {
        return BossPolicy.sentinelWeakness(phase);
    }

    @Override
    protected String barKey(boolean shielded) {
        return shielded ? "bossbar.verden_world.sentinel." + phase : "bossbar.verden_world.sentinel.broken";
    }

    @Override
    protected String loot() {
        return "casthiel";
    }

    @Override
    protected void onPhase(net.minecraft.server.world.ServerWorld world) {
        speak(world, "message.verden_world.sentinel.phase");
    }
}
