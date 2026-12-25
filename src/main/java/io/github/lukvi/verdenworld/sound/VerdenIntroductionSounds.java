package io.github.lukvi.verdenworld.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/**
 * Eventos exclusivos da introdução. Os arquivos de áudio ainda usam sons
 * base do Minecraft como placeholders; IDs próprios permitem silenciá-los
 * sem interromper sons do mundo que usem os mesmos efeitos.
 */
public final class VerdenIntroductionSounds {
    public static final SoundEvent CITY = event("intro_city_cue");
    public static final SoundEvent TRANSITION = event("intro_transition_cue");
    public static final SoundEvent HALL = event("intro_hall_cue");
    public static final SoundEvent ARRIVAL = event("intro_arrival_cue");

    private VerdenIntroductionSounds() { }

    private static SoundEvent event(String path) {
        return SoundEvent.of(Identifier.of("verden_world", path));
    }

    public static void register() {
        register(CITY);
        register(TRANSITION);
        register(HALL);
        register(ARRIVAL);
    }

    private static void register(SoundEvent sound) {
        Registry.register(Registries.SOUND_EVENT, sound.getId(), sound);
    }
}
