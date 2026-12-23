package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.world.World;

/**
 * Entidade própria da carroça. Mantém o inventário persistente e o suporte a guia de ChestBoatEntity
 * enquanto a física terrestre dedicada é desenvolvida.
 */
public final class VerdenCargoCartEntity extends ChestBoatEntity {
    public VerdenCargoCartEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(BoatEntity.Type.OAK);
    }
}