package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Dados escolhidos pelo cliente; todas as opções são revalidadas no servidor. */
public record VerdenCharacterSheetSubmitPayload(String race, String characterClass,
                                                 String subclass, String skills) implements CustomPayload {
    public static final Id<VerdenCharacterSheetSubmitPayload> ID =
            new Id<>(Identifier.of("verden_world", "save_character_sheet"));
    public static final PacketCodec<RegistryByteBuf, VerdenCharacterSheetSubmitPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenCharacterSheetSubmitPayload::race,
                    PacketCodecs.STRING, VerdenCharacterSheetSubmitPayload::characterClass,
                    PacketCodecs.STRING, VerdenCharacterSheetSubmitPayload::subclass,
                    PacketCodecs.STRING, VerdenCharacterSheetSubmitPayload::skills,
                    VerdenCharacterSheetSubmitPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
