package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Embarcação que mantém o rumo sozinha. Um impulso isolado morre no atrito da água em menos de um
 * bloco, por isso a velocidade é reaplicada a cada tick até chegar. Com jogador a bordo, ele manda.
 */
public abstract class SailingVesselEntity extends ChestBoatEntity {
    private static final double CRUISE_SPEED = 0.1;
    private static final TrackedData<Boolean> VOYAGE =
            DataTracker.registerData(SailingVesselEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private Vec3d course;

    protected SailingVesselEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VOYAGE, false);
    }

    /** Em viagem guiada o passageiro não rema, e cabem ele e o marinheiro. */
    public void setOnVoyage() {
        dataTracker.set(VOYAGE, true);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return dataTracker.get(VOYAGE) ? null : super.getControllingPassenger();
    }

    @Override
    protected int getMaxPassengers() {
        return dataTracker.get(VOYAGE) ? 2 : super.getMaxPassengers();
    }

    /** Destino atual; null para parar. Não é salvo: o serviço de transporte o renova. */
    public void setCourse(Vec3d destination) {
        this.course = destination;
    }

    @Override
    public void tick() {
        if (!getWorld().isClient && course != null) steer();
        super.tick();
    }

    private void steer() {
        if (getPassengerList().stream().anyMatch(rider -> rider instanceof PlayerEntity)) return;
        double dx = course.x - getX(), dz = course.z - getZ();
        double distance = Math.hypot(dx, dz);
        if (distance < 1.5 || !isTouchingWater()) {
            course = null;
            return;
        }
        setVelocity(dx / distance * CRUISE_SPEED, getVelocity().y, dz / distance * CRUISE_SPEED);
        setYaw((float) Math.toDegrees(Math.atan2(-dx, dz)));
    }
}
