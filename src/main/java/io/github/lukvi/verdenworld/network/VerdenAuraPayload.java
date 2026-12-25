package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Estado de Aura e dos quatro espaços de habilidade enviado ao HUD do jogador. */
public record VerdenAuraPayload(int current, int maximum,
                                String slot1, String slot2, String slot3, String slot4, int cooldownsPacked)
        implements CustomPayload {
    public static final Id<VerdenAuraPayload> ID =
            new Id<>(Identifier.of("verden_world", "aura_state"));
    public static final PacketCodec<RegistryByteBuf, VerdenAuraPayload> CODEC =
            // PacketCodec.tuple aceita no máximo seis campos nesta versão; são sete.
            PacketCodec.of((value, buf) -> {
                buf.writeVarInt(value.current());
                buf.writeVarInt(value.maximum());
                buf.writeString(value.slot1());
                buf.writeString(value.slot2());
                buf.writeString(value.slot3());
                buf.writeString(value.slot4());
                buf.writeVarInt(value.cooldownsPacked());
            }, buf -> new VerdenAuraPayload(buf.readVarInt(), buf.readVarInt(), buf.readString(),
                    buf.readString(), buf.readString(), buf.readString(), buf.readVarInt()));
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
