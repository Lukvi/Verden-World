package io.github.lukvi.verdenworld.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;

/**
 * Lamparina luminosa de construção inspirada na oficina de Dan.
 * Reutiliza a geometria e os estados de colocação da lanterna do Minecraft.
 */
public final class FairyLampBlock extends LanternBlock {
    public FairyLampBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState()
                .with(WATERLOGGED, false)
                .with(HANGING, false));
    }
}
