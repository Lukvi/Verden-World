package io.github.lukvi.verdenworld.item;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;

/** Chá de ervas: alimento leve que concede um breve efeito restaurador. */
public final class HerbalTeaItem extends Item {
    public HerbalTeaItem(Settings settings) {
        super(settings.food(new FoodComponent.Builder()
                .nutrition(4)
                .saturationModifier(0.6F)
                .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 80, 0), 1.0F)
                .build()));
    }
}
