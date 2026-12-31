package io.github.lukvi.verdenworld.item;

import net.fabricmc.fabric.api.entity.event.v1.FabricElytraItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Asas de ferro: peitoral que voa como uma élitra e tem reservatório de gás. */
public final class IronWingsItem extends ArmorItem implements FabricElytraItem {
    public IronWingsItem(Item.Settings settings) {
        super(ArmorMaterials.IRON, ArmorItem.Type.CHESTPLATE, settings);
    }

    /** São de ferro: planar não as gasta. */
    @Override
    public boolean useCustomElytra(LivingEntity entity, ItemStack chestStack, boolean tickElytra) {
        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.verden_world.asas_de_ferro").formatted(Formatting.GRAY));
    }
}
