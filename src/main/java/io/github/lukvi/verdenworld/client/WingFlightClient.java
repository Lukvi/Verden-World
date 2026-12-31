package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.WingGasPolicy;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * Voo das Asas de Ferro por cima do voo de élitra do jogo (gravidade, mergulho e subida são dele):
 * propulsão a gás, decolagem do chão, freio de ar e impulso. O movimento do jogador é do cliente.
 */
final class WingFlightClient {
    private static float gas = WingGasPolicy.FULL;
    private static int gliding, takeoff;
    private static boolean jumpWas, sprintWas;

    private WingFlightClient() { }

    private static boolean wearing(ClientPlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.CHEST).isOf(MedievalContent.ASAS_DE_FERRO);
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(WingFlightClient::tick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity player = client.player;
            if (player == null || client.options.hudHidden || player.isCreative() || player.isSpectator()
                    || !wearing(player) || !player.isFallFlying() && gas >= WingGasPolicy.FULL) return;
            // Barra em pé, ao lado da mira.
            int x = context.getScaledWindowWidth() / 2 + 16, y = context.getScaledWindowHeight() / 2 - 22;
            int height = 44, fill = Math.round((height - 2) * gas / WingGasPolicy.FULL);
            context.fill(x, y, x + 5, y + height, 0xA0101018);
            context.fill(x + 1, y + height - 1 - fill, x + 4, y + height - 1,
                    gas < WingGasPolicy.TAKEOFF ? 0xFFE0603A : 0xFF8FD8FF);
        });
    }

    private static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.isPaused()) return;
        boolean jump = client.options.jumpKey.isPressed(), sneak = client.options.sneakKey.isPressed(),
                sprint = client.options.sprintKey.isPressed();
        boolean jumped = jump && !jumpWas, dashed = sprint && !sprintWas;
        jumpWas = jump;
        sprintWas = sprint;
        if (!wearing(player) || player.getAbilities().flying || player.isTouchingWater() || player.hasVehicle()) {
            gliding = 0;
            takeoff = 0;
            gas = WingGasPolicy.refill(gas, player.isOnGround());
            return;
        }
        if (player.isCreative()) gas = WingGasPolicy.FULL;
        if (player.isOnGround()) {
            gas = WingGasPolicy.refill(gas, true);
            if (sneak && jumped && gas >= WingGasPolicy.TAKEOFF) {
                gas = WingGasPolicy.spend(gas, WingGasPolicy.TAKEOFF);
                Vec3d ahead = Vec3d.fromPolar(0.0F, player.getYaw());
                player.setVelocity(ahead.x * 0.5D, 1.25D, ahead.z * 0.5D);
                takeoff = 9;
                vapour(player, 40, 0.5D);
            }
        }
        // Depois do salto, abre as asas sozinho.
        if (takeoff > 0 && --takeoff == 0 && !player.isOnGround() && player.checkFallFlying())
            player.networkHandler.sendPacket(
                    new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
        if (!player.isFallFlying()) {
            gliding = 0;
            if (!player.isOnGround()) gas = WingGasPolicy.refill(gas, false);
            return;
        }
        gliding++;
        Vec3d look = player.getRotationVector(), speed = player.getVelocity();
        if (jump && gliding > 6 && gas >= WingGasPolicy.THRUST) {
            gas = WingGasPolicy.spend(gas, WingGasPolicy.THRUST);
            player.setVelocity(speed.add(look.multiply(1.35D).subtract(speed).multiply(0.11D))
                    .add(look.multiply(0.03D)));
            vapour(player, 3, 0.15D);
        } else if (dashed && gas >= WingGasPolicy.BURST) {
            gas = WingGasPolicy.spend(gas, WingGasPolicy.BURST);
            player.setVelocity(speed.multiply(0.5D).add(look.multiply(1.5D)));
            vapour(player, 30, 0.4D);
        } else if (sneak) {
            // Asas contra o vento; com gás, quase parado no ar.
            double fall = speed.y;
            if (gas >= WingGasPolicy.HOVER) {
                gas = WingGasPolicy.spend(gas, WingGasPolicy.HOVER);
                fall = Math.max(speed.y * 0.7D, -0.06D);
                vapour(player, 1, 0.3D);
            }
            player.setVelocity(speed.x * 0.9D, fall, speed.z * 0.9D);
        } else {
            gas = WingGasPolicy.refill(gas, false);
        }
    }

    /** O jato das válvulas, saindo das costas. */
    private static void vapour(ClientPlayerEntity player, int count, double spread) {
        Vec3d back = player.getRotationVector().multiply(-0.8D);
        var random = player.getRandom();
        for (int i = 0; i < count; i++)
            player.getWorld().addParticle(ParticleTypes.CLOUD,
                    player.getX() + back.x + (random.nextDouble() - 0.5D) * spread,
                    player.getY() + 0.6D + back.y + (random.nextDouble() - 0.5D) * spread,
                    player.getZ() + back.z + (random.nextDouble() - 0.5D) * spread,
                    back.x * 0.25D, back.y * 0.25D - 0.02D, back.z * 0.25D);
        if (count > 10 || player.age % 5 == 0)
            player.playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH, count > 10 ? 0.6F : 0.2F, 1.6F);
    }
}
