package io.github.lukvi.verdenworld.block;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

/**
 * Calçamento com a cara das ruas que dá luz: ilumina as cidades sem tochas pelo chão. É um bloco
 * comum e maciço, para não confundir quem procura ar ou chão.
 */
public final class LitPaving {
    private LitPaving() { }

    public static void register() {
        for (String name : new String[]{"arenito", "pedra_negra", "diorito", "pedregulho", "tijolo", "barro"})
            add("calcada_luz_" + name, 13);
        add("calcada_luz_pedregulho_fraca", 9);
    }

    private static void add(String name, int light) {
        Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), new Block(AbstractBlock.Settings.create()
                .strength(1.5F, 6.0F).sounds(BlockSoundGroup.STONE).luminance(state -> light)));
    }
}
