package io.github.lukvi.verdenworld.network;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
/** Ações pequenas da ficha; o servidor valida atributo e pontos disponíveis. */
public record VerdenCharacterProgressActionPayload(String action,String attribute) implements CustomPayload {
 public static final Id<VerdenCharacterProgressActionPayload> ID=
  new Id<>(Identifier.of("verden_world","character_progress_action"));
 public static final PacketCodec<RegistryByteBuf,VerdenCharacterProgressActionPayload> CODEC=
  PacketCodec.tuple(PacketCodecs.STRING,VerdenCharacterProgressActionPayload::action,
   PacketCodecs.STRING,VerdenCharacterProgressActionPayload::attribute,VerdenCharacterProgressActionPayload::new);
 @Override public Id<? extends CustomPayload> getId(){return ID;}
}