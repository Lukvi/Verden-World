package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Pede o diário; com um destino preenchido, pede para viajar até ele. */
public record VerdenJournalRequestPayload(String destination) implements CustomPayload {
    public static final Id<VerdenJournalRequestPayload> ID =
            new Id<>(Identifier.of("verden_world", "journal_request"));
    public static final PacketCodec<RegistryByteBuf, VerdenJournalRequestPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenJournalRequestPayload::destination,
                    VerdenJournalRequestPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
