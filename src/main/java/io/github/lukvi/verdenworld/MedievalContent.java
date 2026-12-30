package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.entity.VerdenArcherEntity;
import io.github.lukvi.verdenworld.entity.VerdenRaiderEntity;
import io.github.lukvi.verdenworld.event.MedievalEncounterService;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.recipe.Ingredient;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Equipamentos, mantimentos e inimigos de tema medieval. Valores são adaptações de gameplay. */
public final class MedievalContent {
    private static final List<Item> ITEMS = new ArrayList<>();

    public static final RegistryEntry<ArmorMaterial> KNIGHT_STEEL = Registry.registerReference(
            Registries.ARMOR_MATERIAL, VerdenWorldMod.id("knight"), new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 7,
                            ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
                    9, SoundEvents.ITEM_ARMOR_EQUIP_IRON, () -> Ingredient.ofItems(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(VerdenWorldMod.id("knight"))), 1.0F, 0.0F));

    public static final Item LONGSWORD = item("longsword", new SwordItem(ToolMaterials.IRON, new Item.Settings()
            .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 4, -2.8F))));
    public static final Item WAR_AXE = item("war_axe", new AxeItem(ToolMaterials.IRON, new Item.Settings()
            .attributeModifiers(AxeItem.createAttributeModifiers(ToolMaterials.IRON, 7.0F, -3.2F))));
    public static final Item WAR_MACE = item("war_mace", new io.github.lukvi.verdenworld.item.VerdenWeaponItem(ToolMaterials.IRON, new Item.Settings()
            .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 5, -3.1F)),
            io.github.lukvi.verdenworld.item.VerdenWeaponItem.Trait.CRUSHING));
    public static final Item HALBERD = item("halberd", new SwordItem(ToolMaterials.IRON, new Item.Settings()
            .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 6, -3.3F)
                    .with(net.minecraft.entity.attribute.EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
                            new net.minecraft.entity.attribute.EntityAttributeModifier(
                                    VerdenWorldMod.id("halberd_reach"), 1.0,
                                    net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE),
                            net.minecraft.component.type.AttributeModifierSlot.MAINHAND))));
    public static final Item THROWING_KNIFE = item("throwing_knife",
            new io.github.lukvi.verdenworld.item.ThrowingKnifeItem(new Item.Settings().maxCount(16)));
    public static final Item KNIGHT_HELMET = armor("knight_helmet", ArmorItem.Type.HELMET);
    public static final Item KNIGHT_CHESTPLATE = armor("knight_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final Item KNIGHT_LEGGINGS = armor("knight_leggings", ArmorItem.Type.LEGGINGS);
    public static final Item KNIGHT_BOOTS = armor("knight_boots", ArmorItem.Type.BOOTS);
    public static final Item CHEESE = food("cheese", 4, 0.5F);
    public static final Item MEAT_PIE = food("meat_pie", 9, 0.8F);
    public static final Item SMOKED_SAUSAGE = food("smoked_sausage", 6, 0.7F);
    public static final Item TROLL_BLOOD = item("troll_blood", new Item(new Item.Settings()));
    public static final Item GOLEM_CORE = item("golem_core", new Item(new Item.Settings()));
    public static final Item WOLF_FANG = item("wolf_fang", new Item(new Item.Settings()));
    public static final Item TROLL_TONIC = item("troll_tonic",
            new io.github.lukvi.verdenworld.item.TrollTonicItem(new Item.Settings().maxCount(16)));
    public static final Item WHETSTONE = item("whetstone",
            new io.github.lukvi.verdenworld.item.WhetstoneItem(new Item.Settings().maxDamage(12)));
    public static final Item HUNTER_AMULET = item("hunter_amulet",
            new io.github.lukvi.verdenworld.item.HunterAmuletItem(new Item.Settings().maxCount(1)));
    public static final Item TRIQUETRA = item("triquetra", new Item(new Item.Settings().maxCount(1)));
    public static final Item DRAGON_HEART = item("dragon_heart",
            new Item(new Item.Settings().maxCount(1).fireproof()));

    public static final EntityType<VerdenRaiderEntity> BANDIT = entity("bandit", EntityType.Builder
            .<VerdenRaiderEntity>create(VerdenRaiderEntity::new, SpawnGroup.MONSTER).dimensions(0.6F, 1.95F));
    public static final EntityType<VerdenArcherEntity> BANDIT_ARCHER = entity("bandit_archer", EntityType.Builder
            .<VerdenArcherEntity>create(VerdenArcherEntity::new, SpawnGroup.MONSTER).dimensions(0.6F, 1.95F));
    public static final EntityType<VerdenRaiderEntity> RENEGADE_KNIGHT = entity("renegade_knight", EntityType.Builder
            .<VerdenRaiderEntity>create(VerdenRaiderEntity::new, SpawnGroup.MONSTER).dimensions(0.6F, 1.95F));
    public static final EntityType<VerdenRaiderEntity> TROLL = entity("troll", EntityType.Builder
            .<VerdenRaiderEntity>create(VerdenRaiderEntity::new, SpawnGroup.MONSTER).dimensions(1.1F, 3.1F));

    public static final EntityType<VerdenRaiderEntity> BANDIT_CHIEF = entity("bandit_chief", EntityType.Builder
            .<VerdenRaiderEntity>create(VerdenRaiderEntity::new, SpawnGroup.MONSTER).dimensions(0.7F, 2.15F));
    public static final EntityType<VerdenRaiderEntity> STONE_GOLEM = entity("stone_golem", EntityType.Builder
            .<VerdenRaiderEntity>create(VerdenRaiderEntity::new, SpawnGroup.MONSTER).dimensions(1.3F, 2.8F));
    public static final EntityType<VerdenRaiderEntity> DIRE_WOLF = entity("dire_wolf", EntityType.Builder
            .<VerdenRaiderEntity>create(VerdenRaiderEntity::new, SpawnGroup.MONSTER).dimensions(0.9F, 1.1F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.SpellEffectEntity> SPELL_EFFECT =
            Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id("spell_effect"),
                    EntityType.Builder.<io.github.lukvi.verdenworld.entity.SpellEffectEntity>create(
                                    io.github.lukvi.verdenworld.entity.SpellEffectEntity::new, SpawnGroup.MISC)
                            .dimensions(0.3F, 0.3F).maxTrackingRange(8).trackingTickInterval(1)
                            .build("verden_world:spell_effect"));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenWarlockEntity> RENEGADE_WARLOCK =
            entity("renegade_warlock", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenWarlockEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenWarlockEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6F, 1.95F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenGuardianEntity> SEALED_GUARDIAN =
            entity("sealed_guardian", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenGuardianEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenGuardianEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.6F, 3.4F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenAmalgamEntity> AMALGAM =
            entity("amalgam", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenAmalgamEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenAmalgamEntity::new, SpawnGroup.MONSTER)
                    .dimensions(2.4F, 5.2F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenTentacleEntity> TENTACLE =
            entity("tentacle", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenTentacleEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenTentacleEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.8F, 2.4F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenRazorEntity> RAZOR =
            entity("razor", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenRazorEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenRazorEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.7F, 2.1F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSentinelEntity> SEAL_SENTINEL =
            entity("seal_sentinel", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenSentinelEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenSentinelEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.6F, 3.4F));
    public static final Item AMALGAM_CLAW = item("amalgam_claw", new io.github.lukvi.verdenworld.item.AmalgamClawItem(
            ToolMaterials.DIAMOND, new Item.Settings().fireproof()
            .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.DIAMOND, 5, -2.6F))));
    public static final Item MARIE_PRESILHA = item("marie_presilha", new io.github.lukvi.verdenworld.item.HeadFocusItem(
            "tooltip.verden_world.marie_presilha", new Item.Settings().maxCount(1)));
    public static final Item ASAS_DE_FERRO = item("asas_de_ferro", new io.github.lukvi.verdenworld.item.IronWingsItem(
            new Item.Settings().maxDamage(net.minecraft.item.ArmorItem.Type.CHESTPLATE.getMaxDamage(33))));
    public static final Item RAZOR_HAT = item("razor_hat", new io.github.lukvi.verdenworld.item.RazorHatItem(
            new Item.Settings().maxCount(1).fireproof()));
    public static final Item SEAL_BLADE = item("seal_blade", new io.github.lukvi.verdenworld.item.SealBladeItem(
            ToolMaterials.DIAMOND, new Item.Settings().fireproof()
            .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.DIAMOND, 4, -2.4F))));
    public static final Item AURA_ESSENCE = item("aura_essence",
            new io.github.lukvi.verdenworld.item.AuraEssenceItem(new Item.Settings().maxCount(16)));
    public static final EntityType<io.github.lukvi.verdenworld.entity.ThrowingKnifeEntity> KNIFE_ENTITY =
            entity("throwing_knife", EntityType.Builder
                    .<io.github.lukvi.verdenworld.entity.ThrowingKnifeEntity>create(
                            io.github.lukvi.verdenworld.entity.ThrowingKnifeEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25F, 0.25F).trackingTickInterval(10));

    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity> MERCENARY =
            entity("mercenary", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F));
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity> MERCENARY_ARCHER =
            entity("mercenary_archer", EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity>create(
                    io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F));

    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_GOLEM =
            summon("summon_golem", 0.9F, 2.0F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_MAGMA =
            summon("summon_magma", 0.9F, 2.0F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_ICEGOLEM =
            summon("summon_ice_golem", 0.9F, 2.0F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_TITAN =
            summon("summon_titan", 1.6F, 3.6F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_TROLL =
            summon("summon_troll", 1.0F, 2.8F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_WOLF =
            summon("summon_wolf", 0.8F, 0.9F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_SPECTRE =
            summon("summon_spectre", 0.6F, 1.95F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_DEMON =
            summon("summon_demon", 0.6F, 1.95F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_SUCCUBUS =
            summon("summon_succubus", 0.6F, 1.95F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_BONES =
            summon("summon_bones", 0.6F, 1.8F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_ILLUSION =
            summon("summon_illusion", 0.6F, 1.95F);
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> SUMMON_GOLEMITE =
            summon("summon_golemite", 0.5F, 0.9F);

    private static EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> summon(String path, float width,
                                                                                       float height) {
        return entity(path, EntityType.Builder.<io.github.lukvi.verdenworld.entity.VerdenSummonEntity>create(
                io.github.lukvi.verdenworld.entity.VerdenSummonEntity::new, SpawnGroup.MISC).dimensions(width, height));
    }

    private static void summonAttributes(EntityType<io.github.lukvi.verdenworld.entity.VerdenSummonEntity> type,
                                         double health, double speed, double damage, double knockbackResistance) {
        FabricDefaultAttributeRegistry.register(type, net.minecraft.entity.mob.MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, knockbackResistance)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0));
    }

    private MedievalContent() { }

    public static void register() {
        KingdomGear.register();
        attributes(BANDIT, 20.0, 0.30, 3.0, 0.0);
        attributes(BANDIT_ARCHER, 18.0, 0.28, 2.0, 0.0);
        attributes(RENEGADE_KNIGHT, 36.0, 0.25, 4.0, 0.3);
        attributes(TROLL, 90.0, 0.23, 10.0, 0.8);
        attributes(BANDIT_CHIEF, 60.0, 0.28, 6.0, 0.5);
        attributes(STONE_GOLEM, 80.0, 0.20, 9.0, 1.0);
        attributes(RENEGADE_WARLOCK, 30.0, 0.27, 2.0, 0.1);
        attributes(DIRE_WOLF, 22.0, 0.36, 4.0, 0.0);
        attributes(SEALED_GUARDIAN, 420.0, 0.27, 14.0, 1.0);
        // O Amálgama é colossal: o atributo de escala aumenta o modelo e a caixa de colisão juntos.
        FabricDefaultAttributeRegistry.register(AMALGAM, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 850.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_SCALE, 1.5)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0));
        attributes(TENTACLE, 18.0, 0.0, 5.0, 1.0);
        attributes(RAZOR, 460.0, 0.34, 13.0, 0.7);
        attributes(SEAL_SENTINEL, 440.0, 0.27, 14.0, 1.0);
        item("casthiel_seal", new io.github.lukvi.verdenworld.item.SpellFocusItem("casthiel_seal",
                new Item.Settings().maxCount(1)));
        for (var type : java.util.List.of(MERCENARY, MERCENARY_ARCHER)) {
            FabricDefaultAttributeRegistry.register(type, net.minecraft.entity.mob.MobEntity.createMobAttributes()
                    .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0)
                    .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0));
        }
        summonAttributes(SUMMON_GOLEM, 40.0, 0.24, 6.0, 0.6);
        summonAttributes(SUMMON_MAGMA, 44.0, 0.24, 7.0, 0.6);
        summonAttributes(SUMMON_ICEGOLEM, 40.0, 0.24, 6.0, 0.6);
        summonAttributes(SUMMON_TITAN, 160.0, 0.22, 14.0, 1.0);
        summonAttributes(SUMMON_TROLL, 80.0, 0.25, 9.0, 0.8);
        summonAttributes(SUMMON_WOLF, 22.0, 0.38, 4.0, 0.0);
        summonAttributes(SUMMON_SPECTRE, 34.0, 0.3, 7.0, 0.3);
        summonAttributes(SUMMON_DEMON, 30.0, 0.32, 6.0, 0.2);
        summonAttributes(SUMMON_SUCCUBUS, 28.0, 0.34, 5.0, 0.1);
        summonAttributes(SUMMON_BONES, 16.0, 0.3, 4.0, 0.0);
        summonAttributes(SUMMON_ILLUSION, 20.0, 0.3, 0.0, 0.0);
        summonAttributes(SUMMON_GOLEMITE, 14.0, 0.3, 3.0, 0.2);
        for (String focus : new String[] {"ember_staff", "glacial_staff", "storm_orb", "shadow_catalyst"})
            item(focus, new io.github.lukvi.verdenworld.item.SpellFocusItem(focus, new Item.Settings().maxCount(1)));
        egg("mercenary_spawn_egg", MERCENARY, 0x2F4F6F, 0xC9A24A);
        egg("mercenary_archer_spawn_egg", MERCENARY_ARCHER, 0x6F5A2F, 0x2F4F6F);
        egg("bandit_chief_spawn_egg", BANDIT_CHIEF, 0x3A2A20, 0xC9A24A);
        egg("stone_golem_spawn_egg", STONE_GOLEM, 0x77756C, 0x4F6B3A);
        egg("dire_wolf_spawn_egg", DIRE_WOLF, 0x4A4C55, 0xB8362E);
        egg("bandit_spawn_egg", BANDIT, 0x5A4630, 0x8C2F2F);
        egg("bandit_archer_spawn_egg", BANDIT_ARCHER, 0x3F5233, 0xC8A96A);
        egg("renegade_knight_spawn_egg", RENEGADE_KNIGHT, 0x6E747A, 0x3A1F4D);
        egg("renegade_warlock_spawn_egg", RENEGADE_WARLOCK, 0x34224A, 0x84ECFF);
        egg("troll_spawn_egg", TROLL, 0x5E7350, 0x2E3A28);
        Registry.register(Registries.ITEM_GROUP, VerdenWorldMod.id("medieval"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.verden_world.medieval"))
                .icon(() -> new ItemStack(LONGSWORD))
                .entries((context, entries) -> ITEMS.forEach(entries::add))
                .build());
        MedievalEncounterService.register();
        io.github.lukvi.verdenworld.event.DungeonService.register();
        io.github.lukvi.verdenworld.event.MentorService.register();
        io.github.lukvi.verdenworld.event.LegendService.register();
        io.github.lukvi.verdenworld.event.AcademyService.register();
        io.github.lukvi.verdenworld.event.DefenderService.register();
        io.github.lukvi.verdenworld.event.CreativeCatalog.register();
        io.github.lukvi.verdenworld.event.PlacedItemService.register();
        io.github.lukvi.verdenworld.event.MercenaryService.register();
    }

    public static Item item(String path, Item item) {
        ITEMS.add(item);
        return Registry.register(Registries.ITEM, VerdenWorldMod.id(path), item);
    }

    private static Item armor(String path, ArmorItem.Type type) {
        return item(path, new ArmorItem(KNIGHT_STEEL, type, new Item.Settings().maxDamage(type.getMaxDamage(20))));
    }

    private static Item food(String path, int nutrition, float saturation) {
        return item(path, new Item(new Item.Settings().food(new FoodComponent.Builder()
                .nutrition(nutrition).saturationModifier(saturation).build())));
    }

    private static <T extends net.minecraft.entity.Entity> EntityType<T> entity(String path, EntityType.Builder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id(path),
                builder.maxTrackingRange(48).build("verden_world:" + path));
    }

    private static void egg(String path, EntityType<? extends net.minecraft.entity.mob.MobEntity> type, int primary, int secondary) {
        item(path, new SpawnEggItem(type, primary, secondary, new Item.Settings()));
    }

    private static void attributes(EntityType<? extends HostileEntity> type, double health, double speed,
                                   double damage, double knockbackResistance) {
        FabricDefaultAttributeRegistry.register(type, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, knockbackResistance)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0));
    }
}
