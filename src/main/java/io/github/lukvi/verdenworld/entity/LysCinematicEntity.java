package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Ator cinematográfico da Lys. Não possui IA, interação de aldeão ou spawn natural;
 * é instanciado somente pelos sistemas de cena/teste da introdução.
 */
public final class LysCinematicEntity extends PathAwareEntity implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.lys.idle");
    private static final RawAnimation SPEAKING = RawAnimation.begin().thenLoop("animation.lys.speaking");
    private static final RawAnimation WELCOME = RawAnimation.begin().thenPlay("animation.lys.welcome");
    private static final RawAnimation EXPLAIN = RawAnimation.begin().thenLoop("animation.lys.explain");
    private static final RawAnimation EMPATHY = RawAnimation.begin().thenLoop("animation.lys.empathy");
    private static final RawAnimation FAREWELL = RawAnimation.begin().thenPlay("animation.lys.farewell");
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    public LysCinematicEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
        setAiDisabled(true);
        setInvulnerable(true);
        setPersistent();
    }

    @Override
    protected void initGoals() {
        // A atuação é dirigida pela cutscene, nunca por IA autônoma.
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "lys_main", 0,
                state -> state.setAndContinue(IDLE))
                .triggerableAnim("speaking", SPEAKING)
                .triggerableAnim("welcome", WELCOME)
                .triggerableAnim("explain", EXPLAIN)
                .triggerableAnim("empathy", EMPATHY)
                .triggerableAnim("farewell", FAREWELL));
    }

    /** Dispara uma atuação sincronizada pelos pacotes de animação do GeckoLib. */
    public void playSpeaking() {
        triggerAnim("lys_main", "speaking");
    }

    public void playWelcome() {
        triggerAnim("lys_main", "welcome");
    }

    public void playExplanation() {
        triggerAnim("lys_main", "explain");
    }

    public void playEmpathy() {
        triggerAnim("lys_main", "empathy");
    }

    public void playFarewell() {
        triggerAnim("lys_main", "farewell");
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
