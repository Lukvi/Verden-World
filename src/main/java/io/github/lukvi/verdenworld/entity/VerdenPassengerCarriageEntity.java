package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.world.World;

/** Carruagem de passageiros com armazenamento interno e possibilidade de ser puxada por montaria. */
public final class VerdenPassengerCarriageEntity extends ChestBoatEntity {
    public VerdenPassengerCarriageEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.DARK_OAK);
    }
}
