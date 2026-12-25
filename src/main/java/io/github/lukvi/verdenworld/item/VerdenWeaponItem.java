package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.util.math.Vec3d;

/** Arma com um jeito próprio de lutar. São ajustes de jogo, sem efeito mágico. */
public final class VerdenWeaponItem extends SwordItem {
    public enum Trait {
        /** Maça: atordoa, deixando o alvo lento por dois segundos. */
        CRUSHING,
        /** Adaga: golpe pelas costas causa mais dano. */
        BACKSTAB,
        /** Lança de caça: mais dano contra animais. */
        HUNTER
    }

    private final Trait trait;

    public VerdenWeaponItem(ToolMaterial material, Settings settings, Trait trait) {
        super(material, settings);
        this.trait = trait;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (trait == Trait.CRUSHING) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1), attacker);
        }
        return super.postHit(stack, target, attacker);
    }

    @Override
    public float getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource source) {
        if (trait == Trait.HUNTER && target instanceof AnimalEntity) return 4.0F;
        if (trait == Trait.BACKSTAB && target instanceof LivingEntity victim
                && source.getAttacker() instanceof LivingEntity attacker && isBehind(attacker, victim)) {
            return 4.0F;
        }
        return 0.0F;
    }

    private static boolean isBehind(LivingEntity attacker, LivingEntity victim) {
        Vec3d facing = Vec3d.fromPolar(0.0F, victim.getBodyYaw());
        Vec3d toAttacker = attacker.getPos().subtract(victim.getPos()).multiply(1.0D, 0.0D, 1.0D);
        return toAttacker.lengthSquared() > 1.0E-4 && facing.dotProduct(toAttacker.normalize()) < -0.5D;
    }
}
