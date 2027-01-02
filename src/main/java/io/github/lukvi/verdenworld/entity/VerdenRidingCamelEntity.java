package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.CamelEntity;
import net.minecraft.world.World;

/** Camelo de montaria do jogador: controle, sela e dois lugares do camelo comum, com o modelo de Verden. */
public final class VerdenRidingCamelEntity extends CamelEntity {
    public VerdenRidingCamelEntity(EntityType<? extends CamelEntity> type, World world) {
        super(type, world);
    }
}
