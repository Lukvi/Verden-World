package io.github.lukvi.verdenworld.farm;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CropPolicy;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.item.ItemConvertible;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

import java.util.function.Supplier;

/** Cultura que cresce o dobro no clima de casa. */
public final class VerdenCrop extends CropBlock {
    final CropPolicy.Crop crop;
    private final Supplier<ItemConvertible> seed;

    VerdenCrop(Settings settings, CropPolicy.Crop crop, Supplier<ItemConvertible> seed) {
        super(settings);
        this.crop = crop;
        this.seed = seed;
    }

    @Override
    protected ItemConvertible getSeedsItem() {
        return seed.get();
    }

    static CropPolicy.Climate climate(BlockPos pos) {
        var column = VerdenWorldMod.terrain().sample(pos.getX(), pos.getZ());
        return CropPolicy.climate(column.biomeClass, column.mcBiome);
    }

    @Override
    protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        super.randomTick(state, world, pos, random);
        BlockState now = world.getBlockState(pos);
        if (now.isOf(this) && climate(pos) == crop.home()) super.randomTick(now, world, pos, random);
    }
}
