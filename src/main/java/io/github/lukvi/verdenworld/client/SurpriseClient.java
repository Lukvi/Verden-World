package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.TreasureMarkEntity;
import io.github.lukvi.verdenworld.event.MaarizSurprises;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

import java.util.function.Supplier;

public final class SurpriseClient {
    private SurpriseClient() { }

    public static void register() {
        JordClient.add(MaarizSurprises.MARK, "treasure_mark", SurpriseGeometry::mark, false,
                (root, entity, time, a, d, yaw) -> {
            // Depois de cavado, sobram só o monte de areia e a caveira.
            boolean dug = entity instanceof TreasureMarkEntity mark && mark.isDug();
            root.getChild("cross").visible = !dug;
            root.getChild("shovel").visible = !dug;
            root.getChild("grip").visible = !dug;
            root.getChild("mound").yScale = dug ? 2.0F : 1.0F;
        });
        fighter(MaarizSurprises.RED, "fighter_red", SurpriseGeometry::red);
        fighter(MaarizSurprises.BLACK, "fighter_black", SurpriseGeometry::black);
    }

    private static <T extends MobEntity> void fighter(EntityType<T> type, String name, Supplier<TexturedModelData> data) {
        JordClient.add(type, name, data, false, (root, entity, time, angle, distance, yaw) -> {
            float stride = MathHelper.cos(angle * 0.6662F) * distance;
            float punch = MathHelper.sin(entity.handSwingProgress * MathHelper.PI);
            float bounce = MathHelper.sin(time * 0.35F + entity.getId());
            root.pivotY = -Math.abs(bounce) * 0.6F;
            root.getChild("right_leg").pitch = stride * 1.2F - 0.15F;
            root.getChild("left_leg").pitch = -stride * 1.2F + 0.15F;
            // Guarda alta; o soco estica o braço da frente.
            root.getChild("right_arm").pitch = -1.25F - punch * 0.9F;
            root.getChild("left_arm").pitch = -1.4F + bounce * 0.08F;
            root.getChild("right_arm").yaw = -0.35F + punch * 0.3F;
            root.getChild("left_arm").yaw = 0.45F;
            root.getChild("body").yaw = punch * 0.35F;
            root.getChild("head").yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        });
    }
}
