package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Tecla de colocar ou recolher item no chão. O servidor decide o que acontece. */
public record VerdenPlaceItemPayload() implements CustomPayload {
    public static final Id<VerdenPlaceItemPayload> ID =
            new Id<>(Identifier.of("verden_world", "place_item"));
    public static final PacketCodec<RegistryByteBuf, VerdenPlaceItemPayload> CODEC =
            PacketCodec.unit(new VerdenPlaceItemPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
