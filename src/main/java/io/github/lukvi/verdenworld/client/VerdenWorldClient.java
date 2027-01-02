package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.AuraHudPolicy;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import io.github.lukvi.verdenworld.client.VerdenResidentRenderer;
import io.github.lukvi.verdenworld.client.cinematic.LysCinematicRenderer;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenCombatActionPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionPayload;
import io.github.lukvi.verdenworld.network.VerdenLycanthropyPayload;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.TypedActionResult;

/** Registros exclusivamente visuais do cliente. */
public final class VerdenWorldClient implements ClientModInitializer {
    private static final KeyBinding[] ABILITY_KEYS = new KeyBinding[4];
    private static KeyBinding dodgeKey;
    private static KeyBinding castKey;
    private static KeyBinding wheelKey;
    private static KeyBinding techniqueKey;
    private static volatile int currentAura = 100;
    private static volatile int maximumAura = 100;
    private static volatile String[] equippedAbilityNames = {"", "", "", ""};
    private static volatile int abilityCooldownsPacked;
    /** Aura atual, para a HUD e o Grimório. */
    static int aura() { return currentAura; }
    static int auraMaximum() { return maximumAura; }
    static String slotState(int slot) { return equippedAbilityNames[slot]; }
    static int cooldownsPacked() { return abilityCooldownsPacked; }
    static String castKeyName() { return castKey.getBoundKeyLocalizedText().getString(); }
    static String wheelKeyName() { return wheelKey.getBoundKeyLocalizedText().getString(); }
    static boolean isWheelKey(int keyCode, int scanCode) { return wheelKey.matchesKey(keyCode, scanCode); }

    /** Custo mostrado na HUD: o da magia equipada, sem os descontos de atributo. */
    static int slotCost(int slot) {
        if (slot >= MagicClientState.slots.size()) return 0;
        String id = MagicClientState.slots.get(slot);
        var spell = io.github.lukvi.verdenworld.core.GrimoireSpells.byId(id);
        if (spell != null) return spell.auraCost();
        String state = equippedAbilityNames[slot];
        int bar = state.indexOf('|');
        String name = state.substring(bar + 1);
        var chosen = VerdenWorldMod.rpgCanon().characterClass(MagicClientState.characterClass);
        if (chosen == null) return 0;
        var trail = chosen.subclasses().get(MagicClientState.subclass);
        if (trail == null) return 0;
        for (var ability : trail.abilities()) {
            if (!ability.name().equals(name)) continue;
            return io.github.lukvi.verdenworld.core.AbilityAdaptationPolicy
                    .resolve(chosen.name(), trail.name(), ability.name(), ability.description())
                    .map(value -> value.auraCost()).orElse(0);
        }
        return 0;
    }

    @Override
    public void onInitializeClient() {
        ClientSmokeDriver.register();
        SnakeCharmerClient.register();
        DoveClient.register();
        CamelClient.register();
        CaravanClient.register();
        GuardClient.register();
        DecorClient.register();
        VerooghClient.register();
        JordClient.register();
        MaarizClient.register();
        PirateClient.register();
        SurpriseClient.register();
        BossClient.register();
        MysteryClient.register();
        VerdenTitleScreen.register();
        ParticleFactoryRegistry factories = ParticleFactoryRegistry.getInstance();
        factories.register(VerdenParticles.FIRE_SPARK, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xFF8738, 0.13F, 18));
        factories.register(VerdenParticles.LIGHT_SHARD, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xDCC6FF, 0.105F, 14));
        factories.register(VerdenParticles.GREEN_LEAF, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWindParticle(world, x, y, z, sprites, VerdenWindParticle.Style.LEAF));
        factories.register(VerdenParticles.GOLDEN_LEAF, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWindParticle(world, x, y, z, sprites, VerdenWindParticle.Style.LEAF));
        factories.register(VerdenParticles.SEED, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWindParticle(world, x, y, z, sprites, VerdenWindParticle.Style.SEED));
        factories.register(VerdenParticles.MIST, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWindParticle(world, x, y, z, sprites, VerdenWindParticle.Style.MIST));
        factories.register(VerdenParticles.AURORA, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenSkyParticle(world, x, y, z, vx, vy, vz, sprites, true));
        factories.register(VerdenParticles.SHOOTING_STAR, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenSkyParticle(world, x, y, z, vx, vy, vz, sprites, false));
        factories.register(VerdenParticles.GLINT, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWaterParticle(world, x, y, z, sprites, VerdenWaterParticle.Style.GLINT));
        factories.register(VerdenParticles.FOAM, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWaterParticle(world, x, y, z, sprites, VerdenWaterParticle.Style.FOAM));
        factories.register(VerdenParticles.FLOATING_LEAF, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenWaterParticle(world, x, y, z, sprites, VerdenWaterParticle.Style.LEAF));
        factories.register(VerdenParticles.RAINBOW, sprites -> (type, world, x, y, z, red, green, blue) ->
                new VerdenRainbowParticle(world, x, y, z, sprites, (float) red, (float) green, (float) blue));
        factories.register(VerdenParticles.MOTH, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenNightLightParticle(world, x, y, z, sprites, true));
        factories.register(VerdenParticles.EMBER, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenNightLightParticle(world, x, y, z, sprites, false));
        factories.register(VerdenParticles.BLUE_DRAGONFLY, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenDragonflyParticle(world, x, y, z, sprites));
        factories.register(VerdenParticles.RED_DRAGONFLY, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenDragonflyParticle(world, x, y, z, sprites));
        factories.register(VerdenParticles.LANTERN, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenLanternParticle(world, x, y, z, sprites));
        factories.register(VerdenParticles.FIREFLY, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenFireflyParticle(world, x, y, z, sprites));
        factories.register(VerdenParticles.HEALING_MOTE, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x72E0A7, 0.12F, 22));
        factories.register(VerdenParticles.FROST_SHARD, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x8FD8FF, 0.12F, 18));
        factories.register(VerdenParticles.STORM_SPARK, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xFFE45C, 0.11F, 12));
        factories.register(VerdenParticles.SHADOW_WISP, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x7A3FB8, 0.15F, 22));
        factories.register(VerdenParticles.LEAF_MOTE, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x6FCB5A, 0.12F, 24));
        factories.register(VerdenParticles.BLOOD_DROP, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xD8394A, 0.11F, 18));
        factories.register(VerdenParticles.SOUND_NOTE, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x5FD6D0, 0.12F, 18));
        factories.register(VerdenParticles.WIND_PUFF, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xE4F6F0, 0.14F, 14));
        factories.register(VerdenParticles.EARTH_CHIP, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xB98D58, 0.12F, 20));
        factories.register(VerdenParticles.STEEL_GLINT, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xD6DEEC, 0.09F, 12));
        factories.register(VerdenParticles.RUNE, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xB89CFF, 0.12F, 18));
        // A folhagem possui pixels transparentes; cutout evita um bloco opaco ao redor das folhas.
        BlockRenderLayerMap.INSTANCE.putBlock(VerdenWorldMod.VERDEN_PLANTER, RenderLayer.getCutout());
        for (var crop : io.github.lukvi.verdenworld.farm.Gardens.BLOCKS.values())
            BlockRenderLayerMap.INSTANCE.putBlock(crop, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), io.github.lukvi.verdenworld.CampBlocks.CAMPFIRE,
                io.github.lukvi.verdenworld.CampBlocks.TRAIL_MARKER, io.github.lukvi.verdenworld.CampBlocks.ROPE);
        CargoCartRenderer.registerLayer();
        PassengerCarriageRenderer.registerLayer();
        BalloonRenderer.registerLayer();
        VesselRenderer.registerLayers();
        EntityRendererRegistry.register(VerdenWorldMod.CARGO_CART_ENTITY, CargoCartRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY, PassengerCarriageRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.BALLOON_ENTITY, BalloonRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.SAILING_BOAT_ENTITY, context -> new VesselRenderer<>(context, VesselRenderer.SAILING_BOAT, 1.0F));
        EntityRendererRegistry.register(VerdenWorldMod.MERCHANT_SHIP_ENTITY, context -> new VesselRenderer<>(context, VesselRenderer.MERCHANT_SHIP, 2.2F));
        EntityRendererRegistry.register(VerdenWorldMod.MAGIC_PROJECTILE, net.minecraft.client.render.entity.FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.TAVERN_SEAT, TavernSeatRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.LYS_CINEMATIC, LysCinematicRenderer::new);
        int[] keyCodes = {GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V};
        for (int i = 0; i < ABILITY_KEYS.length; i++) {
            ABILITY_KEYS[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.verden_world.ability_" + (i + 1), InputUtil.Type.KEYSYM, keyCodes[i],
                    "category.verden_world"));
        }
        dodgeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.dodge", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G,
                "category.verden_world"));
        techniqueKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.technique", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
                "category.verden_world"));
        castKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.cast", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.verden_world"));
        wheelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.wheel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            // Segurar mostra onde a magia vai agir; soltar lança.
            while (castKey.wasPressed()) SpellAimRenderer.aiming = true;
            if (SpellAimRenderer.aiming && client.currentScreen != null) SpellAimRenderer.aiming = false;
            else if (SpellAimRenderer.aiming && !castKey.isPressed()) {
                SpellAimRenderer.aiming = false;
                ClientPlayNetworking.send(new VerdenAbilityPayload("use", "", MagicHud.selected));
            }
            if (wheelKey.wasPressed() && client.currentScreen == null) {
                for (int i = 0; i < 4; i++)
                    if (!equippedAbilityNames[i].isEmpty()) {
                        client.setScreen(new SpellWheelScreen());
                        break;
                    }
            }
            if (techniqueKey.wasPressed()) ClientPlayNetworking.send(new VerdenCombatActionPayload("technique"));
            if (dodgeKey.wasPressed()) ClientPlayNetworking.send(new VerdenCombatActionPayload("dodge"));
            for (int i = 0; i < ABILITY_KEYS.length; i++) {
                while (ABILITY_KEYS[i].wasPressed()) {
                    MagicHud.selected = i;
                    ClientPlayNetworking.send(new VerdenAbilityPayload("use", "", i));
                }
            }
        });
        EntityModelLayerRegistry.registerModelLayer(VerdenResidentModel.LAYER, VerdenResidentModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(VerdenLycanthropeModel.LAYER, VerdenLycanthropeModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(VerdenLeviathanModel.LAYER, VerdenLeviathanModel::getTexturedModelData);
        EntityRendererRegistry.register(VerdenWorldMod.LEVIATHAN, VerdenLeviathanRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(LycanthropyPlayerModel.LAYER,
                LycanthropyPlayerModel::getTexturedModelData);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer,
                registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new LycanthropyPlayerFeature(playerRenderer,
                        context.getPart(LycanthropyPlayerModel.LAYER)));
                registrationHelper.register(new RaceTraitFeature(playerRenderer,
                        context.getPart(RaceTraitFeature.LAYER)));
                registrationHelper.register(new AppearanceFeature(playerRenderer,
                        context.getPart(AppearanceFeature.LAYER)));
            }
        });
        // Texturas procedurais criam IDs OpenGL. O entrypoint de ClientModInitializer
        // roda antes da criação completa do contexto gráfico em algumas versões/launchers.
        // Registra somente após o cliente iniciar, quando o contexto OpenGL já está ativo.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            NagdaarPatrolTexture.register();
            MarketVendorTexture.register();
            LinaTexture.register();
            TavernTableTexture.register();
            TavernStoolTexture.register();
        });
        EntityModelLayerRegistry.registerModelLayer(io.github.lukvi.verdenworld.client.ResidentPeopleFeature.LAYER,
                io.github.lukvi.verdenworld.client.ResidentPeopleFeature::modelData);
        EntityModelLayerRegistry.registerModelLayer(io.github.lukvi.verdenworld.client.RegionClothingFeature.LAYER,
                io.github.lukvi.verdenworld.client.RegionClothingFeature::modelData);
        io.github.lukvi.verdenworld.client.TemperatureHud.register();
        EntityModelLayerRegistry.registerModelLayer(MorkeistRenderer.HOODED, MorkeistRenderer::hooded);
        EntityModelLayerRegistry.registerModelLayer(MorkeistRenderer.FARK, MorkeistRenderer::fark);
        for (var type : java.util.List.of(io.github.lukvi.verdenworld.morke.Morke.ACOLYTE,
                io.github.lukvi.verdenworld.morke.Morke.CONJURER, io.github.lukvi.verdenworld.morke.Morke.GUARDIAN))
            EntityRendererRegistry.register(type, context -> new MorkeistRenderer(context, false));
        EntityModelLayerRegistry.registerModelLayer(MorkeistRenderer.SHADOW, MorkeistRenderer::shadow);
        EntityModelLayerRegistry.registerModelLayer(CrowRenderer.LAYER, CrowRenderer::data);
        EntityRendererRegistry.register(io.github.lukvi.verdenworld.morke.Morke.SHADOW,
                context -> new MorkeistRenderer(context, MorkeistRenderer.SHADOW));
        EntityRendererRegistry.register(io.github.lukvi.verdenworld.morke.Morke.CROW, CrowRenderer::new);
        EntityRendererRegistry.register(io.github.lukvi.verdenworld.morke.Morke.FARK,
                context -> new MorkeistRenderer(context, true));
        io.github.lukvi.verdenworld.client.NatureAmbience.register();
        EntityRendererRegistry.register(VerdenWorldMod.RESIDENT, VerdenResidentRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.LYCANTHROPE, VerdenLycanthropeRenderer::new);
        MedievalClient.register();
        ItemTooltips.register();
        CapitalFlyoverTrigger.register();
        VoyageClient.register();
        VoyageSceneScreen.register();
        AmbienceSettings.register();
        CineDirector.register();
        VerdenWindEffects.register();
        VerdenLanternSky.register();
        VerdenWaterEffects.register();
        VerdenRainEffects.register();
        VerdenNightLights.register();
        LeviathanPresence.register();
        VerdenFootDust.register();
        VerdenNightSky.register();
        AuroraRenderer.register();
        TollClient.register();
        MoonStagClient.register();
        WhaleClient.register();
        // O jogo só colore um ovo por tipo de entidade; os demais são coloridos aqui.
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                (stack, tint) -> 0xFF000000 | ((net.minecraft.item.SpawnEggItem) stack.getItem()).getColor(tint),
                io.github.lukvi.verdenworld.LifeContent.eggs());
        for (var variant : io.github.lukvi.verdenworld.core.WildLife.Variant.values()) {
            var model = VerdenCritterModel.data(variant);
            net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
                    VerdenCritterModel.layer(variant), model::get);
        }
        EntityRendererRegistry.register(io.github.lukvi.verdenworld.LifeContent.CRITTER, VerdenCritterRenderer::new);
        for (String name : new String[] {"folhas_rubras", "folhas_prateadas", "flor_sussurrante", "capim_dourado", "estandarte_jord", "estandarte_flerin", "vaso_ipe", "ipe_folhas", "lirio_verlaaf", "folhas_lilas", "orbe_verlaaf", "cipo_verlaaf", "junco_verlaaf", "cristal_verlaaf", "cogumelo_luar", "tapecaria_flerin", "rede_pesca", "candelabro_veroogh", "braseiro_ferro",
                "lareira_pedra", "poste_chama_palida", "lustre_cristal"}) {
            BlockRenderLayerMap.INSTANCE.putBlock(
                    net.minecraft.registry.Registries.BLOCK.get(VerdenWorldMod.id(name)), RenderLayer.getCutout());
        }
        BlockRenderLayerMap.INSTANCE.putBlock(net.minecraft.registry.Registries.BLOCK.get(
                VerdenWorldMod.id("vitral_purpura")), RenderLayer.getTranslucent());
        RaceTraitFeature.register();
        AppearanceFeature.register();
        CompassHud.register();
        EventHud.register();
        JourneyHud.register();
        ShiftHud.register();
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenStoryPayload.ID,
                (payload, context) -> context.client().setScreen(new StoryScreen(payload.data())));
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenSkyPayload.ID,
                (payload, context) -> {
                    if (context.client().currentScreen instanceof SkyScreen sky) sky.update(payload.data());
                    else context.client().setScreen(new SkyScreen(payload.data()));
                });
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenChroniclePayload.ID,
                (payload, context) -> context.client().setScreen(new ChronicleScreen(payload.data())));
        io.github.lukvi.verdenworld.client.gps.GpsHud.register();
        PartyClient.register();
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenJournalPayload.ID,
                (payload, context) -> context.client().setScreen(switch (payload.data().getString("screen")) {
                    case "" -> new JournalScreen(payload.data());
                    case "espelho" -> new AppearanceScreen();
                    case "lacos" -> new TiesScreen(payload.data());
                    case "jogadores" -> new PlayersScreen(payload.data());
                    case "crime" -> new CrimeScreen(payload.data());
                    case "cena" -> new CutsceneScreen(payload.data());
                    case "viagem" -> new VoyageScreen(payload.data());
                    case "comercio" -> new ShopScreen(payload.data()).keeping(context.client().currentScreen);
                    case "livro" -> new net.minecraft.client.gui.screen.ingame.BookScreen(
                            new net.minecraft.client.gui.screen.ingame.BookScreen.Contents(
                                    payload.data().getList("pages", net.minecraft.nbt.NbtElement.STRING_TYPE).stream()
                                            .map(page -> (net.minecraft.text.Text) net.minecraft.text.Text.literal(page.asString()))
                                            .toList()));
                    default -> new BoardScreen(payload.data());
                }));
        KeyBinding journalKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.journal", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (journalKey.wasPressed() && client.player != null && client.currentScreen == null)
                ClientPlayNetworking.send(new io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload(""));
        });
        FaunaClient.register();
        ClientPlayNetworking.registerGlobalReceiver(VerdenAuraPayload.ID, (payload, context) -> {
            maximumAura = AuraHudPolicy.normalizeMaximum(payload.maximum());
            currentAura = AuraHudPolicy.normalizeCurrent(payload.current(), maximumAura);
            equippedAbilityNames = new String[] {
                    payload.slot1(), payload.slot2(), payload.slot3(), payload.slot4()
            };
            abilityCooldownsPacked = payload.cooldownsPacked();
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenLycanthropyPayload.ID, (payload, context) ->
                LycanthropyClientState.update(payload.entityId(), payload.transformed()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            LycanthropyClientState.clear();
            currentAura = 100;
            maximumAura = 100;
            equippedAbilityNames = new String[] {"", "", "", ""};
            abilityCooldownsPacked = 0;
            MagicClientState.update("");
        });
        // A HUD de magia só aparece quando há habilidades equipadas.
        MagicHud.register();
        SpellAimRenderer.register();
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenAbilityStatePayload.ID,
                (payload, context) -> {
                    MagicClientState.update(payload.data());
                    if (context.client().currentScreen instanceof GrimoireScreen screen) screen.refresh();
                });
        KeyBinding grimoireKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.grimoire", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (grimoireKey.wasPressed() && client.player != null && client.currentScreen == null)
                client.setScreen(new GrimoireScreen());
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenIntroductionPayload.ID, (payload, context) -> {
            CapitalFlyoverTrigger.hush();
            if (payload.stage() >= 99 && payload.choice() == io.github.lukvi.verdenworld.event.IntroductionService.BORN)
                context.client().setScreen(null);
            else if (payload.stage() >= 99) context.client().setScreen(new VerdenArrivalScreen());
            else if (payload.stage() == io.github.lukvi.verdenworld.event.IntroductionService.BIRTH_STAGE)
                context.client().setScreen(new BirthplaceScreen());
            else if (payload.stage() == 7) context.client().setScreen(new CharacterIdentityScreen(""));
            else context.client().setScreen(new VerdenIntroductionScreen(payload.stage(), payload.choice()));
        });
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenDialoguePayload.ID,
                (payload, context) -> {
                    if (context.client().currentScreen instanceof ResidentDialogueScreen open
                            && open.entityId() == payload.entityId()) open.update(payload);
                    else context.client().setScreen(new ResidentDialogueScreen(payload));
                });
        ProsaClient.register();
        ClientPlayNetworking.registerGlobalReceiver(VerdenCharacterSheetPayload.ID, (payload, context) ->
                context.client().setScreen(new CharacterSheetScreen(payload.data())));
        ClientPlayNetworking.registerGlobalReceiver(VerdenCharacterProgressPayload.ID, (payload, context) -> {
            if (context.client().currentScreen instanceof CharacterDevelopmentScreen screen) screen.updateData(payload.data());
            else context.client().setScreen(new CharacterDevelopmentScreen(payload.data()));
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenPanelPayload.ID, (payload, context) -> {
            int activeTab = context.client().currentScreen instanceof VerdenPanelScreen panel
                    ? panel.currentTabIndex() : payload.initialTab();
            context.client().setScreen(new VerdenPanelScreen(payload.data(), activeTab));
        });
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient && player.getStackInHand(hand).isOf(VerdenWorldMod.GRIMOIRE)) {
                MinecraftClient.getInstance().setScreen(new GrimoireScreen());
                return TypedActionResult.success(player.getStackInHand(hand));
            }
            if (!world.isClient || !player.getStackInHand(hand).isOf(VerdenWorldMod.WORLD_MAP))
                return TypedActionResult.pass(player.getStackInHand(hand));
            MinecraftClient.getInstance().setScreen(new io.github.lukvi.verdenworld.client.gps.GpsScreen(null));
            return TypedActionResult.success(player.getStackInHand(hand));
        });
    }
}
