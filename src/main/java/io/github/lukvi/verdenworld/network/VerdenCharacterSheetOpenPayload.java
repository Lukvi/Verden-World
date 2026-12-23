package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Solicita ao servidor a ficha atual para edição. */
public record VerdenCharacterSheetOpenPayload() implements CustomPayload {
    public static final Id<VerdenCharacterSheetOpenPayload> ID =
            new Id<>(Identifier.of("verden_world", "open_character_sheet"));
    public static final PacketCodec<RegistryByteBuf, VerdenCharacterSheetOpenPayload> CODEC =
            PacketCodec.unit(new VerdenCharacterSheetOpenPayload());
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
