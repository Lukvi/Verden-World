package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RumorPolicy;
import io.github.lukvi.verdenworld.core.StampPolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.StampState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** A caderneta: o taverneiro carimba na primeira visita e o livro mostra por onde se andou. */
public final class StampService {
    public static final Item BOOK = new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                stack.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, content(player));
                // O cliente abre o livro pelo que está na mão: manda o conteúdo antes.
                player.playerScreenHandler.sendContentUpdates();
                BookPages.open(player, stack);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    };

    private StampService() { }

    public static void register() {
        Registry.register(Registries.ITEM, VerdenWorldMod.id("caderneta"), BOOK);
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> restore(handler.player));
    }

    /** Chamado quando o jogador abre o balcão: carimba se for taverna ou estalagem de um lugar novo. */
    static void visit(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        // Vale pela casa, não pelo ofício: a adega de Veroogh e a cova de Nagdaar vendem como adega e bar.
        if (!keeper.getCommandTags().contains(ShopTradeService.TAVERN)) return;
        String town = tag(keeper, ShopTradeService.TOWN);
        if (!StampPolicy.TOWNS.contains(town)) return;
        StampState state = StampState.get(player.getServerWorld());
        Map<String, StampState.Stamp> book = state.of(player.getUuid());
        if (book.containsKey(town)) return;
        String sign = tag(keeper, "verden_placa:");
        book.put(town, new StampState.Stamp(sign, player.getServerWorld().getTimeOfDay() / 24000L + 1));
        state.markDirty();
        player.playSoundToPlayer(SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.PLAYERS, 1.0F, 0.6F);
        say(player, "Carimbo na caderneta: " + name(town) + " (" + book.size() + "/" + StampPolicy.TOWNS.size() + ").",
                Formatting.GOLD);
        var recipe = io.github.lukvi.verdenworld.core.OwnTavernPolicy.recipeOf(town);
        if (recipe != null) say(player, "O taverneiro ensina uma receita da casa: " + recipe.dish().name()
                + ". Os fregueses da sua taverna agora podem pedir.", Formatting.AQUA);
        if (book.size() == 1) {
            give(player, new ItemStack(BOOK));
            say(player, "Você ganhou a Caderneta do Viajante. Use-a para ver os carimbos e a próxima taverna.",
                    Formatting.GRAY);
        }
        StampPolicy.Prize prize = StampPolicy.prizeAt(book.size());
        if (prize == null) return;
        give(player, new ItemStack(VerdenWorldMod.MONTER, Math.min(prize.monters(), 64)));
        for (int left = prize.monters() - 64; left > 0; left -= 64)
            give(player, new ItemStack(VerdenWorldMod.MONTER, Math.min(left, 64)));
        for (String item : prize.items())
            give(player, new ItemStack(Registries.ITEM.get(VerdenWorldMod.id(item))));
        player.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8F, 1.0F);
        say(player, "\"" + prize.name() + "\": " + prize.monters() + " Monters"
                + (prize.items().isEmpty() ? "." : " e um presente para a viagem."), Formatting.GREEN);
    }

    /** Devolve a caderneta a quem já tem carimbos e a perdeu. */
    private static void restore(ServerPlayerEntity player) {
        if (StampState.get(player.getServerWorld()).of(player.getUuid()).isEmpty()) return;
        if (!player.getInventory().contains(new ItemStack(BOOK))
                && player.getEnderChestInventory().count(BOOK) == 0) give(player, new ItemStack(BOOK));
    }

    private static WrittenBookContentComponent content(ServerPlayerEntity player) {
        Map<String, StampState.Stamp> book = StampState.get(player.getServerWorld()).of(player.getUuid());
        int stamps = book.size();
        List<RawFilteredPair<Text>> pages = new ArrayList<>();
        StringBuilder first = new StringBuilder("CADERNETA DO\nVIAJANTE\n\n")
                .append(StampPolicy.title(stamps)).append("\n")
                .append(stamps).append(" de ").append(StampPolicy.TOWNS.size()).append(" carimbos\n");
        StampPolicy.Prize next = StampPolicy.next(stamps);
        if (next != null) first.append("Próximo prêmio: ").append(next.stamps()).append("\n");
        Location nearest = null;
        double best = Double.MAX_VALUE;
        for (String id : StampPolicy.TOWNS) {
            Location at = VerdenWorldMod.terrain().byId.get(id);
            if (at == null || book.containsKey(id)) continue;
            double d = Math.hypot(at.x - player.getX(), at.z - player.getZ());
            if (d < best) {
                best = d;
                nearest = at;
            }
        }
        if (nearest != null) first.append("\nMais perto:\n").append(nearest.name).append(", ")
                .append(String.format(java.util.Locale.ROOT, "%.1f", best / 1000).replace('.', ','))
                .append(" km a ").append(RumorPolicy.direction((int) (nearest.x - player.getX()),
                        (int) (nearest.z - player.getZ())));
        pages.add(RawFilteredPair.of(Text.literal(first.toString())));
        var entries = new ArrayList<>(book.entrySet());
        for (int i = 0; i < entries.size(); i += 3) {
            var page = Text.empty();
            for (var entry : entries.subList(i, Math.min(i + 3, entries.size())))
                page.append(Text.literal("✦ " + name(entry.getKey()) + "\n").formatted(Formatting.DARK_RED))
                        .append(Text.literal(entry.getValue().sign().replace('|', ' ') + "\ndia "
                                + entry.getValue().day() + "\n\n").formatted(Formatting.DARK_GRAY));
            pages.add(RawFilteredPair.of(page));
        }
        return new WrittenBookContentComponent(RawFilteredPair.of("Caderneta"), player.getGameProfile().getName(),
                0, pages, true);
    }

    private static String name(String town) {
        Location at = VerdenWorldMod.terrain().byId.get(town);
        return at == null ? town : at.name;
    }

    private static String tag(VerdenResidentEntity keeper, String prefix) {
        return keeper.getCommandTags().stream().filter(t -> t.startsWith(prefix))
                .map(t -> t.substring(prefix.length())).findFirst().orElse("");
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) player.dropItem(stack, false);
    }

    private static void say(ServerPlayerEntity player, String text, Formatting color) {
        player.sendMessage(Text.literal(text).formatted(color), false);
    }
}
