package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.entity.VerdenBoarEntity;
import io.github.lukvi.verdenworld.entity.VerdenDeerEntity;
import io.github.lukvi.verdenworld.item.HuntingHornItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Fauna própria (cervo e javali) e o que se faz com ela: carne, couro, galhada e presa.
 * São animais comuns de ambientação, não afirmações sobre o cânone dos livros.
 */
public final class FaunaContent {
    private static final List<Item> ITEMS = new ArrayList<>();

    public static final Item VENISON = food("venison", 3, 0.3F);
    public static final Item COOKED_VENISON = food("cooked_venison", 8, 0.8F);
    public static final Item BOAR_MEAT = food("boar_meat", 3, 0.3F);
    public static final Item COOKED_BOAR_MEAT = food("cooked_boar_meat", 8, 0.8F);
    public static final Item DEER_HIDE = item("deer_hide", new Item(new Item.Settings()));
    public static final Item ANTLER = item("antler", new Item(new Item.Settings()));
    public static final Item BOAR_TUSK = item("boar_tusk", new Item(new Item.Settings()));
    public static final Item HUNTING_HORN = item("hunting_horn",
            new HuntingHornItem(new Item.Settings().maxCount(1)));
    /** Lança: golpe mais lento que o da espada, com um bloco a mais de alcance. */
    public static final Item BOAR_SPEAR = item("boar_spear", new io.github.lukvi.verdenworld.item.VerdenWeaponItem(ToolMaterials.IRON,
            new Item.Settings().attributeModifiers(SwordItem
                    .createAttributeModifiers(ToolMaterials.IRON, 3, -2.8F)
                    .with(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
                            new EntityAttributeModifier(VerdenWorldMod.id("spear_reach"), 1.0,
                                    EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)),
            io.github.lukvi.verdenworld.item.VerdenWeaponItem.Trait.HUNTER));

    public static final EntityType<VerdenDeerEntity> DEER = entity("deer", EntityType.Builder
            .<VerdenDeerEntity>create(VerdenDeerEntity::new, SpawnGroup.CREATURE).dimensions(0.9F, 1.5F));
    public static final EntityType<VerdenBoarEntity> BOAR = entity("boar", EntityType.Builder
            .<VerdenBoarEntity>create(VerdenBoarEntity::new, SpawnGroup.CREATURE).dimensions(0.9F, 0.95F));

    private FaunaContent() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(DEER, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 14.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25));
        FabricDefaultAttributeRegistry.register(BOAR, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 18.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.3));
        item("deer_spawn_egg", new SpawnEggItem(DEER, 0x8A5A32, 0xE8D8B8, new Item.Settings()));
        item("boar_spawn_egg", new SpawnEggItem(BOAR, 0x4A382C, 0xD9CBB0, new Item.Settings()));
        Registry.register(Registries.ITEM_GROUP, VerdenWorldMod.id("hunting"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.verden_world.hunting"))
                .icon(() -> new ItemStack(ANTLER))
                .entries((context, entries) -> ITEMS.forEach(entries::add))
                .build());
    }

    private static Item item(String path, Item item) {
        ITEMS.add(item);
        return Registry.register(Registries.ITEM, VerdenWorldMod.id(path), item);
    }

    private static Item food(String path, int nutrition, float saturation) {
        return item(path, new Item(new Item.Settings().food(new FoodComponent.Builder()
                .nutrition(nutrition).saturationModifier(saturation).build())));
    }

    private static <T extends net.minecraft.entity.Entity> EntityType<T> entity(String path, EntityType.Builder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id(path),
                builder.maxTrackingRange(10).build("verden_world:" + path));
    }
}
