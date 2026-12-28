package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Garra do Amálgama: a carne ainda viva devolve um pouco de vida a cada golpe carregado. */
public final class AmalgamClawItem extends SwordItem {
    public AmalgamClawItem(ToolMaterial material, Settings settings) {
        super(material, settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof PlayerEntity player && !player.getItemCooldownManager().isCoolingDown(this)) {
            player.heal(2.0F);
            player.getItemCooldownManager().set(this, 30);
        }
        return super.postHit(stack, target, attacker);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.verden_world.amalgam_claw").formatted(Formatting.GRAY));
    }
}
