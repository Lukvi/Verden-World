package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Estado atual da Aura enviado pelo servidor ao HUD do jogador. */
public record VerdenAuraPayload(int current, int maximum) implements CustomPayload {
    public static final Id<VerdenAuraPayload> ID =
            new Id<>(Identifier.of("verden_world", "aura_state"));
    public static final PacketCodec<RegistryByteBuf, VerdenAuraPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, VerdenAuraPayload::current,
                    PacketCodecs.VAR_INT, VerdenAuraPayload::maximum, VerdenAuraPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
