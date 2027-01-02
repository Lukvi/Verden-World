package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.event.MaarizSouls;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** A fogueira de descanso e as mensagens que outros caçadores riscaram no chão. */
public final class SoulsPropEntity extends PathAwareEntity {
    private static final String[] MESSAGES = {
            "Cuidado: o terceiro golpe demora mais do que parece.",
            "Quando o chão abrir em anel, pule.",
            "Olhe para o céu antes que a chuva de metal olhe para você.",
            "Não pare de bater: até o metal perde a postura.",
            "Ele teme o fogo. Os barris também.",
            "Beirada adiante. Use-a contra ele.",
            "Não confie no primeiro afogamento.",
            "Espinhos em linha: um passo para o lado basta."};

    public SoulsPropEntity(EntityType<? extends SoulsPropEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!(player instanceof ServerPlayerEntity server)) return ActionResult.SUCCESS;
        if (getType() == MaarizSouls.REST) {
            server.setSpawnPoint(getWorld().getRegistryKey(), getBlockPos(), 0.0F, true, false);
            server.setHealth(server.getMaxHealth());
            server.getHungerManager().add(20, 1.0F);
            server.extinguish();
            server.networkHandler.sendPacket(new TitleS2CPacket(Text.literal("FOGUEIRA ACESA").formatted(Formatting.GOLD)));
            playSound(SoundEvents.ITEM_FIRECHARGE_USE, 1.5F, 0.6F);
        } else {
            // Cada marca no chão guarda sempre o mesmo recado.
            int index = Math.floorMod(getBlockPos().getX() * 31 + getBlockPos().getZ(), MESSAGES.length);
            player.sendMessage(Text.literal("Mensagem riscada: \"" + MESSAGES[index] + "\"").formatted(Formatting.GOLD), false);
            playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.5F, 0.7F);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world) || age % 10 != 0) return;
        world.spawnParticles(getType() == MaarizSouls.REST ? ParticleTypes.LAVA : ParticleTypes.END_ROD,
                getX(), getY() + 0.5, getZ(), 1, 0.2, 0.1, 0.2, 0.005);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
