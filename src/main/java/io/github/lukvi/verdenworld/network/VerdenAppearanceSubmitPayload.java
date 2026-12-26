package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O jogador confirmou a aparência no editor. */
public record VerdenAppearanceSubmitPayload(int packed) implements CustomPayload {
    public static final Id<VerdenAppearanceSubmitPayload> ID =
            new Id<>(Identifier.of("verden_world", "appearance_submit"));
    public static final PacketCodec<RegistryByteBuf, VerdenAppearanceSubmitPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, VerdenAppearanceSubmitPayload::packed,
                    VerdenAppearanceSubmitPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
