package io.github.lukvi.verdenworld.event;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressActionPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
/** Serviço autoritativo de consulta e distribuição de atributos. */
public final class CharacterProgressService {
 private CharacterProgressService(){}
 public static void register(){
  ServerPlayNetworking.registerGlobalReceiver(VerdenCharacterProgressActionPayload.ID,
   (payload,context)->context.server().execute(()->handle(context.player(),payload)));
 }
 private static void handle(ServerPlayerEntity player,VerdenCharacterProgressActionPayload payload){
  if(payload.action()==null||payload.attribute()==null||payload.action().length()>16||payload.attribute().length()>24)return;
  if("open".equals(payload.action())){sync(player);return;}
  if(!"allocate".equals(payload.action()))return;
  CharacterProgress.Attribute attribute;
  try{attribute=CharacterProgress.Attribute.valueOf(payload.attribute());}catch(IllegalArgumentException invalid){return;}
  PlayerProgressState state=PlayerProgressState.get(player.getServerWorld());
  if(!state.allocateCharacterAttribute(player.getUuid(),attribute))
   player.sendMessage(Text.literal("Você não possui pontos de atributo disponíveis.").formatted(Formatting.RED),true);
  else {
   CharacterAttributeService.apply(player);
   CharacterHealthService.apply(player);
  }
  sync(player);
 }
 public static void sync(ServerPlayerEntity player){
  CharacterProgress p=PlayerProgressState.get(player.getServerWorld()).characterProgress(player.getUuid());
  StringBuilder stats=new StringBuilder();
  for(CharacterProgress.Attribute a:CharacterProgress.Attribute.values()){if(!stats.isEmpty())stats.append(',');stats.append(p.attribute(a));}
  ServerPlayNetworking.send(player,new VerdenCharacterProgressPayload(p.experience()+";"+p.level()+";"+p.availablePoints()+";"+stats));
 }
}