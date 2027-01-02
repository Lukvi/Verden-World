package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.TravelPassportPolicy;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** Os carimbos ficam nas marcas do jogador, que o jogo já salva. */
public final class TravelPassport {
    private static final String TAG = "verden_carimbo:";

    private TravelPassport() { }

    public static int stamps(Entity traveler) {
        return (int) traveler.getCommandTags().stream().filter(t -> t.startsWith(TAG)).count();
    }

    public static boolean has(Entity traveler, String town) {
        return traveler.getCommandTags().contains(TAG + town);
    }

    /** Chamado na chegada; {@code destination} é o nome mostrado na viagem. Passeios não carimbam. */
    static void arrived(Entity traveler, String destination) {
        Location town = VerdenWorldMod.terrain().locations.stream()
                .filter(l -> l.isSettlement() && l.name.equals(destination)).findFirst().orElse(null);
        if (town == null || !traveler.addCommandTag(TAG + town.id)) return;
        if (!(traveler instanceof ServerPlayerEntity player)) return;
        int count = stamps(player);
        player.sendMessage(Text.literal("Passaporte: carimbo de " + town.name + " (" + count + ")."), false);
        player.playSoundToPlayer(SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        int reward = TravelPassportPolicy.reward(count);
        if (reward > 0) {
            player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, reward));
            player.sendMessage(Text.literal("Agora você é conhecido como " + TravelPassportPolicy.title(count)
                    + "! Prêmio: " + reward + " Mønters."), false);
            player.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.7F, 1.0F);
        }
    }
}
