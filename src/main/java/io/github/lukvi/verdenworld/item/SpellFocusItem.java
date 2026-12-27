package io.github.lukvi.verdenworld.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Cajado ou catalisador: o bônus vale enquanto estiver numa das mãos. */
public final class SpellFocusItem extends Item {
    private final String key;

    public SpellFocusItem(String key, Settings settings) {
        super(settings);
        this.key = key;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.verden_world.focus." + key).formatted(Formatting.GRAY));
    }
}
