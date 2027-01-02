package io.github.lukvi.verdenworld.client;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;

/**
 * Cópia visual do jogador para as cenas: o jogo não desenha o próprio jogador quando a câmera é outra.
 * Só existe no cliente, com a skin, as camadas e o equipamento dele.
 */
public final class CineDouble extends OtherClientPlayerEntity {
    /** Negativo para nunca colidir com o número de uma entidade do servidor. */
    private static final int ID = -734001;

    private final ClientPlayerEntity original;

    private CineDouble(ClientWorld world, ClientPlayerEntity original) {
        super(world, new GameProfile(UUID.randomUUID(), original.getGameProfile().getName()));
        this.original = original;
        setId(ID);
        refreshPositionAndAngles(original.getX(), original.getY(), original.getZ(),
                original.getYaw(), original.getPitch());
        bodyYaw = prevBodyYaw = original.bodyYaw;
        headYaw = prevHeadYaw = original.headYaw;
        getDataTracker().set(PLAYER_MODEL_PARTS, original.getDataTracker().get(PLAYER_MODEL_PARTS));
        setSneaking(original.isSneaking());
        setPose(original.getPose()); // quem estava agachado continua agachado na cena
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            equipStack(slot, original.getEquippedStack(slot).copy());
        }
    }

    /** Devolve null se o jogador está montado: a cópia flutuaria sem a montaria. */
    public static CineDouble spawn(ClientWorld world, ClientPlayerEntity original) {
        if (original.hasVehicle() || original.isInvisible() || original.isSpectator()) return null;
        CineDouble copy = new CineDouble(world, original);
        world.addEntity(copy);
        return copy;
    }

    public void discardCopy(ClientWorld world) {
        world.removeEntity(ID, Entity.RemovalReason.DISCARDED);
    }

    @Override public SkinTextures getSkinTextures() {
        return original.getSkinTextures();
    }

    @Override public boolean isPushable() {
        return false;
    }
}
