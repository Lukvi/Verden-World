package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.SpellMesh;
import io.github.lukvi.verdenworld.entity.SpellEffectEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Desenha os modelos 3D dos feitiços, sempre luminosos. */
public final class SpellRenderer extends EntityRenderer<SpellEffectEntity> {
    private static final Identifier WHITE = VerdenWorldMod.id("textures/entity/spell_white.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    public SpellRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    /** Usado pelo mundo e pelas telas. */
    static void draw(MatrixStack matrices, VertexConsumerProvider consumers, String form, String school, float age,
                     float opacity) {
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(WHITE));
        MatrixStack.Entry entry = matrices.peek();
        SpellMesh.build(form, school, age, (ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, argb) -> {
            int alpha = Math.round((argb >>> 24) * opacity);
            int color = alpha << 24 | argb & 0xFFFFFF;
            vertex(buffer, entry, ax, ay, az, color, 0, 0);
            vertex(buffer, entry, bx, by, bz, color, 1, 0);
            vertex(buffer, entry, cx, cy, cz, color, 1, 1);
            vertex(buffer, entry, dx, dy, dz, color, 0, 1);
        });
    }

    private static void vertex(VertexConsumer buffer, MatrixStack.Entry entry, float x, float y, float z, int color,
                               float u, float v) {
        buffer.vertex(entry, x, y, z).color(color).texture(u, v).overlay(OverlayTexture.DEFAULT_UV)
                .light(FULL_BRIGHT).normal(entry, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public void render(SpellEffectEntity spell, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        float age = spell.age + tickDelta;
        float opacity = Math.max(0.0F, Math.min(1.0F, Math.min(age / 3.0F, (spell.life() - age) / 5.0F)));
        MinecraftClient client = MinecraftClient.getInstance();
        // De dentro, em primeira pessoa, a cúpula fica quase transparente para não tapar a visão.
        if (client.player != null && spell.followId() == client.player.getId()
                && client.options.getPerspective().isFirstPerson()
                && (spell.form().equals("shield") || spell.form().equals("pillar"))) opacity *= 0.18F;
        if (opacity <= 0.01F) return;
        matrices.push();
        String form = spell.form().startsWith("circle") ? "circle" : spell.form();
        float lift = switch (form) {
            case "circle", "wave" -> 0.06F;
            case "shield" -> 1.0F;
            default -> 0.0F;
        };
        matrices.translate(0.0F, lift, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-spell.getYaw(tickDelta)));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(spell.getPitch(tickDelta)));
        float grow = spell.form().equals("wave") ? Math.min(1.0F, age / Math.max(1.0F, spell.life() - 3.0F)) : 1.0F;
        float size = spell.scale() * Math.max(0.08F, grow);
        matrices.scale(size, spell.form().equals("wave") ? 1.0F : size, size);
        draw(matrices, consumers, form, spell.school(), age, opacity);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(SpellEffectEntity entity) {
        return WHITE;
    }
}
