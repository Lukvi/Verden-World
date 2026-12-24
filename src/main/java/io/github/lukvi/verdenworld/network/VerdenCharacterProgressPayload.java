package io.github.lukvi.verdenworld.network;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
/** Snapshot autoritativo da progressão geral do personagem. */
public record VerdenCharacterProgressPayload(String data) implements CustomPayload {
 public static final Id<VerdenCharacterProgressPayload> ID=new Id<>(Identifier.of("verden_world","character_progress"));
 public static final PacketCodec<RegistryByteBuf,VerdenCharacterProgressPayload> CODEC=
  PacketCodec.tuple(PacketCodecs.STRING,VerdenCharacterProgressPayload::data,VerdenCharacterProgressPayload::new);
 @Override public Id<? extends CustomPayload> getId(){return ID;}
}