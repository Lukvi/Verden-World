package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/** O vulto de Norona: só de noite, some quando alguém chega perto e deixa uma frase. */
public final class NoronaGhostEntity extends PathAwareEntity {
    private static final String SEEN = "verden_vulto_";
    private static final String[] WHISPERS = {
            "Um sussurro na névoa: \"Você também veio pelo silêncio?\"",
            "\"A casa no meio da mata já estava vazia quando cheguei.\"",
            "\"Não conte os pescadores. Conte as redes. Sobra uma.\"",
            "\"Ninguém morou aqui primeiro. Alguém ainda mora.\""};

    public NoronaGhostEntity(EntityType<? extends NoronaGhostEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 24.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (age % 8 == 0) world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 0.2, getZ(), 2, 0.4, 0.1, 0.4, 0.002);
        if (age % 10 != 0) return;
        PlayerEntity player = world.getClosestPlayer(this, 6.0);
        if (player != null) {
            int heard = 0;
            while (heard < WHISPERS.length - 1 && player.getCommandTags().contains(SEEN + heard)) heard++;
            player.addCommandTag(SEEN + heard);
            player.sendMessage(Text.literal(WHISPERS[heard]), false);
            world.playSound(null, getBlockPos(), SoundEvents.PARTICLE_SOUL_ESCAPE.value(), SoundCategory.AMBIENT, 2.5F, 0.6F);
            world.spawnParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 25, 0.3, 0.8, 0.3, 0.03);
            discard();
        } else if (world.isDay()) {
            discard();
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
