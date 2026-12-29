package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.world.World;

/** Navio mercante com porão persistente, convés e espaço para tripulação. */
public final class VerdenMerchantShipEntity extends SailingVesselEntity {
    public VerdenMerchantShipEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.DARK_OAK);
    }
}
