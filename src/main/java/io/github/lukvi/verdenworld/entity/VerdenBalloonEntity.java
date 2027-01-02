package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.world.World;

/** Balão de passeio. Só se move em viagem, conduzido pelo serviço; no posto fica parado. */
public final class VerdenBalloonEntity extends LandVehicleEntity {
    public VerdenBalloonEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.BIRCH);
    }

    @Override
    protected double hitchDistance() {
        return 2.6;
    }

    @Override
    protected float wheelRadius() {
        return 1.0F;
    }
}
