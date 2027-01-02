package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.FishPolicy;
import io.github.lukvi.verdenworld.player.FishState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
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

/** Cada peixe fisgado em Verden vira uma espécie da água onde caiu, anotada no Caderno do Pescador. */
public final class FishingService {
    public static final Item BOOK = new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                stack.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, content(player));
                player.playerScreenHandler.sendContentUpdates();
                BookPages.open(player, stack);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    };

    private FishingService() { }

    public static void register() {
        Registry.register(Registries.ITEM, VerdenWorldMod.id("caderno_pescador"), BOOK);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            if (!FishState.get(player.getServerWorld()).of(player.getUuid()).isEmpty()
                    && !player.getInventory().contains(new ItemStack(BOOK))
                    && player.getEnderChestInventory().count(BOOK) == 0) give(player, new ItemStack(BOOK));
        });
    }

    /** Chamado quando a linha é recolhida com alguma coisa. Botas e lixo não contam. */
    public static void reeled(ServerWorld world, ServerPlayerEntity player, FishingBobberEntity bobber) {
        if (player.isSpectator() || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        if (world.getEntitiesByClass(ItemEntity.class, bobber.getBoundingBox().expand(1.5),
                e -> e.age == 0 && e.getStack().isIn(ItemTags.FISHES)).isEmpty()) return;
        var column = VerdenWorldMod.terrain().sample(bobber.getBlockX(), bobber.getBlockZ());
        var water = FishPolicy.water(column.biomeClass, column.mcBiome, column.sea, column.lake);
        int minute = DailyRoutine.minuteOfDay(world.getTimeOfDay());
        var random = new java.util.Random(player.getRandom().nextLong());
        var fish = FishPolicy.pick(water, minute < 5 * 60 || minute >= 19 * 60, world.isRaining(), random);
        record(player, fish, FishPolicy.size(fish, random));
    }

    static void record(ServerPlayerEntity player, FishPolicy.Fish fish, int cm) {
        FishState state = FishState.get(player.getServerWorld());
        Map<String, FishState.Catch> book = state.of(player.getUuid());
        FishState.Catch old = book.get(fish.id());
        boolean fresh = old == null, record = !fresh && cm > old.best();
        if (book.isEmpty()) {
            give(player, new ItemStack(BOOK));
            say(player, "Você começou um Caderno do Pescador. Use-o para ver o que ainda falta fisgar.", Formatting.GRAY);
        }
        book.put(fish.id(), fresh ? new FishState.Catch(1, cm)
                : new FishState.Catch(old.count() + 1, Math.max(cm, old.best())));
        state.markDirty();
        String line = fish.name() + ", " + cm + " cm";
        if (!fresh && !record) {
            player.sendMessage(Text.literal(line).formatted(Formatting.AQUA), true);
            return;
        }
        say(player, line + (fresh ? " — novo no caderno!" : " — seu maior até agora!"),
                fish.legendary() ? Formatting.LIGHT_PURPLE : Formatting.AQUA);
        if (!fresh) return;
        if (fish.legendary()) {
            ItemStack trophy = new ItemStack(Items.SALMON);
            trophy.set(DataComponentTypes.CUSTOM_NAME, Text.literal(fish.name() + " (" + cm + " cm)")
                    .styled(s -> s.withItalic(false).withColor(Formatting.LIGHT_PURPLE)));
            trophy.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
            give(player, trophy);
            player.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }
        var prize = FishPolicy.prizeAt(book.size());
        if (prize == null) return;
        for (int left = prize.monters(); left > 0; left -= 64)
            give(player, new ItemStack(VerdenWorldMod.MONTER, Math.min(left, 64)));
        say(player, "\"" + prize.title() + "\": " + prize.monters() + " Monters.", Formatting.GREEN);
    }

    private static WrittenBookContentComponent content(ServerPlayerEntity player) {
        Map<String, FishState.Catch> book = FishState.get(player.getServerWorld()).of(player.getUuid());
        List<RawFilteredPair<Text>> pages = new ArrayList<>();
        String title = "Curioso";
        for (var prize : FishPolicy.PRIZES) if (book.size() >= prize.species()) title = prize.title();
        var next = FishPolicy.next(book.size());
        pages.add(RawFilteredPair.of(Text.literal("CADERNO DO\nPESCADOR\n\n" + title + "\n" + book.size() + " de "
                + FishPolicy.ALL.size() + " espécies\n"
                + (next == null ? "" : "Próximo prêmio: " + next.species() + "\n")
                + "\nCada água tem os seus peixes. Alguns só mordem à noite ou na chuva.")));
        for (var water : FishPolicy.Water.values()) {
            var page = Text.literal(water.title.toUpperCase(java.util.Locale.ROOT) + "\n\n").formatted(Formatting.DARK_BLUE);
            for (var fish : FishPolicy.of(water)) {
                var caught = book.get(fish.id());
                page.append(caught == null
                        ? Text.literal("??? — " + fish.when().hint + "\n\n").formatted(Formatting.GRAY)
                        : Text.literal(fish.name() + "\n" + caught.best() + " cm, " + caught.count() + "x\n")
                                .formatted(fish.legendary() ? Formatting.DARK_PURPLE : Formatting.BLACK));
            }
            pages.add(RawFilteredPair.of(page));
        }
        return new WrittenBookContentComponent(RawFilteredPair.of("Caderno"), player.getGameProfile().getName(),
                0, pages, true);
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) player.dropItem(stack, false);
    }

    private static void say(ServerPlayerEntity player, String text, Formatting color) {
        player.sendMessage(Text.literal(text).formatted(color), false);
    }
}
