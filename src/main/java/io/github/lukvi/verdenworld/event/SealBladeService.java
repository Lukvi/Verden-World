package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenGuardianEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** A Lâmina do Selo alterna fogo, gelo e tempestade, marcando o alvo para combinações. */
public final class SealBladeService {
    private static final String[] SCHOOLS = {"fire", "frost", "storm"};
    private static final Map<UUID, Integer> NEXT = new HashMap<>();
    private static final Map<UUID, Long> READY = new HashMap<>();

    private SealBladeService() { }

    public static void hit(ServerPlayerEntity player, LivingEntity target) {
        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        Long ready = READY.get(player.getUuid());
        if (ready != null && now < ready && ready - now <= 20) return;
        READY.put(player.getUuid(), now + 20);
        int turn = NEXT.merge(player.getUuid(), 1, Integer::sum) - 1;
        String school = SCHOOLS[Math.floorMod(turn, SCHOOLS.length)];
        if (target instanceof VerdenGuardianEntity guardian)
            guardian.elementHit(io.github.lukvi.verdenworld.core.SpellCombos.element(school));
        switch (school) {
            case "fire" -> target.setOnFireFor(3);
            case "frost" -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
            default -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0));
        }
        ComboService.touch(player, target, school);
        MagicVfx.construct(world, target.getPos(), "spikes", school, 0.6F, 10);
    }
}
