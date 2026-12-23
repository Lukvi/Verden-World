package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.MathHelper;

/** Geometria cúbica própria da carroça de carga, sem modelos de blocos vanilla. */
public final class CargoCartModel {
    public static final net.minecraft.client.render.entity.model.EntityModelLayer LAYER =
            new net.minecraft.client.render.entity.model.EntityModelLayer(
                    net.minecraft.util.Identifier.of("verden_world", "cargo_cart"), "main");

    private final ModelPart root;
    private final ModelPart[] wheels;

    public CargoCartModel(ModelPart root) {
        this.root = root;
        ModelPart cart = root.getChild("cart");
        this.wheels = new ModelPart[] {
                cart.getChild("wheel_left_front"), cart.getChild("wheel_right_front"),
                cart.getChild("wheel_left_rear"), cart.getChild("wheel_right_rear")
        };
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData cart = root.addChild("cart", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 19.0F, 0.0F));

        cart.addChild("bed", ModelPartBuilder.create().uv(0, 32)
                .cuboid(-10.0F, -5.0F, -13.0F, 20.0F, 3.0F, 26.0F),
                ModelTransform.NONE);

        // Laterais reforçadas e travessas frontais/traseiras.
        cart.addChild("left_side", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-10.0F, -12.0F, -13.0F, 2.0F, 7.0F, 26.0F),
                ModelTransform.NONE);
        cart.addChild("right_side", ModelPartBuilder.create().uv(64, 0)
                .cuboid(8.0F, -12.0F, -13.0F, 2.0F, 7.0F, 26.0F),
                ModelTransform.NONE);
        cart.addChild("front_board", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-8.0F, -12.0F, 11.0F, 16.0F, 7.0F, 2.0F),
                ModelTransform.NONE);
        cart.addChild("rear_board", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-8.0F, -12.0F, -13.0F, 16.0F, 7.0F, 2.0F),
                ModelTransform.NONE);

        // Longarinas, eixo transversal e quatro rodas quadradas estilizadas.
        cart.addChild("left_runner", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-11.0F, -2.0F, -12.0F, 2.0F, 3.0F, 24.0F),
                ModelTransform.NONE);
        cart.addChild("right_runner", ModelPartBuilder.create().uv(0, 0)
                .cuboid(9.0F, -2.0F, -12.0F, 2.0F, 3.0F, 24.0F),
                ModelTransform.NONE);
        cart.addChild("axle_front", ModelPartBuilder.create().uv(64, 32)
                .cuboid(-14.0F, 0.0F, 6.0F, 28.0F, 2.0F, 2.0F),
                ModelTransform.NONE);
        cart.addChild("axle_rear", ModelPartBuilder.create().uv(64, 32)
                .cuboid(-14.0F, 0.0F, -8.0F, 28.0F, 2.0F, 2.0F),
                ModelTransform.NONE);

        addWheel(cart, "wheel_left_front", -12.0F, 1.0F, 8.0F);
        addWheel(cart, "wheel_right_front", 12.0F, 1.0F, 8.0F);
        addWheel(cart, "wheel_left_rear", -12.0F, 1.0F, -8.0F);
        addWheel(cart, "wheel_right_rear", 12.0F, 1.0F, -8.0F);

        // Varais frontais de madeira com ponteira metálica.
        cart.addChild("left_shaft", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-10.0F, -3.0F, 12.0F, 2.0F, 2.0F, 22.0F),
                ModelTransform.NONE);
        cart.addChild("right_shaft", ModelPartBuilder.create().uv(0, 0)
                .cuboid(8.0F, -3.0F, 12.0F, 2.0F, 2.0F, 22.0F),
                ModelTransform.NONE);
        cart.addChild("hitch", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-3.0F, -4.0F, 31.0F, 6.0F, 3.0F, 3.0F),
                ModelTransform.NONE);

        return TexturedModelData.of(data, 128, 64);
    }

    private static void addWheel(ModelPartData cart, String name, float x, float y, float z) {
        cart.addChild(name, ModelPartBuilder.create().uv(64, 0)
                .cuboid(-2.0F, -4.0F, -4.0F, 4.0F, 8.0F, 8.0F),
                ModelTransform.pivot(x, y, z));
    }

    public void animate(VerdenCargoCartEntity entity, float tickDelta) {
        float speed = (float) entity.getVelocity().horizontalLength();
        float rotation = speed > 0.002F
                ? (entity.age + tickDelta) * Math.min(0.9F, speed * 2.8F) : 0.0F;
        for (ModelPart wheel : wheels) wheel.pitch = rotation;
    }

    public void render(net.minecraft.client.util.math.MatrixStack matrices,
                       net.minecraft.client.render.VertexConsumer vertices,
                       int light, int overlay) {
        root.render(matrices, vertices, light, overlay, 0xFFFFFFFF);
    }
}
