package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Enfeite animado de rua (poste de lanternas ou varal). Fica parado onde foi colocado. */
public final class FlerinDecorEntity extends PathAwareEntity {
    public FlerinDecorEntity(EntityType<? extends FlerinDecorEntity> type, World world) {
        super(type, world);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
