package io.github.lukvi.verdenworld.item;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Asas de ferro: peitoral com dois pares de asas; agachado no ar, o dono plana. */
public final class IronWingsItem extends ArmorItem {
    public IronWingsItem(Item.Settings settings) {
        super(ArmorMaterials.IRON, ArmorItem.Type.CHESTPLATE, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.verden_world.asas_de_ferro").formatted(Formatting.GRAY));
    }
}
