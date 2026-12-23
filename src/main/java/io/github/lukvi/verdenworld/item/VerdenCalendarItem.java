package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Calendário portátil: data, hora e acontecimentos anunciados na região atual. */
public final class VerdenCalendarItem extends Item {
    public VerdenCalendarItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(world.getTime());
            VerdenCalendar.ClockTime time = VerdenCalendar.atDayTicks(world.getTimeOfDay());
            Location nearest = VerdenWorldMod.terrain().nearestLocation(user.getBlockX(), user.getBlockZ());
            String region = nearest.region.toLowerCase(java.util.Locale.ROOT);
            StringBuilder message = new StringBuilder("Calendário de Verden\n")
                    .append("Mês ").append(date.monthNumber()).append(", dia ").append(date.dayOfMonth())
                    .append(" — ").append(time.formatted()).append("\n")
                    .append("Dia ").append(date.dayOfWorld()).append(" desde a criação deste mundo.\n")
                    .append("Região: ").append(region).append("\n\n")
                    .append("Acontecimentos locais:\n");
            var events = PlayerProgressState.get(serverWorld).worldEvents()
                    .upcomingFrom(date.dayOfWorld(), region, 5);
            if (events.isEmpty()) {
                message.append("Nenhum anúncio para esta região.");
            } else {
                for (WorldEvent event : events) {
                    message.append(event.phaseOn(date.dayOfWorld()) == WorldEvent.Phase.ACTIVE
                                    ? "• Em andamento: " : "• Dia " + event.startDay() + ": ")
                            .append(event.title()).append(" (")
                            .append(event.durationDays()).append(" dias)\n");
                }
            }
            user.sendMessage(Text.literal(message.toString()), false);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
