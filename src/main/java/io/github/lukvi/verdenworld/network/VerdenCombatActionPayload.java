package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Ações físicas de combate solicitadas pelo cliente e validadas no servidor. */
public record VerdenCombatActionPayload(String action) implements CustomPayload {
    public static final Id<VerdenCombatActionPayload> ID =
            new Id<>(Identifier.of("verden_world", "combat_action"));
    public static final PacketCodec<RegistryByteBuf, VerdenCombatActionPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenCombatActionPayload::action,
                    VerdenCombatActionPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
