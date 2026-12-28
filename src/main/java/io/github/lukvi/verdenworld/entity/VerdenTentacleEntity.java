package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Tentáculo que brota do chão, açoita quem chega perto e murcha depois de um tempo. */
public class VerdenTentacleEntity extends HostileEntity {
    public VerdenTentacleEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 2;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (age > 500) {
            discard();
            return;
        }
        var target = getTarget();
        if (target != null && age % 30 == 0 && squaredDistanceTo(target) < 7.5D) {
            swingHand(Hand.MAIN_HAND);
            tryAttack(target);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // Carne negra queima depressa.
        if (source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE)) amount *= 2.0F;
        return super.damage(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void takeKnockback(double strength, double x, double z) { }
}
