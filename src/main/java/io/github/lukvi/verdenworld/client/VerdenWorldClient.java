package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.client.VerdenResidentRenderer;
import io.github.lukvi.verdenworld.client.cinematic.LysCinematicRenderer;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionPayload;
import io.github.lukvi.verdenworld.network.VerdenLycanthropyPayload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CargoCartModel.LAYER, CargoCartModel::getTexturedModelData);
        EntityRendererRegistry.register(VerdenWorldMod.CARGO_CART_ENTITY, CargoCartRenderer::new);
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
        EntityModelLayerRegistry.registerModelLayer(LycanthropyPlayerModel.LAYER,
                LycanthropyPlayerModel::getTexturedModelData);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer,
                registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new LycanthropyPlayerFeature(playerRenderer,
                        context.getPart(LycanthropyPlayerModel.LAYER)));
            }
        });
        EntityRendererRegistry.register(VerdenWorldMod.RESIDENT, VerdenResidentRenderer::new);
        EntityRendererRegistry.register(VerdenWorldMod.LYCANTHROPE, VerdenLycanthropeRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(VerdenAuraPayload.ID, (payload, context) -> {
            currentAura = Math.max(0, payload.current());
            maximumAura = Math.max(1, payload.maximum());
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenLycanthropyPayload.ID, (payload, context) ->
                LycanthropyClientState.update(payload.entityId(), payload.transformed()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                LycanthropyClientState.clear());
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            int x = client.getWindow().getScaledWidth() / 2 - 50;
            int y = client.getWindow().getScaledHeight() - 58;
            drawContext.fill(x, y, x + 100, y + 5, 0xCC211B25);
            int fill = Math.max(0, Math.min(100, currentAura * 100 / maximumAura));
            drawContext.fill(x, y, x + fill, y + 5, 0xFF9B68C9);
            drawContext.drawTextWithShadow(client.textRenderer,
                    Text.literal("Aura " + currentAura + "/" + maximumAura), x + 22, y - 11, 0xFFE6D7F5);
            if (LycanthropyClientState.isTransformed(client.player.getUuid())) {
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal("Forma bestial"), x + 25, y - 24, 0xFFD77A72);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenIntroductionPayload.ID, (payload, context) -> {
            if (payload.stage() >= 99) context.client().setScreen(new VerdenArrivalScreen());
            else if (payload.stage() == 7) context.client().setScreen(new CharacterIdentityScreen(""));
            else context.client().setScreen(new VerdenIntroductionScreen(payload.stage(), payload.choice()));
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenCharacterSheetPayload.ID, (payload, context) ->
                context.client().setScreen(new CharacterSheetScreen(payload.data())));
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
