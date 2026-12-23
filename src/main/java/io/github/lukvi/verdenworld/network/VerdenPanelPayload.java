package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Snapshot do jogador enviado pelo servidor ao abrir o painel de Verden. */
public record VerdenPanelPayload(String data) implements CustomPayload {
    public static final Id<VerdenPanelPayload> ID =
            new Id<>(Identifier.of("verden_world", "open_panel"));
    public static final PacketCodec<RegistryByteBuf, VerdenPanelPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenPanelPayload::data, VerdenPanelPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
