package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.core.VerdenCalendar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Itemo de consulta do calendário corrente do mundo. */
public final class VerdenCalendarItem extends Item {
    public VerdenCalendarItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(world.getTime());
            VerdenCalendar.ClockTime time = VerdenCalendar.atDayTicks(world.getTimeOfDay());
            String message = "Calendário de Verden\n"
                    + "Mês " + date.monthNumber() + ", dia " + date.dayOfMonth()
                    + " — " + time.formatted() + "\n"
                    + "Dia " + date.dayOfWorld() + " desde a criação deste mundo.";
            user.sendMessage(net.minecraft.text.Text.literal(message), false);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
