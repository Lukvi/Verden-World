package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.entity.WhaleEntity;
import io.github.lukvi.verdenworld.event.WhaleService;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Baleias do mar aberto. Acréscimo do mod, não vem dos livros. */
public final class WhaleContent {
    private WhaleContent() { }

    public static final EntityType<WhaleEntity> WHALE = Registry.register(Registries.ENTITY_TYPE,
            VerdenWorldMod.id("baleia"), EntityType.Builder
                    .<WhaleEntity>create(WhaleEntity::new, SpawnGroup.MISC)
                    .dimensions(5.0F, 3.0F).maxTrackingRange(12).build("baleia"));

    public static void register() {
        FabricDefaultAttributeRegistry.register(WHALE, MobEntity.createMobAttributes());
        WhaleService.register();
    }
}
