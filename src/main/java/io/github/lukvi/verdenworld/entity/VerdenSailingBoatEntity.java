package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.world.World;

/** Pequena embarcação robusta à vela, com porão de carga acessível. */
public final class VerdenSailingBoatEntity extends ChestBoatEntity {
    public VerdenSailingBoatEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.SPRUCE);
    }
}
