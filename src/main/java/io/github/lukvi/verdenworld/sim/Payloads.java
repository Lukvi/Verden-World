package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public final class Payloads {
    private Payloads() { }

    /** Servidor -> cliente: abrir a tela de criação. */
    public record OpenCreator(String unused) implements CustomPayload {
        public static final CustomPayload.Id<OpenCreator> ID = new CustomPayload.Id<>(VerdenWorldMod.id("open_creator"));
        public static final PacketCodec<RegistryByteBuf, OpenCreator> CODEC = PacketCodec.tuple(PacketCodecs.STRING, OpenCreator::unused, OpenCreator::new);
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }
    /** Cliente -> servidor: personagem escolhido (CharacterProfile.serialize). */
    public record Create(String data) implements CustomPayload {
        public static final CustomPayload.Id<Create> ID = new CustomPayload.Id<>(VerdenWorldMod.id("create_character"));
        public static final PacketCodec<RegistryByteBuf, Create> CODEC = PacketCodec.tuple(PacketCodecs.STRING, Create::data, Create::new);
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }
    public static void register() {
        PayloadTypeRegistry.playS2C().register(OpenCreator.ID, OpenCreator.CODEC);
        PayloadTypeRegistry.playC2S().register(Create.ID, Create.CODEC);
    }
}
