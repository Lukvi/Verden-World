package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.Comparator;

/** Instrumento de orientação que consulta as localidades do atlas, sem teleporte. */
public final class VerdenTravelCompassItem extends Item {
    private static final String[] DIRECTIONS = {
            "norte", "nordeste", "leste", "sudeste",
            "sul", "sudoeste", "oeste", "noroeste"
    };

    public VerdenTravelCompassItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            VerdenTerrain terrain = VerdenWorldMod.terrain();
            java.util.List<Location> known = terrain.locations.stream()
                    .filter(location -> !location.pending)
                    .sorted(Comparator.comparingDouble(location -> distanceSquared(
                            location.x - user.getX(), location.z - user.getZ())))
                    .toList();
            Location nearest = known.isEmpty() ? null : known.get(0);
            boolean alternate = user.isSneaking() && nearest != null
                    && distanceSquared(nearest.x - user.getX(), nearest.z - user.getZ()) < 1600.0;
            Location destination = alternate
                    ? known.stream().filter(location -> location != nearest).findFirst().orElse(nearest)
                    : nearest;

            if (destination == null) {
                user.sendMessage(Text.literal("A bússola não encontrou localidades conhecidas."), false);
            } else {
                double dx = destination.x - user.getX();
                double dz = destination.z - user.getZ();
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance < 40.0) {
                    user.sendMessage(Text.literal("Você está em " + destination.name + ", na região de " + destination.region + "."), false);
                } else {
                    double angle = Math.toDegrees(Math.atan2(dx, -dz));
                    int sector = Math.floorMod((int) Math.round(angle / 45.0), 8);
                    String measure = distance < 1000.0
                            ? Math.round(distance / 10.0) * 10 + " m"
                            : String.format(java.util.Locale.ROOT, "%.1f km", distance / 1000.0);
                    String prefix = alternate ? "Outra localidade próxima: " : "A localidade mapeada mais próxima é ";
                    user.sendMessage(Text.literal(prefix + destination.name + " (" + destination.region + "), a " + measure
                            + " a " + DIRECTIONS[sector] + "."), false);
                }
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    private static double distanceSquared(double dx, double dz) {
        return dx * dx + dz * dz;
    }
}
