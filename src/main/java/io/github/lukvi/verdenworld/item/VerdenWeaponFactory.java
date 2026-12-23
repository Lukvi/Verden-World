package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.EquipmentSlotGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAttributeModifiers;
import net.minecraft.util.Identifier;

/**
 * Armas iniciais de Verden. Dano e velocidade são valores de adaptação ao combate
 * do Minecraft, não dados oficiais do sistema de mesa.
 */
public final class VerdenWeaponFactory {
    private VerdenWeaponFactory() { }

    public static Item create(String id, double damageBonus, double attackSpeed, int durability) {
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(EntityAttributes.ATTACK_DAMAGE,
                        new EntityAttributeModifier(Identifier.of("verden_world", id + "_damage"),
                                damageBonus, EntityAttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(EntityAttributes.ATTACK_SPEED,
                        new EntityAttributeModifier(Identifier.of("verden_world", id + "_speed"),
                                attackSpeed, EntityAttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
        return new Item(new Item.Settings().maxDamage(durability).attributeModifiers(modifiers));
    }
}
