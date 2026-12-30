package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import net.minecraft.item.ArmorItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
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

    private static final String[] COLORS = {"Dourado", "Carmesim", "Azul", "Verde", "Púrpura", "Branco", "Negro"};
    private static final int[] RGB = {0xE2B446, 0xB0202E, 0x2F5FB0, 0x2F7D4A, 0x7B3FA0, 0xEDEAE0, 0x26222A};
    private static final String COLOR = "verden_cor_";

    private static int chosen(ServerPlayerEntity player) {
        for (String tag : player.getCommandTags())
            if (tag.startsWith(COLOR)) return Math.floorMod(Integer.parseInt(tag.substring(COLOR.length())), RGB.length);
        return 0;
    }

    public static String colorName(ServerPlayerEntity player) { return COLORS[chosen(player)]; }

    public static void nextColor(ServerPlayerEntity player) {
        int next = (chosen(player) + 1) % RGB.length;
        player.getCommandTags().removeIf(tag -> tag.startsWith(COLOR));
        player.addCommandTag(COLOR + next);
    }

    /** Aplica a cor escolhida e borda o nome de quem encomendou. */
    public static ItemStack tailored(ServerPlayerEntity player, Item item, int rgb) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(rgb, false));
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.translatable(item.getTranslationKey())
                .append(" · " + player.getName().getString()).styled(style -> style.withItalic(false)));
        return stack;
    }

    public static int color(ServerPlayerEntity player) { return RGB[chosen(player)]; }

    /** O alfaiate repara no que o freguês veste. */
    public static String comment(ServerPlayerEntity player, String town) {
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof ClothingItem piece))
            return chest.isEmpty() ? "Sem casaco? Deixe-me cuidar disso." : "Essa armadura aperta. Quer algo leve?";
        if (chest.isDamaged() && chest.getDamage() > chest.getMaxDamage() / 2)
            return "Esse casaco já viu dias melhores.";
        int region = region(VerdenWorldMod.terrain().byId.get(town));
        if (region == 2 && piece.warmth < 0) return "Tecido fino aqui no Norte? Vai congelar!";
        if (region == 0 && piece.warmth > 0) return "Lã em Flerin? Você vai derreter.";
        if (Clothing.pieces(true).contains(piece)) return "Que corte! Reconheço um trabalho sob medida.";
        return "Caiu bem. Já pensou em um sob medida?";
    }

    /** Itens de viagem, vendidos no balcão junto das mercadorias da casa. */
    public static final List<ShopCatalog.Good> TRAVEL = List.of(
            new ShopCatalog.Good("verden_world:cantil", 1, 14),
            new ShopCatalog.Good("verden_world:garrafa_termica", 1, 18));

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
