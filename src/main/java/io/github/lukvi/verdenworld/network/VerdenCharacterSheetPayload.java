package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Abre a criação/edição da ficha com os dados atuais, quando existentes. */
public record VerdenCharacterSheetPayload(String data) implements CustomPayload {
    public static final Id<VerdenCharacterSheetPayload> ID =
            new Id<>(Identifier.of("verden_world", "character_sheet"));
    public static final PacketCodec<RegistryByteBuf, VerdenCharacterSheetPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenCharacterSheetPayload::data,
                    VerdenCharacterSheetPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
