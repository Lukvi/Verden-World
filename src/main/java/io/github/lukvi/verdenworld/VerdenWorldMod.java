package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.item.CanonItems;
import io.github.lukvi.verdenworld.sim.LifeSkills;

import io.github.lukvi.verdenworld.event.WeaponCombatService;
import io.github.lukvi.verdenworld.event.DodgeService;
import io.github.lukvi.verdenworld.event.ShieldParryService;
import io.github.lukvi.verdenworld.event.EnemyCombatService;
import io.github.lukvi.verdenworld.event.PlayerCombatSkillEvents;
import io.github.lukvi.verdenworld.event.ResidentTransportService;
import io.github.lukvi.verdenworld.entity.VerdenMagicProjectileEntity;
import io.github.lukvi.verdenworld.item.KnowledgePageItem;
import io.github.lukvi.verdenworld.item.LoreRecordItem;
import io.github.lukvi.verdenworld.entity.VerdenPassengerCarriageEntity;
import io.github.lukvi.verdenworld.entity.VerdenSailingBoatEntity;
import io.github.lukvi.verdenworld.entity.VerdenMerchantShipEntity;
import io.github.lukvi.verdenworld.item.VerdenWeaponFactory;
import io.github.lukvi.verdenworld.item.VerdenFoodFactory;
import io.github.lukvi.verdenworld.item.FishingBaitItem;
import io.github.lukvi.verdenworld.item.HerbalBundleItem;
import io.github.lukvi.verdenworld.item.RoughClothItem;
import io.github.lukvi.verdenworld.item.HerbalTeaItem;
import io.github.lukvi.verdenworld.item.TravelerRopeItem;
import io.github.lukvi.verdenworld.item.DeployableUtilityItem;
import io.github.lukvi.verdenworld.network.VerdenAbilityStatePayload;
import io.github.lukvi.verdenworld.network.VerdenCombatActionPayload;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.item.ShieldItem;
import io.github.lukvi.verdenworld.block.VerdenNoticeBoardBlock;
import io.github.lukvi.verdenworld.block.VerdenStreetLampBlock;
import io.github.lukvi.verdenworld.block.VerdenBenchBlock;
import io.github.lukvi.verdenworld.block.VerdenPlanterBlock;
import io.github.lukvi.verdenworld.block.TavernTableBlock;
import io.github.lukvi.verdenworld.block.TavernStoolBlock;
import io.github.lukvi.verdenworld.compat.CompanionModService;
import io.github.lukvi.verdenworld.sound.VerdenIntroductionSounds;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.event.ExplorationService;
import io.github.lukvi.verdenworld.event.CommunityRequestService;
import io.github.lukvi.verdenworld.event.CharacterSheetService;
import io.github.lukvi.verdenworld.event.CharacterHealthService;
import io.github.lukvi.verdenworld.event.CharacterAttributeService;
import io.github.lukvi.verdenworld.event.IntroductionService;
import io.github.lukvi.verdenworld.event.AbilityService;
import io.github.lukvi.verdenworld.event.CombatDefenseService;
import io.github.lukvi.verdenworld.event.ResidentSpawnService;
import io.github.lukvi.verdenworld.event.ResidentRoutineService;
import io.github.lukvi.verdenworld.event.ResidentPopulationService;
import io.github.lukvi.verdenworld.event.WildlifePopulationService;
import io.github.lukvi.verdenworld.event.RoadEncounterService;
import io.github.lukvi.verdenworld.event.LycanthropeEncounterService;
import io.github.lukvi.verdenworld.event.LycanthropyService;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import io.github.lukvi.verdenworld.entity.LysCinematicEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import io.github.lukvi.verdenworld.event.WorldEventService;
import io.github.lukvi.verdenworld.event.RegionalMarketTradeService;
import io.github.lukvi.verdenworld.event.MarketVendorService;
import io.github.lukvi.verdenworld.event.MarketConsignmentService;
import io.github.lukvi.verdenworld.event.RegionalEconomyService;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.item.VerdenCalendarItem;
import io.github.lukvi.verdenworld.item.LycanthropyAntidoteItem;
import io.github.lukvi.verdenworld.item.VerdenMapItem;
import io.github.lukvi.verdenworld.item.VerdenTravelCompassItem;
import io.github.lukvi.verdenworld.item.GrimoireItem;
import io.github.lukvi.verdenworld.item.AttributeRespecSealItem;
import io.github.lukvi.verdenworld.event.CharacterProgressService;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressActionPayload;
import io.github.lukvi.verdenworld.item.VerdenHealingPotionItem;
import io.github.lukvi.verdenworld.item.FerticiliosPotionItem;
import io.github.lukvi.verdenworld.item.BinkySummonItem;
import io.github.lukvi.verdenworld.item.VerdenPressureCylinderItem;
import io.github.lukvi.verdenworld.item.ExplosiveDartItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import io.github.lukvi.verdenworld.item.CargoCartItem;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetSubmitPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetOpenPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import io.github.lukvi.verdenworld.network.VerdenIdentitySubmitPayload;
import io.github.lukvi.verdenworld.network.VerdenRequestPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenLycanthropyPayload;
import io.github.lukvi.verdenworld.network.WorldEventCreatePayload;
import io.github.lukvi.verdenworld.network.MarketTradePayload;
import io.github.lukvi.verdenworld.world.VerdenBiomeSource;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import io.github.lukvi.verdenworld.block.FairyLampBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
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
    public static final Item TRAVEL_COMPASS = new VerdenTravelCompassItem(new Item.Settings().maxCount(1));
    /** Placa de madeira colocável e editável pelo editor nativo de placas do Minecraft. */
    public static final Item ROAD_SIGN = new net.minecraft.item.SignItem(
            new Item.Settings().maxCount(16), Blocks.DARK_OAK_SIGN, Blocks.DARK_OAK_WALL_SIGN);
    public static final Item GRIMOIRE = new GrimoireItem(new Item.Settings().maxCount(1));
    public static final Item ATTRIBUTE_RESPEC_SEAL = new AttributeRespecSealItem(new Item.Settings().maxCount(1));
    public static final Item CARGO_CART = new CargoCartItem(new Item.Settings().maxCount(1));
    /** Moeda física canônica de Verden; jogadores não recebem saldo inicial. */
    public static final Item MONTER = new Item(new Item.Settings());
    /** Para pedir alguém em casamento. */
    public static final Item ALIANCA = new Item(new Item.Settings().maxCount(1));
    /** Refeição simples de gameplay; não representa uma receita canônica dos livros. */
    public static final Item TRAVEL_STEW = new io.github.lukvi.verdenworld.item.VerdenStewItem(
            new Item.Settings().food(new net.minecraft.component.type.FoodComponent.Builder()
                    .nutrition(7).saturationModifier(0.8f).build()).maxCount(1));
    public static final Item LYCANTHROPY_ANTIDOTE = new LycanthropyAntidoteItem(new Item.Settings().maxCount(16));
    /** Arma nomeada de Trinity; item narrativo, sem receita ou distribuição inicial. */
    public static final Item LUMINA = new SwordItem(ToolMaterials.DIAMOND,
            new Item.Settings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC).attributeModifiers(
                    SwordItem.createAttributeModifiers(ToolMaterials.DIAMOND, 3, -2.4f)));
    /** A Virtuosa, espada rúnica de Hethephéres; não concede a Runa da Fúria automaticamente. */
    public static final Item VIRTUOSA = new SwordItem(ToolMaterials.IRON,
            new Item.Settings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC).attributeModifiers(
                    SwordItem.createAttributeModifiers(ToolMaterials.IRON, 3, -2.4f)));
    /** Cilindro de Dan; o impulso de pressão em área é uma adaptação de gameplay sem dano a blocos. */
    public static final Item PRESSURE_CYLINDER = new VerdenPressureCylinderItem(new Item.Settings().maxCount(16));
    /** Dardo de Dan; dano em área pequena e quebra limitada de blocos são adaptações de gameplay. */
    public static final Item EXPLOSIVE_DART = new ExplosiveDartItem(new Item.Settings().maxCount(16));
    /** Poção vermelha de cura leve descrita no encontro inicial de Trinity e Dan. */
    public static final Item HEALING_POTION = new VerdenHealingPotionItem(new Item.Settings().maxCount(16));
    /** Poção Ferticilios citada nos livros; valores de cura são adaptação de gameplay. */
    public static final Item FERTICILIOS_POTION = new FerticiliosPotionItem(new Item.Settings().maxCount(16));
    /** Pó luminoso usado para iluminar a oficina secreta de Dan; item narrativo. */
    public static final Item FAIRY_DUST = new Item(new Item.Settings().maxCount(16));
    /** Caderno de capa negra encontrado por Dan; artefato narrativo ainda sem interação. */
    public static final Item BLACK_LEATHER_NOTEBOOK = new Item(new Item.Settings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE));
    /** Adaga curva observada entre os pertences de Marie. */
    public static final Item CURVED_DAGGER = new io.github.lukvi.verdenworld.item.VerdenWeaponItem(ToolMaterials.IRON,
            new Item.Settings().maxCount(1).attributeModifiers(
                    SwordItem.createAttributeModifiers(ToolMaterials.IRON, 1, -1.6f)),
            io.github.lukvi.verdenworld.item.VerdenWeaponItem.Trait.BACKSTAB);
    public static final Item BINKY_SUMMON = new BinkySummonItem(new Item.Settings().maxCount(1));
    /** Coroa descrita no episódio do elfo; artefato narrativo, sem efeito inventado. */
    public static final Item VITALITY_DRAINING_CROWN = new Item(new Item.Settings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE));
    /** Ração militar carregada por Caesar durante a expedição. */
    public static final Item MILITARY_RATION = new Item(new Item.Settings().food(
            new net.minecraft.component.type.FoodComponent.Builder().nutrition(6)
                    .saturationModifier(0.6f).build()).maxCount(16));
    /** Lamparina inspirada na cena em que Dan ilumina a oficina secreta com pó de fada. */
    public static final Block FAIRY_LAMP = new FairyLampBlock(Block.Settings.copy(Blocks.LANTERN).luminance(state -> 15).strength(1.0F));
    /** Poste urbano com geometria própria e emissão de luz para ruas de Verden. */
    public static final Block STREET_LAMP = new VerdenStreetLampBlock(Block.Settings.copy(Blocks.LANTERN)
            .luminance(state -> 15).strength(1.0F));
    public static final Item STREET_LAMP_ITEM = new BlockItem(STREET_LAMP, new Item.Settings());
    /** Banco público cúbico para praças e calçadas de Verden. */
    public static final Block VERDEN_BENCH = new VerdenBenchBlock(Block.Settings.copy(Blocks.OAK_PLANKS).strength(1.5F));
    public static final Item VERDEN_BENCH_ITEM = new BlockItem(VERDEN_BENCH, new Item.Settings());
    /** Jardineira cúbica com folhagem pixel art própria para praças e ruas arborizadas. */
    public static final Block VERDEN_PLANTER = new VerdenPlanterBlock(Block.Settings.copy(Blocks.STONE_BRICKS).strength(1.5F).nonOpaque());
    public static final Item VERDEN_PLANTER_ITEM = new BlockItem(VERDEN_PLANTER, new Item.Settings());
    /** Cristal luminoso inspirado nos veios de âmbar que iluminam a mina dos anões. */
    public static final Block AMBER_CRYSTAL = new Block(Block.Settings.copy(Blocks.OCHRE_FROGLIGHT).luminance(state -> 12).strength(1.5F));
    public static final Item FAIRY_LAMP_ITEM = new BlockItem(FAIRY_LAMP, new Item.Settings());
    public static final Item AMBER_CRYSTAL_ITEM = new BlockItem(AMBER_CRYSTAL, new Item.Settings());
    public static final Block NOTICE_BOARD = new VerdenNoticeBoardBlock(Block.Settings.copy(Blocks.SPRUCE_PLANKS).strength(2.0f).nonOpaque());
    public static final Item NOTICE_BOARD_ITEM = new BlockItem(NOTICE_BOARD, new Item.Settings());
    public static final Block ESTATE_POSTER = new VerdenNoticeBoardBlock(Block.Settings.copy(Blocks.SPRUCE_PLANKS).strength(2.0f).nonOpaque(),
            io.github.lukvi.verdenworld.event.BoardService.ESTATE);
    public static final Item ESTATE_POSTER_ITEM = new BlockItem(ESTATE_POSTER, new Item.Settings());
    public static final Block COACH_POST = new VerdenNoticeBoardBlock(Block.Settings.copy(Blocks.SPRUCE_PLANKS).strength(2.0f).nonOpaque(),
            io.github.lukvi.verdenworld.event.BoardService.COACH);
    public static final Item COACH_POST_ITEM = new BlockItem(COACH_POST, new Item.Settings());
    public static final Block MIRROR = new VerdenNoticeBoardBlock(Block.Settings.copy(Blocks.SPRUCE_PLANKS).strength(2.0f).nonOpaque(),
            io.github.lukvi.verdenworld.event.BoardService.MIRROR);
    public static final Item MIRROR_ITEM = new BlockItem(MIRROR, new Item.Settings());
    /** Caixote decorativo para interiores e áreas de comércio; não possui inventário. */
    public static final Block WOODEN_CRATE = new Block(Block.Settings.copy(Blocks.BARREL).strength(2.0F));
    public static final Item WOODEN_CRATE_ITEM = new BlockItem(WOODEN_CRATE, new Item.Settings());
    public static final Block REMAINS_SAILOR = new io.github.lukvi.verdenworld.block.RemainsBlock(
            Block.Settings.copy(Blocks.BONE_BLOCK).strength(0.6F).noCollision().nonOpaque());
    public static final Item REMAINS_SAILOR_ITEM = new BlockItem(REMAINS_SAILOR, new Item.Settings());
    public static final Block REMAINS_SOLDIER = new io.github.lukvi.verdenworld.block.RemainsBlock(
            Block.Settings.copy(Blocks.BONE_BLOCK).strength(0.6F).noCollision().nonOpaque());
    public static final Item REMAINS_SOLDIER_ITEM = new BlockItem(REMAINS_SOLDIER, new Item.Settings());
    public static final Block REMAINS_OLD = new io.github.lukvi.verdenworld.block.RemainsBlock(
            Block.Settings.copy(Blocks.BONE_BLOCK).strength(0.6F).noCollision().nonOpaque());
    public static final Item REMAINS_OLD_ITEM = new BlockItem(REMAINS_OLD, new Item.Settings());
    /** Módulo de mesa com geometria e textura próprias para o interior da taverna. */
    public static final Block TAVERN_TABLE = new TavernTableBlock(Block.Settings.copy(Blocks.OAK_PLANKS).strength(1.5F).nonOpaque());
    public static final Item TAVERN_TABLE_ITEM = new BlockItem(TAVERN_TABLE, new Item.Settings());
    /** Banqueta cúbica de madeira para o mobiliário da taverna. */
    public static final Block TAVERN_STOOL = new TavernStoolBlock(Block.Settings.copy(Blocks.OAK_PLANKS).strength(1.2F).nonOpaque());
    public static final Item TAVERN_STOOL_ITEM = new BlockItem(TAVERN_STOOL, new Item.Settings());
    public static final Item PAGE_LIGHT_RAY = new KnowledgePageItem(
            "feiticeiro.feiticeiro_evocador.raio_de_luz", new Item.Settings().maxCount(16));

public static final Item PAGE_FIREBALL = new KnowledgePageItem(
            "mago.mago_vulcanico.bola_de_fogo", new Item.Settings().maxCount(16));

public static final Item CASHTIEL_TABLET_FIRST = new LoreRecordItem(
            "casthiel_tablet_first", new Item.Settings().maxCount(1));

public static final Item CASHTIEL_TABLET_SECOND = new LoreRecordItem(
            "casthiel_tablet_second", new Item.Settings().maxCount(1));

public static final Item ARCANE_SHARD = new Item(new Item.Settings());

public static final Item WATCHMAN_SHIELD = new ShieldItem(new Item.Settings().maxDamage(420));

public static final Item ASHEN_BUCKLER = new ShieldItem(new Item.Settings().maxDamage(260));

public static final Item VERDEN_GUARD_SWORD = VerdenWeaponFactory.create("verden_guard_sword", 5, -2.4, 420);

public static final Item TRAVELER_DAGGER = VerdenWeaponFactory.create("traveler_dagger", 3, -1.6, 260);

public static final Item ASH_SPEAR = VerdenWeaponFactory.create("ash_spear", 4, -2.8, 360);

public static final Item RUNE_STAFF = VerdenWeaponFactory.create("rune_staff", 2, -1.2, 300);

public static final Item SMITH_HAMMER = VerdenWeaponFactory.create("smith_hammer", 6, -3.1, 500);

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

public static final Item CAMPFIRE_KIT = new DeployableUtilityItem(CampBlocks.CAMPFIRE, new Item.Settings().maxCount(16));

public static final Item FISHING_BAIT = new FishingBaitItem(new Item.Settings().maxCount(32), 1200, 0);

public static final Item REPAIR_KIT = new io.github.lukvi.verdenworld.item.RepairKitItem(new Item.Settings().maxCount(16));

public static final Item BLANK_PARCHMENT = new Item(new Item.Settings());

public static final Item LAMP_OIL = new Item(new Item.Settings());

public static final Item HERB_TEA = new HerbalTeaItem(new Item.Settings().maxCount(16));

public static final Item FISH_CHOWDER = VerdenFoodFactory.create(8, 0.8f);

public static final Item BERRY_PORRIDGE = VerdenFoodFactory.create(6, 0.7f);

public static final Item TRAVELER_ROPE = new TravelerRopeItem(new Item.Settings().maxCount(16));

public static final Item TRAIL_MARKER = new DeployableUtilityItem(CampBlocks.TRAIL_MARKER, new Item.Settings().maxCount(16));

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

public static final Item MACE = VerdenWeaponFactory.create("mace", 6.5, -3.2, 480);

public static final Item WAR_HAMMER = VerdenWeaponFactory.create("war_hammer", 7, -3.3, 560);

public static final Item BATTLEAXE = VerdenWeaponFactory.create("battleaxe", 6, -3.1, 520);

public static final Item HAND_AXE = VerdenWeaponFactory.create("hand_axe", 4.5, -2.8, 380);

public static final Item PIKE = VerdenWeaponFactory.create("pike", 5, -3.2, 460);

public static final Item RAPIER = VerdenWeaponFactory.create("rapier", 3.5, -1.8, 360);

public static final Item SABRE = VerdenWeaponFactory.create("sabre", 4, -2, 390);

public static final Item FLAIL = VerdenWeaponFactory.create("flail", 6, -3, 460);

public static final Item BLACK_STEEL_DAGGER = VerdenWeaponFactory.create("black_steel_dagger", 4, -1.7, 300);

public static final Item TRAVELER_HOOD = ArmorLooks.piece(ArmorLooks.TRAVELER, net.minecraft.item.ArmorItem.Type.HELMET);

public static final Item TRAVELER_TUNIC = ArmorLooks.piece(ArmorLooks.TRAVELER, net.minecraft.item.ArmorItem.Type.CHESTPLATE);

public static final Item TRAVELER_TROUSERS = ArmorLooks.piece(ArmorLooks.TRAVELER, net.minecraft.item.ArmorItem.Type.LEGGINGS);

public static final Item TRAVELER_BOOTS = ArmorLooks.piece(ArmorLooks.TRAVELER, net.minecraft.item.ArmorItem.Type.BOOTS);

public static final Item GUARD_COIF = ArmorLooks.piece(ArmorLooks.GUARD, net.minecraft.item.ArmorItem.Type.HELMET);

public static final Item GUARD_HAUBERK = ArmorLooks.piece(ArmorLooks.GUARD, net.minecraft.item.ArmorItem.Type.CHESTPLATE);

public static final Item GUARD_CHAUSSES = ArmorLooks.piece(ArmorLooks.GUARD, net.minecraft.item.ArmorItem.Type.LEGGINGS);

public static final Item GUARD_GREAVES = ArmorLooks.piece(ArmorLooks.GUARD, net.minecraft.item.ArmorItem.Type.BOOTS);

public static final Item KNIGHT_HELM = ArmorLooks.piece(ArmorLooks.PLATE, net.minecraft.item.ArmorItem.Type.HELMET);

public static final Item KNIGHT_CUIRASS = ArmorLooks.piece(ArmorLooks.PLATE, net.minecraft.item.ArmorItem.Type.CHESTPLATE);

public static final Item KNIGHT_GREAVES = ArmorLooks.piece(ArmorLooks.PLATE, net.minecraft.item.ArmorItem.Type.LEGGINGS);

public static final Item KNIGHT_SABATONS = ArmorLooks.piece(ArmorLooks.PLATE, net.minecraft.item.ArmorItem.Type.BOOTS);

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
            .dimensions(1.15F, 2.25F).maxTrackingRange(48).trackingTickInterval(2)
            .build("verden_world:lycanthrope");

    public static final Item LYCANTHROPE_SPAWN_EGG = new net.minecraft.item.SpawnEggItem(
            LYCANTHROPE, 0x3B302D, 0xB49A82, new Item.Settings());

public static final EntityType<VerdenPassengerCarriageEntity> PASSENGER_CARRIAGE_ENTITY = EntityType.Builder
            .create(VerdenPassengerCarriageEntity::new, SpawnGroup.MISC)
            .dimensions(2.8F, 1.8F).maxTrackingRange(12).trackingTickInterval(3)
            .build("verden_world:passenger_carriage");

public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenBalloonEntity> BALLOON_ENTITY = EntityType.Builder
            .create(io.github.lukvi.verdenworld.entity.VerdenBalloonEntity::new, SpawnGroup.MISC)
            .dimensions(1.8F, 1.0F).maxTrackingRange(16).trackingTickInterval(3)
            .build("verden_world:balloon");

public static final EntityType<VerdenSailingBoatEntity> SAILING_BOAT_ENTITY = EntityType.Builder
            .create(VerdenSailingBoatEntity::new, SpawnGroup.MISC)
            .dimensions(1.8F, 1.0F).maxTrackingRange(16).trackingTickInterval(3)
            .build("verden_world:sailing_boat");

public static final EntityType<VerdenMerchantShipEntity> MERCHANT_SHIP_ENTITY = EntityType.Builder
            .create(VerdenMerchantShipEntity::new, SpawnGroup.MISC)
            .dimensions(4.6F, 1.0F).maxTrackingRange(24).trackingTickInterval(3)
            .build("verden_world:merchant_ship");

public static final EntityType<VerdenMagicProjectileEntity> MAGIC_PROJECTILE = EntityType.Builder
            .create(VerdenMagicProjectileEntity::new, SpawnGroup.MISC)
            .dimensions(0.25F, 0.25F).maxTrackingRange(64).trackingTickInterval(1)
            .build("verden_world:magic_projectile");

public static final ItemGroup VERDEN_GROUP = FabricItemGroup.builder()
            .displayName(Text.translatable("itemGroup.verden_world.verden"))
            .icon(() -> new ItemStack(WORLD_MAP))
            .entries((context, entries) -> {
                entries.add(WORLD_MAP);
                entries.add(TRAVEL_COMPASS);
                entries.add(ROAD_SIGN);
                entries.add(GRIMOIRE);
                entries.add(ATTRIBUTE_RESPEC_SEAL);
                entries.add(CALENDAR);
                entries.add(CARGO_CART);
                entries.add(MONTER);
                entries.add(ALIANCA);
                entries.add(TRAVEL_STEW);
                entries.add(LYCANTHROPY_ANTIDOTE);
                entries.add(LUMINA);
                entries.add(VIRTUOSA);
                entries.add(PRESSURE_CYLINDER);
                entries.add(EXPLOSIVE_DART);
                entries.add(HEALING_POTION);
                entries.add(MILITARY_RATION);
                entries.add(FERTICILIOS_POTION);
                entries.add(FAIRY_DUST);
                entries.add(BLACK_LEATHER_NOTEBOOK);
                entries.add(CURVED_DAGGER);
                entries.add(BINKY_SUMMON);
                entries.add(VITALITY_DRAINING_CROWN);
                entries.add(NOTICE_BOARD_ITEM);
                entries.add(ESTATE_POSTER_ITEM);
                entries.add(COACH_POST_ITEM);
                entries.add(MIRROR_ITEM);
                entries.add(FAIRY_LAMP_ITEM);
                entries.add(STREET_LAMP_ITEM);
                entries.add(VERDEN_BENCH_ITEM);
                entries.add(VERDEN_PLANTER_ITEM);
                entries.add(AMBER_CRYSTAL_ITEM);
                entries.add(WOODEN_CRATE_ITEM);
                entries.add(REMAINS_SAILOR_ITEM);
                entries.add(REMAINS_SOLDIER_ITEM);
                entries.add(REMAINS_OLD_ITEM);
                entries.add(TAVERN_TABLE_ITEM);
                entries.add(TAVERN_STOOL_ITEM);
                entries.add(PAGE_LIGHT_RAY);
                entries.add(PAGE_FIREBALL);
                entries.add(CASHTIEL_TABLET_FIRST);
                entries.add(CASHTIEL_TABLET_SECOND);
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
                entries.add(HAND_AXE);
                entries.add(BATTLEAXE);
                entries.add(WAR_HAMMER);
                entries.add(MACE);
                entries.add(SHORTSWORD);
            }).build();
    public static final EntityType<VerdenCargoCartEntity> CARGO_CART_ENTITY = EntityType.Builder
            .create(VerdenCargoCartEntity::new, SpawnGroup.MISC)
            .dimensions(1.8F, 1.0F).maxTrackingRange(10).trackingTickInterval(3)
            .build("verden_world:cargo_cart");
    /** Assento temporário para banquetas próprias; não é uma entidade visível do mundo. */
    public static final EntityType<TavernSeatEntity> TAVERN_SEAT = EntityType.Builder
            .create(TavernSeatEntity::new, SpawnGroup.MISC)
            .dimensions(0.01F, 0.01F).maxTrackingRange(8).trackingTickInterval(20)
            .build("verden_world:tavern_seat");
    /** Serpente marinha de grande porte descrita em Prelúdio e Agouro. */
    public static final EntityType<io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity> LEVIATHAN =
            EntityType.Builder.create(io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity::new, SpawnGroup.MONSTER)
                    .dimensions(4.2F, 3.4F).maxTrackingRange(64).trackingTickInterval(2)
                    .build("verden_world:leviathan");
    public static final EntityType<LysCinematicEntity> LYS_CINEMATIC = EntityType.Builder
            .create(LysCinematicEntity::new, SpawnGroup.MISC)
            .dimensions(0.65F, 2.0F).maxTrackingRange(32).trackingTickInterval(1)
            .build("verden_world:lys_cinematic");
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
        VerdenParticles.register();
        io.github.lukvi.verdenworld.event.ClientSmoke.register();
        VerdenIntroductionSounds.register();
        Registry.register(Registries.CHUNK_GENERATOR, id("continent"), VerdenChunkGenerator.CODEC);
        Registry.register(Registries.BIOME_SOURCE, id("continent"), VerdenBiomeSource.CODEC);
        Registry.register(Registries.ITEM, id("alianca"), ALIANCA);
        Registry.register(Registries.ITEM, id("calendar"), CALENDAR);
        Registry.register(Registries.ITEM, id("world_map"), WORLD_MAP);
        Registry.register(Registries.ITEM, id("travel_compass"), TRAVEL_COMPASS);
        Registry.register(Registries.ITEM, id("road_sign"), ROAD_SIGN);
        Registry.register(Registries.ITEM, id("grimoire"), GRIMOIRE);
        Registry.register(Registries.ITEM, id("attribute_respec_seal"), ATTRIBUTE_RESPEC_SEAL);
        Registry.register(Registries.ITEM, id("knowledge_page_light_ray"), PAGE_LIGHT_RAY);
        Registry.register(Registries.ITEM, id("knowledge_page_fireball"), PAGE_FIREBALL);
        Registry.register(Registries.ITEM, id("casthiel_tablet_first"), CASHTIEL_TABLET_FIRST);
        Registry.register(Registries.ITEM, id("casthiel_tablet_second"), CASHTIEL_TABLET_SECOND);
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
        Registry.register(Registries.ITEM, id("mace"), MACE);
        Registry.register(Registries.ITEM, id("war_hammer"), WAR_HAMMER);
        Registry.register(Registries.ITEM, id("battleaxe"), BATTLEAXE);
        Registry.register(Registries.ITEM, id("hand_axe"), HAND_AXE);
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
        Registry.register(Registries.ITEM_GROUP, id("verden"), VERDEN_GROUP);
        Registry.register(Registries.ITEM, id("cargo_cart"), CARGO_CART);
        TransportContent.register();
        Registry.register(Registries.ENTITY_TYPE, id("tavern_seat"), TAVERN_SEAT);
        Registry.register(Registries.ITEM, id("monter"), MONTER);
        Registry.register(Registries.ITEM, id("travel_stew"), TRAVEL_STEW);
        Registry.register(Registries.ITEM, id("lycanthropy_antidote"), LYCANTHROPY_ANTIDOTE);
        Registry.register(Registries.ITEM, id("lumina"), LUMINA);
        Registry.register(Registries.ITEM, id("virtuosa"), VIRTUOSA);
        Registry.register(Registries.ITEM, id("pressure_cylinder"), PRESSURE_CYLINDER);
        Registry.register(Registries.ITEM, id("explosive_dart"), EXPLOSIVE_DART);
        Registry.register(Registries.ITEM, id("healing_potion"), HEALING_POTION);
        Registry.register(Registries.ITEM, id("military_ration"), MILITARY_RATION);
        Registry.register(Registries.ITEM, id("ferticilios_potion"), FERTICILIOS_POTION);
        Registry.register(Registries.ITEM, id("fairy_dust"), FAIRY_DUST);
        Registry.register(Registries.ITEM, id("black_leather_notebook"), BLACK_LEATHER_NOTEBOOK);
        Registry.register(Registries.ITEM, id("curved_dagger"), CURVED_DAGGER);
        Registry.register(Registries.ITEM, id("binky_summon"), BINKY_SUMMON);
        Registry.register(Registries.ITEM, id("vitality_draining_crown"), VITALITY_DRAINING_CROWN);
        Registry.register(Registries.BLOCK, id("notice_board"), NOTICE_BOARD);
        Registry.register(Registries.BLOCK, id("cartaz_imoveis"), ESTATE_POSTER);
        Registry.register(Registries.ITEM, id("cartaz_imoveis"), ESTATE_POSTER_ITEM);
        Registry.register(Registries.BLOCK, id("posto_diligencia"), COACH_POST);
        Registry.register(Registries.ITEM, id("posto_diligencia"), COACH_POST_ITEM);
        Registry.register(Registries.BLOCK, id("espelho"), MIRROR);
        Registry.register(Registries.ITEM, id("espelho"), MIRROR_ITEM);
        Registry.register(Registries.BLOCK, id("fairy_lamp"), FAIRY_LAMP);
        Registry.register(Registries.BLOCK, id("street_lamp"), STREET_LAMP);
        Registry.register(Registries.ITEM, id("street_lamp"), STREET_LAMP_ITEM);
        Registry.register(Registries.BLOCK, id("verden_bench"), VERDEN_BENCH);
        Registry.register(Registries.ITEM, id("verden_bench"), VERDEN_BENCH_ITEM);
        Registry.register(Registries.BLOCK, id("verden_planter"), VERDEN_PLANTER);
        Registry.register(Registries.ITEM, id("verden_planter"), VERDEN_PLANTER_ITEM);
        Registry.register(Registries.ITEM, id("fairy_lamp"), FAIRY_LAMP_ITEM);
        Registry.register(Registries.BLOCK, id("amber_crystal"), AMBER_CRYSTAL);
        Registry.register(Registries.ITEM, id("amber_crystal"), AMBER_CRYSTAL_ITEM);
        Registry.register(Registries.ITEM, id("notice_board"), NOTICE_BOARD_ITEM);
        Registry.register(Registries.BLOCK, id("wooden_crate"), WOODEN_CRATE);
        Registry.register(Registries.ITEM, id("wooden_crate"), WOODEN_CRATE_ITEM);
        Registry.register(Registries.BLOCK, id("restos_marinheiro"), REMAINS_SAILOR);
        Registry.register(Registries.ITEM, id("restos_marinheiro"), REMAINS_SAILOR_ITEM);
        Registry.register(Registries.BLOCK, id("restos_soldado"), REMAINS_SOLDIER);
        Registry.register(Registries.ITEM, id("restos_soldado"), REMAINS_SOLDIER_ITEM);
        Registry.register(Registries.BLOCK, id("ossada_antiga"), REMAINS_OLD);
        Registry.register(Registries.ITEM, id("ossada_antiga"), REMAINS_OLD_ITEM);
        Registry.register(Registries.BLOCK, id("tavern_table"), TAVERN_TABLE);
        Registry.register(Registries.ITEM, id("tavern_table"), TAVERN_TABLE_ITEM);
        Registry.register(Registries.BLOCK, id("tavern_stool"), TAVERN_STOOL);
        Registry.register(Registries.ITEM, id("tavern_stool"), TAVERN_STOOL_ITEM);
        Registry.register(Registries.ENTITY_TYPE, id("cargo_cart"), CARGO_CART_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("resident"), RESIDENT);
        Registry.register(Registries.ENTITY_TYPE, id("lycanthrope"), LYCANTHROPE);
        Registry.register(Registries.ENTITY_TYPE, id("leviathan"), LEVIATHAN);
        Registry.register(Registries.ENTITY_TYPE, id("lys_cinematic"), LYS_CINEMATIC);
        Registry.register(Registries.ENTITY_TYPE, id("passenger_carriage"), PASSENGER_CARRIAGE_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("sailing_boat"), SAILING_BOAT_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("balloon"), BALLOON_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("merchant_ship"), MERCHANT_SHIP_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("magic_projectile"), MAGIC_PROJECTILE);
        FabricDefaultAttributeRegistry.register(RESIDENT, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, VerdenResidentEntity.BASE_SPEED));
        FabricDefaultAttributeRegistry.register(LYS_CINEMATIC, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1000.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0));
        FabricDefaultAttributeRegistry.register(LYCANTHROPE, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 34.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0));
        FabricDefaultAttributeRegistry.register(LEVIATHAN, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 600.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 24.0)
                .add(EntityAttributes.GENERIC_SCALE, 3.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85));
        PayloadTypeRegistry.playS2C().register(VerdenPanelPayload.ID, VerdenPanelPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenPartyPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenPartyPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenCharacterSheetPayload.ID, VerdenCharacterSheetPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenCharacterProgressPayload.ID, VerdenCharacterProgressPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenAuraPayload.ID, VerdenAuraPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenLycanthropyPayload.ID, VerdenLycanthropyPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenIntroductionPayload.ID, VerdenIntroductionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCharacterSheetSubmitPayload.ID, VerdenCharacterSheetSubmitPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCharacterSheetOpenPayload.ID, VerdenCharacterSheetOpenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCharacterProgressActionPayload.ID, VerdenCharacterProgressActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenIntroductionActionPayload.ID, VerdenIntroductionActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenIdentitySubmitPayload.ID, VerdenIdentitySubmitPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenRequestPayload.ID, VerdenRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenAbilityPayload.ID, VerdenAbilityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(WorldEventCreatePayload.ID, WorldEventCreatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(MarketTradePayload.ID, MarketTradePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenDialoguePayload.ID,
                io.github.lukvi.verdenworld.network.VerdenDialoguePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(io.github.lukvi.verdenworld.network.VerdenDialogueChoicePayload.ID,
                io.github.lukvi.verdenworld.network.VerdenDialogueChoicePayload.CODEC);
        io.github.lukvi.verdenworld.event.ResidentDialogueService.register();
        io.github.lukvi.verdenworld.event.ResidentBarkService.register();
        PayloadTypeRegistry.playS2C().register(VerdenAbilityStatePayload.ID, VerdenAbilityStatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenCombatActionPayload.ID, VerdenCombatActionPayload.CODEC);
        CommunityRequestService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenVoyageHudPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenVoyageHudPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenVoyagePayload.ID,
                io.github.lukvi.verdenworld.network.VerdenVoyagePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenArrivalBannerPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenArrivalBannerPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenRacePayload.ID,
                io.github.lukvi.verdenworld.network.VerdenRacePayload.CODEC);
        io.github.lukvi.verdenworld.event.RaceAppearanceService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenAppearancePayload.ID,
                io.github.lukvi.verdenworld.network.VerdenAppearancePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(io.github.lukvi.verdenworld.network.VerdenAppearanceSubmitPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenAppearanceSubmitPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenCompassPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenCompassPayload.CODEC);
        io.github.lukvi.verdenworld.event.CompassService.register();
        io.github.lukvi.verdenworld.event.GpsService.register();
        CampBlocks.register();
        io.github.lukvi.verdenworld.event.ParcelService.register();
        io.github.lukvi.verdenworld.event.HuntService.register();
        io.github.lukvi.verdenworld.event.StampService.register();
        io.github.lukvi.verdenworld.event.FishingService.register();
        io.github.lukvi.verdenworld.farm.Gardens.register();
        io.github.lukvi.verdenworld.event.MailService.register();
        io.github.lukvi.verdenworld.event.OwnTavernService.register();
        io.github.lukvi.verdenworld.block.LitPaving.register();
        PayloadTypeRegistry.playC2S().register(io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenJournalPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenJournalPayload.CODEC);
        io.github.lukvi.verdenworld.event.JournalService.register();
        io.github.lukvi.verdenworld.event.PropertyService.register();
        io.github.lukvi.verdenworld.event.CompanionService.register();
        io.github.lukvi.verdenworld.event.PartyService.register();
        io.github.lukvi.verdenworld.event.RelationshipService.register();
        io.github.lukvi.verdenworld.event.PlayerSocialService.register();
        io.github.lukvi.verdenworld.world.IntersectionBlocks.register();
        io.github.lukvi.verdenworld.world.WhisperFieldsBlocks.register();
        io.github.lukvi.verdenworld.event.TollService.register();
        MoonStagContent.register();
        WhaleContent.register();
        io.github.lukvi.verdenworld.event.WhisperFieldsService.register();
        io.github.lukvi.verdenworld.event.IntersectionLifeService.register();
        io.github.lukvi.verdenworld.event.BlockadeService.register();
        io.github.lukvi.verdenworld.event.QuestProgressService.register();
        ExplorationService.register();
        DecorContent.register();
        LanternContent.register();
        io.github.lukvi.verdenworld.clothing.Clothing.register();
        io.github.lukvi.verdenworld.nature.Nature.register();
        io.github.lukvi.verdenworld.morke.Morke.register();
        LifeContent.register();
        io.github.lukvi.verdenworld.event.CityAtmosphereService.register();
        io.github.lukvi.verdenworld.event.FlerinStreetLife.register();
        io.github.lukvi.verdenworld.event.FlerinCaravan.register();
        io.github.lukvi.verdenworld.event.FlerinDecor.register();
        io.github.lukvi.verdenworld.event.VerooghLife.register();
        io.github.lukvi.verdenworld.event.JordLife.register();
        io.github.lukvi.verdenworld.event.MaarizLife.register();
        io.github.lukvi.verdenworld.event.MaarizPirates.register();
        io.github.lukvi.verdenworld.event.MaarizSurprises.register();
        io.github.lukvi.verdenworld.event.MaarizBoss.register();
        io.github.lukvi.verdenworld.event.MaarizSouls.register();
        io.github.lukvi.verdenworld.event.MaarizMysteries.register();
        CharacterSheetService.register();
        CharacterProgressService.register();
        CharacterHealthService.register();
        CharacterAttributeService.register();
        IntroductionService.register();
        AbilityService.register();
        WeaponCombatService.register();
        DodgeService.register();
        ShieldParryService.register();
        EnemyCombatService.register();
        PlayerCombatSkillEvents.register();
        ResidentTransportService.register();
        io.github.lukvi.verdenworld.event.TravelStationService.register();
        io.github.lukvi.verdenworld.event.VoyageService.register();
        io.github.lukvi.verdenworld.event.ShipVoyageService.register();
        io.github.lukvi.verdenworld.event.RoadTravelerService.register();
        CombatDefenseService.register();
        io.github.lukvi.verdenworld.event.DistrictService.register();
        io.github.lukvi.verdenworld.event.CombatReactionService.register();
        ResidentRoutineService.register();
        ResidentPopulationService.register();
        io.github.lukvi.verdenworld.event.CastleCourtService.register();
        WildlifePopulationService.register();
        RoadEncounterService.register();
        LycanthropeEncounterService.register();
        LycanthropyService.register();
        WorldEventService.register();
        CanonItems.register();
        KingdomGear.register();
        MedievalContent.register();
        FaunaContent.register();
        RegionalMarketTradeService.register();
        io.github.lukvi.verdenworld.event.ShopLifeService.register();
        io.github.lukvi.verdenworld.event.GossipService.register();
        io.github.lukvi.verdenworld.event.FamilyService.register();
        io.github.lukvi.verdenworld.event.PlacementService.register();
        io.github.lukvi.verdenworld.event.CrimeService.register();
        io.github.lukvi.verdenworld.event.CutsceneDirector.register();
        io.github.lukvi.verdenworld.event.PrisonService.register();
        io.github.lukvi.verdenworld.event.BountyService.register();
        io.github.lukvi.verdenworld.event.GateService.register();
        io.github.lukvi.verdenworld.event.StreetSceneService.register();
        io.github.lukvi.verdenworld.event.FolkTalkService.register();
        ProsaContent.register();
        io.github.lukvi.verdenworld.event.ProsaService.register();
        io.github.lukvi.verdenworld.event.CrowdService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenEventPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenEventPayload.CODEC);
        io.github.lukvi.verdenworld.event.StreetEventService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenJourneyPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenJourneyPayload.CODEC);
        io.github.lukvi.verdenworld.event.JourneyService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenShiftPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenShiftPayload.CODEC);
        io.github.lukvi.verdenworld.event.CareerService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenStoryPayload.ID,
                io.github.lukvi.verdenworld.network.VerdenStoryPayload.CODEC);
        io.github.lukvi.verdenworld.event.GuildService.register();
        io.github.lukvi.verdenworld.event.SkyService.register();
        PayloadTypeRegistry.playS2C().register(io.github.lukvi.verdenworld.network.VerdenChroniclePayload.ID,
                io.github.lukvi.verdenworld.network.VerdenChroniclePayload.CODEC);
        io.github.lukvi.verdenworld.event.ChronicleService.register();
        io.github.lukvi.verdenworld.event.WantedPosterService.register();
        MarketVendorService.register();
        RegionalEconomyService.register();
        LifeSkills.register();
        FuelRegistry.INSTANCE.add(LAMP_OIL, 400);
        FuelRegistry.INSTANCE.add(CHARCOAL_POUCH, 1600);
        CompostingChanceRegistry.INSTANCE.add(HERBAL_BUNDLE, 0.85F);
        CompostingChanceRegistry.INSTANCE.add(DRIED_BERRIES, 0.30F);
        CompostingChanceRegistry.INSTANCE.add(ROASTED_ROOTS, 0.50F);
        CompostingChanceRegistry.INSTANCE.add(HONEYED_CARROTS, 0.50F);
        CompostingChanceRegistry.INSTANCE.add(PUMPKIN_SOUP, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(WILD_BERRY_TART, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(APPLE_PRESERVES, 0.50F);
        CompostingChanceRegistry.INSTANCE.add(BERRY_PORRIDGE, 0.50F);
        MarketConsignmentService.register();
        io.github.lukvi.verdenworld.event.PeddlerService.register();
        io.github.lukvi.verdenworld.event.WingFlightService.register();
        io.github.lukvi.verdenworld.event.DanService.register();
        io.github.lukvi.verdenworld.event.InnService.register();
        io.github.lukvi.verdenworld.event.KaramarrawService.register();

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
        CompanionModService.reportEnvironment();
        RpgCanon canon = rpgCanon();
        LOG.info("Tomo RPG carregado: {} raças, {} classes, {} subclasses (fonte {})",
                canon.races().size(), canon.classes().size(), canon.subclassCount(), canon.sourceCommit());
        LOG.info("Verden-World carregado: {} localidades, escala 1:1", terrain().locations.size());
    }
}
