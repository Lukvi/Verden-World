package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CutscenePath;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Onde fica a câmera da cena em andamento. Fora de uma cena, não mexe em nada. */
public final class CutsceneCamera {
    private CutsceneCamera() { }

    public static CutscenePath.Pose pose(Entity focused, float tickDelta) {
        var client = MinecraftClient.getInstance();
        if (focused == null || client.world == null) return null;
        CutscenePath.Pose pose = null;
        if (client.currentScreen instanceof CutsceneScreen scene)
            pose = scene.pose(tickDelta, focused.getLerpedPos(tickDelta));
        else if (client.currentScreen instanceof ResidentDialogueScreen talk)
            pose = talk.pose(tickDelta, focused);
        if (pose == null) return null;
        Vec3d look = new Vec3d(pose.lookX(), pose.lookY(), pose.lookZ());
        Vec3d wanted = new Vec3d(pose.x(), pose.y(), pose.z());
        // Parede maciça no caminho: a câmera chega mais perto. Grades não contam, filma-se através delas.
        double length = wanted.distanceTo(look);
        Vec3d clear = wanted;
        for (double d = 0.5; d <= length; d += 0.25) {
            Vec3d point = look.lerp(wanted, d / length);
            BlockPos block = BlockPos.ofFloored(point);
            if (client.world.getBlockState(block).isOpaqueFullCube(client.world, block)) {
                clear = look.lerp(wanted, Math.max(0.0, d - 0.6) / length);
                break;
            }
        }
        return new CutscenePath.Pose(clear.x, clear.y, clear.z, look.x, look.y, look.z);
    }
}
