package io.github.lukvi.verdenworld.particle;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** Tipos de partículas próprios para as manifestações mágicas de Verden. */
public final class VerdenParticles {
    public static final SimpleParticleType FIRE_SPARK = FabricParticleTypes.simple();
    public static final SimpleParticleType LIGHT_SHARD = FabricParticleTypes.simple();
    public static final SimpleParticleType HEALING_MOTE = FabricParticleTypes.simple();

    public static final SimpleParticleType FIREFLY = FabricParticleTypes.simple();

    private VerdenParticles() { }

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "fire_spark"), FIRE_SPARK);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "light_shard"), LIGHT_SHARD);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "healing_mote"), HEALING_MOTE);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "firefly"), FIREFLY);
    }
}
