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
            PacketCodec.tuple(PacketCodecs.VAR_INT, VerdenAuraPayload::current,
                    PacketCodecs.VAR_INT, VerdenAuraPayload::maximum,
                    PacketCodecs.STRING, VerdenAuraPayload::slot1,
                    PacketCodecs.STRING, VerdenAuraPayload::slot2,
                    PacketCodecs.STRING, VerdenAuraPayload::slot3,
                    PacketCodecs.STRING, VerdenAuraPayload::slot4,
                    PacketCodecs.VAR_INT, VerdenAuraPayload::cooldownsPacked,
                    VerdenAuraPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
