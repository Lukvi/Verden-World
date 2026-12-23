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
import java.util.List;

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
            Location nearest = terrain.locations.stream()
                    .filter(location -> !location.pending)
                    .min(Comparator.comparingDouble(location -> distanceSquared(
                            location.x - user.getX(), location.z - user.getZ())))
                    .orElse(null);

            if (nearest == null) {
                user.sendMessage(Text.literal("A bússola não encontrou localidades conhecidas."), false);
            } else {
                double dx = nearest.x - user.getX();
                double dz = nearest.z - user.getZ();
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance < 40.0) {
                    user.sendMessage(Text.literal("Você está em " + nearest.name + "."), false);
                } else {
                    double angle = Math.toDegrees(Math.atan2(dx, -dz));
                    int sector = Math.floorMod((int) Math.round(angle / 45.0), 8);
                    String measure = distance < 1000.0
                            ? Math.round(distance / 10.0) * 10 + " m"
                            : String.format(java.util.Locale.ROOT, "%.1f km", distance / 1000.0);
                    user.sendMessage(Text.literal("A localidade mapeada mais próxima é "
                            + nearest.name + ", a " + measure + " a " + DIRECTIONS[sector] + "."), false);
                }
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    private static double distanceSquared(double dx, double dz) {
        return dx * dx + dz * dz;
    }
}
