package io.github.lukvi.verdenworld.item;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;

/** Pequena fábrica para refeições regionais; valores são balanceamento de gameplay Minecraft. */
public final class VerdenFoodFactory {
    private VerdenFoodFactory() { }

    public static Item create(int nutrition, float saturation) {
        FoodComponent food = new FoodComponent.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturation)
                .build();
        return new Item(new Item.Settings().food(food));
    }
}
