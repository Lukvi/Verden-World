package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Estado de Aura e dos quatro espaços de habilidade enviado ao HUD do jogador. */
public record VerdenAuraPayload(int current, int maximum,
                                String slot1, String slot2, String slot3, String slot4, int cooldownsPacked)
        implements CustomPayload {
    public static final Id<VerdenAuraPayload> ID =
            new Id<>(Identifier.of("verden_world", "aura_state"));
    public static final PacketCodec<RegistryByteBuf, VerdenAuraPayload> CODEC =
            PacketCodec.of((payload, buf) -> {
                buf.writeVarInt(payload.current());
                buf.writeVarInt(payload.maximum());
                buf.writeString(payload.slot1());
                buf.writeString(payload.slot2());
                buf.writeString(payload.slot3());
                buf.writeString(payload.slot4());
                buf.writeVarInt(payload.cooldownsPacked());
            }, buf -> new VerdenAuraPayload(
                    buf.readVarInt(), buf.readVarInt(),
                    buf.readString(), buf.readString(), buf.readString(), buf.readString(),
                    buf.readVarInt()));
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
