package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.event.AbilityService;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.TypedActionResult;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Página consumível que registra uma habilidade canônica específica após estudo. */
public final class KnowledgePageItem extends Item {
    private final String abilityId;

    public KnowledgePageItem(String abilityId, Settings settings) {
        super(settings);
        this.abilityId = abilityId;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient) return TypedActionResult.success(user.getStackInHand(hand), true);
        if (user instanceof ServerPlayerEntity player) {
            AbilityService.studyFromPage(player, abilityId, player.getStackInHand(hand));
        }
        return TypedActionResult.success(user.getStackInHand(hand), false);
    }
}
