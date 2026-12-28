package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.village.TradedItem;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.Merchant;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundEvent;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Mercador da caravana: parte do acampamento, vai até a estrada, volta e descansa. */
public final class CaravanMerchantEntity extends PathAwareEntity implements Merchant {
    private static final int CYCLE = 6000;
    private static final int LEG = 1200;
    private BlockPos camp;
    private PlayerEntity customer;
    private TradeOfferList offers;

    public CaravanMerchantEntity(EntityType<? extends CaravanMerchantEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (player.getStackInHand(hand).getItem() instanceof SpawnEggItem || !isAlive() || customer != null) {
            return super.interactMob(player, hand);
        }
        if (!getWorld().isClient) {
            // Abrir a banca de novo renova o estoque.
            offers = null;
            setCustomer(player);
            sendOffers(player, getDisplayName(), 1);
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public void setCustomer(PlayerEntity player) {
        customer = player;
    }

    @Override
    public PlayerEntity getCustomer() {
        return customer;
    }

    @Override
    public TradeOfferList getOffers() {
        if (offers == null) {
            offers = new TradeOfferList();
            offer(1, new ItemStack(Items.BREAD, 3), 16);
            offer(2, new ItemStack(Items.HONEY_BOTTLE), 8);
            offer(2, new ItemStack(Items.RED_CARPET, 4), 8);
            offer(3, new ItemStack(Items.LEATHER, 3), 8);
            offer(4, new ItemStack(Items.LANTERN, 2), 8);
            offer(5, new ItemStack(Items.LEAD, 2), 4);
            offer(12, new ItemStack(Items.SADDLE), 1);
        }
        return offers;
    }

    private void offer(int monter, ItemStack goods, int uses) {
        offers.add(new TradeOffer(new TradedItem(VerdenWorldMod.MONTER, monter), goods, uses, 0, 0.0F));
    }

    @Override
    public void setOffersFromServer(TradeOfferList list) {
        offers = list;
    }

    @Override
    public void trade(TradeOffer offer) {
        offer.use();
        playSound(SoundEvents.ENTITY_WANDERING_TRADER_YES, 1.0F, 1.0F);
    }

    @Override
    public void onSellingItem(ItemStack stack) { }

    @Override
    public int getExperience() {
        return 0;
    }

    @Override
    public void setExperienceFromServer(int experience) { }

    @Override
    public boolean isLeveledMerchant() {
        return false;
    }

    @Override
    public SoundEvent getYesSound() {
        return SoundEvents.ENTITY_WANDERING_TRADER_YES;
    }

    @Override
    public boolean isClient() {
        return getWorld().isClient;
    }

    /** Verdadeiro enquanto ainda falta caminho; os camelos usam isso para saber quando deitar. */
    public boolean isTravelling() {
        return !getNavigation().isIdle();
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (customer != null) {
            getNavigation().stop();
            if (!customer.isAlive() || squaredDistanceTo(customer) > 64) customer = null;
            return;
        }
        if (camp == null) camp = getBlockPos();
        if (age % 40 != 0) return;
        long phase = getWorld().getTime() % CYCLE;
        int x = camp.getX() + (phase < LEG ? 28 : 0);
        int z = camp.getZ();
        BlockPos target = phase < LEG
                ? new BlockPos(x, getWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z) : camp;
        if (getBlockPos().getSquaredDistance(target) > 6) {
            getNavigation().startMovingTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.75);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (camp != null) nbt.putLong("Camp", camp.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Camp")) camp = BlockPos.fromLong(nbt.getLong("Camp"));
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
