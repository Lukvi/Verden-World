package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.CinematicCameraPath;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Aplica a trajetória de câmera individual sem criar uma entidade de câmera compartilhada. */
final class IntroductionCameraDirector {
    private record StageClock(int stage, long startedAt) { }

    private static final Map<UUID, StageClock> CLOCKS = new ConcurrentHashMap<>();

    private IntroductionCameraDirector() { }

    static void apply(ServerPlayerEntity player, int stage) {
        long now = player.getServerWorld().getTime();
        UUID id = player.getUuid();
        StageClock clock = CLOCKS.compute(id, (key, previous) ->
                previous == null || previous.stage() != stage || now < previous.startedAt()
                        ? new StageClock(stage, now) : previous);
        long elapsed = Math.max(0L, now - clock.startedAt());
        CinematicCameraPath.Pose pose = CinematicCameraPath.sample(stage, elapsed);
        BlockPos anchor = stage <= 1
                ? IntroductionCitySceneBuilder.base(player)
                : IntroductionSceneBuilder.base(player);

        player.setPosition(anchor.getX() + 0.5 + pose.x(),
                anchor.getY() + pose.y(),
                anchor.getZ() + pose.z());
        player.setYaw(pose.yaw());
        player.setPitch(pose.pitch());
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
    }

    static void clear(ServerPlayerEntity player) {
        CLOCKS.remove(player.getUuid());
    }
}
