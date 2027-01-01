package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.event.MaarizPirates;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

import java.util.function.Supplier;

public final class PirateClient {
    private PirateClient() { }

    public static void register() {
        walker(MaarizPirates.CAPTAIN, "pirate_captain", PirateGeometry::captain);
        walker(MaarizPirates.SAILOR, "pirate_sailor", PirateGeometry::sailor);
        JordClient.add(MaarizPirates.FLAG, "pirate_flag", PirateGeometry::flag, false, (root, entity, time, a, d, yaw) -> {
            ModelPart cloth = root.getChild("flag0");
            cloth.yaw = MathHelper.sin(time * 0.12F) * 0.25F;
            cloth.getChild("flag1").yaw = MathHelper.sin(time * 0.12F - 1.3F) * 0.4F;
        });
        JordClient.add(MaarizPirates.CANNON, "pirate_cannon", PirateGeometry::cannon, false,
                (root, entity, time, a, d, yaw) -> {
            // Recuo logo depois do disparo, no mesmo compasso do servidor (a cada 600 ticks).
            float since = entity.age % 600;
            root.getChild("barrel").pivotZ = 1 + (since < 12 ? (12 - since) * 0.3F : 0);
        });
        JordClient.add(MaarizPirates.TREASURE, "pirate_treasure", PirateGeometry::treasure, false,
                (root, entity, time, a, d, yaw) -> {
            root.getChild("gem").yaw = time * 0.05F;
            root.getChild("gem").pivotY = 16.4F + MathHelper.sin(time * 0.08F) * 0.4F;
        });
    }

    private static <T extends MobEntity> void walker(EntityType<T> type, String name, Supplier<TexturedModelData> data) {
        JordClient.add(type, name, data, false, (root, entity, time, angle, distance, yaw) -> {
            float stride = MathHelper.cos(angle * 0.6662F) * distance;
            // Gingado de quem passou a vida no convés (ou na taverna).
            float sway = MathHelper.sin(time * 0.06F + entity.getId()) * 0.05F;
            root.getChild("right_leg").pitch = stride * 1.3F;
            root.getChild("left_leg").pitch = -stride * 1.3F;
            boolean brandish = (time + entity.getId() * 41) % 260 < 30;
            root.getChild("right_arm").pitch = brandish ? -2.2F + MathHelper.sin(time * 0.6F) * 0.3F : -0.2F - stride * 0.5F;
            root.getChild("left_arm").pitch = stride * 0.8F;
            root.getChild("body").roll = sway;
            root.getChild("head").roll = sway * 1.6F;
            root.getChild("head").yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        });
    }
}
