package io.github.lukvi.verdenworld.clothing;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.List;

/** Roupa vestível. Calor positivo aquece; negativo refresca. */
public final class ClothingItem extends ArmorItem {
    public final int warmth;

    ClothingItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings, int warmth) {
        super(material, type, settings);
        this.warmth = warmth;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> lines, TooltipType type) {
        lines.add(Text.literal(warmth > 0 ? "Aquece +" + warmth : "Refresca +" + (-warmth))
                .formatted(warmth > 0 ? Formatting.GOLD : Formatting.AQUA));
    }
}
