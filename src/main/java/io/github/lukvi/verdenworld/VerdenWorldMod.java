package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.event.CommunityRequestService;
import io.github.lukvi.verdenworld.event.CharacterSheetService;
import io.github.lukvi.verdenworld.event.AbilityService;
import io.github.lukvi.verdenworld.event.WeaponCombatService;
import io.github.lukvi.verdenworld.event.DodgeService;
import io.github.lukvi.verdenworld.event.ShieldParryService;
import io.github.lukvi.verdenworld.event.EnemyCombatService;
import io.github.lukvi.verdenworld.event.PlayerCombatSkillEvents;
import io.github.lukvi.verdenworld.event.ResidentSpawnService;
import io.github.lukvi.verdenworld.event.ResidentRoutineService;
import io.github.lukvi.verdenworld.event.ResidentPopulationService;
import io.github.lukvi.verdenworld.event.ResidentTransportService;
import io.github.lukvi.verdenworld.event.RegionalEconomyService;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.entity.VerdenMagicProjectileEntity;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import io.github.lukvi.verdenworld.item.VerdenCalendarItem;
import io.github.lukvi.verdenworld.item.VerdenMapItem;
import io.github.lukvi.verdenworld.item.GrimoireItem;
import io.github.lukvi.verdenworld.item.KnowledgePageItem;
import io.github.lukvi.verdenworld.item.LoreRecordItem;
import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import io.github.lukvi.verdenworld.entity.VerdenPassengerCarriageEntity;
import io.github.lukvi.verdenworld.entity.VerdenSailingBoatEntity;
import io.github.lukvi.verdenworld.entity.VerdenMerchantShipEntity;
import io.github.lukvi.verdenworld.item.CargoCartItem;
import io.github.lukvi.verdenworld.item.VerdenWeaponFactory;
import io.github.lukvi.verdenworld.item.VerdenFoodFactory;
import io.github.lukvi.verdenworld.item.FishingBaitItem;
import io.github.lukvi.verdenworld.item.HerbalBundleItem;
import io.github.lukvi.verdenworld.item.RoughClothItem;
import io.github.lukvi.verdenworld.item.HerbalTeaItem;
import io.github.lukvi.verdenworld.item.TravelerRopeItem;
import io.github.lukvi.verdenworld.item.DeployableUtilityItem;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetSubmitPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetOpenPayload;
import io.github.lukvi.verdenworld.network.VerdenRequestPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityStatePayload;
import io.github.lukvi.verdenworld.network.VerdenCombatActionPayload;
import io.github.lukvi.verdenworld.world.VerdenBiomeSource;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.block.Blocks;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.item.Items;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.util.ActionResult;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Verden-World: o continente de Verden em escala 1:1. Mod independente (não depende de nenhum outro projeto Verden). */
public class VerdenWorldMod implements ModInitializer {
    public static final String ID = "verden_world";
    public static final Logger LOG = LoggerFactory.getLogger(ID);
    public static final Item CALENDAR = new VerdenCalendarItem(new Item.Settings().maxCount(1));
    public static final Item WORLD_MAP = new VerdenMapItem(new Item.Settings().maxCount(1));
    public static final Item GRIMOIRE = new GrimoireItem(new Item.Settings().maxCount(1));
    public static final Item PAGE_LIGHT_RAY = new KnowledgePageItem(
            "feiticeiro.feiticeiro_evocador.raio_de_luz", new Item.Settings().maxCount(16));
    public static final Item PAGE_FIREBALL = new KnowledgePageItem(
            "mago.mago_vulcanico.bola_de_fogo", new Item.Settings().maxCount(16));
    public static final Item CASHTIEL_TABLET_FIRST = new LoreRecordItem(
            "casthiel_tablet_first", new Item.Settings().maxCount(1));
    public static final Item CASHTIEL_TABLET_SECOND = new LoreRecordItem(
            "casthiel_tablet_second", new Item.Settings().maxCount(1));
    public static final Item CARGO_CART = new CargoCartItem(new Item.Settings().maxCount(1));
    public static final Item ARCANE_SHARD = new Item(new Item.Settings());
    public static final Item WATCHMAN_SHIELD = new ShieldItem(new Item.Settings().maxDamage(420));
    public static final Item ASHEN_BUCKLER = new ShieldItem(new Item.Settings().maxDamage(260));
    public static final Item VERDEN_GUARD_SWORD = VerdenWeaponFactory.create("verden_guard_sword", 5, -2.4, 420);
    public static final Item TRAVELER_DAGGER = VerdenWeaponFactory.create("traveler_dagger", 3, -1.6, 260);
    public static final Item ASH_SPEAR = VerdenWeaponFactory.create("ash_spear", 4, -2.8, 360);
    public static final Item RUNE_STAFF = VerdenWeaponFactory.create("rune_staff", 2, -1.2, 300);
    public static final Item SMITH_HAMMER = VerdenWeaponFactory.create("smith_hammer", 6, -3.1, 500);
    // Refeições regionais: conteúdo de culinária da adaptação Minecraft.
    public static final Item FARMER_STEW = VerdenFoodFactory.create(8, 0.8f);
    public static final Item HERB_ROASTED_FISH = VerdenFoodFactory.create(7, 0.8f);
    public static final Item HONEY_OAT_BREAD = VerdenFoodFactory.create(6, 0.7f);
    public static final Item WILD_BERRY_TART = VerdenFoodFactory.create(6, 0.6f);
    public static final Item MUSHROOM_STEW = VerdenFoodFactory.create(8, 0.8f);
    public static final Item ROASTED_ROOTS = VerdenFoodFactory.create(7, 0.7f);
    public static final Item SMOKED_TROUT = VerdenFoodFactory.create(7, 0.8f);
    public static final Item APPLE_PRESERVES = VerdenFoodFactory.create(5, 0.6f);
    public static final Item BERRY_JUICE = VerdenFoodFactory.create(5, 0.6f);
    public static final Item OAT_COOKIES = VerdenFoodFactory.create(4, 0.5f);
    public static final Item CHEESE_TOAST = VerdenFoodFactory.create(6, 0.7f);
    public static final Item HONEYED_CARROTS = VerdenFoodFactory.create(6, 0.7f);
    public static final Item PUMPKIN_SOUP = VerdenFoodFactory.create(8, 0.8f);
    public static final Item DRIED_BERRIES = VerdenFoodFactory.create(4, 0.5f);
    public static final Item LINEN_BANDAGE = new io.github.lukvi.verdenworld.item.HealingSupplyItem(new Item.Settings().maxCount(16));
    public static final Item HERBAL_BUNDLE = new HerbalBundleItem(new Item.Settings().maxCount(16));
    public static final Item ROUGH_CLOTH = new RoughClothItem(new Item.Settings().maxCount(32));
    public static final Item LEATHER_POUCH = new Item(new Item.Settings());
    public static final Item CHARCOAL_POUCH = new Item(new Item.Settings());
    public static final Item CAMPFIRE_KIT = new DeployableUtilityItem(Blocks.CAMPFIRE, new Item.Settings().maxCount(16));
    public static final Item FISHING_BAIT = new FishingBaitItem(new Item.Settings().maxCount(32), 1200, 0);
    public static final Item REPAIR_KIT = new io.github.lukvi.verdenworld.item.RepairKitItem(new Item.Settings().maxCount(16));
    public static final Item BLANK_PARCHMENT = new Item(new Item.Settings());
    public static final Item LAMP_OIL = new Item(new Item.Settings());
    public static final Item HERB_TEA = new HerbalTeaItem(new Item.Settings().maxCount(16));
    public static final Item FISH_CHOWDER = VerdenFoodFactory.create(8, 0.8f);
    public static final Item BERRY_PORRIDGE = VerdenFoodFactory.create(6, 0.7f);
    public static final Item TRAVELER_ROPE = new TravelerRopeItem(new Item.Settings().maxCount(16));
    public static final Item TRAIL_MARKER = new DeployableUtilityItem(Blocks.LANTERN, new Item.Settings().maxCount(16));
    public static final Item MAP_CASE = new Item(new Item.Settings().maxCount(1));
    public static final Item HUNTER_KNIFE = VerdenWeaponFactory.create("hunter_knife", 4, -2.0, 320);
    public static final Item WOODCUTTER_AXE = VerdenWeaponFactory.create("woodcutter_axe", 5, -3.0, 480);
    public static final Item GUARD_SPEAR = VerdenWeaponFactory.create("guard_spear", 4.5, -2.6, 400);
    public static final Item HERBAL_COMPRESS = new io.github.lukvi.verdenworld.item.HealingSupplyItem(
            new Item.Settings().maxCount(16), 8.0F);
    public static final Item FIELD_REPAIR_KIT = new io.github.lukvi.verdenworld.item.RepairKitItem(
            new Item.Settings().maxCount(16), 160);
    public static final Item BAIT_BOX = new FishingBaitItem(new Item.Settings().maxCount(16), 3600, 1);
    public static final Item FIELD_RATIONS = VerdenFoodFactory.create(8, 0.8f);
    public static final Item ROOT_VEGETABLE_PIE = VerdenFoodFactory.create(8, 0.8f);
    public static final Item TRAVELERS_TEA = VerdenFoodFactory.create(5, 0.6f);
    public static final Item HEALING_BALM = new io.github.lukvi.verdenworld.item.HealingSupplyItem(
            new Item.Settings().maxCount(16), 6.0F);

    public static final Item SHORTSWORD = VerdenWeaponFactory.create("shortsword", 3.5, -2.2, 340);
    public static final Item LONGSWORD = VerdenWeaponFactory.create("longsword", 5.5, -2.7, 520);
    public static final Item MACE = VerdenWeaponFactory.create("mace", 6.5, -3.2, 480);
    public static final Item WAR_HAMMER = VerdenWeaponFactory.create("war_hammer", 7, -3.3, 560);
    public static final Item BATTLEAXE = VerdenWeaponFactory.create("battleaxe", 6, -3.1, 520);
    public static final Item HAND_AXE = VerdenWeaponFactory.create("hand_axe", 4.5, -2.8, 380);
    public static final Item HALBERD = VerdenWeaponFactory.create("halberd", 6, -3, 520);
    public static final Item PIKE = VerdenWeaponFactory.create("pike", 5, -3.2, 460);
    public static final Item RAPIER = VerdenWeaponFactory.create("rapier", 3.5, -1.8, 360);
    public static final Item SABRE = VerdenWeaponFactory.create("sabre", 4, -2, 390);
    public static final Item FLAIL = VerdenWeaponFactory.create("flail", 6, -3, 460);
    public static final Item BLACK_STEEL_DAGGER = VerdenWeaponFactory.create("black_steel_dagger", 4, -1.7, 300);
    public static final Item TRAVELER_HOOD = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.LEATHER, net.minecraft.item.ArmorItem.Type.HELMET, new Item.Settings());
    public static final Item TRAVELER_TUNIC = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.LEATHER, net.minecraft.item.ArmorItem.Type.CHESTPLATE, new Item.Settings());
    public static final Item TRAVELER_TROUSERS = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.LEATHER, net.minecraft.item.ArmorItem.Type.LEGGINGS, new Item.Settings());
    public static final Item TRAVELER_BOOTS = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.LEATHER, net.minecraft.item.ArmorItem.Type.BOOTS, new Item.Settings());
    public static final Item GUARD_COIF = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.CHAIN, net.minecraft.item.ArmorItem.Type.HELMET, new Item.Settings());
    public static final Item GUARD_HAUBERK = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.CHAIN, net.minecraft.item.ArmorItem.Type.CHESTPLATE, new Item.Settings());
    public static final Item GUARD_CHAUSSES = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.CHAIN, net.minecraft.item.ArmorItem.Type.LEGGINGS, new Item.Settings());
    public static final Item GUARD_GREAVES = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.CHAIN, net.minecraft.item.ArmorItem.Type.BOOTS, new Item.Settings());
    public static final Item KNIGHT_HELM = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.IRON, net.minecraft.item.ArmorItem.Type.HELMET, new Item.Settings());
    public static final Item KNIGHT_CUIRASS = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.IRON, net.minecraft.item.ArmorItem.Type.CHESTPLATE, new Item.Settings());
    public static final Item KNIGHT_GREAVES = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.IRON, net.minecraft.item.ArmorItem.Type.LEGGINGS, new Item.Settings());
    public static final Item KNIGHT_SABATONS = new net.minecraft.item.ArmorItem(net.minecraft.item.ArmorMaterials.IRON, net.minecraft.item.ArmorItem.Type.BOOTS, new Item.Settings());
    public static final Item PAGE_LIGHT_RAY_ARCANE = new KnowledgePageItem("mago.mago_arcano.raio_de_luz", new Item.Settings().maxCount(16));
    public static final Item PAGE_DARK_FLAMES = new KnowledgePageItem("bruxo.bruxo_controlador.chamas_negras", new Item.Settings().maxCount(16));
    public static final Item PAGE_ELEMENTAL_MAGIC = new KnowledgePageItem("xama.xama_elemental.magia_elemental", new Item.Settings().maxCount(16));
    public static final Item PAGE_WINDY_FIST = new KnowledgePageItem("monge.monge_espiritual.punho_ventoso", new Item.Settings().maxCount(16));
    public static final Item PAGE_OFFENSIVE_NATURE = new KnowledgePageItem("druida.druida_verdeal.natureza_ofensiva", new Item.Settings().maxCount(16));
    public static final Item PAGE_EARTH_CONTROL = new KnowledgePageItem("druida.druida_verdeal.controle_da_terra", new Item.Settings().maxCount(16));
    public static final Item PAGE_VITAL_ASSAULT = new KnowledgePageItem("feiticeiro.feiticeiro_runico.assalto_vital", new Item.Settings().maxCount(16));
    public static final Item PAGE_LIFE_DRAIN = new KnowledgePageItem("bruxo.bruxo_necromante.dreno_vital", new Item.Settings().maxCount(16));
    public static final Item PAGE_SOUL_STEAL = new KnowledgePageItem("bruxo.bruxo_ceifador.roubo_de_alma", new Item.Settings().maxCount(16));
    public static final Item PAGE_SHADOW_MAGIC = new KnowledgePageItem("sacerdote.sacerdote_sombrio.magia", new Item.Settings().maxCount(16));
    public static final Item PAGE_DARK_PRIEST_HEALING = new KnowledgePageItem("sacerdote.sacerdote_sombrio.cura", new Item.Settings().maxCount(16));
    public static final Item PAGE_GREEN_HEALING = new KnowledgePageItem("druida.druida_verdeal.cura_verdeal", new Item.Settings().maxCount(16));
    public static final Item PAGE_BARD_BANJO_NOTES = new KnowledgePageItem("bardo.bardo_banjista.notas_ofensivas", new Item.Settings().maxCount(16));
    public static final Item PAGE_BARD_FLUTE_NOTES = new KnowledgePageItem("bardo.bardo_flautista.notas_ofensivas", new Item.Settings().maxCount(16));
    public static final Item PAGE_STORM_DRUMS = new KnowledgePageItem("bardo.bardo_tamborista.tambores_tempestuosos", new Item.Settings().maxCount(16));
    public static final Item PAGE_LIGHT_PRIEST_ATTACKS = new KnowledgePageItem("sacerdote.sacerdote_da_luz.ataques", new Item.Settings().maxCount(16));
    public static final Item PAGE_PURIFYING_PRIEST_ATTACKS = new KnowledgePageItem("sacerdote.sacerdote_purificante.ataques", new Item.Settings().maxCount(16));
    public static final Item FERTICILIOS_POTION = new io.github.lukvi.verdenworld.item.HealingSupplyItem(new Item.Settings().maxCount(8), 12.0F);
    public static final Item ENCHANTED_NOTEBOOK = new LoreRecordItem("enchanted_notebook", new Item.Settings().maxCount(1));
    public static final Item RISHNUU_GRIMOIRE = new LoreRecordItem("rishnuu_grimoire", new Item.Settings().maxCount(1));
    public static final Item CASTHIEL_RELIC_HEART = new LoreRecordItem("casthiel_relic_heart", new Item.Settings().maxCount(1));
    public static final Item SILVER_HEART_PENDANT = new LoreRecordItem("silver_heart_pendant", new Item.Settings().maxCount(1));
    public static final Item VIRTUOSA_RECORD = new LoreRecordItem("virtuosa_record", new Item.Settings().maxCount(1));
    public static final Item LUMINA_RECORD = new LoreRecordItem("lumina_record", new Item.Settings().maxCount(1));
    public static final Item VINDHEED_MANUSCRIPT = new LoreRecordItem("vindheed_manuscript", new Item.Settings().maxCount(1));
    public static final Item KONGE_SEALED_LETTER = new LoreRecordItem("konge_sealed_letter", new Item.Settings().maxCount(1));

    public static final EntityType<VerdenLycanthropeEntity> LYCANTHROPE = EntityType.Builder
            .create(VerdenLycanthropeEntity::new, SpawnGroup.MONSTER)
            .dimensions(0.85F, 2.25F).maxTrackingRange(10).trackingTickInterval(2)
            .build("verden_world:lycanthrope");
    public static final Item LYCANTHROPE_SPAWN_EGG = new net.minecraft.item.SpawnEggItem(
            LYCANTHROPE, 0x3B302D, 0xB49A82, new Item.Settings());


    public static final ItemGroup VERDEN_GROUP = FabricItemGroup.builder()
            .displayName(Text.translatable("itemGroup.verden_world.verden"))
            .icon(() -> new ItemStack(WORLD_MAP))
            .entries((context, entries) -> {
                entries.add(WORLD_MAP);
                entries.add(GRIMOIRE);
                entries.add(PAGE_LIGHT_RAY);
                entries.add(PAGE_FIREBALL);
                entries.add(CASHTIEL_TABLET_FIRST);
                entries.add(CASHTIEL_TABLET_SECOND);
                entries.add(CALENDAR);
                entries.add(CARGO_CART);
                entries.add(ARCANE_SHARD);
                entries.add(WATCHMAN_SHIELD);
                entries.add(ASHEN_BUCKLER);
                entries.add(LYCANTHROPE_SPAWN_EGG);
                entries.add(VERDEN_GUARD_SWORD);
                entries.add(TRAVELER_DAGGER);
                entries.add(ASH_SPEAR);
                entries.add(RUNE_STAFF);
                entries.add(SMITH_HAMMER);
                entries.add(FARMER_STEW);
                entries.add(HERB_ROASTED_FISH);
                entries.add(HONEY_OAT_BREAD);
                entries.add(WILD_BERRY_TART);
                entries.add(MUSHROOM_STEW);
                entries.add(ROASTED_ROOTS);
                entries.add(SMOKED_TROUT);
                entries.add(APPLE_PRESERVES);
                entries.add(BERRY_JUICE);
                entries.add(OAT_COOKIES);
                entries.add(CHEESE_TOAST);
                entries.add(HONEYED_CARROTS);
                entries.add(PUMPKIN_SOUP);
                entries.add(DRIED_BERRIES);
                entries.add(LINEN_BANDAGE);
                entries.add(HERBAL_BUNDLE);
                entries.add(ROUGH_CLOTH);
                entries.add(LEATHER_POUCH);
                entries.add(CHARCOAL_POUCH);
                entries.add(CAMPFIRE_KIT);
                entries.add(FISHING_BAIT);
                entries.add(REPAIR_KIT);
                entries.add(BLANK_PARCHMENT);
                entries.add(LAMP_OIL);
                entries.add(HERB_TEA);
                entries.add(FISH_CHOWDER);
                entries.add(BERRY_PORRIDGE);
                entries.add(TRAVELER_ROPE);
                entries.add(TRAIL_MARKER);
                entries.add(MAP_CASE);
                entries.add(HUNTER_KNIFE);
                entries.add(WOODCUTTER_AXE);
                entries.add(GUARD_SPEAR);
                entries.add(HERBAL_COMPRESS);
                entries.add(FIELD_REPAIR_KIT);
                entries.add(BAIT_BOX);
                entries.add(FIELD_RATIONS);
                entries.add(ROOT_VEGETABLE_PIE);
                entries.add(TRAVELERS_TEA);
                entries.add(HEALING_BALM);
                entries.add(FERTICILIOS_POTION);
                entries.add(KONGE_SEALED_LETTER);
                entries.add(VINDHEED_MANUSCRIPT);
                entries.add(LUMINA_RECORD);
                entries.add(VIRTUOSA_RECORD);
                entries.add(SILVER_HEART_PENDANT);
                entries.add(CASTHIEL_RELIC_HEART);
                entries.add(RISHNUU_GRIMOIRE);
                entries.add(ENCHANTED_NOTEBOOK);
                entries.add(PAGE_PURIFYING_PRIEST_ATTACKS);
                entries.add(PAGE_LIGHT_PRIEST_ATTACKS);
                entries.add(PAGE_STORM_DRUMS);
                entries.add(PAGE_BARD_FLUTE_NOTES);
                entries.add(PAGE_BARD_BANJO_NOTES);
                entries.add(PAGE_GREEN_HEALING);
                entries.add(PAGE_DARK_PRIEST_HEALING);
                entries.add(PAGE_SHADOW_MAGIC);
                entries.add(PAGE_SOUL_STEAL);
                entries.add(PAGE_LIFE_DRAIN);
                entries.add(PAGE_VITAL_ASSAULT);
                entries.add(PAGE_EARTH_CONTROL);
                entries.add(PAGE_OFFENSIVE_NATURE);
                entries.add(PAGE_WINDY_FIST);
                entries.add(PAGE_ELEMENTAL_MAGIC);
                entries.add(PAGE_DARK_FLAMES);
                entries.add(PAGE_LIGHT_RAY_ARCANE);
                entries.add(KNIGHT_SABATONS);
                entries.add(KNIGHT_GREAVES);
                entries.add(KNIGHT_CUIRASS);
                entries.add(KNIGHT_HELM);
                entries.add(GUARD_GREAVES);
                entries.add(GUARD_CHAUSSES);
                entries.add(GUARD_HAUBERK);
                entries.add(GUARD_COIF);
                entries.add(TRAVELER_BOOTS);
                entries.add(TRAVELER_TROUSERS);
                entries.add(TRAVELER_TUNIC);
                entries.add(TRAVELER_HOOD);
                entries.add(BLACK_STEEL_DAGGER);
                entries.add(FLAIL);
                entries.add(SABRE);
                entries.add(RAPIER);
                entries.add(PIKE);
                entries.add(HALBERD);
                entries.add(HAND_AXE);
                entries.add(BATTLEAXE);
                entries.add(WAR_HAMMER);
                entries.add(MACE);
                entries.add(LONGSWORD);
                entries.add(SHORTSWORD);

            }).build();
    public static final EntityType<VerdenCargoCartEntity> CARGO_CART_ENTITY = EntityType.Builder
            .create(VerdenCargoCartEntity::new, SpawnGroup.MISC)
            .dimensions(1.8F, 0.8F).maxTrackingRange(10).trackingTickInterval(3)
            .build("verden_world:cargo_cart");
    public static final EntityType<VerdenPassengerCarriageEntity> PASSENGER_CARRIAGE_ENTITY = EntityType.Builder
            .create(VerdenPassengerCarriageEntity::new, SpawnGroup.MISC)
            .dimensions(2.8F, 1.8F).maxTrackingRange(12).trackingTickInterval(3)
            .build("verden_world:passenger_carriage");
    public static final EntityType<VerdenSailingBoatEntity> SAILING_BOAT_ENTITY = EntityType.Builder
            .create(VerdenSailingBoatEntity::new, SpawnGroup.MISC)
            .dimensions(1.8F, 1.0F).maxTrackingRange(16).trackingTickInterval(3)
            .build("verden_world:sailing_boat");
    public static final EntityType<VerdenMerchantShipEntity> MERCHANT_SHIP_ENTITY = EntityType.Builder
            .create(VerdenMerchantShipEntity::new, SpawnGroup.MISC)
            .dimensions(4.6F, 2.2F).maxTrackingRange(24).trackingTickInterval(3)
            .build("verden_world:merchant_ship");
    public static final EntityType<VerdenMagicProjectileEntity> MAGIC_PROJECTILE = EntityType.Builder
            .create(VerdenMagicProjectileEntity::new, SpawnGroup.MISC)
            .dimensions(0.25F, 0.25F).maxTrackingRange(64).trackingTickInterval(1)
            .build("verden_world:magic_projectile");
    public static final EntityType<VerdenResidentEntity> RESIDENT = EntityType.Builder
            .create(VerdenResidentEntity::new, SpawnGroup.CREATURE)
            .dimensions(0.6F, 1.95F).maxTrackingRange(48).trackingTickInterval(2)
            .build("verden_world:resident");
    private static VerdenTerrain terrain;
    private static RpgCanon rpgCanon;

    public static synchronized VerdenTerrain terrain() {
        if (terrain == null) {
            try { terrain = VerdenTerrain.loadFromClasspath(); }
            catch (Exception e) { throw new IllegalStateException("Falha ao carregar os mapas do Verden", e); }
        }
        return terrain;
    }

    public static synchronized RpgCanon rpgCanon() {
        if (rpgCanon == null) rpgCanon = RpgCanon.load();
        return rpgCanon;
    }

    public static Identifier id(String path) { return Identifier.of(ID, path); }

    @Override
    public void onInitialize() {
        Registry.register(Registries.CHUNK_GENERATOR, id("continent"), VerdenChunkGenerator.CODEC);
        Registry.register(Registries.BIOME_SOURCE, id("continent"), VerdenBiomeSource.CODEC);
        Registry.register(Registries.ITEM, id("calendar"), CALENDAR);
        Registry.register(Registries.ITEM, id("world_map"), WORLD_MAP);
        Registry.register(Registries.ITEM, id("grimoire"), GRIMOIRE);
        Registry.register(Registries.ITEM, id("knowledge_page_light_ray"), PAGE_LIGHT_RAY);
        Registry.register(Registries.ITEM, id("knowledge_page_fireball"), PAGE_FIREBALL);
        Registry.register(Registries.ITEM, id("casthiel_tablet_first"), CASHTIEL_TABLET_FIRST);
        Registry.register(Registries.ITEM, id("casthiel_tablet_second"), CASHTIEL_TABLET_SECOND);
        Registry.register(Registries.ITEM_GROUP, id("verden"), VERDEN_GROUP);
        Registry.register(Registries.ITEM, id("cargo_cart"), CARGO_CART);
        Registry.register(Registries.ITEM, id("arcane_shard"), ARCANE_SHARD);
        Registry.register(Registries.ITEM, id("watchman_shield"), WATCHMAN_SHIELD);
        Registry.register(Registries.ITEM, id("ashen_buckler"), ASHEN_BUCKLER);
        Registry.register(Registries.ITEM, id("lycanthrope_spawn_egg"), LYCANTHROPE_SPAWN_EGG);
        Registry.register(Registries.ITEM, id("verden_guard_sword"), VERDEN_GUARD_SWORD);
        Registry.register(Registries.ITEM, id("traveler_dagger"), TRAVELER_DAGGER);
        Registry.register(Registries.ITEM, id("ash_spear"), ASH_SPEAR);
        Registry.register(Registries.ITEM, id("rune_staff"), RUNE_STAFF);
        Registry.register(Registries.ITEM, id("smith_hammer"), SMITH_HAMMER);
        Registry.register(Registries.ITEM, id("farmer_stew"), FARMER_STEW);
        Registry.register(Registries.ITEM, id("herb_roasted_fish"), HERB_ROASTED_FISH);
        Registry.register(Registries.ITEM, id("honey_oat_bread"), HONEY_OAT_BREAD);
        Registry.register(Registries.ITEM, id("wild_berry_tart"), WILD_BERRY_TART);
        Registry.register(Registries.ITEM, id("mushroom_stew"), MUSHROOM_STEW);
        Registry.register(Registries.ITEM, id("roasted_roots"), ROASTED_ROOTS);
        Registry.register(Registries.ITEM, id("smoked_trout"), SMOKED_TROUT);
        Registry.register(Registries.ITEM, id("apple_preserves"), APPLE_PRESERVES);
        Registry.register(Registries.ITEM, id("berry_juice"), BERRY_JUICE);
        Registry.register(Registries.ITEM, id("oat_cookies"), OAT_COOKIES);
        Registry.register(Registries.ITEM, id("cheese_toast"), CHEESE_TOAST);
        Registry.register(Registries.ITEM, id("honeyed_carrots"), HONEYED_CARROTS);
        Registry.register(Registries.ITEM, id("pumpkin_soup"), PUMPKIN_SOUP);
        Registry.register(Registries.ITEM, id("dried_berries"), DRIED_BERRIES);
        Registry.register(Registries.ITEM, id("linen_bandage"), LINEN_BANDAGE);
        Registry.register(Registries.ITEM, id("herbal_bundle"), HERBAL_BUNDLE);
        Registry.register(Registries.ITEM, id("rough_cloth"), ROUGH_CLOTH);
        Registry.register(Registries.ITEM, id("leather_pouch"), LEATHER_POUCH);
        Registry.register(Registries.ITEM, id("charcoal_pouch"), CHARCOAL_POUCH);
        Registry.register(Registries.ITEM, id("campfire_kit"), CAMPFIRE_KIT);
        Registry.register(Registries.ITEM, id("fishing_bait"), FISHING_BAIT);
        Registry.register(Registries.ITEM, id("repair_kit"), REPAIR_KIT);
        Registry.register(Registries.ITEM, id("blank_parchment"), BLANK_PARCHMENT);
        Registry.register(Registries.ITEM, id("lamp_oil"), LAMP_OIL);
        // Recursos de iluminação e forja também alimentam fornalhas.
        FuelRegistry.INSTANCE.add(LAMP_OIL, 400);
        FuelRegistry.INSTANCE.add(CHARCOAL_POUCH, 1600);
        // Restos vegetais e provisões orgânicas podem virar adubo no compostor.
        // Chances seguem a qualidade/quantidade de matéria vegetal de cada item.
        CompostingChanceRegistry.INSTANCE.add(HERBAL_BUNDLE, 0.85F);
        CompostingChanceRegistry.INSTANCE.add(DRIED_BERRIES, 0.30F);
        CompostingChanceRegistry.INSTANCE.add(ROASTED_ROOTS, 0.50F);
        CompostingChanceRegistry.INSTANCE.add(HONEYED_CARROTS, 0.50F);
        CompostingChanceRegistry.INSTANCE.add(PUMPKIN_SOUP, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(WILD_BERRY_TART, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(APPLE_PRESERVES, 0.50F);
        CompostingChanceRegistry.INSTANCE.add(BERRY_PORRIDGE, 0.50F);
        Registry.register(Registries.ITEM, id("herb_tea"), HERB_TEA);
        Registry.register(Registries.ITEM, id("fish_chowder"), FISH_CHOWDER);
        Registry.register(Registries.ITEM, id("berry_porridge"), BERRY_PORRIDGE);
        Registry.register(Registries.ITEM, id("traveler_rope"), TRAVELER_ROPE);
        Registry.register(Registries.ITEM, id("trail_marker"), TRAIL_MARKER);
        Registry.register(Registries.ITEM, id("map_case"), MAP_CASE);
        Registry.register(Registries.ITEM, id("hunter_knife"), HUNTER_KNIFE);
        Registry.register(Registries.ITEM, id("woodcutter_axe"), WOODCUTTER_AXE);
        Registry.register(Registries.ITEM, id("guard_spear"), GUARD_SPEAR);
        Registry.register(Registries.ITEM, id("herbal_compress"), HERBAL_COMPRESS);
        Registry.register(Registries.ITEM, id("field_repair_kit"), FIELD_REPAIR_KIT);
        Registry.register(Registries.ITEM, id("bait_box"), BAIT_BOX);
        Registry.register(Registries.ITEM, id("field_rations"), FIELD_RATIONS);
        Registry.register(Registries.ITEM, id("root_vegetable_pie"), ROOT_VEGETABLE_PIE);
        Registry.register(Registries.ITEM, id("travelers_tea"), TRAVELERS_TEA);
        Registry.register(Registries.ITEM, id("healing_balm"), HEALING_BALM);

        Registry.register(Registries.ITEM, id("shortsword"), SHORTSWORD);
        Registry.register(Registries.ITEM, id("longsword"), LONGSWORD);
        Registry.register(Registries.ITEM, id("mace"), MACE);
        Registry.register(Registries.ITEM, id("war_hammer"), WAR_HAMMER);
        Registry.register(Registries.ITEM, id("battleaxe"), BATTLEAXE);
        Registry.register(Registries.ITEM, id("hand_axe"), HAND_AXE);
        Registry.register(Registries.ITEM, id("halberd"), HALBERD);
        Registry.register(Registries.ITEM, id("pike"), PIKE);
        Registry.register(Registries.ITEM, id("rapier"), RAPIER);
        Registry.register(Registries.ITEM, id("sabre"), SABRE);
        Registry.register(Registries.ITEM, id("flail"), FLAIL);
        Registry.register(Registries.ITEM, id("black_steel_dagger"), BLACK_STEEL_DAGGER);
        Registry.register(Registries.ITEM, id("traveler_hood"), TRAVELER_HOOD);
        Registry.register(Registries.ITEM, id("traveler_tunic"), TRAVELER_TUNIC);
        Registry.register(Registries.ITEM, id("traveler_trousers"), TRAVELER_TROUSERS);
        Registry.register(Registries.ITEM, id("traveler_boots"), TRAVELER_BOOTS);
        Registry.register(Registries.ITEM, id("guard_coif"), GUARD_COIF);
        Registry.register(Registries.ITEM, id("guard_hauberk"), GUARD_HAUBERK);
        Registry.register(Registries.ITEM, id("guard_chausses"), GUARD_CHAUSSES);
        Registry.register(Registries.ITEM, id("guard_greaves"), GUARD_GREAVES);
        Registry.register(Registries.ITEM, id("knight_helm"), KNIGHT_HELM);
        Registry.register(Registries.ITEM, id("knight_cuirass"), KNIGHT_CUIRASS);
        Registry.register(Registries.ITEM, id("knight_greaves"), KNIGHT_GREAVES);
        Registry.register(Registries.ITEM, id("knight_sabatons"), KNIGHT_SABATONS);
        Registry.register(Registries.ITEM, id("page_light_ray_arcane"), PAGE_LIGHT_RAY_ARCANE);
        Registry.register(Registries.ITEM, id("page_dark_flames"), PAGE_DARK_FLAMES);
        Registry.register(Registries.ITEM, id("page_elemental_magic"), PAGE_ELEMENTAL_MAGIC);
        Registry.register(Registries.ITEM, id("page_windy_fist"), PAGE_WINDY_FIST);
        Registry.register(Registries.ITEM, id("page_offensive_nature"), PAGE_OFFENSIVE_NATURE);
        Registry.register(Registries.ITEM, id("page_earth_control"), PAGE_EARTH_CONTROL);
        Registry.register(Registries.ITEM, id("page_vital_assault"), PAGE_VITAL_ASSAULT);
        Registry.register(Registries.ITEM, id("page_life_drain"), PAGE_LIFE_DRAIN);
        Registry.register(Registries.ITEM, id("page_soul_steal"), PAGE_SOUL_STEAL);
        Registry.register(Registries.ITEM, id("page_shadow_magic"), PAGE_SHADOW_MAGIC);
        Registry.register(Registries.ITEM, id("page_dark_priest_healing"), PAGE_DARK_PRIEST_HEALING);
        Registry.register(Registries.ITEM, id("page_green_healing"), PAGE_GREEN_HEALING);
        Registry.register(Registries.ITEM, id("page_bard_banjo_notes"), PAGE_BARD_BANJO_NOTES);
        Registry.register(Registries.ITEM, id("page_bard_flute_notes"), PAGE_BARD_FLUTE_NOTES);
        Registry.register(Registries.ITEM, id("page_storm_drums"), PAGE_STORM_DRUMS);
        Registry.register(Registries.ITEM, id("page_light_priest_attacks"), PAGE_LIGHT_PRIEST_ATTACKS);
        Registry.register(Registries.ITEM, id("page_purifying_priest_attacks"), PAGE_PURIFYING_PRIEST_ATTACKS);
        Registry.register(Registries.ITEM, id("enchanted_notebook"), ENCHANTED_NOTEBOOK);
        Registry.register(Registries.ITEM, id("rishnuu_grimoire"), RISHNUU_GRIMOIRE);
        Registry.register(Registries.ITEM, id("casthiel_relic_heart"), CASTHIEL_RELIC_HEART);
        Registry.register(Registries.ITEM, id("silver_heart_pendant"), SILVER_HEART_PENDANT);
        Registry.register(Registries.ITEM, id("virtuosa_record"), VIRTUOSA_RECORD);
        Registry.register(Registries.ITEM, id("lumina_record"), LUMINA_RECORD);
        Registry.register(Registries.ITEM, id("vindheed_manuscript"), VINDHEED_MANUSCRIPT);
        Registry.register(Registries.ITEM, id("konge_sealed_letter"), KONGE_SEALED_LETTER);
        Registry.register(Registries.ITEM, id("ferticilios_potion"), FERTICILIOS_POTION);
        Registry.register(Registries.ENTITY_TYPE, id("cargo_cart"), CARGO_CART_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("passenger_carriage"), PASSENGER_CARRIAGE_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("sailing_boat"), SAILING_BOAT_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("merchant_ship"), MERCHANT_SHIP_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("resident"), RESIDENT);
        Registry.register(Registries.ENTITY_TYPE, id("magic_projectile"), MAGIC_PROJECTILE);
        Registry.register(Registries.ENTITY_TYPE, id("lycanthrope"), LYCANTHROPE);
        FabricDefaultAttributeRegistry.register(RESIDENT, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(LYCANTHROPE, VerdenLycanthropeEntity.createAttributes());
        PayloadTypeRegistry.playS2C().register(VerdenPanelPayload.ID, VerdenPanelPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenCharacterSheetPayload.ID, VerdenCharacterSheetPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenAuraPayload.ID, VerdenAuraPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenAbilityStatePayload.ID, VerdenAbilityStatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCharacterSheetSubmitPayload.ID, VerdenCharacterSheetSubmitPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCharacterSheetOpenPayload.ID, VerdenCharacterSheetOpenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenRequestPayload.ID, VerdenRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenAbilityPayload.ID, VerdenAbilityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCombatActionPayload.ID, VerdenCombatActionPayload.CODEC);
        CommunityRequestService.register();
        CharacterSheetService.register();
        AbilityService.register();
        WeaponCombatService.register();
        DodgeService.register();
        ShieldParryService.register();
        EnemyCombatService.register();
        PlayerCombatSkillEvents.register();
        ResidentRoutineService.register();
        ResidentPopulationService.register();
        ResidentTransportService.register();
        RegionalEconomyService.register();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> VerdenCommands.register(dispatcher));

        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (world.isClient || !(target instanceof AbstractHorseEntity horse)
                    || !player.getStackInHand(hand).isOf(Items.LEAD)) return ActionResult.PASS;
            VerdenCargoCartEntity cart = world.getEntitiesByClass(VerdenCargoCartEntity.class,
                    horse.getBoundingBox().expand(6.0), candidate -> candidate.getCommandTags().contains("verden_cargo_cart") && !candidate.isLeashed())
                    .stream().min(java.util.Comparator.comparingDouble(horse::squaredDistanceTo)).orElse(null);
            if (cart == null) return ActionResult.PASS;
            cart.attachLeash(horse, true);
            if (!player.getAbilities().creativeMode) player.getStackInHand(hand).decrement(1);
            return ActionResult.SUCCESS;
        });

        ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.getRegistryKey() != World.OVERWORLD || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
            Location flerin = terrain().byId.get("flerin");
            if (flerin == null) {
                LOG.error("Localidade inicial 'flerin' não foi encontrada nos dados do mundo.");
                return;
            }
            ResidentSpawnService.spawnInitialResidents(world, flerin);
            if (world.getTime() > 20) return;
            int y = terrain().sample(flerin.x, flerin.z).surface + 2;
            world.setSpawnPos(new BlockPos(flerin.x, y, flerin.z), 0.0f);
            LOG.info("Spawn de Verden definido em Flerin ({}, {}, {})", flerin.x, y, flerin.z);
        });
        RpgCanon canon = rpgCanon();
        LOG.info("Tomo RPG carregado: {} raças, {} classes, {} subclasses (fonte {})",
                canon.races().size(), canon.classes().size(), canon.subclassCount(), canon.sourceCommit());
        LOG.info("Verden-World carregado: {} localidades, escala 1:1", terrain().locations.size());
    }
}
