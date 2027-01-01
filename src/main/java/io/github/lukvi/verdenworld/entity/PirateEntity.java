package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Pirata de Maariz: perambula pelo povoado e solta uma frase quando alguém puxa conversa. */
public final class PirateEntity extends PathAwareEntity {
    private static final String[] LINES = {
            "Guarde sua bolsa, forasteiro. Aqui ela muda de dono depressa.",
            "Dívida em Tortuga se cobra com lâmina, não com moeda.",
            "Se ouvir o canhão, não pergunte quem atirou.",
            "Em Barba D'Ouro o ouro brilha tanto que cega. É para ninguém ver de onde veio.",
            "Ninguém sabe quem morou primeiro em Norona. Eu é que não vou perguntar.",
            "Rum acabando é o único motim de que tenho medo.",
            "Descansar? Vá a Ilhabela. E durma de olho aberto mesmo assim.",
            "Tem um X riscado na areia de Norona. Outro em Ilhabela. Leve uma pá.",
            "No golfo enterraram o que não coube no navio.",
            "Quer dobrar suas moedas? Sodom tem um ringue. Quer perdê-las? Também."};
    private boolean wild;

    public PirateEntity(EntityType<? extends PirateEntity> type, World world) {
        super(type, world);
    }

    /** Os que o mod solta nos povoados não são salvos; reaparecem quando alguém volta. */
    public void setWild() {
        wild = true;
        setPositionTarget(getBlockPos(), 18);
    }

    public boolean isWild() {
        return wild;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new WanderAroundFarGoal(this, 0.6));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 7.0F));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || player.getStackInHand(hand).getItem() instanceof SpawnEggItem) {
            return super.interactMob(player, hand);
        }
        if (!getWorld().isClient) player.sendMessage(Text.literal(LINES[random.nextInt(LINES.length)]), true);
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean shouldSave() {
        return !wild;
    }
}
