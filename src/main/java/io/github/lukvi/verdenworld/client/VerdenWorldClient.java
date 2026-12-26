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
    private static KeyBinding techniqueKey;
    private static volatile int currentAura = 100;
    private static volatile int maximumAura = 100;
    private static volatile String[] equippedAbilityNames = {"", "", "", ""};
    private static volatile int abilityCooldownsPacked;
    private static void drawAuraGlyph(net.minecraft.client.gui.DrawContext context, int x, int y,
                                      int glow, int core) {
        context.fill(x + 4, y, x + 8, y + 2, glow);
        context.fill(x + 2, y + 2, x + 10, y + 5, glow);
        context.fill(x + 1, y + 5, x + 11, y + 9, glow);
        context.fill(x + 3, y + 9, x + 9, y + 12, glow);
        context.fill(x + 5, y + 12, x + 7, y + 14, glow);
        context.fill(x + 4, y + 3, x + 8, y + 9, core);
        context.fill(x + 5, y + 9, x + 7, y + 11, core);
    }

    /** Sigilos pixel art de cada família de habilidade, desenhados sem sprites vanilla. */
    private static void drawAbilityGlyph(net.minecraft.client.gui.DrawContext context, int x, int y,
                                         String effect) {
        switch (effect) {
            case "fireball" -> {
                context.fill(x + 4, y, x + 6, y + 3, 0xFFFFD16A);
                context.fill(x + 2, y + 3, x + 8, y + 7, 0xFFFF8A35);
                context.fill(x, y + 5, x + 4, y + 9, 0xFFE94E38);
                context.fill(x + 6, y + 6, x + 10, y + 9, 0xFFFFA044);
                context.fill(x + 3, y + 7, x + 7, y + 10, 0xFFFFD16A);
            }
            case "light_ray", "sonic_note", "blink", "invisibility", "night_invisibility" -> {
                context.fill(x + 4, y, x + 6, y + 10, 0xFFEAD0FF);
                context.fill(x + 2, y + 3, x + 8, y + 7, 0xFFB77CE0);
                context.fill(x, y + 4, x + 10, y + 6, 0xFFDCC0FF);
                context.fill(x + 3, y + 2, x + 7, y + 8, 0xFFF8EFFF);
            }
            case "healing_ally" -> {
                context.fill(x + 1, y + 1, x + 5, y + 5, 0xFF73D6A0);
                context.fill(x + 6, y + 1, x + 10, y + 5, 0xFF73D6A0);
                context.fill(x + 3, y + 4, x + 8, y + 8, 0xFF4AAE83);
                context.fill(x + 4, y + 7, x + 7, y + 10, 0xFF4AAE83);
                context.fill(x + 4, y + 3, x + 7, y + 6, 0xFFE9FFE9);
            }
            default -> {
                context.fill(x + 4, y, x + 6, y + 10, 0xFFB77CE0);
                context.fill(x, y + 4, x + 10, y + 6, 0xFFB77CE0);
                context.fill(x + 3, y + 3, x + 7, y + 7, 0xFFEAD0FF);
            }
        }
    }

    @Override
    public void onInitializeClient() {
        ParticleFactoryRegistry factories = ParticleFactoryRegistry.getInstance();
        factories.register(VerdenParticles.FIRE_SPARK, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xFF8738, 0.13F, 18));
        factories.register(VerdenParticles.LIGHT_SHARD, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0xDCC6FF, 0.105F, 14));
        factories.register(VerdenParticles.FIREFLY, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenFireflyParticle(world, x, y, z, sprites));
        factories.register(VerdenParticles.HEALING_MOTE, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x72E0A7, 0.12F, 22));
        // A folhagem possui pixels transparentes; cutout evita um bloco opaco ao redor das folhas.
        BlockRenderLayerMap.INSTANCE.putBlock(VerdenWorldMod.VERDEN_PLANTER, RenderLayer.getCutout());
        EntityModelLayerRegistry.registerModelLayer(CargoCartModel.LAYER, CargoCartModel::getTexturedModelData);
        EntityRendererRegistry.register(VerdenWorldMod.CARGO_CART_ENTITY, CargoCartRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY, PassengerCarriageRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.SAILING_BOAT_ENTITY, SailingBoatRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.MERCHANT_SHIP_ENTITY, MerchantShipRenderer::new);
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
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            if (techniqueKey.wasPressed()) ClientPlayNetworking.send(new VerdenCombatActionPayload("technique"));
            if (dodgeKey.wasPressed()) ClientPlayNetworking.send(new VerdenCombatActionPayload("dodge"));
            for (int i = 0; i < ABILITY_KEYS.length; i++) {
                while (ABILITY_KEYS[i].wasPressed())
                    ClientPlayNetworking.send(new VerdenAbilityPayload("use", "", i));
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
        EntityRendererRegistry.register(VerdenWorldMod.RESIDENT, VerdenResidentRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.LYCANTHROPE, VerdenLycanthropeRenderer::new);
        MedievalClient.register();
        ItemTooltips.register();
        CapitalFlyoverTrigger.register();
        for (String name : new String[] {"estandarte_jord", "estandarte_flerin", "vaso_ipe", "tapecaria_flerin"}) {
            BlockRenderLayerMap.INSTANCE.putBlock(
                    net.minecraft.registry.Registries.BLOCK.get(VerdenWorldMod.id(name)), RenderLayer.getCutout());
        }
        BlockRenderLayerMap.INSTANCE.putBlock(net.minecraft.registry.Registries.BLOCK.get(
                VerdenWorldMod.id("vitral_purpura")), RenderLayer.getTranslucent());
        RaceTraitFeature.register();
        AppearanceFeature.register();
        CompassHud.register();
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenJournalPayload.ID,
                (payload, context) -> context.client().setScreen(new JournalScreen(payload.data())));
        KeyBinding journalKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.journal", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (journalKey.wasPressed() && client.player != null && client.currentScreen == null)
                ClientPlayNetworking.send(new io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload(""));
        });
        KeyBinding appearanceKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.appearance", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (appearanceKey.wasPressed() && client.player != null && client.currentScreen == null)
                client.setScreen(new AppearanceScreen());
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
        });
        // Aura não ocupa mais a tela durante a exploração. O valor permanece
        // disponível nos sistemas de personagem e grimório, sem HUD persistente.
        ClientPlayNetworking.registerGlobalReceiver(VerdenIntroductionPayload.ID, (payload, context) -> {
            if (payload.stage() >= 99) context.client().setScreen(new VerdenArrivalScreen());
            else if (payload.stage() == 7) context.client().setScreen(new CharacterIdentityScreen(""));
            else context.client().setScreen(new VerdenIntroductionScreen(payload.stage(), payload.choice()));
        });
        ClientPlayNetworking.registerGlobalReceiver(io.github.lukvi.verdenworld.network.VerdenDialoguePayload.ID,
                (payload, context) -> context.client().setScreen(new ResidentDialogueScreen(payload)));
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
            MinecraftClient.getInstance().setScreen(new VerdenMapScreen());
            return TypedActionResult.success(player.getStackInHand(hand));
        });
    }
}
