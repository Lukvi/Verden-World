package io.github.lukvi.verdenworld.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.lukvi.verdenworld.core.NightSkyPolicy;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/** Cortinas de aurora no céu do norte, desenhadas como luz somada ao fundo. */
final class AuroraRenderer {
    private static final int SEGMENTS = 96;
    /** Altura relativa, cor e brilho de cada linha da cortina, de baixo para cima. */
    private static final float[][] ROWS = {
            {0.00F, 0.25F, 1.00F, 0.55F, 0.00F},
            {0.12F, 0.30F, 1.00F, 0.60F, 0.55F},
            {0.42F, 0.15F, 0.80F, 0.85F, 0.26F},
            {1.00F, 0.55F, 0.25F, 0.95F, 0.00F}};

    private AuroraRenderer() { }

    static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (AmbienceSettings.off() || client.world == null || context.matrixStack() == null
                    || client.world.getRegistryKey() != World.OVERWORLD || client.world.isRaining()) return;
            var camera = context.camera().getPos();
            float strength = NightSkyPolicy.auroraStrength(client.world.getTimeOfDay());
            if (strength <= 0 || !VerdenNightSky.nearNorth(camera.x, camera.z)) return;
            float time = (client.world.getTime() % 240000L) + context.tickCounter().getTickDelta(false);
            float far = Math.max(96, client.options.getClampedViewDistance() * 16) * 0.9F;
            Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();

            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                    VertexFormats.POSITION_COLOR);
            for (int band = 0; band < 3; band++)
                for (int i = 0; i < SEGMENTS; i++)
                    for (int row = 0; row < ROWS.length - 1; row++) {
                        vertex(buffer, matrix, far, band, i, row, time, strength);
                        vertex(buffer, matrix, far, band, i + 1, row, time, strength);
                        vertex(buffer, matrix, far, band, i + 1, row + 1, time, strength);
                        vertex(buffer, matrix, far, band, i, row + 1, time, strength);
                    }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        });
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, float far, int band, int i, int row,
                               float time, float strength) {
        float u = i / (float) SEGMENTS, x = (u - 0.5F) * far * (2.6F - band * 0.3F);
        double wave = Math.sin(u * 11 + band * 2.1 + time * 0.006) + 0.5 * Math.sin(u * 23 - time * 0.011 + band);
        float z = -far * (0.62F + band * 0.13F) + (float) wave * far * 0.07F;
        float bottom = far * (0.16F + band * 0.09F) + (float) Math.sin(u * 7 - time * 0.004 + band * 4) * far * 0.04F;
        float height = far * (0.34F + 0.12F * (float) Math.sin(u * 17 + time * 0.007 + band));
        // Raios verticais correndo pela cortina e pontas que somem.
        float ray = 0.62F + 0.38F * (float) Math.sin(u * 140 + Math.sin(u * 31 + time * 0.02) * 3 + band);
        float edge = Math.min(1F, Math.min(u, 1 - u) * 5);
        float[] line = ROWS[row];
        buffer.vertex(matrix, x, bottom + height * line[0], z)
                .color(line[1], line[2], line[3], line[4] * ray * edge * strength * (1F - band * 0.22F));
    }
}
