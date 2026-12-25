package io.github.lukvi.verdenworld.item;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

/**
 * Armas iniciais de Verden. Dano e velocidade são valores de adaptação ao combate
 * do Minecraft, não dados oficiais do sistema de mesa.
 */
public final class VerdenWeaponFactory {
    private VerdenWeaponFactory() { }

    public static Item create(String id, double damageBonus, double attackSpeed, int durability) {
        AttributeModifiersComponent modifiers = AttributeModifiersComponent.builder()
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                        new EntityAttributeModifier(Identifier.of("verden_world", id + "_damage"),
                                damageBonus, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.GENERIC_ATTACK_SPEED,
                        new EntityAttributeModifier(Identifier.of("verden_world", id + "_speed"),
                                attackSpeed, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .build();
        return new Item(new Item.Settings().maxDamage(durability).attributeModifiers(modifiers));
    }
}
