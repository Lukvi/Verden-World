package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.morke.Morke;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Vigia da seita: ao ver um intruso, grasna e todos vêm. Um deles acompanha Fark. */
public final class CrowEntity extends HostileEntity {
    private int rest;

    public CrowEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        var masters = world.getEntitiesByClass(MorkeistEntity.class, getBoundingBox().expand(12.0),
                m -> m.getType() == Morke.FARK && m.isAlive());
        if (!masters.isEmpty()) {
            MorkeistEntity fark = masters.get(0);
            Vec3d perch = fark.getPos().add(1.1, 2.4, 0.3);
            setVelocity(perch.subtract(getPos()).multiply(0.12));
            setYaw(fark.getYaw());
            setBodyYaw(fark.getYaw());
        } else {
            setVelocity(0, Math.sin(age * 0.12) * 0.01, 0);
        }
        if (rest > 0) {
            rest--;
            return;
        }
        PlayerEntity intruder = world.getClosestPlayer(this, 11.0);
        if (intruder == null || intruder.isCreative() || intruder.isSpectator() || !canSee(intruder)
                || Morke.disguised(intruder) && squaredDistanceTo(intruder) > 16.0) return;
        rest = 300;
        playSound(SoundEvents.ENTITY_PARROT_IMITATE_PHANTOM, 2.0F, 0.6F);
        intruder.sendMessage(Text.literal("O corvo grasna. A seita sabe que você está aqui."), true);
        for (MorkeistEntity cultist : world.getEntitiesByClass(MorkeistEntity.class,
                getBoundingBox().expand(32.0), MorkeistEntity::isAlive))
            cultist.setTarget(intruder);
    }
}
