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
    public static final SimpleParticleType FROST_SHARD = FabricParticleTypes.simple();
    public static final SimpleParticleType STORM_SPARK = FabricParticleTypes.simple();
    public static final SimpleParticleType SHADOW_WISP = FabricParticleTypes.simple();
    public static final SimpleParticleType LEAF_MOTE = FabricParticleTypes.simple();
    public static final SimpleParticleType BLOOD_DROP = FabricParticleTypes.simple();
    public static final SimpleParticleType SOUND_NOTE = FabricParticleTypes.simple();
    public static final SimpleParticleType WIND_PUFF = FabricParticleTypes.simple();
    public static final SimpleParticleType EARTH_CHIP = FabricParticleTypes.simple();
    public static final SimpleParticleType STEEL_GLINT = FabricParticleTypes.simple();
    public static final SimpleParticleType RUNE = FabricParticleTypes.simple();

    public static final SimpleParticleType GREEN_LEAF = FabricParticleTypes.simple();
    public static final SimpleParticleType GOLDEN_LEAF = FabricParticleTypes.simple();
    public static final SimpleParticleType SEED = FabricParticleTypes.simple();
    public static final SimpleParticleType MIST = FabricParticleTypes.simple();

    public static final SimpleParticleType AURORA = FabricParticleTypes.simple(true);
    public static final SimpleParticleType SHOOTING_STAR = FabricParticleTypes.simple(true);

    public static final SimpleParticleType GLINT = FabricParticleTypes.simple();
    public static final SimpleParticleType FOAM = FabricParticleTypes.simple();
    public static final SimpleParticleType FLOATING_LEAF = FabricParticleTypes.simple();

    public static final SimpleParticleType RAINBOW = FabricParticleTypes.simple(true);

    public static final SimpleParticleType MOTH = FabricParticleTypes.simple();
    public static final SimpleParticleType EMBER = FabricParticleTypes.simple();

    public static final SimpleParticleType BLUE_DRAGONFLY = FabricParticleTypes.simple();
    public static final SimpleParticleType RED_DRAGONFLY = FabricParticleTypes.simple();

    public static final SimpleParticleType LANTERN = FabricParticleTypes.simple(true);

    private VerdenParticles() { }

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "fire_spark"), FIRE_SPARK);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "light_shard"), LIGHT_SHARD);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "healing_mote"), HEALING_MOTE);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "firefly"), FIREFLY);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "folha_verde"), GREEN_LEAF);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "folha_dourada"), GOLDEN_LEAF);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "semente"), SEED);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "nevoa"), MIST);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "lanterna"), LANTERN);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "libelula_azul"), BLUE_DRAGONFLY);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "libelula_rubra"), RED_DRAGONFLY);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "mariposa"), MOTH);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "faisca"), EMBER);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "arco_iris"), RAINBOW);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "reflexo"), GLINT);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "espuma"), FOAM);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "folha_boiando"), FLOATING_LEAF);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "aurora"), AURORA);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "estrela_cadente"), SHOOTING_STAR);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "frost_shard"), FROST_SHARD);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "storm_spark"), STORM_SPARK);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "shadow_wisp"), SHADOW_WISP);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "leaf_mote"), LEAF_MOTE);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "blood_drop"), BLOOD_DROP);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "sound_note"), SOUND_NOTE);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "wind_puff"), WIND_PUFF);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "earth_chip"), EARTH_CHIP);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "steel_glint"), STEEL_GLINT);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("verden_world", "rune"), RUNE);
    }
}
