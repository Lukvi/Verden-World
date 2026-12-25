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
    private record StageClock(int stage, long startedAt,
                              CinematicCameraPath.Pose fromPose,
                              CinematicCameraPath.Pose lastPose) { }

    private static final Map<UUID, StageClock> CLOCKS = new ConcurrentHashMap<>();

    private IntroductionCameraDirector() { }

    static void apply(ServerPlayerEntity player, int stage) {
        long now = player.getServerWorld().getTime();
        UUID id = player.getUuid();
        StageClock clock = CLOCKS.compute(id, (key, previous) -> {
            if (previous == null || previous.stage() != stage || now < previous.startedAt()) {
                // Entre falas dentro do salão, começa da pose realmente exibida no
                // quadro anterior. A mudança rua -> salão continua sendo um corte
                // intencional, pois os dois estágios usam âncoras espaciais distintas.
                CinematicCameraPath.Pose from = previous != null
                        && previous.stage() >= 2 && stage >= 2 ? previous.lastPose() : null;
                return new StageClock(stage, now, from, from);
            }
            return previous;
        });
        long elapsed = Math.max(0L, now - clock.startedAt());
        CinematicCameraPath.Pose target = CinematicCameraPath.sample(stage, elapsed);
        CinematicCameraPath.Pose pose = clock.fromPose() == null ? target
                : CinematicCameraPath.blend(clock.fromPose(), target, elapsed / 18.0);
        CLOCKS.put(id, new StageClock(stage, clock.startedAt(), clock.fromPose(), pose));
        BlockPos anchor = stage <= 1
                ? IntroductionCitySceneBuilder.base(player)
                : IntroductionSceneBuilder.base(player);

        // A câmera é o próprio jogador: use teleport para enviar a correção de posição
        // ao cliente. setPosition isolado só altera o servidor e deixa a câmera local parada.
        player.teleport(player.getServerWorld(), anchor.getX() + 0.5 + pose.x(),
                anchor.getY() + pose.y(), anchor.getZ() + pose.z(),
                pose.yaw(), pose.pitch());
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
    }

    static void clear(ServerPlayerEntity player) {
        CLOCKS.remove(player.getUuid());
    }
}
