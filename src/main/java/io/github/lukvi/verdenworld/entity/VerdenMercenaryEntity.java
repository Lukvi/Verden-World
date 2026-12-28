package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Mercenário contratável: recebe em Mønters, acompanha o contratante por um dia de jogo e
 * enfrenta monstros. Preço e duração são valores de gameplay.
 */
public class VerdenMercenaryEntity extends PathAwareEntity implements RangedAttackMob {
    public static final int PRICE = 40;
    private static final long CONTRACT_TICKS = 24000L;

    private UUID employer;
    private long contractEnd;
    private boolean waiting;
    private int idleTicks;

    public VerdenMercenaryEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
    }

    /** Liga a criatura a um dono por um tempo (usado também pelas invocações). */
    protected void bind(UUID owner, long until) {
        employer = owner;
        contractEnd = until;
    }

    public UUID employer() {
        return employer;
    }

    private boolean isArcher() {
        return getType() == MedievalContent.MERCENARY_ARCHER;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, isArcher() ? new ProjectileAttackGoal(this, 1.0, 30, 15.0F)
                : new MeleeAttackGoal(this, 1.2, false));
        goalSelector.add(3, new FollowEmployerGoal());
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.6) {
            @Override
            public boolean canStart() {
                return employer == null && super.canStart();
            }
        });
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, HostileEntity.class, 10, true, false,
                mob -> !(mob instanceof CreeperEntity) && !(mob instanceof EndermanEntity)));
    }

    /** Mercenários contratáveis também têm classe e usam as habilidades dela; invocações não. */
    @Override
    protected void mobTick() {
        super.mobTick();
        if (getClass() != VerdenMercenaryEntity.class || age % 5 != 0) return;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !canSee(target)) return;
        io.github.lukvi.verdenworld.event.NpcCombatService.act(this, ResidentIdentity.generate(getUuid()),
                io.github.lukvi.verdenworld.core.NpcSheet.level(getUuid(), true), target, false, false);
    }

    /** Nunca ataca jogadores, nem por engano. */
    @Override
    public boolean canTarget(LivingEntity target) {
        return !(target instanceof PlayerEntity) && !(target instanceof VerdenMercenaryEntity)
                && super.canTarget(target);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (employer != null && source.getAttacker() instanceof PlayerEntity player
                && player.getUuid().equals(employer)) return false;
        return super.damage(source, amount);
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                 SpawnReason reason, @Nullable EntityData data) {
        equipStack(EquipmentSlot.MAINHAND, new ItemStack(isArcher() ? Items.BOW : Items.IRON_SWORD));
        setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
        setCustomName(Text.translatable(getType().getTranslationKey()));
        return super.initialize(world, difficulty, reason, data);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;
        if (employer == null) {
            if (!player.getAbilities().creativeMode && !pay(player)) {
                say(player, Text.translatable("message.verden_world.mercenary.price", PRICE));
                return ActionResult.SUCCESS;
            }
            employer = player.getUuid();
            contractEnd = getWorld().getTime() + CONTRACT_TICKS;
            say(player, Text.translatable("message.verden_world.mercenary.hired"));
        } else if (employer.equals(player.getUuid())) {
            waiting = !waiting;
            getNavigation().stop();
            say(player, Text.translatable(waiting ? "message.verden_world.mercenary.wait"
                    : "message.verden_world.mercenary.follow"));
        } else {
            say(player, Text.translatable("message.verden_world.mercenary.busy"));
        }
        return ActionResult.SUCCESS;
    }

    private static void say(PlayerEntity player, Text text) {
        player.sendMessage(text, true);
    }

    private static boolean pay(PlayerEntity player) {
        var inventory = player.getInventory();
        if (inventory.count(VerdenWorldMod.MONTER) < PRICE) return false;
        int left = PRICE;
        for (int slot = 0; slot < inventory.size() && left > 0; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isOf(VerdenWorldMod.MONTER)) continue;
            int taken = Math.min(left, stack.getCount());
            stack.decrement(taken);
            left -= taken;
        }
        inventory.markDirty();
        return true;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (employer != null) {
            if (getWorld().getTime() >= contractEnd) {
                PlayerEntity player = getWorld().getPlayerByUuid(employer);
                if (player != null) say(player, Text.translatable("message.verden_world.mercenary.ended"));
                employer = null;
                waiting = false;
            } else if (getTarget() == null && age % 40 == 0) {
                heal(1.0F);
            }
        } else if (++idleTicks > CONTRACT_TICKS && getWorld().getClosestPlayer(this, 32.0D) == null) {
            discard(); // segue viagem se ninguém o contratar
        }
    }

    @Override
    public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        ItemStack bow = getStackInHand(Hand.MAIN_HAND);
        PersistentProjectileEntity shot = ProjectileUtil.createArrowProjectile(this,
                new ItemStack(Items.ARROW), pullProgress, bow);
        double dx = target.getX() - getX();
        double dy = target.getBodyY(0.333) - shot.getY();
        double dz = target.getZ() - getZ();
        shot.setVelocity(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.6F, 6.0F);
        playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F);
        getWorld().spawnEntity(shot);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (employer != null) nbt.putUuid("verden_employer", employer);
        nbt.putLong("verden_contract_end", contractEnd);
        nbt.putBoolean("verden_waiting", waiting);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        employer = nbt.containsUuid("verden_employer") ? nbt.getUuid("verden_employer") : null;
        contractEnd = nbt.getLong("verden_contract_end");
        waiting = nbt.getBoolean("verden_waiting");
    }

    /** Acompanha quem contratou; se ficar muito para trás, alcança. */
    private final class FollowEmployerGoal extends Goal {
        private PlayerEntity player;

        FollowEmployerGoal() {
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (employer == null || waiting) return false;
            player = getWorld().getPlayerByUuid(employer);
            return player != null && !player.isSpectator() && squaredDistanceTo(player) > 36.0D;
        }

        @Override
        public boolean shouldContinue() {
            return employer != null && !waiting && player != null && player.isAlive()
                    && squaredDistanceTo(player) > 9.0D;
        }

        @Override
        public void tick() {
            getLookControl().lookAt(player, 10.0F, 30.0F);
            if (squaredDistanceTo(player) > 576.0D && player.isOnGround()
                    && getWorld().isSpaceEmpty(VerdenMercenaryEntity.this,
                            getBoundingBox().offset(player.getPos().subtract(getPos())))) {
                refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), getYaw(), getPitch());
                getNavigation().stop();
            } else if (age % 10 == 0) {
                getNavigation().startMovingTo(player, 1.25D);
            }
        }
    }
}
