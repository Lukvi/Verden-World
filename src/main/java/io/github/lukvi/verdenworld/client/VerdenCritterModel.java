package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WildLife;
import io.github.lukvi.verdenworld.entity.VerdenCritterEntity;
import java.util.function.Supplier;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Bate as asas em voo e as recolhe no pouso. */
public final class VerdenCritterModel extends EntityModel<VerdenCritterEntity> {
    private final ModelPart root;

    public VerdenCritterModel(ModelPart root) {
        this.root = root;
    }

    public static EntityModelLayer layer(WildLife.Variant variant) {
        return new EntityModelLayer(Identifier.of("verden_world", "critter_" + variant.id), "main");
    }

    public static Supplier<TexturedModelData> data(WildLife.Variant variant) {
        return switch (variant) {
            case SABIA -> LifeGeometry::sabia;
            case AZULAO -> LifeGeometry::azulao;
            case CANARIO -> LifeGeometry::canario;
            case GAIVOTA -> LifeGeometry::gaivota;
            case BORBOLETA_DOURADA -> LifeGeometry::borboleta_dourada;
            case BORBOLETA_AZUL -> LifeGeometry::borboleta_azul;
            case BORBOLETA_IPE -> LifeGeometry::borboleta_ipe;
            case SAPO_VERDE -> LifeGeometry::sapo_verde;
            case SAPO_DO_BREJO -> LifeGeometry::sapo_do_brejo;
            case PERERECA_AZUL -> LifeGeometry::perereca_azul;
            case PEIXE_DOURADO -> LifeGeometry::peixe_dourado;
            case TRUTA_PRATEADA -> LifeGeometry::truta_prateada;
            case PEIXE_RUBRO -> LifeGeometry::peixe_rubro;
        };
    }

    @Override public void setAngles(VerdenCritterEntity entity, float limbAngle, float limbDistance,
                                    float age, float headYaw, float headPitch) {
        WildLife.Kind kind = entity.variant().kind;
        float phase = age + entity.getId() * 7;
        root.pitch = 0F;
        switch (kind) {
            case FROG -> {
                // No ar, as pernas se esticam; parado, o papo pulsa.
                boolean air = !entity.isOnGround();
                root.pitch = air ? -0.3F : 0F;
                part("thigh_r").pitch = air ? 0.9F : 0F;
                part("thigh_l").pitch = air ? 0.9F : 0F;
                part("throat").xScale = 1F + Math.max(0F, MathHelper.sin(phase * 0.25F)) * 0.3F;
            }
            case FISH -> {
                float wag = MathHelper.sin(phase * (entity.isTouchingWater() ? 0.6F : 1.4F)) * 0.45F;
                part("tail_base").yaw = wag * 0.5F;
                part("tail").yaw = wag;
                part("tail_low").yaw = wag;
                if (!entity.isTouchingWater()) {
                    float rise = (float) (entity.getY() - entity.prevY);
                    root.pitch = -MathHelper.clamp(rise * 2.5F, -1.1F, 1.1F);
                }
            }
            case BUTTERFLY -> {
                // Pousada, abre e fecha as asas devagar.
                float up = entity.perched() ? 0.7F + MathHelper.sin(phase * 0.12F) * 0.65F
                        : 0.35F + MathHelper.sin(phase * 0.9F) * 0.9F;
                setWings(part("wing_r"), part("wing_l"), up, 0F);
                setWings(part("hind_r"), part("hind_l"), up * 0.85F, 0F);
            }
            case SONGBIRD, GULL -> {
                float up;
                float back = 0.12F;
                if (entity.perched()) {
                    up = -1.3F; // asas dobradas para baixo e para trás
                    back = 0.75F;
                } else if (kind == WildLife.Kind.GULL) {
                    // Plana a maior parte do tempo, com algumas batidas.
                    up = (MathHelper.sin(phase * 0.04F) > 0.4F ? MathHelper.sin(phase * 0.55F) * 0.7F : 0.08F) + 0.12F;
                } else {
                    up = MathHelper.sin(phase * 1.5F) * 0.95F;
                }
                setWings(part("wing_r"), part("wing_l"), up, back);
            }
        }
    }

    private ModelPart part(String name) {
        return root.getChild(name);
    }

    private static void setWings(ModelPart right, ModelPart left, float up, float back) {
        right.roll = up;
        left.roll = -up;
        right.yaw = back;
        left.yaw = -back;
    }

    @Override public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
