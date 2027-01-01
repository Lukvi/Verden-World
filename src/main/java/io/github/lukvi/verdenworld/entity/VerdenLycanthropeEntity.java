package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * Licantropo inspirado nas descrições de Prelúdio e Agouro.
 * WolfEntity é usado somente como base técnica de navegação e seleção de alvos;
 * a aparência final é fornecida pelo modelo e textura próprios do mod.
 * A infecção é tratada por LycanthropyService: ferimentos transmitem a condição
 * e a transformação aguarda a lua cheia.
 */
public final class VerdenLycanthropeEntity extends WolfEntity implements Monster {
    public VerdenLycanthropeEntity(EntityType<? extends WolfEntity> type, World world) {
        super(type, world);
        setAttacking(true);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.add(2, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
    }

    /** A base de lobo não torna a criatura um lobo: ossos não a domesticam e carne não a alimenta. */
    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        return ActionResult.PASS;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    /** Some longe dos jogadores como outros monstros, para os encontros não se acumularem pelo mapa. */
    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return true;
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return true;
    }

    /** A fera dos Campos Malditos tem pele quase impenetrável: só a magia a fere de verdade. */
    @Override
    public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
        if (getCommandTags().contains(io.github.lukvi.verdenworld.event.TollService.CURSED)
                && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.WITCH_RESISTANT_TO)
                && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY))
            amount *= 0.25F;
        return super.damage(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && isAlive() && getHealth() < getMaxHealth()) {
            boolean night = getWorld().isNight();
            int interval = night ? 40 : 100;
            if (age % interval == 0) heal(night ? 2.0F : 1.0F);
        }
    }
}
