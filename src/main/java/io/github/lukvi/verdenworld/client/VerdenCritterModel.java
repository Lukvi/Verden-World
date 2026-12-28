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
    private final ModelPart root, wingRight, wingLeft, hindRight, hindLeft;

    public VerdenCritterModel(ModelPart root, WildLife.Kind kind) {
        this.root = root;
        wingRight = root.getChild("wing_r");
        wingLeft = root.getChild("wing_l");
        boolean butterfly = kind == WildLife.Kind.BUTTERFLY;
        hindRight = butterfly ? root.getChild("hind_r") : null;
        hindLeft = butterfly ? root.getChild("hind_l") : null;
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
        };
    }

    @Override public void setAngles(VerdenCritterEntity entity, float limbAngle, float limbDistance,
                                    float age, float headYaw, float headPitch) {
        WildLife.Kind kind = entity.variant().kind;
        float phase = age + entity.getId() * 7;
        if (kind == WildLife.Kind.BUTTERFLY) {
            // Pousada, abre e fecha as asas devagar.
            float up = entity.perched() ? 0.7F + MathHelper.sin(phase * 0.12F) * 0.65F
                    : 0.35F + MathHelper.sin(phase * 0.9F) * 0.9F;
            setWings(wingRight, wingLeft, up, 0F);
            setWings(hindRight, hindLeft, up * 0.85F, 0F);
        } else if (entity.perched()) {
            // Asas dobradas para baixo e para trás.
            setWings(wingRight, wingLeft, -1.3F, 0.75F);
        } else if (kind == WildLife.Kind.GULL) {
            // Plana a maior parte do tempo, com algumas batidas.
            float beat = MathHelper.sin(phase * 0.04F) > 0.4F ? MathHelper.sin(phase * 0.55F) * 0.7F : 0.08F;
            setWings(wingRight, wingLeft, beat + 0.12F, 0.12F);
        } else {
            setWings(wingRight, wingLeft, MathHelper.sin(phase * 1.5F) * 0.95F, 0.12F);
        }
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
