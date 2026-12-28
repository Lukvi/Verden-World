package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.GuardianPolicy;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/** Guardião Selado da Ruína do Selo. */
public class VerdenGuardianEntity extends VerdenBossEntity {
    public VerdenGuardianEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected int computePhase() {
        return GuardianPolicy.phase(getHealth() / getMaxHealth());
    }

    @Override
    protected String weakness() {
        return GuardianPolicy.weakness(phase);
    }

    @Override
    protected String barKey(boolean shielded) {
        return shielded ? "bossbar.verden_world.guardian." + phase : "bossbar.verden_world.guardian.broken";
    }

    @Override
    protected String loot() {
        return "guardian";
    }

    @Override
    protected void onPhase(ServerWorld world) {
        speak(world, "message.verden_world.guardian.phase." + phase);
    }

    @Override
    protected void attack(ServerWorld world, LivingEntity target, double squaredDistance) {
        if (phase == 3 && random.nextInt(3) == 0) nova(world, "storm", 12.0F);
        else if (squaredDistance < 20.0D) slam(world, "earth", 4.0D, 9.0F);
        else spikes(world, target, school(), 8.0F);
    }
}
