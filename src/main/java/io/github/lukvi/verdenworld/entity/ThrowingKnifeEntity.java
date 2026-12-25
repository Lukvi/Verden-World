package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.MedievalContent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** Faca em voo. Se errar e bater num bloco, pode ser recolhida. */
public final class ThrowingKnifeEntity extends ThrownItemEntity {
    public ThrowingKnifeEntity(EntityType<? extends ThrowingKnifeEntity> type, World world) {
        super(type, world);
    }

    public ThrowingKnifeEntity(World world, LivingEntity owner) {
        super(MedievalContent.KNIFE_ENTITY, owner, world);
    }

    @Override
    protected Item getDefaultItem() {
        return MedievalContent.THROWING_KNIFE;
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        hit.getEntity().damage(getDamageSources().thrown(this, getOwner()), 5.0F);
    }

    @Override
    protected void onBlockHit(BlockHitResult hit) {
        super.onBlockHit(hit);
        // No criativo a faca não é gasta, então também não cai no chão.
        if (!getWorld().isClient && !(getOwner() instanceof PlayerEntity player && player.isCreative())) {
            dropItem(getDefaultItem());
        }
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!getWorld().isClient) discard();
    }
}
