package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.entity.VerdenCritterEntity;
import io.github.lukvi.verdenworld.event.WildLifeService;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Registro das aves e borboletas. */
public final class LifeContent {
    public static final EntityType<VerdenCritterEntity> CRITTER = EntityType.Builder
            .create(VerdenCritterEntity::new, SpawnGroup.AMBIENT)
            .dimensions(0.35F, 0.35F).build("bichinho");

    private LifeContent() { }

    public static void register() {
        Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id("bichinho"), CRITTER);
        FabricDefaultAttributeRegistry.register(CRITTER, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 2));
        WildLifeService.register();
    }
}
