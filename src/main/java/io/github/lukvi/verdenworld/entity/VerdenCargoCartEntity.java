package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/** Carroça de carga, com baú. */
public final class VerdenCargoCartEntity extends LandVehicleEntity {
    public VerdenCargoCartEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.OAK);
    }

    @Override
    protected double hitchDistance() {
        return 2.6;
    }

    @Override
    protected float wheelRadius() {
        return 9.0F / 16.0F;
    }

    /** Ao quebrar, devolve a carroça (antes caía um barco de carvalho com baú). */
    @Override
    public Item asItem() {
        return VerdenWorldMod.CARGO_CART;
    }
}
