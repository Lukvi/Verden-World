package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Solicitação de publicação de aviso pelo painel; todos os campos são revalidados no servidor. */
public record WorldEventCreatePayload(String title, String region, String startDay, String duration, String category)
        implements CustomPayload {
    public static final Id<WorldEventCreatePayload> ID =
            new Id<>(Identifier.of("verden_world", "create_world_event"));
    public static final PacketCodec<RegistryByteBuf, WorldEventCreatePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, WorldEventCreatePayload::title,
            PacketCodecs.STRING, WorldEventCreatePayload::region,
            PacketCodecs.STRING, WorldEventCreatePayload::startDay,
            PacketCodecs.STRING, WorldEventCreatePayload::duration,
            PacketCodecs.STRING, WorldEventCreatePayload::category,
            WorldEventCreatePayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
