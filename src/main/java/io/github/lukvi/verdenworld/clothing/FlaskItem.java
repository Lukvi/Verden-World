package io.github.lukvi.verdenworld.clothing;

import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import java.util.List;

/** Seis goles por carga. O cantil enche na água; a garrafa térmica, no fogo de acampamento. */
public final class FlaskItem extends Item {
    private static final int SIPS = 6;
    private final boolean hot;

    FlaskItem(Settings settings, boolean hot) {
        super(settings);
        this.hot = hot;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!hot) {
            BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK
                    && world.getFluidState(hit.getBlockPos()).getFluid() == Fluids.WATER) {
                stack.setDamage(0);
                user.playSound(SoundEvents.ITEM_BOTTLE_FILL, 1.0F, 1.0F);
                return TypedActionResult.success(stack, world.isClient);
            }
        }
        if (stack.getDamage() >= SIPS) return TypedActionResult.fail(stack);
        return ItemUsage.consumeHeldItem(world, user, hand);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        var state = context.getWorld().getBlockState(context.getBlockPos());
        if (!hot || !(state.isOf(Blocks.CAMPFIRE) || state.isOf(Blocks.SOUL_CAMPFIRE))) return ActionResult.PASS;
        context.getStack().setDamage(0);
        context.getWorld().playSound(null, context.getBlockPos(), SoundEvents.ITEM_BOTTLE_FILL,
                SoundCategory.PLAYERS, 1.0F, 0.8F);
        return ActionResult.success(context.getWorld().isClient);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (user instanceof ServerPlayerEntity player) {
            ClimateService.drink(player, hot);
            if (!player.getAbilities().creativeMode) stack.setDamage(Math.min(SIPS, stack.getDamage() + 1));
        }
        return stack;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) { return UseAction.DRINK; }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) { return 32; }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> lines, TooltipType type) {
        lines.add(Text.literal((SIPS - stack.getDamage()) + " de " + SIPS + " goles")
                .formatted(hot ? Formatting.GOLD : Formatting.AQUA));
        lines.add(Text.literal(hot ? "Use numa fogueira para reaquecer" : "Use na água para encher")
                .formatted(Formatting.GRAY));
    }
}
