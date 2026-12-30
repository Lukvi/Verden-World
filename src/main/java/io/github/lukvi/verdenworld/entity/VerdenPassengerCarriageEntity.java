package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.world.World;

/** Carruagem de passageiros com bagageiro, puxada por cavalo. */
public final class VerdenPassengerCarriageEntity extends LandVehicleEntity {
    public VerdenPassengerCarriageEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.DARK_OAK);
    }

    @Override
    protected double hitchDistance() {
        return 3.0;
    }

    @Override
    protected float wheelRadius() {
        return 10.0F / 16.0F;
    }
}
