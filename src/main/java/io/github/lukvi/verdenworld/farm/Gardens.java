package io.github.lukvi.verdenworld.farm;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CropPolicy;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Registro das culturas, mudas achadas no mato e colheitas gigantes. */
public final class Gardens {
    public static final Map<String, VerdenCrop> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    private Gardens() { }

    public static void register() {
        for (CropPolicy.Crop crop : CropPolicy.ALL) {
            VerdenCrop block = Registry.register(Registries.BLOCK, VerdenWorldMod.id(crop.id() + "_plantado"),
                    new VerdenCrop(AbstractBlock.Settings.copy(Blocks.WHEAT), crop, () -> ITEMS.get(crop.id())));
            BLOCKS.put(crop.id(), block);
            ITEMS.put(crop.id(), Registry.register(Registries.ITEM, VerdenWorldMod.id(crop.id()),
                    new AliasedBlockItem(block, new Item.Settings().food(food(crop.hunger(), crop.saturation())))));
        }
        dish("sopa_da_horta", 10, 0.8f);
        dish("torta_de_morango", 8, 0.6f);
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (!(world instanceof ServerWorld server) || !(player instanceof ServerPlayerEntity picker)
                    || picker.isCreative()
                    || !(server.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
            if (state.getBlock() instanceof VerdenCrop plant) {
                if (plant.isMature(state) && picker.getRandom().nextInt(CropPolicy.GIANT_ONE_IN) == 0)
                    giant(server, picker, pos, plant.crop);
            } else if (wild(state.getBlock()) && picker.getRandom().nextInt(CropPolicy.FORAGE_ONE_IN) == 0) {
                var crop = CropPolicy.of(VerdenCrop.climate(pos));
                Block.dropStack(server, pos, new ItemStack(ITEMS.get(crop.id())));
                picker.sendMessage(Text.literal("Havia uma muda no mato: " + crop.name()
                        + ". Plante em terra arada.").formatted(Formatting.GREEN), true);
            }
        });
    }

    private static boolean wild(Block block) {
        return block == Blocks.SHORT_GRASS || block == Blocks.TALL_GRASS || block == Blocks.FERN
                || block == Blocks.LARGE_FERN || block == Blocks.DEAD_BUSH;
    }

    static void giant(ServerWorld world, ServerPlayerEntity picker, net.minecraft.util.math.BlockPos pos,
                      CropPolicy.Crop crop) {
        double kilos = CropPolicy.giantKilos(picker.getRandom().nextInt(1 << 20));
        String name = crop.name() + " gigante, " + String.format(Locale.ROOT, "%.1f", kilos).replace('.', ',') + " kg";
        ItemStack trophy = new ItemStack(ITEMS.get(crop.id()));
        trophy.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name)
                .styled(s -> s.withItalic(false).withColor(Formatting.GOLD)));
        trophy.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        Block.dropStack(world, pos, trophy);
        Block.dropStack(world, pos, new ItemStack(ITEMS.get(crop.id()), CropPolicy.GIANT_BONUS));
        world.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 0.7F, 1.2F);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30, 0.5, 0.4, 0.5, 0);
        picker.sendMessage(Text.literal("Colheita gigante! " + name + ".").formatted(Formatting.GOLD), false);
    }

    private static FoodComponent food(int hunger, float saturation) {
        return new FoodComponent.Builder().nutrition(hunger).saturationModifier(saturation).build();
    }

    private static void dish(String id, int hunger, float saturation) {
        ITEMS.put(id, Registry.register(Registries.ITEM, VerdenWorldMod.id(id),
                new Item(new Item.Settings().food(food(hunger, saturation)))));
    }
}
