package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShovelItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** O X na areia. Cavado com uma pá, paga em Mønters e só volta a valer três dias depois. */
public final class TreasureMarkEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> DUG =
            DataTracker.registerData(TreasureMarkEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final long REFILL = 72000L;
    private long dugAt;

    public TreasureMarkEntity(EntityType<? extends TreasureMarkEntity> type, World world) {
        super(type, world);
    }

    public boolean isDug() {
        return dataTracker.get(DUG);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(DUG, false);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        ItemStack tool = player.getStackInHand(hand);
        if (!(getWorld() instanceof ServerWorld world)) return ActionResult.SUCCESS;
        if (isDug()) {
            player.sendMessage(Text.literal("Só sobrou o buraco. Volte daqui a alguns dias."), true);
        } else if (!(tool.getItem() instanceof ShovelItem)) {
            player.sendMessage(Text.literal("Há algo enterrado aqui. Você precisa de uma pá."), true);
        } else {
            int coins = 8 + random.nextInt(13);
            player.giveItemStack(new ItemStack(VerdenWorldMod.MONTER, coins));
            dugAt = world.getTime();
            dataTracker.set(DUG, true);
            world.spawnParticles(ParticleTypes.POOF, getX(), getY() + 0.3, getZ(), 30, 0.5, 0.2, 0.5, 0.02);
            world.playSound(null, getBlockPos(), SoundEvents.ITEM_SHOVEL_FLATTEN, SoundCategory.BLOCKS, 1.0F, 0.8F);
            player.sendMessage(Text.literal("Tesouro! Você desenterrou " + coins + " Mønters."), false);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && age % 100 == 0 && isDug() && getWorld().getTime() - dugAt >= REFILL) {
            dataTracker.set(DUG, false);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Dug", isDug());
        nbt.putLong("DugAt", dugAt);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(DUG, nbt.getBoolean("Dug"));
        dugAt = nbt.getLong("DugAt");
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
