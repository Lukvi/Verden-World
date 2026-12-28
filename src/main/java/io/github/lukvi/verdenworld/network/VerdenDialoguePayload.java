package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;

import java.util.List;

/** Uma página de conversa: quem fala, o que diz e quais respostas o jogador pode dar. */
public record VerdenDialoguePayload(int entityId, Text speaker, List<Text> lines, List<String> options,
                                    NbtCompound card)
        implements CustomPayload {
    public static final Id<VerdenDialoguePayload> ID =
            new Id<>(Identifier.of("verden_world", "dialogue"));
    public static final PacketCodec<RegistryByteBuf, VerdenDialoguePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, VerdenDialoguePayload::entityId,
            TextCodecs.REGISTRY_PACKET_CODEC, VerdenDialoguePayload::speaker,
            TextCodecs.REGISTRY_PACKET_CODEC.collect(PacketCodecs.toList()), VerdenDialoguePayload::lines,
            PacketCodecs.STRING.collect(PacketCodecs.toList()), VerdenDialoguePayload::options,
            PacketCodecs.NBT_COMPOUND, VerdenDialoguePayload::card,
            VerdenDialoguePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
