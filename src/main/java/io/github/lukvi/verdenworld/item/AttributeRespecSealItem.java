package io.github.lukvi.verdenworld.item;
import io.github.lukvi.verdenworld.event.CharacterProgressService;
import io.github.lukvi.verdenworld.event.CharacterAttributeService;
import io.github.lukvi.verdenworld.event.CharacterHealthService;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
/** Selo consumível que devolve os pontos de atributo para nova distribuição. */
public final class AttributeRespecSealItem extends Item {
 public AttributeRespecSealItem(Settings settings){super(settings);}
 @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity user,Hand hand){
  ItemStack stack=user.getStackInHand(hand);
  if(world.isClient)return TypedActionResult.success(stack,true);
  if(!(world instanceof ServerWorld serverWorld))return TypedActionResult.fail(stack);
  PlayerProgressState state=PlayerProgressState.get(serverWorld);
  if(!state.resetCharacterAttributes(user.getUuid())){
   user.sendMessage(Text.literal("Não há pontos distribuídos para reorganizar.").formatted(Formatting.YELLOW),true);
   return TypedActionResult.fail(stack);
  }
  if(!user.getAbilities().creativeMode)stack.decrement(1);
  user.sendMessage(Text.literal("Seus atributos foram reorganizados. Seu nível e sua experiência permanecem intactos.")
   .formatted(Formatting.GREEN),false);
  if(user instanceof net.minecraft.server.network.ServerPlayerEntity player){
   CharacterAttributeService.apply(player);
   CharacterHealthService.apply(player);
   CharacterProgressService.sync(player);
  }
  return TypedActionResult.success(stack,false);
 }
}