package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/carroca.py. Não edite à mão. */
final class CarriageGeometry {
    public static TexturedModelData carriage() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("floor", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-10.0F, -1.0F, -13.0F, 20.0F, 3.0F, 27.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("lower_r", ModelPartBuilder.create().uv(94, 0)
                .cuboid(-10.0F, -8.0F, -10.0F, 2.0F, 7.0F, 22.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("lower_l", ModelPartBuilder.create().uv(142, 0)
                .cuboid(8.0F, -8.0F, -10.0F, 2.0F, 7.0F, 22.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("wall_f", ModelPartBuilder.create().uv(210, 59)
                .cuboid(-8.0F, -19.0F, -10.0F, 16.0F, 18.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("wall_b", ModelPartBuilder.create().uv(0, 82)
                .cuboid(-8.0F, -19.0F, 10.0F, 16.0F, 18.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("roof", ModelPartBuilder.create().uv(0, 30)
                .cuboid(-11.0F, -22.0F, -12.0F, 22.0F, 3.0F, 26.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("roof_top", ModelPartBuilder.create().uv(138, 59)
                .cuboid(-8.0F, -24.0F, -9.0F, 16.0F, 2.0F, 20.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("bench", ModelPartBuilder.create().uv(90, 124)
                .cuboid(-8.0F, -5.0F, -15.0F, 16.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("pillar_0", ModelPartBuilder.create().uv(132, 82)
                .cuboid(-10.0F, -19.0F, -10.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("pillar_1", ModelPartBuilder.create().uv(140, 82)
                .cuboid(8.0F, -19.0F, -10.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("pillar_2", ModelPartBuilder.create().uv(148, 82)
                .cuboid(-10.0F, -19.0F, 10.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("pillar_3", ModelPartBuilder.create().uv(156, 82)
                .cuboid(8.0F, -19.0F, 10.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("pillar_4", ModelPartBuilder.create().uv(164, 82)
                .cuboid(-10.0F, -19.0F, 0.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("pillar_5", ModelPartBuilder.create().uv(172, 82)
                .cuboid(8.0F, -19.0F, 0.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("trim_low_r", ModelPartBuilder.create().uv(200, 30)
                .cuboid(-10.3F, -9.0F, -10.0F, 1.0F, 1.0F, 22.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("trim_top_r", ModelPartBuilder.create().uv(0, 59)
                .cuboid(-10.3F, -19.0F, -10.0F, 1.0F, 1.0F, 22.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("lamp_r", ModelPartBuilder.create().uv(188, 124)
                .cuboid(-10.8F, -16.0F, -12.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("trim_low_l", ModelPartBuilder.create().uv(46, 59)
                .cuboid(9.3F, -9.0F, -10.0F, 1.0F, 1.0F, 22.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("trim_top_l", ModelPartBuilder.create().uv(92, 59)
                .cuboid(9.3F, -19.0F, -10.0F, 1.0F, 1.0F, 22.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("lamp_l", ModelPartBuilder.create().uv(196, 124)
                .cuboid(8.8F, -16.0F, -12.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        ModelPartData p_front_r = root.addChild("front_r", ModelPartBuilder.create().uv(132, 124)
                .cuboid(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                ModelTransform.pivot(-12.5F, 16.0F, -9.0F));
        p_front_r.addChild("front_r_aro0", ModelPartBuilder.create().uv(44, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro1", ModelPartBuilder.create().uv(62, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro2", ModelPartBuilder.create().uv(80, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro3", ModelPartBuilder.create().uv(98, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro4", ModelPartBuilder.create().uv(116, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro5", ModelPartBuilder.create().uv(134, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.927F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro6", ModelPartBuilder.create().uv(152, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_aro7", ModelPartBuilder.create().uv(170, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 5.498F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_raio0", ModelPartBuilder.create().uv(84, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_raio1", ModelPartBuilder.create().uv(90, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_raio2", ModelPartBuilder.create().uv(96, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_front_r.addChild("front_r_raio3", ModelPartBuilder.create().uv(102, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        ModelPartData p_rear_r = root.addChild("rear_r", ModelPartBuilder.create().uv(146, 124)
                .cuboid(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                ModelTransform.pivot(-12.5F, 14.0F, 9.0F));
        p_rear_r.addChild("rear_r_aro0", ModelPartBuilder.create().uv(180, 82)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro1", ModelPartBuilder.create().uv(202, 82)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro2", ModelPartBuilder.create().uv(224, 82)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro3", ModelPartBuilder.create().uv(0, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro4", ModelPartBuilder.create().uv(22, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro5", ModelPartBuilder.create().uv(44, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.927F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro6", ModelPartBuilder.create().uv(66, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_aro7", ModelPartBuilder.create().uv(88, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 5.498F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_raio0", ModelPartBuilder.create().uv(36, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_raio1", ModelPartBuilder.create().uv(42, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_raio2", ModelPartBuilder.create().uv(48, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_rear_r.addChild("rear_r_raio3", ModelPartBuilder.create().uv(54, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        ModelPartData p_front_l = root.addChild("front_l", ModelPartBuilder.create().uv(160, 124)
                .cuboid(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                ModelTransform.pivot(12.5F, 16.0F, -9.0F));
        p_front_l.addChild("front_l_aro0", ModelPartBuilder.create().uv(188, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro1", ModelPartBuilder.create().uv(206, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro2", ModelPartBuilder.create().uv(224, 113)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro3", ModelPartBuilder.create().uv(0, 124)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro4", ModelPartBuilder.create().uv(18, 124)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro5", ModelPartBuilder.create().uv(36, 124)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.927F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro6", ModelPartBuilder.create().uv(54, 124)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_aro7", ModelPartBuilder.create().uv(72, 124)
                .cuboid(-1.0F, -8.0F, -3.28F, 2.0F, 2.0F, 6.56F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 5.498F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_raio0", ModelPartBuilder.create().uv(108, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_raio1", ModelPartBuilder.create().uv(114, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_raio2", ModelPartBuilder.create().uv(120, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_front_l.addChild("front_l_raio3", ModelPartBuilder.create().uv(126, 82)
                .cuboid(-0.5F, -6.5F, -0.7F, 1.0F, 13.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        ModelPartData p_rear_l = root.addChild("rear_l", ModelPartBuilder.create().uv(174, 124)
                .cuboid(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                ModelTransform.pivot(12.5F, 14.0F, 9.0F));
        p_rear_l.addChild("rear_l_aro0", ModelPartBuilder.create().uv(110, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro1", ModelPartBuilder.create().uv(132, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro2", ModelPartBuilder.create().uv(154, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro3", ModelPartBuilder.create().uv(176, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro4", ModelPartBuilder.create().uv(198, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro5", ModelPartBuilder.create().uv(220, 102)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.927F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro6", ModelPartBuilder.create().uv(0, 113)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_aro7", ModelPartBuilder.create().uv(22, 113)
                .cuboid(-1.0F, -10.0F, -4.1F, 2.0F, 2.0F, 8.2F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 5.498F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_raio0", ModelPartBuilder.create().uv(60, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_raio1", ModelPartBuilder.create().uv(66, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_raio2", ModelPartBuilder.create().uv(72, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_rear_l.addChild("rear_l_raio3", ModelPartBuilder.create().uv(78, 82)
                .cuboid(-0.5F, -8.5F, -0.7F, 1.0F, 17.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        ModelPartData p_shafts = root.addChild("shafts", ModelPartBuilder.create().uv(204, 124)
                .cuboid(-9.0F, -1.0F, -1.0F, 18.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 13.0F, -13.0F));
        p_shafts.addChild("shaft_r", ModelPartBuilder.create().uv(96, 30)
                .cuboid(-7.0F, -1.0F, -24.0F, 2.0F, 2.0F, 24.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_shafts.addChild("shaft_l", ModelPartBuilder.create().uv(148, 30)
                .cuboid(5.0F, -1.0F, -24.0F, 2.0F, 2.0F, 24.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
