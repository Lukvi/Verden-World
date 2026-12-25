package io.github.lukvi.verdenworld;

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
    /** Caixote decorativo para interiores e áreas de comércio; não possui inventário. */
    public static final Block WOODEN_CRATE = new Block(Block.Settings.copy(Blocks.BARREL).strength(2.0F));
    public static final Item WOODEN_CRATE_ITEM = new BlockItem(WOODEN_CRATE, new Item.Settings());
    /** Módulo de mesa com geometria e textura próprias para o interior da taverna. */
    public static final Block TAVERN_TABLE = new TavernTableBlock(Block.Settings.copy(Blocks.OAK_PLANKS).strength(1.5F).nonOpaque());
    public static final Item TAVERN_TABLE_ITEM = new BlockItem(TAVERN_TABLE, new Item.Settings());
    /** Banqueta cúbica de madeira para o mobiliário da taverna. */
    public static final Block TAVERN_STOOL = new TavernStoolBlock(Block.Settings.copy(Blocks.OAK_PLANKS).strength(1.2F).nonOpaque());
    public static final Item TAVERN_STOOL_ITEM = new BlockItem(TAVERN_STOOL, new Item.Settings());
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
                entries.add(FAIRY_LAMP_ITEM);
                entries.add(STREET_LAMP_ITEM);
                entries.add(VERDEN_BENCH_ITEM);
                entries.add(VERDEN_PLANTER_ITEM);
                entries.add(AMBER_CRYSTAL_ITEM);
                entries.add(WOODEN_CRATE_ITEM);
                entries.add(TAVERN_TABLE_ITEM);
                entries.add(TAVERN_STOOL_ITEM);
            }).build();
    public static final EntityType<VerdenCargoCartEntity> CARGO_CART_ENTITY = EntityType.Builder
            .create(VerdenCargoCartEntity::new, SpawnGroup.MISC)
            .dimensions(1.8F, 0.8F).maxTrackingRange(10).trackingTickInterval(3)
            .build("verden_world:cargo_cart");
    /** Assento temporário para banquetas próprias; não é uma entidade visível do mundo. */
    public static final EntityType<TavernSeatEntity> TAVERN_SEAT = EntityType.Builder
            .create(TavernSeatEntity::new, SpawnGroup.MISC)
            .dimensions(0.01F, 0.01F).maxTrackingRange(8).trackingTickInterval(20)
            .build("verden_world:tavern_seat");
    public static final EntityType<VerdenLycanthropeEntity> LYCANTHROPE = EntityType.Builder
            .create(VerdenLycanthropeEntity::new, SpawnGroup.MONSTER)
            .dimensions(1.15F, 2.25F).maxTrackingRange(48).trackingTickInterval(2)
            .build("verden_world:lycanthrope");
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
        VerdenIntroductionSounds.register();
        Registry.register(Registries.CHUNK_GENERATOR, id("continent"), VerdenChunkGenerator.CODEC);
        Registry.register(Registries.BIOME_SOURCE, id("continent"), VerdenBiomeSource.CODEC);
        Registry.register(Registries.ITEM, id("calendar"), CALENDAR);
        Registry.register(Registries.ITEM, id("world_map"), WORLD_MAP);
        Registry.register(Registries.ITEM, id("travel_compass"), TRAVEL_COMPASS);
        Registry.register(Registries.ITEM, id("road_sign"), ROAD_SIGN);
        Registry.register(Registries.ITEM, id("grimoire"), GRIMOIRE);
        Registry.register(Registries.ITEM, id("attribute_respec_seal"), ATTRIBUTE_RESPEC_SEAL);
        Registry.register(Registries.ITEM_GROUP, id("verden"), VERDEN_GROUP);
        Registry.register(Registries.ITEM, id("cargo_cart"), CARGO_CART);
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
        Registry.register(Registries.BLOCK, id("tavern_table"), TAVERN_TABLE);
        Registry.register(Registries.ITEM, id("tavern_table"), TAVERN_TABLE_ITEM);
        Registry.register(Registries.BLOCK, id("tavern_stool"), TAVERN_STOOL);
        Registry.register(Registries.ITEM, id("tavern_stool"), TAVERN_STOOL_ITEM);
        Registry.register(Registries.ENTITY_TYPE, id("cargo_cart"), CARGO_CART_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("resident"), RESIDENT);
        Registry.register(Registries.ENTITY_TYPE, id("lycanthrope"), LYCANTHROPE);
        Registry.register(Registries.ENTITY_TYPE, id("leviathan"), LEVIATHAN);
        Registry.register(Registries.ENTITY_TYPE, id("lys_cinematic"), LYS_CINEMATIC);
        FabricDefaultAttributeRegistry.register(RESIDENT, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(LYS_CINEMATIC, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1000.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0));
        FabricDefaultAttributeRegistry.register(LYCANTHROPE, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 34.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0));
        FabricDefaultAttributeRegistry.register(LEVIATHAN, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 180.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85));
        PayloadTypeRegistry.playS2C().register(VerdenPanelPayload.ID, VerdenPanelPayload.CODEC);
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
        CommunityRequestService.register();
        ExplorationService.register();
        CharacterSheetService.register();
        CharacterProgressService.register();
        CharacterHealthService.register();
        CharacterAttributeService.register();
        IntroductionService.register();
        AbilityService.register();
        CombatDefenseService.register();
        ResidentRoutineService.register();
        ResidentPopulationService.register();
        WildlifePopulationService.register();
        RoadEncounterService.register();
        LycanthropeEncounterService.register();
        LycanthropyService.register();
        WorldEventService.register();
        MedievalContent.register();
        FaunaContent.register();
        RegionalMarketTradeService.register();
        MarketVendorService.register();
        RegionalEconomyService.register();
        MarketConsignmentService.register();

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
