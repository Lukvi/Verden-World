package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import net.minecraft.item.ArmorItem;
import net.minecraft.registry.Registries;
import java.util.ArrayList;
import java.util.List;

/** O que o alfaiate de cada lugar vende, para a tela de loja do mod. */
public final class TailorGoods {
    private TailorGoods() { }

    /** Estilo da capital mais próxima (0 Flerin, 1 Jord, 2 Veroogh, 3 Nagdaar). */
    static int region(Location town) {
        String[] capitals = {"flerin", "jord", "veroogh", "nagdaar"};
        int best = 3;
        double distance = Double.MAX_VALUE;
        for (int i = 0; i < capitals.length; i++) {
            Location at = VerdenWorldMod.terrain().byId.get(capitals[i]);
            double d = at == null || town == null ? Double.MAX_VALUE : Math.hypot(town.x - at.x, town.z - at.z);
            if (d < distance) {
                distance = d;
                best = i;
            }
        }
        return best;
    }

    public static List<ShopCatalog.Good> goods(String town, boolean fine) {
        int first = region(VerdenWorldMod.terrain().byId.get(town)) * 4;
        List<ShopCatalog.Good> goods = new ArrayList<>();
        for (ClothingItem piece : Clothing.pieces(fine).subList(first, first + 4)) {
            int price = piece.getType() == ArmorItem.Type.CHESTPLATE ? 24
                    : piece.getType() == ArmorItem.Type.LEGGINGS ? 18 : 12;
            goods.add(new ShopCatalog.Good(Registries.ITEM.getId(piece).toString(), 1, fine ? price * 4 : price));
        }
        return goods;
    }
}
