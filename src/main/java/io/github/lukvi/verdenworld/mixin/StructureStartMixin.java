package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.StructurePlacementPolicy;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Protege as localidades de Verden e arbitra colisões entre estruturas vanilla/mods.
 * Só atua no gerador de Verden; não muda a geração de outros mundos/dimensões.
 */
@Mixin(StructureStart.class)
public abstract class StructureStartMixin {
    private static final int SETTLEMENT_BUFFER = 256;

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void verden$coordinateStructurePlacement(StructureWorldAccess world,
                                                       StructureAccessor structureAccessor,
                                                       ChunkGenerator chunkGenerator,
                                                       Random random,
                                                       BlockBox chunkBox,
                                                       ChunkPos chunkPos,
                                                       CallbackInfo ci) {
        if (!(chunkGenerator instanceof VerdenChunkGenerator)) return;

        StructureStart current = (StructureStart) (Object) this;
        BlockBox bounds = current.getBoundingBox();
        if (bounds == null) return;

        if (verden$isReserved(bounds)) {
            ci.cancel();
            return;
        }

        String currentId = String.valueOf(structureAccessor.getRegistryManager().get(RegistryKeys.STRUCTURE).getId(current.getStructure()));
        ChunkPos currentOrigin = current.getPos();
        for (StructureStart other : structureAccessor.getStructureStarts(chunkPos, candidate -> true)) {
            if (other == current) continue;
            BlockBox otherBounds = other.getBoundingBox();
            // Uma estrutura que já será bloqueada por uma localidade não pode
            // eliminar outra estrutura válida durante o desempate.
            if (otherBounds == null || !bounds.intersects(otherBounds) || verden$isReserved(otherBounds)) continue;

            String otherId = String.valueOf(structureAccessor.getRegistryManager().get(RegistryKeys.STRUCTURE).getId(other.getStructure()));
            ChunkPos otherOrigin = other.getPos();
            if (StructurePlacementPolicy.shouldSuppressCurrentForOverlap(
                    currentId, currentOrigin.x, currentOrigin.z,
                    otherId, otherOrigin.x, otherOrigin.z)) {
                ci.cancel();
                return;
            }
        }
    }

    private static boolean verden$isReserved(BlockBox bounds) {
        if (bounds == null) return false;
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (StructurePlacementPolicy.overlapsReservedArea(
                    location.pending, location.x, location.z, location.flatRadius,
                    SETTLEMENT_BUFFER,
                    bounds.getMinX(), bounds.getMinZ(), bounds.getMaxX(), bounds.getMaxZ())) {
                return true;
            }
        }
        return false;
    }
}
