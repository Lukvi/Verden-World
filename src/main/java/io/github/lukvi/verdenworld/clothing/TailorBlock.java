package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.SimpleMerchant;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;
import java.util.Optional;

/** Balcão que abre a loja: peças simples, ou o ateliê, bem mais caro. */
public final class TailorBlock extends Block {
    private final boolean atelier;

    TailorBlock(Settings settings, boolean atelier) {
        super(settings);
        this.atelier = atelier;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        TradeOfferList offers = new TradeOfferList();
        for (ClothingItem piece : Clothing.pieces(atelier)) {
            int price = switch (piece.getType()) {
                case CHESTPLATE -> 24;
                case LEGGINGS -> 18;
                default -> 12;
            };
            if (atelier) price *= 4;
            // Cada espaço de troca leva no máximo uma pilha de 64 Mønters.
            offers.add(new TradeOffer(new TradedItem(VerdenWorldMod.MONTER, Math.min(64, price)),
                    price > 64 ? Optional.of(new TradedItem(VerdenWorldMod.MONTER, price - 64)) : Optional.empty(),
                    new ItemStack(piece), 9999, 0, 0.0F));
        }
        SimpleMerchant merchant = new SimpleMerchant(player);
        merchant.setOffersFromServer(offers);
        merchant.sendOffers(player, Text.literal(atelier ? "Ateliê sob medida" : "Loja de roupas"), 1);
        return ActionResult.SUCCESS;
    }
}
