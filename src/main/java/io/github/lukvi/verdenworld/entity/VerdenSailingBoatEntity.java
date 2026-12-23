package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.world.World;

/** Pequena embarcação robusta à vela, inspirada na viagem de Lysander. */
public final class VerdenSailingBoatEntity extends BoatEntity {
    public VerdenSailingBoatEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.SPRUCE);
    }
}
