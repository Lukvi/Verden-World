package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.List;

public record ProsaOpenPayload(int entityId) implements CustomPayload {
    public static final Id<ProsaOpenPayload> ID = new Id<>(Identifier.of("verden_world", "prosa_open"));
    public static final PacketCodec<RegistryByteBuf, ProsaOpenPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ProsaOpenPayload::entityId,
            ProsaOpenPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
