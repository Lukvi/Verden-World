package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/vida.py. Não edite à mão. */
final class LifeGeometry {
    public static TexturedModelData sabia() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-1.5F, -2.0F, -2.4F, 3.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 19.4F, -2.1F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(20, 8)
                .cuboid(-0.5F, -0.6F, -3.6F, 1.0F, 1.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(28, 0)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 4.0F),
                ModelTransform.of(0.0F, 19.6F, 2.5F, 0.15F, 0.0F, 0.0F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(42, 0)
                .cuboid(-6.0F, -0.25F, -1.8F, 6.0F, 0.5F, 3.4F),
                ModelTransform.of(-1.5F, 19.2F, -0.4F, 0.0F, 0.12F, 0.5F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(0, 8)
                .cuboid(0.0F, -0.25F, -1.8F, 6.0F, 0.5F, 3.4F),
                ModelTransform.of(1.5F, 19.2F, -0.4F, 0.0F, -0.12F, -0.5F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData azulao() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-1.5F, -2.0F, -2.4F, 3.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 19.4F, -2.1F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(20, 8)
                .cuboid(-0.5F, -0.6F, -3.6F, 1.0F, 1.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(28, 0)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 4.0F),
                ModelTransform.of(0.0F, 19.6F, 2.5F, 0.15F, 0.0F, 0.0F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(42, 0)
                .cuboid(-6.0F, -0.25F, -1.8F, 6.0F, 0.5F, 3.4F),
                ModelTransform.of(-1.5F, 19.2F, -0.4F, 0.0F, 0.12F, 0.5F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(0, 8)
                .cuboid(0.0F, -0.25F, -1.8F, 6.0F, 0.5F, 3.4F),
                ModelTransform.of(1.5F, 19.2F, -0.4F, 0.0F, -0.12F, -0.5F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData canario() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -1.5F, -2.0F, 3.0F, 3.0F, 4.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(14, 0)
                .cuboid(-1.5F, -2.0F, -2.4F, 3.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 19.4F, -1.6F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(12, 7)
                .cuboid(-0.5F, -0.6F, -3.6F, 1.0F, 1.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(0, 7)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 3.0F),
                ModelTransform.of(0.0F, 19.6F, 2.0F, 0.15F, 0.0F, 0.0F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(26, 0)
                .cuboid(-5.0F, -0.25F, -1.8F, 5.0F, 0.5F, 3.4F),
                ModelTransform.of(-1.5F, 19.2F, -0.4F, 0.0F, 0.12F, 0.5F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(44, 0)
                .cuboid(0.0F, -0.25F, -1.8F, 5.0F, 0.5F, 3.4F),
                ModelTransform.of(1.5F, 19.2F, -0.4F, 0.0F, -0.12F, -0.5F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData gaivota() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -1.5F, -3.5F, 3.0F, 3.0F, 7.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(20, 0)
                .cuboid(-1.5F, -2.0F, -2.4F, 3.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 19.4F, -3.1F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(40, 10)
                .cuboid(-0.5F, -0.6F, -3.6F, 1.0F, 1.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(28, 10)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 3.0F),
                ModelTransform.of(0.0F, 19.6F, 3.5F, 0.15F, 0.0F, 0.0F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-10.0F, -0.25F, -1.8F, 10.0F, 0.5F, 3.4F),
                ModelTransform.of(-1.5F, 19.2F, -0.4F, 0.0F, 0.12F, 0.5F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(0, 10)
                .cuboid(0.0F, -0.25F, -1.8F, 10.0F, 0.5F, 3.4F),
                ModelTransform.of(1.5F, 19.2F, -0.4F, 0.0F, -0.12F, -0.5F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData borboleta_dourada() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(46, 0)
                .cuboid(-0.75F, -0.75F, -1.4F, 1.5F, 1.5F, 1.4F),
                ModelTransform.pivot(0.0F, 19.8F, -2.0F));
        p_head.addChild("antenna_r", ModelPartBuilder.create().uv(54, 0)
                .cuboid(-0.25F, -2.4F, -0.25F, 0.5F, 2.4F, 0.5F),
                ModelTransform.of(-0.4F, -0.4F, -1.0F, 0.5F, 0.0F, -0.4F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(10, 0)
                .cuboid(-5.0F, -0.1F, -3.6F, 5.0F, 0.2F, 4.0F),
                ModelTransform.of(-0.4F, 19.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        root.addChild("hind_r", ModelPartBuilder.create().uv(0, 5)
                .cuboid(-4.0F, -0.1F, 0.1F, 4.0F, 0.2F, 3.0F),
                ModelTransform.of(-0.4F, 19.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        p_head.addChild("antenna_l", ModelPartBuilder.create().uv(14, 5)
                .cuboid(-0.25F, -2.4F, -0.25F, 0.5F, 2.4F, 0.5F),
                ModelTransform.of(0.4F, -0.4F, -1.0F, 0.5F, 0.0F, 0.4F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(28, 0)
                .cuboid(0.0F, -0.1F, -3.6F, 5.0F, 0.2F, 4.0F),
                ModelTransform.of(0.4F, 19.5F, 0.0F, 0.0F, 0.0F, -0.6F));
        root.addChild("hind_l", ModelPartBuilder.create().uv(18, 5)
                .cuboid(0.0F, -0.1F, 0.1F, 4.0F, 0.2F, 3.0F),
                ModelTransform.of(0.4F, 19.5F, 0.0F, 0.0F, 0.0F, -0.6F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData borboleta_azul() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(46, 0)
                .cuboid(-0.75F, -0.75F, -1.4F, 1.5F, 1.5F, 1.4F),
                ModelTransform.pivot(0.0F, 19.8F, -2.0F));
        p_head.addChild("antenna_r", ModelPartBuilder.create().uv(54, 0)
                .cuboid(-0.25F, -2.4F, -0.25F, 0.5F, 2.4F, 0.5F),
                ModelTransform.of(-0.4F, -0.4F, -1.0F, 0.5F, 0.0F, -0.4F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(10, 0)
                .cuboid(-5.0F, -0.1F, -3.6F, 5.0F, 0.2F, 4.0F),
                ModelTransform.of(-0.4F, 19.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        root.addChild("hind_r", ModelPartBuilder.create().uv(0, 5)
                .cuboid(-4.0F, -0.1F, 0.1F, 4.0F, 0.2F, 3.0F),
                ModelTransform.of(-0.4F, 19.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        p_head.addChild("antenna_l", ModelPartBuilder.create().uv(14, 5)
                .cuboid(-0.25F, -2.4F, -0.25F, 0.5F, 2.4F, 0.5F),
                ModelTransform.of(0.4F, -0.4F, -1.0F, 0.5F, 0.0F, 0.4F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(28, 0)
                .cuboid(0.0F, -0.1F, -3.6F, 5.0F, 0.2F, 4.0F),
                ModelTransform.of(0.4F, 19.5F, 0.0F, 0.0F, 0.0F, -0.6F));
        root.addChild("hind_l", ModelPartBuilder.create().uv(18, 5)
                .cuboid(0.0F, -0.1F, 0.1F, 4.0F, 0.2F, 3.0F),
                ModelTransform.of(0.4F, 19.5F, 0.0F, 0.0F, 0.0F, -0.6F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData borboleta_ipe() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(46, 0)
                .cuboid(-0.75F, -0.75F, -1.4F, 1.5F, 1.5F, 1.4F),
                ModelTransform.pivot(0.0F, 19.8F, -2.0F));
        p_head.addChild("antenna_r", ModelPartBuilder.create().uv(54, 0)
                .cuboid(-0.25F, -2.4F, -0.25F, 0.5F, 2.4F, 0.5F),
                ModelTransform.of(-0.4F, -0.4F, -1.0F, 0.5F, 0.0F, -0.4F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(10, 0)
                .cuboid(-5.0F, -0.1F, -3.6F, 5.0F, 0.2F, 4.0F),
                ModelTransform.of(-0.4F, 19.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        root.addChild("hind_r", ModelPartBuilder.create().uv(0, 5)
                .cuboid(-4.0F, -0.1F, 0.1F, 4.0F, 0.2F, 3.0F),
                ModelTransform.of(-0.4F, 19.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        p_head.addChild("antenna_l", ModelPartBuilder.create().uv(14, 5)
                .cuboid(-0.25F, -2.4F, -0.25F, 0.5F, 2.4F, 0.5F),
                ModelTransform.of(0.4F, -0.4F, -1.0F, 0.5F, 0.0F, 0.4F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(28, 0)
                .cuboid(0.0F, -0.1F, -3.6F, 5.0F, 0.2F, 4.0F),
                ModelTransform.of(0.4F, 19.5F, 0.0F, 0.0F, 0.0F, -0.6F));
        root.addChild("hind_l", ModelPartBuilder.create().uv(18, 5)
                .cuboid(0.0F, -0.1F, 0.1F, 4.0F, 0.2F, 3.0F),
                ModelTransform.of(0.4F, 19.5F, 0.0F, 0.0F, 0.0F, -0.6F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData sapo_verde() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                ModelTransform.of(0.0F, 22.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        root.addChild("throat", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-2.0F, 0.0F, -3.4F, 4.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 21.6F, 0.0F));
        root.addChild("eye_r", ModelPartBuilder.create().uv(0, 10)
                .cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(-1.9F, 19.4F, -2.0F));
        root.addChild("thigh_r", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-1.2F, -1.5F, -1.5F, 2.4F, 2.6F, 4.0F),
                ModelTransform.of(-3.5F, 22.4F, 1.6F, 0.0F, -0.25F, 0.0F));
        root.addChild("foot_r", ModelPartBuilder.create().uv(8, 10)
                .cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 2.6F),
                ModelTransform.of(-3.3F, 23.5F, 2.6F, 0.0F, 0.45F, 0.0F));
        root.addChild("hand_r", ModelPartBuilder.create().uv(20, 10)
                .cuboid(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 2.6F),
                ModelTransform.of(-3.3F, 23.5F, -3.6F, 0.0F, 0.45F, 0.0F));
        root.addChild("eye_l", ModelPartBuilder.create().uv(30, 10)
                .cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(1.9F, 19.4F, -2.0F));
        root.addChild("thigh_l", ModelPartBuilder.create().uv(38, 0)
                .cuboid(-1.2F, -1.5F, -1.5F, 2.4F, 2.6F, 4.0F),
                ModelTransform.of(3.5F, 22.4F, 1.6F, 0.0F, 0.25F, 0.0F));
        root.addChild("foot_l", ModelPartBuilder.create().uv(38, 10)
                .cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 2.6F),
                ModelTransform.of(3.3F, 23.5F, 2.6F, 0.0F, -0.45F, 0.0F));
        root.addChild("hand_l", ModelPartBuilder.create().uv(50, 10)
                .cuboid(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 2.6F),
                ModelTransform.of(3.3F, 23.5F, -3.6F, 0.0F, -0.45F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData sapo_do_brejo() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                ModelTransform.of(0.0F, 22.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        root.addChild("throat", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-2.0F, 0.0F, -3.4F, 4.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 21.6F, 0.0F));
        root.addChild("eye_r", ModelPartBuilder.create().uv(0, 10)
                .cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(-1.9F, 19.4F, -2.0F));
        root.addChild("thigh_r", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-1.2F, -1.5F, -1.5F, 2.4F, 2.6F, 4.0F),
                ModelTransform.of(-3.5F, 22.4F, 1.6F, 0.0F, -0.25F, 0.0F));
        root.addChild("foot_r", ModelPartBuilder.create().uv(8, 10)
                .cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 2.6F),
                ModelTransform.of(-3.3F, 23.5F, 2.6F, 0.0F, 0.45F, 0.0F));
        root.addChild("hand_r", ModelPartBuilder.create().uv(20, 10)
                .cuboid(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 2.6F),
                ModelTransform.of(-3.3F, 23.5F, -3.6F, 0.0F, 0.45F, 0.0F));
        root.addChild("eye_l", ModelPartBuilder.create().uv(30, 10)
                .cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(1.9F, 19.4F, -2.0F));
        root.addChild("thigh_l", ModelPartBuilder.create().uv(38, 0)
                .cuboid(-1.2F, -1.5F, -1.5F, 2.4F, 2.6F, 4.0F),
                ModelTransform.of(3.5F, 22.4F, 1.6F, 0.0F, 0.25F, 0.0F));
        root.addChild("foot_l", ModelPartBuilder.create().uv(38, 10)
                .cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 2.6F),
                ModelTransform.of(3.3F, 23.5F, 2.6F, 0.0F, -0.45F, 0.0F));
        root.addChild("hand_l", ModelPartBuilder.create().uv(50, 10)
                .cuboid(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 2.6F),
                ModelTransform.of(3.3F, 23.5F, -3.6F, 0.0F, -0.45F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData perereca_azul() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                ModelTransform.of(0.0F, 22.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        root.addChild("throat", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-2.0F, 0.0F, -3.4F, 4.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 21.6F, 0.0F));
        root.addChild("eye_r", ModelPartBuilder.create().uv(0, 10)
                .cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(-1.9F, 19.4F, -2.0F));
        root.addChild("thigh_r", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-1.2F, -1.5F, -1.5F, 2.4F, 2.6F, 4.0F),
                ModelTransform.of(-3.5F, 22.4F, 1.6F, 0.0F, -0.25F, 0.0F));
        root.addChild("foot_r", ModelPartBuilder.create().uv(8, 10)
                .cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 2.6F),
                ModelTransform.of(-3.3F, 23.5F, 2.6F, 0.0F, 0.45F, 0.0F));
        root.addChild("hand_r", ModelPartBuilder.create().uv(20, 10)
                .cuboid(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 2.6F),
                ModelTransform.of(-3.3F, 23.5F, -3.6F, 0.0F, 0.45F, 0.0F));
        root.addChild("eye_l", ModelPartBuilder.create().uv(30, 10)
                .cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(1.9F, 19.4F, -2.0F));
        root.addChild("thigh_l", ModelPartBuilder.create().uv(38, 0)
                .cuboid(-1.2F, -1.5F, -1.5F, 2.4F, 2.6F, 4.0F),
                ModelTransform.of(3.5F, 22.4F, 1.6F, 0.0F, 0.25F, 0.0F));
        root.addChild("foot_l", ModelPartBuilder.create().uv(38, 10)
                .cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 2.6F),
                ModelTransform.of(3.3F, 23.5F, 2.6F, 0.0F, -0.45F, 0.0F));
        root.addChild("hand_l", ModelPartBuilder.create().uv(50, 10)
                .cuboid(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 2.6F),
                ModelTransform.of(3.3F, 23.5F, -3.6F, 0.0F, -0.45F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData peixe_dourado() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        root.addChild("head", ModelPartBuilder.create().uv(22, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 20.0F, -4.0F));
        root.addChild("tail_base", ModelPartBuilder.create().uv(0, 13)
                .cuboid(-0.75F, -1.5F, 0.0F, 1.5F, 3.0F, 2.0F),
                ModelTransform.pivot(0.0F, 20.0F, 4.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(30, 0)
                .cuboid(-0.25F, -2.0F, 0.0F, 0.5F, 2.0F, 3.4F),
                ModelTransform.of(0.0F, 20.0F, 5.6F, 0.55F, 0.0F, 0.0F));
        root.addChild("tail_low", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 3.4F),
                ModelTransform.of(0.0F, 20.0F, 5.6F, -0.55F, 0.0F, 0.0F));
        root.addChild("dorsal", ModelPartBuilder.create().uv(50, 0)
                .cuboid(-0.25F, -2.0F, -2.0F, 0.5F, 2.0F, 4.0F),
                ModelTransform.of(0.0F, 17.6F, 0.0F, -0.12F, 0.0F, 0.0F));
        root.addChild("fin_r", ModelPartBuilder.create().uv(8, 13)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 2.6F),
                ModelTransform.of(-1.7F, 21.0F, -2.0F, 0.5F, 0.0F, 0.7F));
        root.addChild("fin_l", ModelPartBuilder.create().uv(16, 13)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 2.6F),
                ModelTransform.of(1.7F, 21.0F, -2.0F, 0.5F, 0.0F, -0.7F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData truta_prateada() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        root.addChild("head", ModelPartBuilder.create().uv(22, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 20.0F, -4.0F));
        root.addChild("tail_base", ModelPartBuilder.create().uv(0, 13)
                .cuboid(-0.75F, -1.5F, 0.0F, 1.5F, 3.0F, 2.0F),
                ModelTransform.pivot(0.0F, 20.0F, 4.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(30, 0)
                .cuboid(-0.25F, -2.0F, 0.0F, 0.5F, 2.0F, 3.4F),
                ModelTransform.of(0.0F, 20.0F, 5.6F, 0.55F, 0.0F, 0.0F));
        root.addChild("tail_low", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 3.4F),
                ModelTransform.of(0.0F, 20.0F, 5.6F, -0.55F, 0.0F, 0.0F));
        root.addChild("dorsal", ModelPartBuilder.create().uv(50, 0)
                .cuboid(-0.25F, -2.0F, -2.0F, 0.5F, 2.0F, 4.0F),
                ModelTransform.of(0.0F, 17.6F, 0.0F, -0.12F, 0.0F, 0.0F));
        root.addChild("fin_r", ModelPartBuilder.create().uv(8, 13)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 2.6F),
                ModelTransform.of(-1.7F, 21.0F, -2.0F, 0.5F, 0.0F, 0.7F));
        root.addChild("fin_l", ModelPartBuilder.create().uv(16, 13)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 2.6F),
                ModelTransform.of(1.7F, 21.0F, -2.0F, 0.5F, 0.0F, -0.7F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData peixe_rubro() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F),
                ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        root.addChild("head", ModelPartBuilder.create().uv(22, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 20.0F, -4.0F));
        root.addChild("tail_base", ModelPartBuilder.create().uv(0, 13)
                .cuboid(-0.75F, -1.5F, 0.0F, 1.5F, 3.0F, 2.0F),
                ModelTransform.pivot(0.0F, 20.0F, 4.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(30, 0)
                .cuboid(-0.25F, -2.0F, 0.0F, 0.5F, 2.0F, 3.4F),
                ModelTransform.of(0.0F, 20.0F, 5.6F, 0.55F, 0.0F, 0.0F));
        root.addChild("tail_low", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 3.4F),
                ModelTransform.of(0.0F, 20.0F, 5.6F, -0.55F, 0.0F, 0.0F));
        root.addChild("dorsal", ModelPartBuilder.create().uv(50, 0)
                .cuboid(-0.25F, -2.0F, -2.0F, 0.5F, 2.0F, 4.0F),
                ModelTransform.of(0.0F, 17.6F, 0.0F, -0.12F, 0.0F, 0.0F));
        root.addChild("fin_r", ModelPartBuilder.create().uv(8, 13)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 2.6F),
                ModelTransform.of(-1.7F, 21.0F, -2.0F, 0.5F, 0.0F, 0.7F));
        root.addChild("fin_l", ModelPartBuilder.create().uv(16, 13)
                .cuboid(-0.25F, 0.0F, 0.0F, 0.5F, 2.0F, 2.6F),
                ModelTransform.of(1.7F, 21.0F, -2.0F, 0.5F, 0.0F, -0.7F));
        return TexturedModelData.of(data, 64, 64);
    }
}
