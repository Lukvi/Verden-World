package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.event.AbilityService;
import io.github.lukvi.verdenworld.event.MagicVfx;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Cristal largado por feiticeiros: devolve Aura na hora. */
public class AuraEssenceItem extends Item {
    private static final int RESTORE = 40;

    public AuraEssenceItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.success(stack, true);
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        int maximum = state.maxAura(CharacterAttributePolicy.spiritMaximumAuraBonus(
                state.characterProgress(player.getUuid()).attribute(CharacterProgress.Attribute.SPIRIT)));
        if (state.aura(player.getUuid(), maximum) >= maximum) {
            player.sendMessage(Text.translatable("message.verden_world.aura.full"), true);
            return TypedActionResult.fail(stack);
        }
        state.restoreAura(player.getUuid(), RESTORE, maximum);
        stack.decrementUnlessCreative(1, player);
        player.getItemCooldownManager().set(this, 100);
        MagicVfx.dome(player, "arcane", 30);
        MagicVfx.sound(player.getServerWorld(), player.getPos(), "arcane", 1.4F);
        AbilityService.sendAbilityState(player);
        return TypedActionResult.success(stack, false);
    }
}
