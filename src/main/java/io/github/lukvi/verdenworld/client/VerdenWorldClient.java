package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import io.github.lukvi.verdenworld.core.AuraHudPolicy;
import io.github.lukvi.verdenworld.client.VerdenResidentRenderer;
import io.github.lukvi.verdenworld.client.cinematic.LysCinematicRenderer;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionPayload;
import io.github.lukvi.verdenworld.network.VerdenLycanthropyPayload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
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
            case "light_ray" -> {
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
        factories.register(VerdenParticles.HEALING_MOTE, sprites -> (type, world, x, y, z, vx, vy, vz) ->
                new VerdenMagicParticle(world, x, y, z, vx, vy, vz, sprites, 0x72E0A7, 0.12F, 22));
        // A folhagem possui pixels transparentes; cutout evita um bloco opaco ao redor das folhas.
        BlockRenderLayerMap.INSTANCE.putBlock(VerdenWorldMod.VERDEN_PLANTER, RenderLayer.getCutout());
        EntityModelLayerRegistry.registerModelLayer(CargoCartModel.LAYER, CargoCartModel::getTexturedModelData);
        EntityRendererRegistry.register(VerdenWorldMod.CARGO_CART_ENTITY, CargoCartRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.TAVERN_SEAT, TavernSeatRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.LYS_CINEMATIC, LysCinematicRenderer::new);
        int[] keyCodes = {GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V};
        for (int i = 0; i < ABILITY_KEYS.length; i++) {
            ABILITY_KEYS[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.verden_world.ability_" + (i + 1), InputUtil.Type.KEYSYM, keyCodes[i],
                    "category.verden_world"));
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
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
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            int x = client.getWindow().getScaledWidth() / 2 - 65;
            int y = client.getWindow().getScaledHeight() - 91;
            boolean lowAura = AuraHudPolicy.isLow(currentAura, maximumAura);
            int auraGlow = lowAura ? 0xFFE18B62 : 0xFFB77CE0;
            int auraCore = lowAura ? 0xFFFFD2A6 : 0xFFEAD0FF;
            int auraHighlight = lowAura ? 0xFFFFE2C5 : 0xFFE4BFFF;
            int auraFrame = lowAura ? 0xFFC36C4F : 0xFF9B68C9;

            // O tom violeta muda para âmbar quando a reserva está baixa; sem flashes
            // ou pulsos, mantendo o alerta legível e confortável.
            drawContext.fill(x + 2, y + 2, x + 132, y + 30, 0x88000000);
            drawContext.fill(x, y, x + 130, y + 28, 0xE510171D);
            drawContext.fill(x + 1, y + 1, x + 129, y + 27, 0xFF28302F);
            drawContext.fill(x + 1, y + 1, x + 129, y + 2, auraFrame);
            drawContext.fill(x + 1, y + 26, x + 129, y + 27,
                    lowAura ? 0xFF704334 : 0xFF55406D);

            drawAuraGlyph(drawContext, x + 8, y + 7, auraGlow, auraCore);
            drawContext.drawTextWithShadow(client.textRenderer,
                    Text.translatable("hud.verden_world.aura", currentAura, maximumAura),
                    x + 27, y + 4, lowAura ? 0xFFFFD2B7 : 0xFFE9D8F7);

            int filledSegments = AuraHudPolicy.filledSegments(currentAura, maximumAura, 12);
            for (int segment = 0; segment < 12; segment++) {
                int segmentX = x + 27 + segment * 8;
                int color = segment < filledSegments ? auraGlow : 0xFF493D52;
                drawContext.fill(segmentX, y + 17, segmentX + 7, y + 23, color);
                if (segment < filledSegments)
                    drawContext.fill(segmentX + 1, y + 17, segmentX + 6, y + 18, auraHighlight);
            }

            // Quatro espaços sincronizados com o estado persistente do servidor.
            // Os nomes são abreviados pelo renderizador para caber sem cobrir a hotbar.
            for (int slot = 0; slot < ABILITY_KEYS.length; slot++) {
                int slotX = x + slot * 33;
                drawContext.fill(slotX, y + 31, slotX + 31, y + 54, 0xE510171D);
                drawContext.fill(slotX + 1, y + 32, slotX + 30, y + 53, 0xFF28302F);
                drawContext.fill(slotX + 1, y + 32, slotX + 30, y + 33, 0xFF76558F);
                // Exibe a tecla realmente configurada pelo jogador, inclusive remapeamentos.
                String keyLabel = client.textRenderer.trimToWidth(
                        ABILITY_KEYS[slot].getBoundKeyLocalizedText().getString(), 22);
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(keyLabel),
                        slotX + 3, y + 36, 0xFFEAD0FF);
                int cooldownSeconds = io.github.lukvi.verdenworld.core.AbilityCooldownHudPolicy.secondsAt(abilityCooldownsPacked, slot);
                if (cooldownSeconds > 0) {
                    String cooldownLabel = cooldownSeconds + "s";
                    int labelWidth = client.textRenderer.getWidth(cooldownLabel);
                    drawContext.drawTextWithShadow(client.textRenderer, cooldownLabel,
                            slotX + 28 - labelWidth, y + 36, 0xFFFFC58A);
                }
                String abilityData = equippedAbilityNames[slot];
                if (abilityData == null || abilityData.isBlank()) {
                    Text empty = Text.translatable("hud.verden_world.ability_empty");
                    drawContext.drawText(client.textRenderer, empty, slotX + 12, y + 36, 0xFF9B9B9B, false);
                } else {
                    int separator = abilityData.indexOf('|');
                    String effect = separator < 0 ? "" : abilityData.substring(0, separator);
                    String abilityName = separator < 0 ? abilityData : abilityData.substring(separator + 1);
                    drawAbilityGlyph(drawContext, slotX + 2, y + 43, effect);
                    String shortName = client.textRenderer.trimToWidth(abilityName, 17);
                    drawContext.drawText(client.textRenderer, shortName, slotX + 14, y + 44,
                            0xFFF1E8F7, false);
                }
            }

            if (LycanthropyClientState.isTransformed(client.player.getUuid())) {
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.translatable("hud.verden_world.beast_form"), x + 40, y - 12, 0xFFD77A72);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenIntroductionPayload.ID, (payload, context) -> {
            if (payload.stage() >= 99) context.client().setScreen(new VerdenArrivalScreen());
            else if (payload.stage() == 7) context.client().setScreen(new CharacterIdentityScreen(""));
            else context.client().setScreen(new VerdenIntroductionScreen(payload.stage(), payload.choice()));
        });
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
