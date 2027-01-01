package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.event.MaarizLife;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.MathHelper;

public final class MaarizClient {
    private MaarizClient() { }

    public static void register() {
        JordClient.add(MaarizLife.NETS, "maariz_nets", MaarizGeometry::rack, false, (root, entity, time, a, d, yaw) -> {
            root.getChild("net_r").pitch = MathHelper.sin(time * 0.07F) * 0.1F;
            root.getChild("net_l").pitch = MathHelper.sin(time * 0.07F - 1.2F) * 0.12F;
            for (int i = 0; i < 4; i++) root.getChild("fish" + i).roll = MathHelper.sin(time * 0.09F + i) * 0.18F;
        });
        JordClient.add(MaarizLife.SMOKEHOUSE, "maariz_smokehouse", MaarizGeometry::smokehouse, false,
                (root, entity, time, a, d, yaw) -> {
            root.getChild("mouth").yScale = 0.85F + MathHelper.sin(time * 0.6F) * 0.15F;
            for (int i = 0; i < 3; i++) root.getChild("fish" + i).roll = MathHelper.sin(time * 0.05F + i) * 0.07F;
        });
        JordClient.add(MaarizLife.FISHER, "maariz_fisher", MaarizGeometry::fisher, false, (root, entity, time, a, d, yaw) -> {
            // Passa a agulha na rede e puxa o fio; de vez em quando levanta os olhos.
            float sew = MathHelper.sin(time * 0.22F);
            root.getChild("right_arm").pitch = -0.85F + sew * 0.25F;
            root.getChild("right_arm").yaw = -0.25F + MathHelper.cos(time * 0.22F) * 0.2F;
            root.getChild("left_arm").pitch = -0.8F;
            root.getChild("left_arm").yaw = 0.2F;
            boolean lookUp = time % 200 < 50;
            root.getChild("head").pitch = lookUp ? -0.05F : 0.4F;
            root.getChild("head").yaw = lookUp ? MathHelper.sin(time * 0.06F) * 0.6F : 0;
        });
        JordClient.add(MaarizLife.CHILD, "maariz_child", MaarizGeometry::child, false,
                (root, entity, time, angle, distance, yaw) -> {
            float stride = MathHelper.cos(angle * 0.9F) * distance;
            root.getChild("right_leg").pitch = stride * 1.4F;
            root.getChild("left_leg").pitch = -stride * 1.4F;
            // Parada, acena; correndo, abre os braços.
            boolean running = distance > 0.1F;
            root.getChild("right_arm").pitch = running ? -stride : time % 160 < 30 ? -2.6F : 0;
            root.getChild("left_arm").pitch = running ? stride : 0;
            root.getChild("right_arm").roll = running ? 0.5F : time % 160 < 30 ? MathHelper.sin(time * 0.8F) * 0.3F : 0;
            root.getChild("left_arm").roll = running ? -0.5F : 0;
            root.getChild("head").yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        });
        JordClient.add(MaarizLife.GOVERNOR, "oon_statue", BossGeometry::oon, false,
                (root, entity, time, a, d, yaw) -> {
            // Metal vivo: respira devagar, os tentáculos e o cabelo nunca param.
            BossClient.tentacles(root, time, 0.05F);
            root.getChild("right_arm").roll = 1.35F + MathHelper.sin(time * 0.03F) * 0.06F;
            root.getChild("left_arm").roll = -1.35F - MathHelper.sin(time * 0.03F) * 0.06F;
            root.getChild("head").yaw = MathHelper.sin(time * 0.012F) * 0.3F;
            for (int i = 0; i < 6; i++) root.getChild("lock" + i).pitch = MathHelper.sin(time * 0.04F + i) * 0.2F;
        });
        JordClient.add(MaarizLife.CRAB, "maariz_crab", MaarizGeometry::crab, false,
                (root, entity, time, angle, distance, yaw) -> {
            // O modelo fica virado de lado em relação ao movimento: caranguejo anda de banda.
            for (ModelPart part : new ModelPart[]{root}) part.yaw = MathHelper.HALF_PI;
            for (int i = 0; i < 3; i++) {
                float step = MathHelper.sin(angle * 2.5F + i * 2.1F) * distance;
                root.getChild("leg_r" + i).roll = -0.5F + step;
                root.getChild("leg_l" + i).roll = 0.5F + step;
            }
            float snap = time % 90 < 14 ? Math.abs(MathHelper.sin(time * 0.9F)) * 0.5F : 0;
            root.getChild("claw_r").pitch = -snap;
            root.getChild("claw_l").pitch = -snap;
        });
    }
}
