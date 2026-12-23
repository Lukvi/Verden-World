package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Habilidades aprendidas e espaços equipados do jogador. */
public record VerdenAbilityStatePayload(String data) implements CustomPayload {
    public static final Id<VerdenAbilityStatePayload> ID =
            new Id<>(Identifier.of("verden_world", "ability_state"));
    public static final PacketCodec<RegistryByteBuf, VerdenAbilityStatePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenAbilityStatePayload::data,
                    VerdenAbilityStatePayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
