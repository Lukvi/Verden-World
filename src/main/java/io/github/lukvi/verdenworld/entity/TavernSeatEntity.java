package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

/** Entidade invisível e temporária que posiciona um jogador sobre uma banqueta própria. */
public final class TavernSeatEntity extends Entity {
    public TavernSeatEntity(EntityType<? extends TavernSeatEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
        setInvisible(true);
        setInvulnerable(true);
        setSilent(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        var support = getWorld().getBlockState(getBlockPos());
        boolean supportedSeat = support.isOf(io.github.lukvi.verdenworld.VerdenWorldMod.TAVERN_STOOL)
                || support.isOf(io.github.lukvi.verdenworld.VerdenWorldMod.VERDEN_BENCH);
        if (getPassengerList().isEmpty() || !supportedSeat) {
            discard();
        }
        setVelocity(0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) { }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) { }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) { }
}
